package com.example.data.remote

import com.example.domain.model.ExtractedPackageData
import com.example.domain.model.FoodCategory
import com.example.domain.model.NutritionPer100g
import com.example.domain.model.ScanSource
import com.example.domain.model.VegNonVegMark
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

class OpenFoodFactsService(
    private val okHttpClient: OkHttpClient
) {
    suspend fun fetchByBarcode(barcode: String): Result<ExtractedPackageData> = withContext(Dispatchers.IO) {
        val cleanBarcode = barcode.trim()
        if (cleanBarcode.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Barcode cannot be empty"))
        }

        val url = "https://world.openfoodfacts.org/api/v2/product/$cleanBarcode.json"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "TruthIn - Android - Version 1.0")
            .get()
            .build()

        runCatching {
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("Open Food Facts returned HTTP ${response.code}")
                }
                val body = response.body?.string() ?: throw IOException("Empty Open Food Facts response")
                val root = JSONObject(body)
                val status = root.optInt("status", 0)
                if (status != 1 || !root.has("product")) {
                    throw NoSuchElementException("Barcode $cleanBarcode was not found in Open Food Facts. Try Photo Label scan instead!")
                }
                parseProductJson(cleanBarcode, root.getJSONObject("product"))
            }
        }
    }

    private fun parseProductJson(barcode: String, product: JSONObject): ExtractedPackageData {
        val name = product.optString("product_name").ifBlank {
            product.optString("product_name_en").ifBlank { "Packaged Food ($barcode)" }
        }
        val brand = product.optString("brands").split(",").firstOrNull()?.trim().orEmpty()
            .ifBlank { "Unknown Brand" }
        val quantity = product.optString("quantity").ifBlank { "100 g" }

        val categoriesText = buildString {
            append(product.optString("categories"))
            append(" ")
            append(product.optJSONArray("categories_tags")?.toStringList()?.joinToString(" ").orEmpty())
        }
        val category = FoodCategory.fromRaw(categoriesText)

        val labelsList = product.optJSONArray("labels_tags")?.toStringList().orEmpty()
        val ingredientsTags = product.optJSONArray("ingredients_analysis_tags")?.toStringList().orEmpty()

        val vegMark = when {
            labelsList.any { it.contains("vegetarian") || it.contains("vegan") } ||
                ingredientsTags.any { it.contains("en:vegetarian") || it.contains("en:vegan") } -> VegNonVegMark.GREEN_DOT_VEG
            ingredientsTags.any { it.contains("non-vegetarian") } -> VegNonVegMark.BROWN_DOT_NON_VEG
            else -> VegNonVegMark.UNKNOWN
        }

        val frontClaims = labelsList.mapNotNull { tag ->
            val clean = tag.substringAfter(":").replace("-", " ").trim()
            when {
                clean.contains("no added sugar") -> "No Added Sugar"
                clean.contains("high protein") || clean.contains("source of protein") -> "High Protein"
                clean.contains("high fiber") || clean.contains("high fibre") -> "High Fibre"
                clean.contains("whole grain") || clean.contains("whole wheat") -> "Whole Grain"
                clean.contains("no preservatives") -> "No Preservatives"
                clean.contains("low fat") -> "Low Fat"
                clean.contains("low sodium") || clean.contains("low salt") -> "Low Sodium"
                clean.contains("gluten free") -> "Gluten Free"
                else -> null
            }
        }.distinct()

        val nutriments = product.optJSONObject("nutriments") ?: JSONObject()
        val sodiumGrams = nutriments.optDoubleOrZero("sodium_100g")
        val saltGrams = nutriments.optDoubleOrZero("salt_100g")
        val sodiumMg = when {
            sodiumGrams > 0.0 -> sodiumGrams * 1000.0
            saltGrams > 0.0 -> saltGrams * 400.0
            else -> 0.0
        }

        val totalSugar = nutriments.optDoubleOrZero("sugars_100g")
        val addedSugar = nutriments.optDoubleOrZero("added-sugars_100g")

        val nutrition = NutritionPer100g(
            caloriesKcal = nutriments.optDoubleOrZero("energy-kcal_100g")
                .takeIf { it > 0.0 } ?: (nutriments.optDoubleOrZero("energy_100g") / 4.184),
            proteinG = nutriments.optDoubleOrZero("proteins_100g"),
            carbsG = nutriments.optDoubleOrZero("carbohydrates_100g"),
            totalSugarG = totalSugar,
            addedSugarG = addedSugar,
            totalFatG = nutriments.optDoubleOrZero("fat_100g"),
            saturatedFatG = nutriments.optDoubleOrZero("saturated-fat_100g"),
            transFatG = nutriments.optDoubleOrZero("trans-fat_100g"),
            sodiumMg = sodiumMg,
            fiberG = nutriments.optDoubleOrZero("fiber_100g")
        )

        val rawIngredients = product.optString("ingredients_text_en").ifBlank {
            product.optString("ingredients_text")
        }

        val parsedIngredients = rawIngredients
            .split(Regex(",(?![^()\\[\\]]*[)\\]])"))
            .map { it.trim().trimEnd('.') }
            .filter { it.isNotEmpty() }

        val allergens = product.optJSONArray("allergens_tags")?.toStringList().orEmpty()
            .map { "Contains " + it.substringAfter(":").replace("-", " ").replaceFirstChar(Char::titlecase) }

        val servingG = product.optDouble("serving_quantity", 30.0).takeIf { !it.isNaN() && it > 0.0 } ?: 30.0

        return ExtractedPackageData(
            barcode = barcode,
            productName = name,
            brandName = brand,
            netWeightOrVolume = quantity,
            category = category,
            fssaiLicenseNumber = extractFssai(rawIngredients + " " + product.optString("emb_codes")),
            vegNonVegMark = vegMark,
            frontMarketingClaims = frontClaims,
            nutritionPer100g = nutrition,
            servingSizeG = servingG,
            rawIngredientsText = rawIngredients,
            parsedIngredientsList = parsedIngredients,
            allergenWarnings = allergens,
            expiryOrBatchDetails = product.optString("expiration_date").takeIf { it.isNotBlank() },
            source = ScanSource.OPEN_FOOD_FACTS
        )
    }

    private fun extractFssai(text: String): String? =
        Regex("\\b\\d{14}\\b").find(text)?.value

    private fun JSONObject.optDoubleOrZero(key: String): Double {
        val v = optDouble(key, 0.0)
        return if (v.isNaN() || v.isInfinite()) 0.0 else v
    }

    private fun JSONArray.toStringList(): List<String> =
        (0 until length()).mapNotNull { optString(it).takeIf { s -> s.isNotBlank() } }
}
