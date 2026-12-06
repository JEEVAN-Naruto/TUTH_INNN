package com.example.domain.model

enum class VegNonVegMark(val label: String) {
    GREEN_DOT_VEG("Veg"),
    BROWN_DOT_NON_VEG("Non-Veg"),
    UNKNOWN("Unmarked");

    companion object {
        fun fromRaw(raw: String?): VegNonVegMark = when (raw?.trim()?.uppercase()) {
            "GREEN_DOT_VEG", "VEG", "VEGETARIAN" -> GREEN_DOT_VEG
            "BROWN_DOT_NON_VEG", "NON_VEG", "NON-VEG", "NONVEG" -> BROWN_DOT_NON_VEG
            else -> UNKNOWN
        }
    }
}

enum class FoodCategory(val label: String) {
    SNACKS("Snacks"),
    DAIRY("Dairy"),
    BEVERAGES("Beverages"),
    CEREALS("Cereals"),
    BISCUITS("Biscuits"),
    SAUCES("Sauces");

    companion object {
        fun fromRaw(raw: String?): FoodCategory {
            val normalized = raw?.trim()?.lowercase().orEmpty()
            return when {
                normalized.contains("dairy") || normalized.contains("milk") || normalized.contains("curd") || normalized.contains("yogurt") || normalized.contains("paneer") || normalized.contains("cheese") -> DAIRY
                normalized.contains("bev") || normalized.contains("drink") || normalized.contains("juice") || normalized.contains("soda") || normalized.contains("water") || normalized.contains("tea") || normalized.contains("coffee") -> BEVERAGES
                normalized.contains("cereal") || normalized.contains("oat") || normalized.contains("muesli") || normalized.contains("flake") || normalized.contains("granola") || normalized.contains("breakfast") -> CEREALS
                normalized.contains("biscuit") || normalized.contains("cookie") || normalized.contains("cracker") || normalized.contains("wafer") -> BISCUITS
                normalized.contains("sauce") || normalized.contains("ketchup") || normalized.contains("spread") || normalized.contains("jam") || normalized.contains("mayo") || normalized.contains("chutney") || normalized.contains("marinara") || normalized.contains("dip") -> SAUCES
                else -> SNACKS
            }
        }
    }
}

enum class MatchStatus(val label: String) {
    GREEN("Great Match"),
    YELLOW("Consume Occasionally"),
    RED("Avoid")
}

enum class RiskTier(val badgeDefault: String) {
    SAFE("SAFE"),
    MODERATE("CAUTION"),
    AVOID("AVOID")
}

enum class ClaimVerdict(val badge: String) {
    VERIFIED("VERIFIED"),
    MISLEADING("MISLEADING"),
    BUSTED("CLAIM BUSTED")
}

enum class ScanSource(val label: String) {
    SEEDED("Catalog"),
    OPEN_FOOD_FACTS("Open Food Facts"),
    GROQ_VISION("Groq Vision"),
    OCR_SPACE("OCR.space + Groq")
}

enum class VisionProvider(val id: String, val displayName: String) {
    GROQ("groq", "Groq Vision"),
    OCR_SPACE("ocrspace", "OCR.space + Groq");

    companion object {
        fun fromId(id: String?): VisionProvider =
            entries.firstOrNull { it.id == id } ?: GROQ
    }
}

enum class HealthCondition(val label: String) {
    DIABETES("Diabetes"),
    HYPERTENSION("Hypertension"),
    PCOS("PCOS"),
    PREGNANCY("Pregnancy"),
    CHILD("Child"),
    VEGAN("Vegan")
}

data class NutritionPer100g(
    val caloriesKcal: Double = 0.0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val totalSugarG: Double = 0.0,
    val addedSugarG: Double = 0.0,
    val totalFatG: Double = 0.0,
    val saturatedFatG: Double = 0.0,
    val transFatG: Double = 0.0,
    val sodiumMg: Double = 0.0,
    val fiberG: Double = 0.0
)

data class ExtractedPackageData(
    val barcode: String? = null,
    val productName: String,
    val brandName: String,
    val netWeightOrVolume: String = "100 g",
    val category: FoodCategory = FoodCategory.SNACKS,
    val fssaiLicenseNumber: String? = null,
    val vegNonVegMark: VegNonVegMark = VegNonVegMark.UNKNOWN,
    val frontMarketingClaims: List<String> = emptyList(),
    val nutritionPer100g: NutritionPer100g = NutritionPer100g(),
    val servingSizeG: Double = 30.0,
    val rawIngredientsText: String = "",
    val parsedIngredientsList: List<String> = emptyList(),
    val allergenWarnings: List<String> = emptyList(),
    val expiryOrBatchDetails: String? = null,
    val source: ScanSource = ScanSource.SEEDED
)

data class IngredientAnalysis(
    val rawText: String,
    val badge: String,
    val riskTier: RiskTier,
    val explanation: String,
    val isAdditive: Boolean = false,
    val isBlacklisted: Boolean = false
)

data class ClaimCheckResult(
    val claim: String,
    val verdict: ClaimVerdict,
    val badge: String,
    val explanation: String
)

data class MatchMeterResult(
    val status: MatchStatus,
    val headline: String,
    val reasons: List<String>
)

data class ScoreHighlight(
    val badge: String,
    val title: String,
    val detail: String,
    val riskTier: RiskTier
)

data class ScoredProduct(
    val id: Long,
    val data: ExtractedPackageData,
    val objectiveScore: Int,
    val novaGroup: Int,
    val ingredientAnalyses: List<IngredientAnalysis>,
    val claimChecks: List<ClaimCheckResult>,
    val matchMeter: MatchMeterResult,
    val summaryHighlights: List<ScoreHighlight>,
    val createdAtMillis: Long
)

data class BetterAlternative(
    val product: ScoredProduct,
    val scoreDelta: Int,
    val cleanerPercent: Int,
    val reason: String
)

data class UserHealthProfile(
    val noAddedSugar: Boolean = true,
    val vegOnly: Boolean = true,
    val lowSodium: Boolean = true,
    val glutenFree: Boolean = false,
    val dairyFree: Boolean = false,
    val kidsSafe: Boolean = false,
    val conditions: Set<HealthCondition> = setOf(HealthCondition.DIABETES),
    val blacklistedIngredients: List<String> = listOf("Palm Oil", "INS 621", "Maltodextrin")
)

data class DayCleanGoal(
    val dayLabel: String,
    val dateEpochDay: Long,
    val isClean: Boolean,
    val isToday: Boolean,
    val loggedCount: Int
)

data class DailyMacroSummary(
    val sugarG: Double,
    val sugarLimitG: Double,
    val sodiumMg: Double,
    val sodiumLimitMg: Double,
    val proteinG: Double,
    val proteinTargetG: Double,
    val fiberG: Double,
    val fiberTargetG: Double,
    val healthyScanCount: Int,
    val avoidScanCount: Int
)

data class CategoryBreakdown(
    val category: FoodCategory,
    val totalCount: Int,
    val healthyCount: Int,
    val ultraProcessedCount: Int,
    val healthyRatio: Float,
    val averageScore: Int
)

data class TiaMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampMillis: Long = System.currentTimeMillis()
)
