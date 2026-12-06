package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.ExtractedPackageData
import com.example.domain.model.FoodCategory
import com.example.domain.model.HealthCondition
import com.example.domain.model.NutritionPer100g
import com.example.domain.model.ScanSource
import com.example.domain.model.UserHealthProfile
import com.example.domain.model.VegNonVegMark

private const val LIST_SEPARATOR = "|||"

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val barcode: String? = null,
    val productName: String,
    val brandName: String,
    val netWeightOrVolume: String,
    val category: String,
    val fssaiLicenseNumber: String?,
    val vegNonVegMark: String,
    val frontMarketingClaimsJoined: String,
    val caloriesKcal: Double,
    val proteinG: Double,
    val carbsG: Double,
    val totalSugarG: Double,
    val addedSugarG: Double,
    val totalFatG: Double,
    val saturatedFatG: Double,
    val transFatG: Double,
    val sodiumMg: Double,
    val fiberG: Double,
    val servingSizeG: Double,
    val rawIngredientsText: String,
    val parsedIngredientsJoined: String,
    val allergenWarningsJoined: String,
    val expiryOrBatchDetails: String?,
    val source: String,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun toDomain(): ExtractedPackageData = ExtractedPackageData(
        barcode = barcode,
        productName = productName,
        brandName = brandName,
        netWeightOrVolume = netWeightOrVolume,
        category = FoodCategory.fromRaw(category),
        fssaiLicenseNumber = fssaiLicenseNumber,
        vegNonVegMark = VegNonVegMark.fromRaw(vegNonVegMark),
        frontMarketingClaims = frontMarketingClaimsJoined.splitList(),
        nutritionPer100g = NutritionPer100g(
            caloriesKcal = caloriesKcal,
            proteinG = proteinG,
            carbsG = carbsG,
            totalSugarG = totalSugarG,
            addedSugarG = addedSugarG,
            totalFatG = totalFatG,
            saturatedFatG = saturatedFatG,
            transFatG = transFatG,
            sodiumMg = sodiumMg,
            fiberG = fiberG
        ),
        servingSizeG = servingSizeG,
        rawIngredientsText = rawIngredientsText,
        parsedIngredientsList = parsedIngredientsJoined.splitList(),
        allergenWarnings = allergenWarningsJoined.splitList(),
        expiryOrBatchDetails = expiryOrBatchDetails,
        source = runCatching { ScanSource.valueOf(source) }.getOrDefault(ScanSource.SEEDED)
    )

    companion object {
        fun fromDomain(data: ExtractedPackageData, id: Long = 0L, createdAtMillis: Long = System.currentTimeMillis()): ProductEntity =
            ProductEntity(
                id = id,
                barcode = data.barcode?.takeIf { it.isNotBlank() },
                productName = data.productName,
                brandName = data.brandName,
                netWeightOrVolume = data.netWeightOrVolume,
                category = data.category.name,
                fssaiLicenseNumber = data.fssaiLicenseNumber,
                vegNonVegMark = data.vegNonVegMark.name,
                frontMarketingClaimsJoined = data.frontMarketingClaims.joinList(),
                caloriesKcal = data.nutritionPer100g.caloriesKcal,
                proteinG = data.nutritionPer100g.proteinG,
                carbsG = data.nutritionPer100g.carbsG,
                totalSugarG = data.nutritionPer100g.totalSugarG,
                addedSugarG = data.nutritionPer100g.addedSugarG,
                totalFatG = data.nutritionPer100g.totalFatG,
                saturatedFatG = data.nutritionPer100g.saturatedFatG,
                transFatG = data.nutritionPer100g.transFatG,
                sodiumMg = data.nutritionPer100g.sodiumMg,
                fiberG = data.nutritionPer100g.fiberG,
                servingSizeG = data.servingSizeG,
                rawIngredientsText = data.rawIngredientsText,
                parsedIngredientsJoined = data.parsedIngredientsList.joinList(),
                allergenWarningsJoined = data.allergenWarnings.joinList(),
                expiryOrBatchDetails = data.expiryOrBatchDetails,
                source = data.source.name,
                createdAtMillis = createdAtMillis
            )
    }
}

@Entity(tableName = "daily_logs")
data class DailyLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val productId: Long,
    val epochDay: Long,
    val servings: Double = 1.0,
    val isCleanChoice: Boolean = true,
    val loggedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "health_profile")
data class HealthProfileEntity(
    @PrimaryKey val id: Int = 1,
    val noAddedSugar: Boolean = true,
    val vegOnly: Boolean = true,
    val lowSodium: Boolean = true,
    val glutenFree: Boolean = false,
    val dairyFree: Boolean = false,
    val kidsSafe: Boolean = false,
    val conditionsJoined: String = HealthCondition.DIABETES.name
) {
    fun toDomain(blacklisted: List<String>): UserHealthProfile = UserHealthProfile(
        noAddedSugar = noAddedSugar,
        vegOnly = vegOnly,
        lowSodium = lowSodium,
        glutenFree = glutenFree,
        dairyFree = dairyFree,
        kidsSafe = kidsSafe,
        conditions = conditionsJoined.splitList().mapNotNull { name ->
            runCatching { HealthCondition.valueOf(name) }.getOrNull()
        }.toSet(),
        blacklistedIngredients = blacklisted
    )

    companion object {
        fun fromDomain(profile: UserHealthProfile): HealthProfileEntity = HealthProfileEntity(
            id = 1,
            noAddedSugar = profile.noAddedSugar,
            vegOnly = profile.vegOnly,
            lowSodium = profile.lowSodium,
            glutenFree = profile.glutenFree,
            dairyFree = profile.dairyFree,
            kidsSafe = profile.kidsSafe,
            conditionsJoined = profile.conditions.map { it.name }.joinList()
        )
    }
}

@Entity(tableName = "blacklisted_ingredients")
data class BlacklistedIngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val ingredientName: String,
    val addedAtMillis: Long = System.currentTimeMillis()
)

private fun List<String>.joinList(): String =
    map { it.trim() }.filter { it.isNotEmpty() }.joinToString(LIST_SEPARATOR)

private fun String.splitList(): List<String> =
    if (isBlank()) emptyList() else split(LIST_SEPARATOR).map { it.trim() }.filter { it.isNotEmpty() }
