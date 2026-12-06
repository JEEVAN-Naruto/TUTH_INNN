package com.example.domain.engine

import com.example.domain.model.BetterAlternative
import com.example.domain.model.ClaimCheckResult
import com.example.domain.model.ClaimVerdict
import com.example.domain.model.ExtractedPackageData
import com.example.domain.model.FoodCategory
import com.example.domain.model.HealthCondition
import com.example.domain.model.IngredientAnalysis
import com.example.domain.model.MatchMeterResult
import com.example.domain.model.MatchStatus
import com.example.domain.model.RiskTier
import com.example.domain.model.ScoreHighlight
import com.example.domain.model.ScoredProduct
import com.example.domain.model.UserHealthProfile
import com.example.domain.model.VegNonVegMark
import kotlin.math.roundToInt

/**
 * Deterministic scoring, additive classification, front-cover claim fact-checker,
 * and personalized MatchMeter engine for TruthIn.
 */
object TruthInScorer {

    private data class AdditiveRule(
        val keywords: List<String>,
        val badge: String,
        val riskTier: RiskTier,
        val penalty: Double,
        val explanation: String,
        val isNova4Marker: Boolean = true,
        val isKidsConcern: Boolean = false
    )

    private val additiveRules = listOf(
        AdditiveRule(
            keywords = listOf("ins 621", "e621", "monosodium glutamate", "msg"),
            badge = "INS 621",
            riskTier = RiskTier.AVOID,
            penalty = 11.0,
            explanation = "Flavour enhancer (MSG) associated with ultra-processed savoury snacks; avoid frequent intake.",
            isKidsConcern = true
        ),
        AdditiveRule(
            keywords = listOf("ins 627", "ins 631", "ins 635", "e627", "e631", "e635", "disodium guanylate", "disodium inosinate"),
            badge = "INS 635",
            riskTier = RiskTier.AVOID,
            penalty = 8.0,
            explanation = "Synthetic nucleotide flavour enhancers typically paired with MSG in ultra-processed foods.",
            isKidsConcern = true
        ),
        AdditiveRule(
            keywords = listOf("ins 211", "e211", "sodium benzoate"),
            badge = "INS 211",
            riskTier = RiskTier.AVOID,
            penalty = 10.0,
            explanation = "Chemical preservative (Sodium Benzoate); can form trace benzene with ascorbic acid.",
            isKidsConcern = true
        ),
        AdditiveRule(
            keywords = listOf("ins 319", "tbhq", "ins 320", "bha", "ins 321", "bht"),
            badge = "INS 319",
            riskTier = RiskTier.AVOID,
            penalty = 10.0,
            explanation = "Synthetic petroleum-derived antioxidant (TBHQ/BHA/BHT) used to extend shelf life of fried snacks.",
            isKidsConcern = true
        ),
        AdditiveRule(
            keywords = listOf("ins 102", "e102", "tartrazine", "ins 110", "sunset yellow", "ins 122", "carmoisine", "ins 129", "allura red", "ins 133", "brilliant blue"),
            badge = "SYNTHETIC DYE",
            riskTier = RiskTier.AVOID,
            penalty = 10.0,
            explanation = "Synthetic food colouring linked to hyperactivity sensitivities in children.",
            isKidsConcern = true
        ),
        AdditiveRule(
            keywords = listOf("ins 950", "acesulfame", "ins 951", "aspartame", "ins 955", "sucralose"),
            badge = "SWEETENER",
            riskTier = RiskTier.AVOID,
            penalty = 8.0,
            explanation = "Artificial non-nutritive sweetener; masks sweetness without whole-food nutrition.",
            isKidsConcern = true
        ),
        AdditiveRule(
            keywords = listOf("palm oil", "palmolein", "refined palm"),
            badge = "PALM OIL",
            riskTier = RiskTier.AVOID,
            penalty = 9.0,
            explanation = "High in saturated palmitic acid; cheap industrial fat common in ultra-processed packaged snacks."
        ),
        AdditiveRule(
            keywords = listOf("hydrogenated vegetable", "partially hydrogenated", "vanaspati"),
            badge = "TRANS FAT",
            riskTier = RiskTier.AVOID,
            penalty = 16.0,
            explanation = "Hydrogenated oil source of harmful trans fats linked to cardiovascular risk."
        ),
        AdditiveRule(
            keywords = listOf("maltodextrin", "invert sugar", "invert syrup", "liquid glucose", "high fructose corn syrup", "dextrose"),
            badge = "HIDDEN SUGAR",
            riskTier = RiskTier.AVOID,
            penalty = 8.5,
            explanation = "High-glycemic refined sweetener or starch derivative that rapidly spikes blood glucose."
        ),
        AdditiveRule(
            keywords = listOf("refined wheat flour", "maida"),
            badge = "MAIDA",
            riskTier = RiskTier.MODERATE,
            penalty = 6.5,
            explanation = "Refined wheat flour stripped of bran and germ; lower fibre and faster glucose spike than whole atta.",
            isNova4Marker = false
        ),
        AdditiveRule(
            keywords = listOf("artificial flavour", "artificial flavor", "nature identical"),
            badge = "FLAVOURING",
            riskTier = RiskTier.MODERATE,
            penalty = 4.5,
            explanation = "Lab-synthesized flavour compound indicating industrial formulation."
        ),
        AdditiveRule(
            keywords = listOf("ins 322", "e322", "lecithin"),
            badge = "INS 322",
            riskTier = RiskTier.MODERATE,
            penalty = 2.0,
            explanation = "Emulsifier (Lecithin) generally safe in small amounts; common in packaged bakery foods."
        ),
        AdditiveRule(
            keywords = listOf("ins 471", "e471", "mono- and diglycerides", "ins 415", "xanthan", "ins 412", "guar gum", "ins 440", "ins 1422"),
            badge = "EMULSIFIER",
            riskTier = RiskTier.MODERATE,
            penalty = 3.5,
            explanation = "Industrial thickener/emulsifier used to stabilize texture in processed foods."
        ),
        AdditiveRule(
            keywords = listOf("ins 202", "potassium sorbate", "ins 223", "ins 260"),
            badge = "PRESERVATIVE",
            riskTier = RiskTier.MODERATE,
            penalty = 4.5,
            explanation = "Shelf-life preservative; acceptable occasionally but fresh/preservative-free options score higher."
        ),
        AdditiveRule(
            keywords = listOf("ins 330", "e330", "citric acid", "ins 300", "ascorbic acid", "ins 500", "ins 503"),
            badge = "REGULATOR",
            riskTier = RiskTier.SAFE,
            penalty = 1.0,
            explanation = "Common acidity regulator or raising agent generally well tolerated.",
            isNova4Marker = false
        )
    )

    private val hiddenSugarTerms = listOf(
        "maltodextrin", "dextrose", "invert sugar", "invert syrup", "liquid glucose",
        "corn syrup", "high fructose", "cane sugar", "sucrose", "fructose", "sugar", "jaggery", "honey", "maltose"
    )

    private val artificialSweetenerTerms = listOf(
        "ins 950", "ins 951", "ins 955", "aspartame", "sucralose", "acesulfame", "saccharin", "neotame"
    )

    private val preservativeTerms = listOf(
        "ins 211", "e211", "sodium benzoate", "ins 202", "potassium sorbate",
        "ins 223", "ins 250", "ins 319", "tbhq", "bha", "bht", "preservative"
    )

    fun scoreProduct(
        id: Long,
        data: ExtractedPackageData,
        profile: UserHealthProfile,
        createdAtMillis: Long = System.currentTimeMillis()
    ): ScoredProduct {
        val ingredients = resolveIngredientsList(data)
        val blacklistLower = profile.blacklistedIngredients.map { it.trim().lowercase() }.filter { it.isNotEmpty() }

        var nova4Markers = 0
        var additivePenalty = 0.0

        val ingredientAnalyses = ingredients.mapIndexed { index, raw ->
            val lower = raw.lowercase()
            val positionMultiplier = when {
                index <= 2 -> 1.35
                index <= 5 -> 1.0
                else -> 0.75
            }

            val blacklistedHit = blacklistLower.firstOrNull { lower.contains(it) }
            val matchedRule = additiveRules.firstOrNull { rule ->
                rule.keywords.any { kw -> lower.contains(kw) }
            }

            if (matchedRule != null) {
                additivePenalty += matchedRule.penalty * positionMultiplier
                if (matchedRule.isNova4Marker) nova4Markers++
            }

            when {
                blacklistedHit != null -> IngredientAnalysis(
                    rawText = raw,
                    badge = "BLACKLISTED",
                    riskTier = RiskTier.AVOID,
                    explanation = "Matches your custom blacklisted ingredient \"$blacklistedHit\". " +
                        (matchedRule?.explanation ?: "Flagged by your personal health rules."),
                    isAdditive = matchedRule != null,
                    isBlacklisted = true
                )
                matchedRule != null -> IngredientAnalysis(
                    rawText = raw,
                    badge = matchedRule.badge,
                    riskTier = matchedRule.riskTier,
                    explanation = matchedRule.explanation,
                    isAdditive = true,
                    isBlacklisted = false
                )
                lower.contains("sugar") && !lower.contains("no added sugar") -> IngredientAnalysis(
                    rawText = raw,
                    badge = "ADDED SUGAR",
                    riskTier = RiskTier.MODERATE,
                    explanation = "Refined sweetener listed at position #${index + 1}; watch daily added sugar limits.",
                    isAdditive = false
                )
                else -> IngredientAnalysis(
                    rawText = raw,
                    badge = "SAFE",
                    riskTier = RiskTier.SAFE,
                    explanation = "Whole or standard culinary ingredient (position #${index + 1}) with no high-risk additive flag.",
                    isAdditive = false
                )
            }
        }

        val novaGroup = when {
            nova4Markers >= 2 || ingredientAnalyses.any { it.isAdditive && it.riskTier == RiskTier.AVOID } -> 4
            nova4Markers == 1 || ingredients.size >= 7 -> 3
            ingredients.size >= 3 -> 2
            else -> 1
        }

        val nutrition = data.nutritionPer100g
        var score = 86.0

        // 1. Added Sugar penalty (category-relative: beverages stricter)
        val effectiveAddedSugar = if (nutrition.addedSugarG > 0.0) {
            nutrition.addedSugarG
        } else if (novaGroup >= 3 && nutrition.totalSugarG > 8.0) {
            nutrition.totalSugarG * 0.65
        } else {
            0.0
        }
        val sugarWeight = if (data.category == FoodCategory.BEVERAGES) 2.5 else 1.45
        score -= (effectiveAddedSugar * sugarWeight).coerceAtMost(32.0)

        // 2. Sodium penalty (category-relative: sauces measured per smaller serving, snacks/cereals stricter)
        val sodiumThreshold = when (data.category) {
            FoodCategory.SAUCES -> 450.0
            FoodCategory.BEVERAGES, FoodCategory.DAIRY -> 120.0
            else -> 250.0
        }
        if (nutrition.sodiumMg > sodiumThreshold) {
            val excessSodium = nutrition.sodiumMg - sodiumThreshold
            val sodiumPenalty = (excessSodium / 42.0).coerceAtMost(22.0)
            score -= sodiumPenalty
        }

        // 3. Saturated Fat penalty
        if (nutrition.saturatedFatG > 3.5) {
            score -= ((nutrition.saturatedFatG - 3.5) * 2.1).coerceAtMost(18.0)
        }

        // 4. Trans Fat strict penalty
        if (nutrition.transFatG > 0.0) {
            score -= 22.0
        }

        // 5. NOVA-4 ultra-processing & additive penalties
        if (novaGroup == 4) {
            score -= 10.0
        }
        score -= additivePenalty.coerceAtMost(28.0)

        // 6. Positive nutrient rewards (Protein, Fiber, Minimal processing)
        val proteinBonus = (nutrition.proteinG * 0.75).coerceAtMost(11.0)
        val fiberBonus = (nutrition.fiberG * 1.1).coerceAtMost(10.0)
        val cleanBonus = if (novaGroup <= 2 && ingredientAnalyses.none { it.riskTier == RiskTier.AVOID }) 6.0 else 0.0
        score += proteinBonus + fiberBonus + cleanBonus

        val objectiveScore = score.roundToInt().coerceIn(5, 98)

        val claimChecks = evaluateFrontClaims(data, ingredients)
        val matchMeter = evaluateMatchMeter(data, ingredients, ingredientAnalyses, claimChecks, objectiveScore, profile)
        val summaryHighlights = buildHighlights(data, objectiveScore, novaGroup, ingredientAnalyses, claimChecks)

        return ScoredProduct(
            id = id,
            data = data,
            objectiveScore = objectiveScore,
            novaGroup = novaGroup,
            ingredientAnalyses = ingredientAnalyses,
            claimChecks = claimChecks,
            matchMeter = matchMeter,
            summaryHighlights = summaryHighlights,
            createdAtMillis = createdAtMillis
        )
    }

    fun evaluateFrontClaims(
        data: ExtractedPackageData,
        ingredients: List<String> = resolveIngredientsList(data)
    ): List<ClaimCheckResult> {
        if (data.frontMarketingClaims.isEmpty()) return emptyList()

        val allIngLower = (data.rawIngredientsText + " " + ingredients.joinToString(", ")).lowercase()
        val firstIngredientLower = ingredients.firstOrNull()?.lowercase().orEmpty()
        val nutrition = data.nutritionPer100g

        return data.frontMarketingClaims.map { claim ->
            val lower = claim.lowercase()
            when {
                lower.contains("no added sugar") || lower.contains("zero added sugar") || lower.contains("sugar free") -> {
                    val hiddenHits = hiddenSugarTerms.filter { term ->
                        // Allow natural dates/fruits without penalizing "sugar" inside "no added sugar"
                        allIngLower.contains(term) && term != "jaggery" || (term == "jaggery" && allIngLower.contains("jaggery"))
                    }.filterNot { it == "sugar" && !Regex("\\bsugar\\b").containsMatchIn(allIngLower) }

                    val artificialHits = artificialSweetenerTerms.filter { allIngLower.contains(it) }

                    when {
                        nutrition.addedSugarG > 0.5 || hiddenHits.isNotEmpty() -> {
                            val detail = if (hiddenHits.isNotEmpty()) {
                                "Back label lists ${hiddenHits.take(2).joinToString(", ")} despite the \"$claim\" front claim (${nutrition.addedSugarG}g added sugar / 100g)."
                            } else {
                                "Nutrition table reports ${nutrition.addedSugarG}g added sugar per 100g."
                            }
                            ClaimCheckResult(claim, ClaimVerdict.BUSTED, ClaimVerdict.BUSTED.badge, detail)
                        }
                        artificialHits.isNotEmpty() -> ClaimCheckResult(
                            claim,
                            ClaimVerdict.MISLEADING,
                            ClaimVerdict.MISLEADING.badge,
                            "Uses artificial sweetener (${artificialHits.first().uppercase()}) instead of natural whole-food sweetness."
                        )
                        else -> ClaimCheckResult(
                            claim,
                            ClaimVerdict.VERIFIED,
                            ClaimVerdict.VERIFIED.badge,
                            "Confirmed: 0g added sugar and no hidden syrups or maltodextrin found in ingredients."
                        )
                    }
                }

                lower.contains("whole wheat") || lower.contains("whole grain") || lower.contains("multigrain") || lower.contains("zero maida") -> {
                    val hasMaida = allIngLower.contains("maida") || allIngLower.contains("refined wheat flour")
                    val maidaIsFirst = firstIngredientLower.contains("maida") || firstIngredientLower.contains("refined wheat flour")
                    when {
                        maidaIsFirst || (lower.contains("zero maida") && hasMaida) -> ClaimCheckResult(
                            claim,
                            ClaimVerdict.BUSTED,
                            ClaimVerdict.BUSTED.badge,
                            "Refined Wheat Flour (Maida) is listed as a primary ingredient ahead of whole grains."
                        )
                        hasMaida -> ClaimCheckResult(
                            claim,
                            ClaimVerdict.MISLEADING,
                            ClaimVerdict.MISLEADING.badge,
                            "Contains Refined Wheat Flour (Maida) blended alongside whole grains."
                        )
                        else -> ClaimCheckResult(
                            claim,
                            ClaimVerdict.VERIFIED,
                            ClaimVerdict.VERIFIED.badge,
                            "Verified: Whole grains lead the ingredient list with zero refined wheat flour (Maida)."
                        )
                    }
                }

                lower.contains("high protein") || lower.contains("protein rich") -> {
                    val minSolid = if (data.category == FoodCategory.BEVERAGES) 4.0 else 10.0
                    val bustedThreshold = if (data.category == FoodCategory.BEVERAGES) 2.0 else 6.5
                    when {
                        nutrition.proteinG < bustedThreshold -> ClaimCheckResult(
                            claim,
                            ClaimVerdict.BUSTED,
                            ClaimVerdict.BUSTED.badge,
                            "Only ${nutrition.proteinG}g protein per 100g — well below a meaningful high-protein threshold."
                        )
                        nutrition.proteinG < minSolid -> ClaimCheckResult(
                            claim,
                            ClaimVerdict.MISLEADING,
                            ClaimVerdict.MISLEADING.badge,
                            "Contains ${nutrition.proteinG}g protein per 100g; moderate rather than high protein."
                        )
                        else -> ClaimCheckResult(
                            claim,
                            ClaimVerdict.VERIFIED,
                            ClaimVerdict.VERIFIED.badge,
                            "Verified: Delivers ${nutrition.proteinG}g protein per 100g."
                        )
                    }
                }

                lower.contains("baked") || lower.contains("low fat") -> {
                    val hasPalmOil = allIngLower.contains("palm oil") || allIngLower.contains("palmolein")
                    when {
                        nutrition.totalFatG > 18.0 || (hasPalmOil && nutrition.totalFatG > 12.0) -> ClaimCheckResult(
                            claim,
                            ClaimVerdict.BUSTED,
                            ClaimVerdict.BUSTED.badge,
                            "Contains ${nutrition.totalFatG}g fat/100g" + if (hasPalmOil) " with refined palm oil/palmolein." else " — as high as fried snacks."
                        )
                        nutrition.saturatedFatG > 5.0 -> ClaimCheckResult(
                            claim,
                            ClaimVerdict.MISLEADING,
                            ClaimVerdict.MISLEADING.badge,
                            "Saturated fat is ${nutrition.saturatedFatG}g/100g despite \"$claim\" positioning."
                        )
                        else -> ClaimCheckResult(
                            claim,
                            ClaimVerdict.VERIFIED,
                            ClaimVerdict.VERIFIED.badge,
                            "Verified: Fat (${nutrition.totalFatG}g) and saturated fat (${nutrition.saturatedFatG}g) per 100g stay controlled."
                        )
                    }
                }

                lower.contains("no preservative") -> {
                    val foundPreservatives = preservativeTerms.filter { allIngLower.contains(it) }
                    if (foundPreservatives.isNotEmpty()) {
                        ClaimCheckResult(
                            claim,
                            ClaimVerdict.BUSTED,
                            ClaimVerdict.BUSTED.badge,
                            "Detected preservative / synthetic antioxidant (${foundPreservatives.first().uppercase()}) on back label."
                        )
                    } else {
                        ClaimCheckResult(
                            claim,
                            ClaimVerdict.VERIFIED,
                            ClaimVerdict.VERIFIED.badge,
                            "Verified: No chemical preservatives detected in the ingredient list."
                        )
                    }
                }

                lower.contains("low sodium") || lower.contains("low salt") -> {
                    when {
                        nutrition.sodiumMg > 300.0 -> ClaimCheckResult(
                            claim,
                            ClaimVerdict.BUSTED,
                            ClaimVerdict.BUSTED.badge,
                            "Sodium is ${nutrition.sodiumMg.roundToInt()}mg/100g — exceeds low-sodium guidelines."
                        )
                        nutrition.sodiumMg > 120.0 -> ClaimCheckResult(
                            claim,
                            ClaimVerdict.MISLEADING,
                            ClaimVerdict.MISLEADING.badge,
                            "Moderate sodium (${nutrition.sodiumMg.roundToInt()}mg/100g); true low-sodium is ≤120mg/100g."
                        )
                        else -> ClaimCheckResult(
                            claim,
                            ClaimVerdict.VERIFIED,
                            ClaimVerdict.VERIFIED.badge,
                            "Verified: Low sodium at ${nutrition.sodiumMg.roundToInt()}mg per 100g."
                        )
                    }
                }

                lower.contains("real fruit") || lower.contains("real tomato") -> {
                    when {
                        nutrition.addedSugarG >= 10.0 -> ClaimCheckResult(
                            claim,
                            ClaimVerdict.MISLEADING,
                            ClaimVerdict.MISLEADING.badge,
                            "Contains ${nutrition.addedSugarG}g added sugar per 100g alongside fruit/tomato base."
                        )
                        else -> ClaimCheckResult(
                            claim,
                            ClaimVerdict.VERIFIED,
                            ClaimVerdict.VERIFIED.badge,
                            "Verified: Real produce leads the formulation without heavy added sugar."
                        )
                    }
                }

                lower.contains("high fibre") || lower.contains("high fiber") -> {
                    if (nutrition.fiberG >= 6.0) {
                        ClaimCheckResult(
                            claim,
                            ClaimVerdict.VERIFIED,
                            ClaimVerdict.VERIFIED.badge,
                            "Verified: Provides ${nutrition.fiberG}g dietary fibre per 100g."
                        )
                    } else {
                        ClaimCheckResult(
                            claim,
                            ClaimVerdict.MISLEADING,
                            ClaimVerdict.MISLEADING.badge,
                            "Only ${nutrition.fiberG}g fibre per 100g (benchmark for High Fibre is ≥6g/100g)."
                        )
                    }
                }

                else -> {
                    if (nutrition.transFatG > 0.0 && lower.contains("no trans fat")) {
                        ClaimCheckResult(claim, ClaimVerdict.BUSTED, ClaimVerdict.BUSTED.badge, "Reports ${nutrition.transFatG}g trans fat per 100g.")
                    } else {
                        ClaimCheckResult(
                            claim,
                            ClaimVerdict.VERIFIED,
                            ClaimVerdict.VERIFIED.badge,
                            "No direct contradiction found on the nutrition panel."
                        )
                    }
                }
            }
        }
    }

    fun evaluateMatchMeter(
        data: ExtractedPackageData,
        ingredients: List<String>,
        analyses: List<IngredientAnalysis>,
        claimChecks: List<ClaimCheckResult>,
        objectiveScore: Int,
        profile: UserHealthProfile
    ): MatchMeterResult {
        val redReasons = mutableListOf<String>()
        val yellowReasons = mutableListOf<String>()
        val greenReasons = mutableListOf<String>()

        val allTextLower = (
            data.rawIngredientsText + " " +
                ingredients.joinToString(" ") + " " +
                data.allergenWarnings.joinToString(" ")
            ).lowercase()
        val nutrition = data.nutritionPer100g

        // 1. Custom blacklisted ingredients
        val blacklistedMatches = analyses.filter { it.isBlacklisted }
        if (blacklistedMatches.isNotEmpty()) {
            val matchedLabels = profile.blacklistedIngredients.filter { bl ->
                bl.isNotBlank() && allTextLower.contains(bl.trim().lowercase())
            }
            redReasons += "Contains blacklisted ingredient: ${matchedLabels.joinToString(", ")}."
        }

        // 2. Veg / Vegan rule
        val hasNonVeg = data.vegNonVegMark == VegNonVegMark.BROWN_DOT_NON_VEG ||
            listOf("chicken", "egg", "fish", "gelatin", "meat", "pork", "beef").any { allTextLower.contains(it) }
        if (profile.vegOnly && hasNonVeg) {
            redReasons += "Violates your 100% Veg preference (Non-Veg ingredients detected)."
        }

        // 3. No Added Sugar rule
        val hasHiddenSugar = hiddenSugarTerms.any { term ->
            term != "sugar" && allTextLower.contains(term)
        }
        if (profile.noAddedSugar) {
            if (nutrition.addedSugarG > 4.0 || hasHiddenSugar) {
                redReasons += "Conflicts with No Added Sugar (${nutrition.addedSugarG}g added sugar/100g or refined syrups)."
            } else if (nutrition.addedSugarG > 0.5) {
                yellowReasons += "Contains small added sugar (${nutrition.addedSugarG}g/100g)."
            } else {
                greenReasons += "Fits your No Added Sugar goal (0g added sugar)."
            }
        }

        // 4. Low Sodium rule
        if (profile.lowSodium) {
            if (nutrition.sodiumMg > 400.0) {
                redReasons += "High sodium (${nutrition.sodiumMg.roundToInt()}mg/100g) conflicts with your Low Sodium target."
            } else if (nutrition.sodiumMg > 200.0) {
                yellowReasons += "Moderate sodium (${nutrition.sodiumMg.roundToInt()}mg/100g) — watch portion size."
            } else {
                greenReasons += "Low sodium (${nutrition.sodiumMg.roundToInt()}mg/100g) aligns with your profile."
            }
        }

        // 5. Gluten Free rule
        val hasGluten = listOf("wheat", "maida", "barley", "rye", "gluten", "atta").any { allTextLower.contains(it) }
        if (profile.glutenFree && hasGluten) {
            redReasons += "Contains wheat/gluten ingredients — not safe for Gluten Free."
        }

        // 6. Dairy Free / Vegan rule
        val hasDairy = listOf("milk", "whey", "casein", "curd", "yogurt", "butter", "cheese", "paneer", "lactose").any { allTextLower.contains(it) }
        if ((profile.dairyFree || HealthCondition.VEGAN in profile.conditions) && hasDairy) {
            redReasons += "Contains dairy/milk derivatives — conflicts with Dairy Free / Vegan rule."
        }

        // 7. Kids Safe & Child condition
        val hasKidsRedFlag = analyses.any { a ->
            additiveRules.any { rule -> rule.isKidsConcern && rule.badge == a.badge }
        }
        if ((profile.kidsSafe || HealthCondition.CHILD in profile.conditions) && (hasKidsRedFlag || nutrition.addedSugarG > 10.0)) {
            redReasons += "Not recommended for Kids Safe (synthetic additives/dyes or high added sugar)."
        }

        // 8. Medical / Lifestyle conditions
        if (HealthCondition.DIABETES in profile.conditions) {
            if (nutrition.addedSugarG > 5.0 || allTextLower.contains("maltodextrin") || allTextLower.contains("liquid glucose")) {
                redReasons += "High glycemic load for Diabetes (${nutrition.addedSugarG}g added sugar / refined starch)."
            } else if (nutrition.totalSugarG > 10.0) {
                yellowReasons += "Moderate total sugars (${nutrition.totalSugarG}g/100g) — monitor blood glucose."
            } else {
                greenReasons += "Low added sugar & steady glycemic profile for Diabetes."
            }
        }
        if (HealthCondition.HYPERTENSION in profile.conditions && nutrition.sodiumMg > 300.0) {
            redReasons += "Exceeds Hypertension sodium ceiling (${nutrition.sodiumMg.roundToInt()}mg/100g)."
        }
        if (HealthCondition.PCOS in profile.conditions && (nutrition.addedSugarG > 6.0 || allTextLower.contains("maida"))) {
            yellowReasons += "Refined flour or added sugar can trigger insulin spikes for PCOS."
        }
        if (HealthCondition.PREGNANCY in profile.conditions && (allTextLower.contains("ins 951") || allTextLower.contains("ins 211") || allTextLower.contains("caffeine"))) {
            redReasons += "Contains preservatives/sweeteners best avoided during Pregnancy."
        }

        // 9. Objective score baseline
        if (objectiveScore < 45 && redReasons.isEmpty()) {
            redReasons += "Low overall TruthIn nutrition score ($objectiveScore/100) due to ultra-processing."
        } else if (objectiveScore in 45..69 && redReasons.isEmpty()) {
            yellowReasons += "Moderate nutrition score ($objectiveScore/100) — enjoy occasionally."
        }

        val hasBustedClaim = claimChecks.any { it.verdict == ClaimVerdict.BUSTED }
        if (hasBustedClaim) {
            yellowReasons += "Front cover contains at least one busted marketing claim."
        }

        return when {
            redReasons.isNotEmpty() -> MatchMeterResult(
                status = MatchStatus.RED,
                headline = if (hasBustedClaim) "Misleading Cover Claim" else "Avoid for Your Profile",
                reasons = (redReasons + yellowReasons).distinct().take(4)
            )
            yellowReasons.isNotEmpty() -> MatchMeterResult(
                status = MatchStatus.YELLOW,
                headline = "Consume Occasionally",
                reasons = yellowReasons.distinct().take(4)
            )
            else -> MatchMeterResult(
                status = MatchStatus.GREEN,
                headline = "Great Match for You",
                reasons = (greenReasons + listOf("Clean formulation scoring $objectiveScore/100 with zero profile conflicts.")).distinct().take(3)
            )
        }
    }

    fun findBetterAlternatives(
        target: ScoredProduct,
        catalog: List<ScoredProduct>
    ): List<BetterAlternative> {
        val sameCategory = catalog.filter {
            it.id != target.id &&
                it.data.category == target.data.category &&
                it.objectiveScore > target.objectiveScore
        }.sortedByDescending { it.objectiveScore }

        val candidates = if (sameCategory.isNotEmpty()) {
            sameCategory
        } else {
            catalog.filter { it.id != target.id && it.objectiveScore >= 80 }
                .sortedByDescending { it.objectiveScore }
        }

        return candidates.take(3).map { alt ->
            val delta = (alt.objectiveScore - target.objectiveScore).coerceAtLeast(1)
            val cleanerPct = ((alt.objectiveScore - target.objectiveScore).coerceAtLeast(12) * 100 /
                (100 - target.objectiveScore).coerceAtLeast(25)).coerceIn(28, 94)
            val reason = buildString {
                if (alt.data.nutritionPer100g.addedSugarG < target.data.nutritionPer100g.addedSugarG) {
                    append("${(target.data.nutritionPer100g.addedSugarG - alt.data.nutritionPer100g.addedSugarG).roundToInt()}g less added sugar")
                } else if (alt.data.nutritionPer100g.proteinG > target.data.nutritionPer100g.proteinG) {
                    append("+${(alt.data.nutritionPer100g.proteinG - target.data.nutritionPer100g.proteinG).roundToInt()}g more protein")
                } else {
                    append("Fewer ultra-processed additives")
                }
                append(" • NOVA ${alt.novaGroup}")
            }
            BetterAlternative(
                product = alt,
                scoreDelta = delta,
                cleanerPercent = cleanerPct,
                reason = reason
            )
        }
    }

    private fun buildHighlights(
        data: ExtractedPackageData,
        score: Int,
        novaGroup: Int,
        analyses: List<IngredientAnalysis>,
        claimChecks: List<ClaimCheckResult>
    ): List<ScoreHighlight> {
        val list = mutableListOf<ScoreHighlight>()
        val n = data.nutritionPer100g

        val bustedCount = claimChecks.count { it.verdict == ClaimVerdict.BUSTED }
        if (bustedCount > 0) {
            list += ScoreHighlight(
                badge = "CLAIM BUSTED",
                title = "$bustedCount Misleading Front Claim${if (bustedCount > 1) "s" else ""}",
                detail = claimChecks.first { it.verdict == ClaimVerdict.BUSTED }.explanation,
                riskTier = RiskTier.AVOID
            )
        }

        val avoidAdditives = analyses.filter { it.riskTier == RiskTier.AVOID }
        if (avoidAdditives.isNotEmpty()) {
            list += ScoreHighlight(
                badge = avoidAdditives.first().badge,
                title = "${avoidAdditives.size} High-Risk Ingredient${if (avoidAdditives.size > 1) "s" else ""}",
                detail = avoidAdditives.take(3).joinToString(", ") { it.rawText },
                riskTier = RiskTier.AVOID
            )
        }

        if (n.addedSugarG > 8.0) {
            list += ScoreHighlight(
                badge = "HIGH SUGAR",
                title = "${n.addedSugarG}g Added Sugar / 100g",
                detail = "Equals ~${(n.addedSugarG / 4.0).roundToInt()} teaspoons of added sugar per 100g.",
                riskTier = RiskTier.AVOID
            )
        } else if (n.addedSugarG == 0.0) {
            list += ScoreHighlight(
                badge = "SAFE",
                title = "Zero Added Sugar",
                detail = "No refined sugar added; total naturally occurring sugar is ${n.totalSugarG}g/100g.",
                riskTier = RiskTier.SAFE
            )
        }

        if (n.sodiumMg > 450.0) {
            list += ScoreHighlight(
                badge = "HIGH SODIUM",
                title = "${n.sodiumMg.roundToInt()}mg Sodium / 100g",
                detail = "Over 22% of the WHO daily 2,000mg sodium limit in 100g.",
                riskTier = RiskTier.AVOID
            )
        }

        if (n.proteinG >= 10.0) {
            list += ScoreHighlight(
                badge = "PROTEIN+",
                title = "${n.proteinG}g Protein / 100g",
                detail = "Strong protein contribution supporting satiety and muscle maintenance.",
                riskTier = RiskTier.SAFE
            )
        }

        if (n.fiberG >= 6.0) {
            list += ScoreHighlight(
                badge = "FIBRE+",
                title = "${n.fiberG}g Dietary Fibre / 100g",
                detail = "High whole-food fibre helps slow glucose absorption.",
                riskTier = RiskTier.SAFE
            )
        }

        list += ScoreHighlight(
            badge = "NOVA $novaGroup",
            title = when (novaGroup) {
                1 -> "Unprocessed / Minimally Processed"
                2 -> "Clean Culinary Ingredients"
                3 -> "Moderately Processed Food"
                else -> "Ultra-Processed Formulation"
            },
            detail = "Objective score $score/100 based on macro density, processing tier, and additive position weights.",
            riskTier = if (novaGroup <= 2) RiskTier.SAFE else if (novaGroup == 3) RiskTier.MODERATE else RiskTier.AVOID
        )

        return list
    }

    private fun resolveIngredientsList(data: ExtractedPackageData): List<String> {
        if (data.parsedIngredientsList.isNotEmpty()) return data.parsedIngredientsList
        if (data.rawIngredientsText.isBlank()) return emptyList()
        return data.rawIngredientsText
            .split(Regex(",(?![^()\\[\\]]*[)\\]])"))
            .map { it.trim().trimEnd('.') }
            .filter { it.isNotEmpty() }
    }
}
