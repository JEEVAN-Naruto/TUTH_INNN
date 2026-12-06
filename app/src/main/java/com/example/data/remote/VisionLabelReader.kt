package com.example.data.remote

import com.example.BuildConfig
import com.example.domain.model.ExtractedPackageData
import com.example.domain.model.FoodCategory
import com.example.domain.model.NutritionPer100g
import com.example.domain.model.ScanSource
import com.example.domain.model.VegNonVegMark
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

interface VisionLabelReader {
    suspend fun extractPackageData(labeledBase64Images: List<Pair<String, String>>): Result<ExtractedPackageData>
}

object PackageJsonParser {
    const val EXTRACTION_PROMPT = """
You are a precision food-packaging label extraction engine for TruthIn.
Inspect ALL provided images (Front Cover, Ingredients List, Nutrition Facts Table) and return ONLY a single valid JSON object matching this exact schema (use null or 0 if not visible; never invent ingredients):
{
  "product_name": "string",
  "brand_name": "string",
  "net_weight_or_volume": "string",
  "category_guess": "Snacks | Dairy | Beverages | Cereals | Biscuits | Sauces",
  "fssai_license_number": "14-digit string or null",
  "veg_nonveg_mark": "GREEN_DOT_VEG | BROWN_DOT_NON_VEG | UNKNOWN",
  "front_marketing_claims": ["No Added Sugar", "Whole Wheat"],
  "serving_size_g": 30,
  "nutrition_per_100g": {
    "calories_kcal": 0,
    "protein_g": 0,
    "carbs_g": 0,
    "total_sugar_g": 0,
    "added_sugar_g": 0,
    "total_fat_g": 0,
    "saturated_fat_g": 0,
    "trans_fat_g": 0,
    "sodium_mg": 0,
    "fiber_g": 0
  },
  "raw_ingredients_text": "exact comma-separated ingredients text",
  "parsed_ingredients_list": ["ingredient 1 in exact label order preserving INS/E-numbers and %"],
  "allergen_warnings": ["Contains Wheat, Milk"],
  "expiry_or_batch_details": "string or null"
}
"""

    fun parseExtractedJson(rawContent: String, source: ScanSource): ExtractedPackageData {
        val trimmed = rawContent.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val startIdx = trimmed.indexOf('{')
        val endIdx = trimmed.lastIndexOf('}')
        val jsonStr = if (startIdx >= 0 && endIdx > startIdx) trimmed.substring(startIdx, endIdx + 1) else trimmed

        val root = JSONObject(jsonStr)
        val nut = root.optJSONObject("nutrition_per_100g") ?: JSONObject()

        val parsedList = root.optJSONArray("parsed_ingredients_list").toCleanStringList()
        val rawIng = root.optString("raw_ingredients_text").ifBlank { parsedList.joinToString(", ") }
        val finalIngredients = if (parsedList.isNotEmpty()) parsedList else rawIng
            .split(Regex(",(?![^()\\[\\]]*[)\\]])"))
            .map { it.trim().trimEnd('.') }
            .filter { it.isNotEmpty() }

        return ExtractedPackageData(
            barcode = null,
            productName = root.optString("product_name").ifBlank { "Scanned Packaged Food" },
            brandName = root.optString("brand_name").ifBlank { "Label Scan" },
            netWeightOrVolume = root.optString("net_weight_or_volume").ifBlank { "100 g" },
            category = FoodCategory.fromRaw(root.optString("category_guess")),
            fssaiLicenseNumber = root.optString("fssai_license_number").takeIf { it.isNotBlank() && it != "null" },
            vegNonVegMark = VegNonVegMark.fromRaw(root.optString("veg_nonveg_mark")),
            frontMarketingClaims = root.optJSONArray("front_marketing_claims").toCleanStringList(),
            nutritionPer100g = NutritionPer100g(
                caloriesKcal = nut.safeDouble("calories_kcal"),
                proteinG = nut.safeDouble("protein_g"),
                carbsG = nut.safeDouble("carbs_g"),
                totalSugarG = nut.safeDouble("total_sugar_g"),
                addedSugarG = nut.safeDouble("added_sugar_g"),
                totalFatG = nut.safeDouble("total_fat_g"),
                saturatedFatG = nut.safeDouble("saturated_fat_g"),
                transFatG = nut.safeDouble("trans_fat_g"),
                sodiumMg = nut.safeDouble("sodium_mg"),
                fiberG = nut.safeDouble("fiber_g")
            ),
            servingSizeG = root.safeDouble("serving_size_g").takeIf { it > 0.0 } ?: 30.0,
            rawIngredientsText = rawIng,
            parsedIngredientsList = finalIngredients,
            allergenWarnings = root.optJSONArray("allergen_warnings").toCleanStringList(),
            expiryOrBatchDetails = root.optString("expiry_or_batch_details").takeIf { it.isNotBlank() && it != "null" },
            source = source
        )
    }

    private fun JSONObject.safeDouble(key: String): Double {
        val v = optDouble(key, 0.0)
        return if (v.isNaN() || v.isInfinite()) 0.0 else v
    }

    private fun JSONArray?.toCleanStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { i ->
            optString(i).trim().takeIf { it.isNotEmpty() && it != "null" }
        }
    }
}

class GroqVisionLabelReader(
    private val okHttpClient: OkHttpClient
) : VisionLabelReader {

    override suspend fun extractPackageData(
        labeledBase64Images: List<Pair<String, String>>
    ): Result<ExtractedPackageData> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GROQ_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GROQ_API_KEY") {
            return@withContext Result.failure(
                IllegalStateException("GROQ_API_KEY is not configured. Add your free Groq API key in the AI Studio Secrets panel to scan package photos with Groq Vision.")
            )
        }
        if (labeledBase64Images.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Please attach at least one package photo."))
        }

        runCatching {
            val contentArray = JSONArray().apply {
                val labelsNote = labeledBase64Images.joinToString(", ") { it.first }
                put(JSONObject().apply {
                    put("type", "text")
                    put("text", "${PackageJsonParser.EXTRACTION_PROMPT}\nAttached photo sections: $labelsNote.")
                })
                labeledBase64Images.forEach { (_, b64) ->
                    put(JSONObject().apply {
                        put("type", "image_url")
                        put("image_url", JSONObject().apply {
                            put("url", "data:image/jpeg;base64,$b64")
                        })
                    })
                }
            }

            val payload = JSONObject().apply {
                put("model", "meta-llama/llama-4-scout-17b-16e-instruct")
                put("temperature", 0.1)
                put("response_format", JSONObject().put("type", "json_object"))
                put("messages", JSONArray().put(
                    JSONObject().apply {
                        put("role", "user")
                        put("content", contentArray)
                    }
                ))
            }

            val request = Request.Builder()
                .url("https://api.groq.com/openai/v1/chat/completions")
                .header("Authorization", "Bearer $apiKey")
                .header("Content-Type", "application/json")
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                val respBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException("Groq Vision API error (${response.code}): ${respBody.take(220)}")
                }
                val root = JSONObject(respBody)
                val messageContent = root.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                PackageJsonParser.parseExtractedJson(messageContent, ScanSource.GROQ_VISION)
            }
        }
    }
}

class OcrSpaceVisionLabelReader(
    private val okHttpClient: OkHttpClient
) : VisionLabelReader {

    override suspend fun extractPackageData(
        labeledBase64Images: List<Pair<String, String>>
    ): Result<ExtractedPackageData> = withContext(Dispatchers.IO) {
        val ocrKey = BuildConfig.OCR_SPACE_API_KEY
        if (ocrKey.isBlank() || ocrKey == "MY_OCR_SPACE_API_KEY") {
            return@withContext Result.failure(
                IllegalStateException("OCR_SPACE_API_KEY is not configured. Add your free OCR.space API key in the AI Studio Secrets panel or switch to Groq Vision.")
            )
        }
        if (labeledBase64Images.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Please attach at least one package photo."))
        }

        runCatching {
            val combinedOcrText = buildString {
                labeledBase64Images.forEach { (section, b64) ->
                    val formBody = FormBody.Builder()
                        .add("base64Image", "data:image/jpeg;base64,$b64")
                        .add("OCREngine", "2")
                        .add("isTable", "true")
                        .add("scale", "true")
                        .build()

                    val request = Request.Builder()
                        .url("https://api.ocr.space/parse/image")
                        .header("apikey", ocrKey)
                        .post(formBody)
                        .build()

                    okHttpClient.newCall(request).execute().use { response ->
                        val body = response.body?.string().orEmpty()
                        if (!response.isSuccessful) {
                            throw IOException("OCR.space error (${response.code}): ${body.take(180)}")
                        }
                        val json = JSONObject(body)
                        val parsedResults = json.optJSONArray("ParsedResults")
                        val text = parsedResults?.optJSONObject(0)?.optString("ParsedText").orEmpty()
                        if (text.isNotBlank()) {
                            appendLine("=== $section ===")
                            appendLine(text)
                        }
                    }
                }
            }.trim()

            if (combinedOcrText.isBlank()) {
                throw IOException("OCR.space could not detect readable text on the package photos. Try sharper lighting.")
            }

            val groqKey = BuildConfig.GROQ_API_KEY
            if (groqKey.isNotBlank() && groqKey != "MY_GROQ_API_KEY") {
                structureOcrWithGroq(combinedOcrText, groqKey)
            } else {
                parseOcrHeuristically(combinedOcrText)
            }
        }
    }

    private fun structureOcrWithGroq(ocrText: String, groqKey: String): ExtractedPackageData {
        val payload = JSONObject().apply {
            put("model", "llama-3.3-70b-versatile")
            put("temperature", 0.1)
            put("response_format", JSONObject().put("type", "json_object"))
            put("messages", JSONArray().put(
                JSONObject().apply {
                    put("role", "user")
                    put("content", "${PackageJsonParser.EXTRACTION_PROMPT}\n\nRaw OCR Text:\n$ocrText")
                }
            ))
        }

        val request = Request.Builder()
            .url("https://api.groq.com/openai/v1/chat/completions")
            .header("Authorization", "Bearer $groqKey")
            .header("Content-Type", "application/json")
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                return parseOcrHeuristically(ocrText)
            }
            val content = JSONObject(body)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
            return PackageJsonParser.parseExtractedJson(content, ScanSource.OCR_SPACE)
        }
    }

    private fun parseOcrHeuristically(ocrText: String): ExtractedPackageData {
        val lines = ocrText.lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("===") }
        val productName = lines.firstOrNull()?.take(60) ?: "OCR Scanned Package"
        val fssai = Regex("\\b\\d{14}\\b").find(ocrText)?.value
        val ingredientsMatch = Regex("(?i)ingredients\\s*:?\\s*([^\\n]+(?:\\n[^\\n]+){0,3})").find(ocrText)
        val rawIngredients = ingredientsMatch?.groupValues?.getOrNull(1)?.replace("\n", " ")?.trim().orEmpty()
        val parsed = rawIngredients.split(",").map { it.trim() }.filter { it.isNotEmpty() }

        fun findMetric(pattern: String): Double {
            val m = Regex(pattern, RegexOption.IGNORE_CASE).find(ocrText)
            return m?.groupValues?.getOrNull(1)?.toDoubleOrNull() ?: 0.0
        }

        return ExtractedPackageData(
            productName = productName,
            brandName = lines.getOrNull(1)?.take(32) ?: "OCR Extract",
            category = FoodCategory.fromRaw(ocrText),
            fssaiLicenseNumber = fssai,
            vegNonVegMark = VegNonVegMark.UNKNOWN,
            nutritionPer100g = NutritionPer100g(
                caloriesKcal = findMetric("(?:energy|calories)[^0-9]*([0-9]+(?:\\.[0-9]+)?)"),
                proteinG = findMetric("protein[^0-9]*([0-9]+(?:\\.[0-9]+)?)"),
                carbsG = findMetric("carbohydrat[^0-9]*([0-9]+(?:\\.[0-9]+)?)"),
                totalSugarG = findMetric("(?:total\\s+)?sugars?[^0-9]*([0-9]+(?:\\.[0-9]+)?)"),
                addedSugarG = findMetric("added\\s+sugars?[^0-9]*([0-9]+(?:\\.[0-9]+)?)"),
                totalFatG = findMetric("total\\s+fat[^0-9]*([0-9]+(?:\\.[0-9]+)?)"),
                saturatedFatG = findMetric("saturated\\s+fat[^0-9]*([0-9]+(?:\\.[0-9]+)?)"),
                transFatG = findMetric("trans\\s+fat[^0-9]*([0-9]+(?:\\.[0-9]+)?)"),
                sodiumMg = findMetric("sodium[^0-9]*([0-9]+(?:\\.[0-9]+)?)"),
                fiberG = findMetric("fib(?:er|re)[^0-9]*([0-9]+(?:\\.[0-9]+)?)")
            ),
            rawIngredientsText = rawIngredients,
            parsedIngredientsList = parsed,
            source = ScanSource.OCR_SPACE
        )
    }
}
