package com.example.data.local

import com.example.domain.model.ExtractedPackageData
import com.example.domain.model.FoodCategory
import com.example.domain.model.NutritionPer100g
import com.example.domain.model.ScanSource
import com.example.domain.model.VegNonVegMark

object SeedCatalog {
    fun initialProducts(baseTimeMillis: Long = System.currentTimeMillis()): List<ProductEntity> {
        val items = listOf(
            // 1. BISCUITS — Misleading "100% Whole Wheat" claim with Maida + Palm Oil
            ExtractedPackageData(
                barcode = "8901063093119",
                productName = "NutriChoice Digestive Wheat Biscuits",
                brandName = "Britannia",
                netWeightOrVolume = "250 g",
                category = FoodCategory.BISCUITS,
                fssaiLicenseNumber = "10015043001129",
                vegNonVegMark = VegNonVegMark.GREEN_DOT_VEG,
                frontMarketingClaims = listOf("High Fibre", "100% Whole Wheat Goodness", "No Trans Fat"),
                nutritionPer100g = NutritionPer100g(
                    caloriesKcal = 482.0,
                    proteinG = 7.8,
                    carbsG = 66.5,
                    totalSugarG = 16.2,
                    addedSugarG = 14.5,
                    totalFatG = 21.0,
                    saturatedFatG = 9.8,
                    transFatG = 0.0,
                    sodiumMg = 385.0,
                    fiberG = 6.0
                ),
                servingSizeG = 30.0,
                rawIngredientsText = "Refined Wheat Flour (Maida 42%), Whole Wheat Flour (Atta 24%), Edible Vegetable Oil (Refined Palm Oil), Sugar, Wheat Bran (5%), Liquid Glucose, Invert Sugar Syrup, Raising Agents [INS 500(ii), INS 503(ii)], Iodised Salt, Emulsifiers [INS 322, INS 471], Nature Identical Flavouring Substances.",
                parsedIngredientsList = listOf(
                    "Refined Wheat Flour (Maida 42%)",
                    "Whole Wheat Flour (Atta 24%)",
                    "Edible Vegetable Oil (Refined Palm Oil)",
                    "Sugar",
                    "Wheat Bran (5%)",
                    "Liquid Glucose",
                    "Invert Sugar Syrup",
                    "Raising Agents (INS 500(ii), INS 503(ii))",
                    "Iodised Salt",
                    "Emulsifiers (INS 322, INS 471)",
                    "Nature Identical Flavouring Substances"
                ),
                allergenWarnings = listOf("Contains Wheat, Soy"),
                expiryOrBatchDetails = "Best before 6 months from packaging",
                source = ScanSource.SEEDED
            ),
            // 2. BISCUITS — Clean Alternative (High Score)
            ExtractedPackageData(
                barcode = "8908012945012",
                productName = "100% Atta & Roasted Almond Oat Cookies",
                brandName = "The Whole Truth",
                netWeightOrVolume = "150 g",
                category = FoodCategory.BISCUITS,
                fssaiLicenseNumber = "10020022011489",
                vegNonVegMark = VegNonVegMark.GREEN_DOT_VEG,
                frontMarketingClaims = listOf("Zero Maida", "No Added Sugar", "100% Whole Wheat"),
                nutritionPer100g = NutritionPer100g(
                    caloriesKcal = 418.0,
                    proteinG = 12.4,
                    carbsG = 52.0,
                    totalSugarG = 8.4,
                    addedSugarG = 0.0,
                    totalFatG = 16.5,
                    saturatedFatG = 4.2,
                    transFatG = 0.0,
                    sodiumMg = 110.0,
                    fiberG = 9.6
                ),
                servingSizeG = 30.0,
                rawIngredientsText = "Whole Wheat Flour (Atta 44%), Rolled Oats (22%), Dates (18%), Roasted Almonds (11%), Cold-Pressed Coconut Oil (4%), Cinnamon, Sea Salt.",
                parsedIngredientsList = listOf(
                    "Whole Wheat Flour (Atta 44%)",
                    "Rolled Oats (22%)",
                    "Dates (18%)",
                    "Roasted Almonds (11%)",
                    "Cold-Pressed Coconut Oil (4%)",
                    "Cinnamon",
                    "Sea Salt"
                ),
                allergenWarnings = listOf("Contains Wheat, Tree Nuts (Almonds)"),
                expiryOrBatchDetails = "Best before 4 months",
                source = ScanSource.SEEDED
            ),
            // 3. SNACKS — Ultra-processed Masala Chips / Noodles with INS 621 / 635 / Palm Oil
            ExtractedPackageData(
                barcode = "8901491101837",
                productName = "Baked Masala Multigrain Crisps",
                brandName = "CrunchBox",
                netWeightOrVolume = "75 g",
                category = FoodCategory.SNACKS,
                fssaiLicenseNumber = "10014064000435",
                vegNonVegMark = VegNonVegMark.GREEN_DOT_VEG,
                frontMarketingClaims = listOf("Baked Not Fried", "Multigrain", "No Added Sugar"),
                nutritionPer100g = NutritionPer100g(
                    caloriesKcal = 496.0,
                    proteinG = 6.2,
                    carbsG = 64.0,
                    totalSugarG = 5.4,
                    addedSugarG = 3.2,
                    totalFatG = 23.4,
                    saturatedFatG = 10.6,
                    transFatG = 0.1,
                    sodiumMg = 890.0,
                    fiberG = 2.8
                ),
                servingSizeG = 30.0,
                rawIngredientsText = "Refined Wheat Flour (Maida 48%), Edible Vegetable Oil (Palmolein), Corn Meal (14%), Maltodextrin, Seasoning Mix, Flavour Enhancers (INS 621, INS 627, INS 631), Sugar, Iodised Salt, Acidity Regulator (INS 330), Antioxidant (INS 319), Artificial Flavour.",
                parsedIngredientsList = listOf(
                    "Refined Wheat Flour (Maida 48%)",
                    "Edible Vegetable Oil (Palmolein)",
                    "Corn Meal (14%)",
                    "Maltodextrin",
                    "Seasoning Mix",
                    "Flavour Enhancers (INS 621, INS 627, INS 631)",
                    "Sugar",
                    "Iodised Salt",
                    "Acidity Regulator (INS 330)",
                    "Antioxidant (INS 319)",
                    "Artificial Flavour"
                ),
                allergenWarnings = listOf("Contains Wheat, Soy"),
                expiryOrBatchDetails = "Best before 5 months",
                source = ScanSource.SEEDED
            ),
            // 4. SNACKS — Clean High-Scoring Swap
            ExtractedPackageData(
                barcode = "8906081920456",
                productName = "Roasted Ragi & Chickpea Millet Puffs",
                brandName = "Slurrp Clean",
                netWeightOrVolume = "60 g",
                category = FoodCategory.SNACKS,
                fssaiLicenseNumber = "10019011006342",
                vegNonVegMark = VegNonVegMark.GREEN_DOT_VEG,
                frontMarketingClaims = listOf("Baked Not Fried", "High Protein", "No Preservatives"),
                nutritionPer100g = NutritionPer100g(
                    caloriesKcal = 378.0,
                    proteinG = 15.8,
                    carbsG = 59.0,
                    totalSugarG = 1.6,
                    addedSugarG = 0.0,
                    totalFatG = 8.4,
                    saturatedFatG = 1.4,
                    transFatG = 0.0,
                    sodiumMg = 175.0,
                    fiberG = 10.2
                ),
                servingSizeG = 30.0,
                rawIngredientsText = "Sprouted Ragi Flour (38%), Roasted Chickpea Flour (34%), Jowar Flour (18%), Cold-Pressed Groundnut Oil (6%), Rock Salt, Turmeric, Cumin, Black Pepper.",
                parsedIngredientsList = listOf(
                    "Sprouted Ragi Flour (38%)",
                    "Roasted Chickpea Flour (34%)",
                    "Jowar Flour (18%)",
                    "Cold-Pressed Groundnut Oil (6%)",
                    "Rock Salt",
                    "Turmeric",
                    "Cumin",
                    "Black Pepper"
                ),
                allergenWarnings = listOf("Contains Peanuts (Groundnut Oil)"),
                expiryOrBatchDetails = "Best before 6 months",
                source = ScanSource.SEEDED
            ),
            // 5. DAIRY — Clean High-Protein Greek Yogurt
            ExtractedPackageData(
                barcode = "8904256001124",
                productName = "Natural Unsweetened Greek Yogurt",
                brandName = "Epigamia",
                netWeightOrVolume = "400 g",
                category = FoodCategory.DAIRY,
                fssaiLicenseNumber = "10016022005197",
                vegNonVegMark = VegNonVegMark.GREEN_DOT_VEG,
                frontMarketingClaims = listOf("High Protein", "No Added Sugar", "No Preservatives"),
                nutritionPer100g = NutritionPer100g(
                    caloriesKcal = 92.0,
                    proteinG = 10.2,
                    carbsG = 4.6,
                    totalSugarG = 3.8,
                    addedSugarG = 0.0,
                    totalFatG = 3.5,
                    saturatedFatG = 2.1,
                    transFatG = 0.0,
                    sodiumMg = 48.0,
                    fiberG = 0.0
                ),
                servingSizeG = 100.0,
                rawIngredientsText = "Pasteurized Toned Milk, Milk Solids, Live Active Yogurt Cultures (Lactobacillus bulgaricus, Streptococcus thermophilus).",
                parsedIngredientsList = listOf(
                    "Pasteurized Toned Milk",
                    "Milk Solids",
                    "Live Active Yogurt Cultures"
                ),
                allergenWarnings = listOf("Contains Milk"),
                expiryOrBatchDetails = "Keep refrigerated at 4°C",
                source = ScanSource.SEEDED
            ),
            // 6. DAIRY — Flavored Sweetened Yogurt
            ExtractedPackageData(
                barcode = "8904256008819",
                productName = "Strawberry Blast Drinkable Yogurt",
                brandName = "DairyPop",
                netWeightOrVolume = "200 ml",
                category = FoodCategory.DAIRY,
                fssaiLicenseNumber = "10017022006944",
                vegNonVegMark = VegNonVegMark.GREEN_DOT_VEG,
                frontMarketingClaims = listOf("Real Fruit", "Low Fat"),
                nutritionPer100g = NutritionPer100g(
                    caloriesKcal = 112.0,
                    proteinG = 3.1,
                    carbsG = 19.8,
                    totalSugarG = 16.4,
                    addedSugarG = 12.8,
                    totalFatG = 1.9,
                    saturatedFatG = 1.2,
                    transFatG = 0.0,
                    sodiumMg = 72.0,
                    fiberG = 0.2
                ),
                servingSizeG = 200.0,
                rawIngredientsText = "Toned Milk, Sugar, Strawberry Puree (4%), Stabilizer (INS 440, INS 412), Acidity Regulator (INS 330), Synthetic Food Colour (INS 122), Nature Identical Strawberry Flavour, Preservative (INS 202).",
                parsedIngredientsList = listOf(
                    "Toned Milk",
                    "Sugar",
                    "Strawberry Puree (4%)",
                    "Stabilizers (INS 440, INS 412)",
                    "Acidity Regulator (INS 330)",
                    "Synthetic Food Colour (INS 122)",
                    "Nature Identical Strawberry Flavour",
                    "Preservative (INS 202)"
                ),
                allergenWarnings = listOf("Contains Milk"),
                expiryOrBatchDetails = "Keep chilled",
                source = ScanSource.SEEDED
            ),
            // 7. BEVERAGES — Sugary Packaged Mango Drink
            ExtractedPackageData(
                barcode = "8901207038412",
                productName = "Real Fruit Power Mango Nectar",
                brandName = "Dabur",
                netWeightOrVolume = "1 L",
                category = FoodCategory.BEVERAGES,
                fssaiLicenseNumber = "10012011000918",
                vegNonVegMark = VegNonVegMark.GREEN_DOT_VEG,
                frontMarketingClaims = listOf("Real Fruit", "No Preservatives"),
                nutritionPer100g = NutritionPer100g(
                    caloriesKcal = 58.0,
                    proteinG = 0.2,
                    carbsG = 14.4,
                    totalSugarG = 13.6,
                    addedSugarG = 10.8,
                    totalFatG = 0.0,
                    saturatedFatG = 0.0,
                    transFatG = 0.0,
                    sodiumMg = 18.0,
                    fiberG = 0.3
                ),
                servingSizeG = 200.0,
                rawIngredientsText = "Water, Mango Pulp (19%), Sugar, Acidity Regulator (INS 330), Stabilizer (INS 415), Antioxidant (INS 300), Added Natural & Nature Identical Mango Flavour.",
                parsedIngredientsList = listOf(
                    "Water",
                    "Mango Pulp (19%)",
                    "Sugar",
                    "Acidity Regulator (INS 330)",
                    "Stabilizer (INS 415)",
                    "Antioxidant (INS 300)",
                    "Nature Identical Mango Flavour"
                ),
                allergenWarnings = emptyList(),
                expiryOrBatchDetails = "Best before 6 months",
                source = ScanSource.SEEDED
            ),
            // 8. BEVERAGES — Clean Tender Coconut Water
            ExtractedPackageData(
                barcode = "8906090571204",
                productName = "100% Pure Tender Coconut Water",
                brandName = "Raw Pressery",
                netWeightOrVolume = "250 ml",
                category = FoodCategory.BEVERAGES,
                fssaiLicenseNumber = "10015022003891",
                vegNonVegMark = VegNonVegMark.GREEN_DOT_VEG,
                frontMarketingClaims = listOf("No Added Sugar", "No Preservatives", "Low Sodium"),
                nutritionPer100g = NutritionPer100g(
                    caloriesKcal = 21.0,
                    proteinG = 0.4,
                    carbsG = 4.8,
                    totalSugarG = 3.9,
                    addedSugarG = 0.0,
                    totalFatG = 0.0,
                    saturatedFatG = 0.0,
                    transFatG = 0.0,
                    sodiumMg = 24.0,
                    fiberG = 0.5
                ),
                servingSizeG = 250.0,
                rawIngredientsText = "100% Tender Coconut Water (Cold-Pressed).",
                parsedIngredientsList = listOf("100% Tender Coconut Water (Cold-Pressed)"),
                allergenWarnings = emptyList(),
                expiryOrBatchDetails = "Best before 21 days chilled",
                source = ScanSource.SEEDED
            ),
            // 9. CEREALS — Misleading "No Added Sugar" Flakes with Maltodextrin & Invert Syrup
            ExtractedPackageData(
                barcode = "8901499010513",
                productName = "Honey Crunch Multigrain Flakes",
                brandName = "MorningGold",
                netWeightOrVolume = "450 g",
                category = FoodCategory.CEREALS,
                fssaiLicenseNumber = "10013022002031",
                vegNonVegMark = VegNonVegMark.GREEN_DOT_VEG,
                frontMarketingClaims = listOf("No Added Sugar", "High Protein", "Whole Grain"),
                nutritionPer100g = NutritionPer100g(
                    caloriesKcal = 388.0,
                    proteinG = 5.6,
                    carbsG = 83.2,
                    totalSugarG = 21.4,
                    addedSugarG = 16.5,
                    totalFatG = 2.4,
                    saturatedFatG = 0.9,
                    transFatG = 0.0,
                    sodiumMg = 460.0,
                    fiberG = 3.1
                ),
                servingSizeG = 30.0,
                rawIngredientsText = "Corn Grits (52%), Refined Wheat Flour (Maida 18%), Maltodextrin, Invert Sugar Syrup, Honey (2%), Barley Malt Extract, Iodised Salt, Emulsifier (INS 471), Antioxidant (INS 320), Artificial Honey Flavour.",
                parsedIngredientsList = listOf(
                    "Corn Grits (52%)",
                    "Refined Wheat Flour (Maida 18%)",
                    "Maltodextrin",
                    "Invert Sugar Syrup",
                    "Honey (2%)",
                    "Barley Malt Extract",
                    "Iodised Salt",
                    "Emulsifier (INS 471)",
                    "Antioxidant (INS 320)",
                    "Artificial Honey Flavour"
                ),
                allergenWarnings = listOf("Contains Wheat, Barley (Gluten)"),
                expiryOrBatchDetails = "Best before 9 months",
                source = ScanSource.SEEDED
            ),
            // 10. CEREALS — Clean Rolled Oats & Seeds Muesli
            ExtractedPackageData(
                barcode = "8906128100348",
                productName = "Unsweetened Rolled Oats & Chia Muesli",
                brandName = "True Elements",
                netWeightOrVolume = "500 g",
                category = FoodCategory.CEREALS,
                fssaiLicenseNumber = "10018022007549",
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
                servingSizeG = 40.0,
                rawIngredientsText = "Whole Rolled Oats (64%), Whole Wheat Flakes (14%), Pumpkin Seeds (8%), Roasted Almonds (6%), Flax Seeds (5%), Chia Seeds (3%).",
                parsedIngredientsList = listOf(
                    "Whole Rolled Oats (64%)",
                    "Whole Wheat Flakes (14%)",
                    "Pumpkin Seeds (8%)",
                    "Roasted Almonds (6%)",
                    "Flax Seeds (5%)",
                    "Chia Seeds (3%)"
                ),
                allergenWarnings = listOf("Contains Oats, Wheat, Almonds"),
                expiryOrBatchDetails = "Best before 9 months",
                source = ScanSource.SEEDED
            ),
            // 11. SAUCES — Sugary Tomato Ketchup with Sodium Benzoate
            ExtractedPackageData(
                barcode = "8901030719028",
                productName = "Classic Tangy Tomato Ketchup",
                brandName = "RedTable",
                netWeightOrVolume = "500 g",
                category = FoodCategory.SAUCES,
                fssaiLicenseNumber = "10013022001897",
                vegNonVegMark = VegNonVegMark.GREEN_DOT_VEG,
                frontMarketingClaims = listOf("100% Real Tomatoes", "Low Fat"),
                nutritionPer100g = NutritionPer100g(
                    caloriesKcal = 136.0,
                    proteinG = 1.4,
                    carbsG = 32.0,
                    totalSugarG = 27.6,
                    addedSugarG = 24.0,
                    totalFatG = 0.2,
                    saturatedFatG = 0.0,
                    transFatG = 0.0,
                    sodiumMg = 1120.0,
                    fiberG = 0.8
                ),
                servingSizeG = 15.0,
                rawIngredientsText = "Water, Sugar, Tomato Paste (22%), Liquid Glucose, Iodised Salt, Thickener (INS 1422, INS 415), Acidity Regulator (INS 260), Preservative (INS 211), Spices & Condiments.",
                parsedIngredientsList = listOf(
                    "Water",
                    "Sugar",
                    "Tomato Paste (22%)",
                    "Liquid Glucose",
                    "Iodised Salt",
                    "Thickeners (INS 1422, INS 415)",
                    "Acidity Regulator (INS 260)",
                    "Preservative (INS 211)",
                    "Spices & Condiments"
                ),
                allergenWarnings = emptyList(),
                expiryOrBatchDetails = "Best before 12 months",
                source = ScanSource.SEEDED
            ),
            // 12. SAUCES — Clean Roasted Tomato & Basil Sauce
            ExtractedPackageData(
                barcode = "8908014761923",
                productName = "No-Sugar Roasted Tomato & Basil Marinara",
                brandName = "GreenJar Kitchen",
                netWeightOrVolume = "320 g",
                category = FoodCategory.SAUCES,
                fssaiLicenseNumber = "10021043002817",
                vegNonVegMark = VegNonVegMark.GREEN_DOT_VEG,
                frontMarketingClaims = listOf("No Added Sugar", "No Preservatives", "100% Real Tomatoes"),
                nutritionPer100g = NutritionPer100g(
                    caloriesKcal = 64.0,
                    proteinG = 2.4,
                    carbsG = 7.8,
                    totalSugarG = 4.2,
                    addedSugarG = 0.0,
                    totalFatG = 2.8,
                    saturatedFatG = 0.4,
                    transFatG = 0.0,
                    sodiumMg = 230.0,
                    fiberG = 2.6
                ),
                servingSizeG = 30.0,
                rawIngredientsText = "Vine-Ripened Tomatoes (84%), Onions (7%), Extra Virgin Olive Oil (3.5%), Fresh Garlic (2.5%), Fresh Basil (1.5%), Sea Salt, Black Pepper, Oregano.",
                parsedIngredientsList = listOf(
                    "Vine-Ripened Tomatoes (84%)",
                    "Onions (7%)",
                    "Extra Virgin Olive Oil (3.5%)",
                    "Fresh Garlic (2.5%)",
                    "Fresh Basil (1.5%)",
                    "Sea Salt",
                    "Black Pepper",
                    "Oregano"
                ),
                allergenWarnings = emptyList(),
                expiryOrBatchDetails = "Refrigerate after opening",
                source = ScanSource.SEEDED
            )
        )
        return items.mapIndexed { index, data ->
            ProductEntity.fromDomain(
                data = data,
                createdAtMillis = baseTimeMillis - (index * 3_600_000L)
            )
        }
    }

    fun defaultBlacklist(): List<BlacklistedIngredientEntity> = listOf(
        BlacklistedIngredientEntity(ingredientName = "Palm Oil"),
        BlacklistedIngredientEntity(ingredientName = "INS 621"),
        BlacklistedIngredientEntity(ingredientName = "Maltodextrin")
    )
}
