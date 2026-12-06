package com.example

import com.example.domain.engine.TruthInScorer
import com.example.domain.model.ClaimVerdict
import com.example.domain.model.ExtractedPackageData
import com.example.domain.model.FoodCategory
import com.example.domain.model.HealthCondition
import com.example.domain.model.MatchStatus
import com.example.domain.model.NutritionPer100g
import com.example.domain.model.UserHealthProfile
import com.example.domain.model.VegNonVegMark
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TruthInScoringEngineTest {

    @Test
    fun cleanWholeFoodScoresHighAndMatchesGreen() {
        val cleanOats = ExtractedPackageData(
            productName = "Unsweetened Rolled Oats & Chia Muesli",
            brandName = "True Elements",
            category = FoodCategory.CEREALS,
            vegNonVegMark = VegNonVegMark.GREEN_DOT_VEG,
            frontMarketingClaims = listOf("No Added Sugar", "High Protein", "Low Sodium"),
            nutritionPer100g = NutritionPer100g(
                caloriesKcal = 374.0,
                proteinG = 14.6,
                carbsG = 58.0,
                totalSugarG = 2.4,
                addedSugarG = 0.0,
                totalFatG = 9.2,
                saturatedFatG = 1.6,
                transFatG = 0.0,
                sodiumMg = 28.0,
                fiberG = 11.4
            ),
            parsedIngredientsList = listOf("Whole Rolled Oats (64%)", "Pumpkin Seeds (8%)", "Chia Seeds (3%)")
        )

        val profile = UserHealthProfile(
            noAddedSugar = true,
            vegOnly = true,
            lowSodium = true,
            conditions = setOf(HealthCondition.DIABETES),
            blacklistedIngredients = listOf("Palm Oil", "INS 621", "Maltodextrin")
        )

        val scored = TruthInScorer.scoreProduct(1L, cleanOats, profile)
        assertTrue("Expected score >= 85, got ${scored.objectiveScore}", scored.objectiveScore >= 85)
        assertEquals(MatchStatus.GREEN, scored.matchMeter.status)
        assertTrue(scored.claimChecks.all { it.verdict == ClaimVerdict.VERIFIED })
    }

    @Test
    fun misleadingNoAddedSugarWithMaltodextrinBustsClaimAndFlagsRed() {
        val misleadingCereal = ExtractedPackageData(
            productName = "Fake Diet Flakes",
            brandName = "TestBrand",
            category = FoodCategory.CEREALS,
            vegNonVegMark = VegNonVegMark.GREEN_DOT_VEG,
            frontMarketingClaims = listOf("No Added Sugar", "100% Whole Wheat"),
            nutritionPer100g = NutritionPer100g(
                caloriesKcal = 395.0,
                proteinG = 5.0,
                totalSugarG = 18.0,
                addedSugarG = 12.0,
                sodiumMg = 480.0,
                fiberG = 2.0
            ),
            parsedIngredientsList = listOf(
                "Refined Wheat Flour (Maida 55%)",
                "Maltodextrin",
                "Invert Sugar Syrup",
                "Flavour Enhancer (INS 621)"
            )
        )

        val profile = UserHealthProfile(
            noAddedSugar = true,
            lowSodium = true,
            conditions = setOf(HealthCondition.DIABETES),
            blacklistedIngredients = listOf("Maltodextrin")
        )

        val scored = TruthInScorer.scoreProduct(2L, misleadingCereal, profile)
        assertTrue("Expected low score < 50, got ${scored.objectiveScore}", scored.objectiveScore < 50)
        assertEquals(MatchStatus.RED, scored.matchMeter.status)
        assertTrue(scored.claimChecks.any { it.claim == "No Added Sugar" && it.verdict == ClaimVerdict.BUSTED })
        assertTrue(scored.claimChecks.any { it.claim == "100% Whole Wheat" && it.verdict == ClaimVerdict.BUSTED })
        assertTrue(scored.ingredientAnalyses.any { it.isBlacklisted && it.rawText.contains("Maltodextrin") })
    }

    @Test
    fun customBlacklistTriggersRedMatchEvenOnOtherwiseCleanProduct() {
        val product = ExtractedPackageData(
            productName = "Peanut Crunch Bar",
            brandName = "SnackCo",
            category = FoodCategory.SNACKS,
            vegNonVegMark = VegNonVegMark.GREEN_DOT_VEG,
            nutritionPer100g = NutritionPer100g(proteinG = 18.0, fiberG = 8.0, addedSugarG = 0.0, sodiumMg = 60.0),
            parsedIngredientsList = listOf("Roasted Peanuts (60%)", "Dates (35%)", "Cocoa Powder (5%)")
        )

        val profile = UserHealthProfile(
            blacklistedIngredients = listOf("Peanuts")
        )

        val scored = TruthInScorer.scoreProduct(3L, product, profile)
        assertEquals(MatchStatus.RED, scored.matchMeter.status)
        assertTrue(scored.matchMeter.reasons.any { it.contains("Peanuts", ignoreCase = true) })
    }
}
