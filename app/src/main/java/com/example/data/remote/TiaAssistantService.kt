package com.example.data.remote

import com.example.BuildConfig
import com.example.domain.model.ScoredProduct
import com.example.domain.model.TiaMessage
import com.example.domain.model.UserHealthProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import kotlin.math.roundToInt

class TiaAssistantService(
    private val okHttpClient: OkHttpClient
) {
    suspend fun askTia(
        userPrompt: String,
        product: ScoredProduct?,
        profile: UserHealthProfile,
        history: List<TiaMessage>
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GROQ_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GROQ_API_KEY") {
            return@withContext buildLocalGroundedAnswer(userPrompt, product, profile)
        }

        val systemContext = buildString {
            appendLine("You are TIA, TruthIn's concise, evidence-based packaged food nutrition assistant.")
            appendLine("Keep answers crisp (3–5 sentences or short bullets), practical, and grounded strictly in the provided label data and user profile.")
            appendLine("User Health Profile:")
            appendLine("- Rules: No Added Sugar=${profile.noAddedSugar}, 100% Veg=${profile.vegOnly}, Low Sodium=${profile.lowSodium}, Gluten Free=${profile.glutenFree}, Dairy Free=${profile.dairyFree}, Kids Safe=${profile.kidsSafe}")
            appendLine("- Conditions: ${profile.conditions.joinToString(", ") { it.label }.ifEmpty { "None" }}")
            appendLine("- Blacklisted Ingredients: ${profile.blacklistedIngredients.joinToString(", ").ifEmpty { "None" }}")
            if (product != null) {
                val n = product.data.nutritionPer100g
                appendLine("Current Product: ${product.data.productName} by ${product.data.brandName}")
                appendLine("- Objective Score: ${product.objectiveScore}/100 (NOVA ${product.novaGroup})")
                appendLine("- MatchMeter: ${product.matchMeter.status.label} — ${product.matchMeter.reasons.joinToString("; ")}")
                appendLine("- Nutrition/100g: ${n.caloriesKcal} kcal, Protein ${n.proteinG}g, Carbs ${n.carbsG}g, Sugar ${n.totalSugarG}g (Added ${n.addedSugarG}g), Fat ${n.totalFatG}g (Sat ${n.saturatedFatG}g, Trans ${n.transFatG}g), Sodium ${n.sodiumMg}mg, Fibre ${n.fiberG}g")
                appendLine("- Ingredients: ${product.data.rawIngredientsText}")
                if (product.claimChecks.isNotEmpty()) {
                    appendLine("- Claim Checks: ${product.claimChecks.joinToString("; ") { "${it.claim}: ${it.badge} (${it.explanation})" }}")
                }
            }
        }

        val messages = JSONArray().apply {
            put(JSONObject().put("role", "system").put("content", systemContext))
            history.takeLast(6).forEach { msg ->
                put(JSONObject().put("role", if (msg.isUser) "user" else "assistant").put("content", msg.text))
            }
            put(JSONObject().put("role", "user").put("content", userPrompt))
        }

        val payload = JSONObject().apply {
            put("model", "llama-3.3-70b-versatile")
            put("temperature", 0.3)
            put("max_tokens", 320)
            put("messages", messages)
        }

        val request = Request.Builder()
            .url("https://api.groq.com/openai/v1/chat/completions")
            .header("Authorization", "Bearer $apiKey")
            .header("Content-Type", "application/json")
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()

        runCatching {
            okHttpClient.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException("Groq TIA error ${response.code}")
                }
                JSONObject(body)
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                    .trim()
            }
        }.getOrElse {
            buildLocalGroundedAnswer(userPrompt, product, profile)
        }
    }

    private fun buildLocalGroundedAnswer(
        prompt: String,
        product: ScoredProduct?,
        profile: UserHealthProfile
    ): String {
        val q = prompt.lowercase()
        if (product == null) {
            return buildString {
                appendLine("Your active MatchMeter watches: ${activeRulesSummary(profile)}.")
                if (profile.blacklistedIngredients.isNotEmpty()) {
                    appendLine("Custom blacklist alerts: ${profile.blacklistedIngredients.joinToString(", ")}.")
                }
                append("Open any product or scan a label to ask about specific INS additives, cover claims, or swaps. (Add GROQ_API_KEY in AI Studio Secrets for open-ended Groq AI replies.)")
            }
        }

        val n = product.data.nutritionPer100g
        return when {
            q.contains("claim") || q.contains("true") || q.contains("mislead") -> {
                if (product.claimChecks.isEmpty()) {
                    "${product.data.productName} has no front marketing claims recorded. Its TruthIn score is ${product.objectiveScore}/100 (NOVA ${product.novaGroup})."
                } else {
                    product.claimChecks.joinToString("\n") { "• ${it.claim} [${it.badge}]: ${it.explanation}" }
                }
            }
            q.contains("sugar") || q.contains("diabet") -> {
                "${product.data.productName} has ${n.totalSugarG}g total sugar (${n.addedSugarG}g added sugar) per 100g, plus ${n.fiberG}g fibre. MatchMeter verdict: ${product.matchMeter.status.label}."
            }
            q.contains("additive") || q.contains("ins") || q.contains("safe") || q.contains("harm") -> {
                val risky = product.ingredientAnalyses.filter { it.riskTier.name != "SAFE" }
                if (risky.isEmpty()) {
                    "Great news — zero high-risk INS/E-number additives were detected in ${product.data.productName} (NOVA ${product.novaGroup})."
                } else {
                    "Flagged ingredients in ${product.data.productName}:\n" +
                        risky.take(4).joinToString("\n") { "• ${it.badge} — ${it.rawText}: ${it.explanation}" }
                }
            }
            else -> {
                buildString {
                    appendLine("${product.data.productName} scores ${product.objectiveScore}/100 (NOVA ${product.novaGroup}) — ${product.matchMeter.headline}.")
                    appendLine("Per 100g: ${n.proteinG}g protein, ${n.fiberG}g fibre, ${n.addedSugarG}g added sugar, ${n.sodiumMg.roundToInt()}mg sodium.")
                    append(product.matchMeter.reasons.firstOrNull().orEmpty())
                }
            }
        }
    }

    private fun activeRulesSummary(p: UserHealthProfile): String = buildList {
        if (p.noAddedSugar) add("No Added Sugar")
        if (p.vegOnly) add("100% Veg")
        if (p.lowSodium) add("Low Sodium")
        if (p.glutenFree) add("Gluten Free")
        if (p.dairyFree) add("Dairy Free")
        if (p.kidsSafe) add("Kids Safe")
    }.ifEmpty { listOf("Standard Nutrition") }.joinToString(", ")
}
