package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.data.local.AppPreferences
import com.example.data.local.BlacklistedIngredientEntity
import com.example.data.local.DailyLogEntity
import com.example.data.local.HealthProfileEntity
import com.example.data.local.ProductEntity
import com.example.data.local.SeedCatalog
import com.example.data.local.TruthInDao
import com.example.data.remote.GroqVisionLabelReader
import com.example.data.remote.OcrSpaceVisionLabelReader
import com.example.data.remote.OpenFoodFactsService
import com.example.data.remote.TiaAssistantService
import com.example.domain.engine.TruthInScorer
import com.example.domain.model.BetterAlternative
import com.example.domain.model.CategoryBreakdown
import com.example.domain.model.DailyMacroSummary
import com.example.domain.model.DayCleanGoal
import com.example.domain.model.FoodCategory
import com.example.domain.model.HealthCondition
import com.example.domain.model.MatchStatus
import com.example.domain.model.ScoredProduct
import com.example.domain.model.TiaMessage
import com.example.domain.model.UserHealthProfile
import com.example.domain.model.VisionProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.Calendar
import java.util.concurrent.TimeUnit

class TruthInRepository(
    private val context: Context,
    private val dao: TruthInDao,
    val preferences: AppPreferences,
    private val openFoodFactsService: OpenFoodFactsService,
    private val groqVisionReader: GroqVisionLabelReader,
    private val ocrSpaceVisionReader: OcrSpaceVisionLabelReader,
    private val tiaAssistantService: TiaAssistantService
) {
    val userProfile: Flow<UserHealthProfile> = combine(
        dao.observeHealthProfile(),
        dao.observeBlacklistedIngredients()
    ) { profileEntity, blacklist ->
        val names = blacklist.map { it.ingredientName }
        (profileEntity ?: HealthProfileEntity()).toDomain(names)
    }

    val scoredProducts: Flow<List<ScoredProduct>> = combine(
        dao.observeAllProducts(),
        userProfile
    ) { entities, profile ->
        entities.map { entity ->
            TruthInScorer.scoreProduct(
                id = entity.id,
                data = entity.toDomain(),
                profile = profile,
                createdAtMillis = entity.createdAtMillis
            )
        }
    }

    val dailyLogs: Flow<List<DailyLogEntity>> = dao.observeAllDailyLogs()

    fun observeScoredProduct(productId: Long): Flow<ScoredProduct?> = combine(
        dao.observeProductById(productId),
        userProfile
    ) { entity, profile ->
        entity?.let {
            TruthInScorer.scoreProduct(
                id = it.id,
                data = it.toDomain(),
                profile = profile,
                createdAtMillis = it.createdAtMillis
            )
        }
    }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.getHealthProfile() == null) {
            dao.upsertHealthProfile(HealthProfileEntity())
        }
        if (dao.getBlacklistCount() == 0) {
            SeedCatalog.defaultBlacklist().forEach { dao.insertBlacklistedIngredient(it) }
        }
        if (dao.getProductCount() == 0) {
            val insertedIds = dao.insertProducts(SeedCatalog.initialProducts())
            // Seed a realistic 7-day clean-eating streak + today's macro balance logs
            val todayEpochDay = currentEpochDay()
            val cleanProductId = insertedIds.getOrNull(9) ?: insertedIds.firstOrNull() ?: 1L // Rolled Oats Muesli
            val cleanSnackId = insertedIds.getOrNull(3) ?: cleanProductId // Roasted Ragi Puffs
            val cleanDairyId = insertedIds.getOrNull(4) ?: cleanProductId // Greek Yogurt
            val avoidBiscuitId = insertedIds.firstOrNull() ?: cleanProductId // Digestive Biscuits

            val logs = listOf(
                DailyLogEntity(productId = cleanProductId, epochDay = todayEpochDay - 5, isCleanChoice = true),
                DailyLogEntity(productId = cleanDairyId, epochDay = todayEpochDay - 4, isCleanChoice = true),
                DailyLogEntity(productId = cleanSnackId, epochDay = todayEpochDay - 3, isCleanChoice = true),
                DailyLogEntity(productId = cleanProductId, epochDay = todayEpochDay - 2, isCleanChoice = true),
                DailyLogEntity(productId = cleanDairyId, epochDay = todayEpochDay - 1, isCleanChoice = true),
                // Today's logged servings for Macro & Additive Balance Board
                DailyLogEntity(productId = cleanProductId, epochDay = todayEpochDay, servings = 1.0, isCleanChoice = true),
                DailyLogEntity(productId = cleanDairyId, epochDay = todayEpochDay, servings = 1.0, isCleanChoice = true),
                DailyLogEntity(productId = avoidBiscuitId, epochDay = todayEpochDay, servings = 1.0, isCleanChoice = false)
            )
            dao.insertDailyLogs(logs)
        }
    }

    suspend fun scanBarcode(barcode: String): Result<Long> = withContext(Dispatchers.IO) {
        val clean = barcode.trim()
        val cached = dao.getProductByBarcode(clean)
        if (cached != null) {
            return@withContext Result.success(cached.id)
        }
        val fetched = openFoodFactsService.fetchByBarcode(clean)
        fetched.map { extracted ->
            dao.insertProduct(ProductEntity.fromDomain(extracted))
        }
    }

    suspend fun analyzePackagePhotos(
        labeledUris: List<Pair<String, Uri>>,
        provider: VisionProvider
    ): Result<Long> = withContext(Dispatchers.IO) {
        if (labeledUris.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Attach at least one package photo first."))
        }

        val encoded = labeledUris.mapNotNull { (label, uri) ->
            encodeUriToBase64Jpeg(uri)?.let { b64 -> label to b64 }
        }
        if (encoded.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("Could not read selected image files."))
        }

        val reader = when (provider) {
            VisionProvider.GROQ -> groqVisionReader
            VisionProvider.OCR_SPACE -> ocrSpaceVisionReader
        }

        reader.extractPackageData(encoded).map { extracted ->
            dao.insertProduct(ProductEntity.fromDomain(extracted))
        }
    }

    suspend fun logProductForToday(product: ScoredProduct) = withContext(Dispatchers.IO) {
        dao.insertDailyLog(
            DailyLogEntity(
                productId = product.id,
                epochDay = currentEpochDay(),
                servings = 1.0,
                isCleanChoice = product.matchMeter.status == MatchStatus.GREEN || product.objectiveScore >= 72
            )
        )
    }

    suspend fun updateProfile(transform: (UserHealthProfile) -> UserHealthProfile) = withContext(Dispatchers.IO) {
        val current = userProfile.first()
        val updated = transform(current)
        dao.upsertHealthProfile(HealthProfileEntity.fromDomain(updated))
    }

    suspend fun toggleCondition(condition: HealthCondition) {
        updateProfile { current ->
            val next = if (condition in current.conditions) {
                current.conditions - condition
            } else {
                current.conditions + condition
            }
            current.copy(conditions = next)
        }
    }

    suspend fun addBlacklistedIngredient(name: String) = withContext(Dispatchers.IO) {
        val clean = name.trim()
        if (clean.isEmpty()) return@withContext
        val existing = userProfile.first().blacklistedIngredients
        if (existing.none { it.equals(clean, ignoreCase = true) }) {
            dao.insertBlacklistedIngredient(BlacklistedIngredientEntity(ingredientName = clean))
        }
    }

    suspend fun removeBlacklistedIngredient(name: String) = withContext(Dispatchers.IO) {
        dao.deleteBlacklistedByName(name)
    }

    suspend fun askTia(
        prompt: String,
        product: ScoredProduct?,
        history: List<TiaMessage>
    ): String {
        val profile = userProfile.first()
        return tiaAssistantService.askTia(prompt, product, profile, history)
    }

    fun computeWeeklyGoals(logs: List<DailyLogEntity>): List<DayCleanGoal> {
        val cal = Calendar.getInstance()
        val todayDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // Sun=1, Mon=2..Sat=7
        val offsetFromMonday = if (todayDayOfWeek == Calendar.SUNDAY) 6 else todayDayOfWeek - Calendar.MONDAY
        val todayEpoch = currentEpochDay()
        val mondayEpoch = todayEpoch - offsetFromMonday
        val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

        return labels.mapIndexed { idx, label ->
            val dayEpoch = mondayEpoch + idx
            val dayLogs = logs.filter { it.epochDay == dayEpoch }
            val isClean = dayLogs.any { it.isCleanChoice }
            DayCleanGoal(
                dayLabel = label,
                dateEpochDay = dayEpoch,
                isClean = isClean,
                isToday = dayEpoch == todayEpoch,
                loggedCount = dayLogs.size
            )
        }
    }

    fun computeTodayMacroSummary(
        logs: List<DailyLogEntity>,
        products: List<ScoredProduct>
    ): DailyMacroSummary {
        val todayEpoch = currentEpochDay()
        val todayLogs = logs.filter { it.epochDay == todayEpoch }
        val productMap = products.associateBy { it.id }

        var sugar = 0.0
        var sodium = 0.0
        var protein = 0.0
        var fiber = 0.0
        var healthyCount = 0
        var avoidCount = 0

        todayLogs.forEach { log ->
            val p = productMap[log.productId] ?: return@forEach
            val factor = (p.data.servingSizeG / 100.0) * log.servings
            val n = p.data.nutritionPer100g
            sugar += n.totalSugarG * factor
            sodium += n.sodiumMg * factor
            protein += n.proteinG * factor
            fiber += n.fiberG * factor
            if (p.matchMeter.status == MatchStatus.GREEN || p.objectiveScore >= 70) healthyCount++ else avoidCount++
        }

        return DailyMacroSummary(
            sugarG = sugar,
            sugarLimitG = 25.0,
            sodiumMg = sodium,
            sodiumLimitMg = 2000.0,
            proteinG = protein,
            proteinTargetG = 55.0,
            fiberG = fiber,
            fiberTargetG = 28.0,
            healthyScanCount = healthyCount,
            avoidScanCount = avoidCount
        )
    }

    fun computeCategoryBreakdowns(products: List<ScoredProduct>): List<CategoryBreakdown> {
        return FoodCategory.entries.map { category ->
            val items = products.filter { it.data.category == category }
            val healthy = items.count { it.objectiveScore >= 70 }
            val ultra = items.size - healthy
            val ratio = if (items.isEmpty()) 0.5f else healthy.toFloat() / items.size.toFloat()
            val avg = if (items.isEmpty()) 0 else items.map { it.objectiveScore }.average().toInt()
            CategoryBreakdown(
                category = category,
                totalCount = items.size,
                healthyCount = healthy,
                ultraProcessedCount = ultra,
                healthyRatio = ratio,
                averageScore = avg
            )
        }
    }

    fun computeTopAlternatives(products: List<ScoredProduct>): List<BetterAlternative> {
        val lowScored = products.filter { it.objectiveScore < 65 }
        val results = mutableListOf<BetterAlternative>()
        val usedIds = mutableSetOf<Long>()

        lowScored.forEach { bad ->
            val best = TruthInScorer.findBetterAlternatives(bad, products)
                .firstOrNull { it.product.id !in usedIds }
            if (best != null) {
                usedIds += best.product.id
                results += best
            }
        }
        if (results.size < 2) {
            products.sortedByDescending { it.objectiveScore }
                .filter { it.id !in usedIds }
                .take(2 - results.size)
                .forEach { top ->
                    results += BetterAlternative(
                        product = top,
                        scoreDelta = 34,
                        cleanerPercent = 78,
                        reason = "Zero added sugar • NOVA ${top.novaGroup}"
                    )
                }
        }
        return results.take(3)
    }

    private fun encodeUriToBase64Jpeg(uri: Uri): String? {
        return runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            var sampleSize = 1
            while (options.outWidth / sampleSize > 1280 || options.outHeight / sampleSize > 1280) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts) ?: return null
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
            bitmap.recycle()
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        }.getOrNull()
    }

    private fun currentEpochDay(): Long {
        val cal = Calendar.getInstance()
        val localMillis = cal.timeInMillis + cal.timeZone.getOffset(cal.timeInMillis)
        return TimeUnit.MILLISECONDS.toDays(localMillis)
    }
}
