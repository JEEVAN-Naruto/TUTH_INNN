package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppPreferences
import com.example.data.local.TruthInDatabase
import com.example.data.remote.GroqVisionLabelReader
import com.example.data.remote.OcrSpaceVisionLabelReader
import com.example.data.remote.OpenFoodFactsService
import com.example.data.remote.TiaAssistantService
import com.example.data.repository.TruthInRepository
import com.example.domain.engine.TruthInScorer
import com.example.domain.model.BetterAlternative
import com.example.domain.model.CategoryBreakdown
import com.example.domain.model.DailyMacroSummary
import com.example.domain.model.DayCleanGoal
import com.example.domain.model.HealthCondition
import com.example.domain.model.MatchStatus
import com.example.domain.model.ScoredProduct
import com.example.domain.model.TiaMessage
import com.example.domain.model.UserHealthProfile
import com.example.domain.model.VisionProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.util.UUID
import java.util.concurrent.TimeUnit

data class ScannerUiState(
    val frontCoverUri: Uri? = null,
    val ingredientsUri: Uri? = null,
    val nutritionUri: Uri? = null,
    val barcodeInput: String = "",
    val isAnalyzing: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val navigatedProductId: Long? = null
) {
    val attachedPhotoCount: Int
        get() = listOfNotNull(frontCoverUri, ingredientsUri, nutritionUri).size
}

data class TiaUiState(
    val isVisible: Boolean = false,
    val contextProduct: ScoredProduct? = null,
    val messages: List<TiaMessage> = emptyList(),
    val isThinking: Boolean = false
)

class TruthInViewModel(application: Application) : AndroidViewModel(application) {

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    private val database = TruthInDatabase.getInstance(application)
    private val preferences = AppPreferences(application)

    private val repository = TruthInRepository(
        context = application,
        dao = database.truthInDao(),
        preferences = preferences,
        openFoodFactsService = OpenFoodFactsService(okHttpClient),
        groqVisionReader = GroqVisionLabelReader(okHttpClient),
        ocrSpaceVisionReader = OcrSpaceVisionLabelReader(okHttpClient),
        tiaAssistantService = TiaAssistantService(okHttpClient)
    )

    val onboardingCompleted: StateFlow<Boolean?> = preferences.onboardingCompleted
        .map<Boolean, Boolean?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val visionProvider: StateFlow<VisionProvider> = preferences.visionProvider
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VisionProvider.GROQ)

    val userName: StateFlow<String> = preferences.userName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Jeevan")

    val userProfile: StateFlow<UserHealthProfile> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserHealthProfile())

    val products: StateFlow<List<ScoredProduct>> = repository.scoredProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyGoals: StateFlow<List<DayCleanGoal>> = repository.dailyLogs
        .map { repository.computeWeeklyGoals(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayMacroSummary: StateFlow<DailyMacroSummary> = combine(
        repository.dailyLogs,
        products
    ) { logs, scored ->
        repository.computeTodayMacroSummary(logs, scored)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        DailyMacroSummary(0.0, 25.0, 0.0, 2000.0, 0.0, 55.0, 0.0, 28.0, 0, 0)
    )

    val healthyStreakDays: StateFlow<Int> = combine(
        preferences.baseStreakDays,
        repository.dailyLogs
    ) { base, logs ->
        val extraCleanDays = logs.filter { it.isCleanChoice }.map { it.epochDay }.distinct().size
        (base + (extraCleanDays - 6).coerceAtLeast(0)).coerceAtLeast(1)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 25)

    val categoryBreakdowns: StateFlow<List<CategoryBreakdown>> = products
        .map { repository.computeCategoryBreakdowns(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topAlternatives: StateFlow<List<BetterAlternative>> = products
        .map { repository.computeTopAlternatives(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val profileCounts: StateFlow<Triple<Int, Int, Int>> = products
        .map { list ->
            Triple(
                list.count { it.matchMeter.status == MatchStatus.GREEN },
                list.count { it.matchMeter.status == MatchStatus.YELLOW },
                list.count { it.matchMeter.status == MatchStatus.RED }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Triple(4, 2, 6))

    private val _scannerState = MutableStateFlow(ScannerUiState())
    val scannerState: StateFlow<ScannerUiState> = _scannerState.asStateFlow()

    private val _tiaState = MutableStateFlow(TiaUiState())
    val tiaState: StateFlow<TiaUiState> = _tiaState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            preferences.setOnboardingCompleted(true)
        }
    }

    fun selectVisionProvider(provider: VisionProvider) {
        viewModelScope.launch {
            preferences.setVisionProvider(provider)
        }
    }

    fun observeProduct(productId: Long): Flow<ScoredProduct?> =
        repository.observeScoredProduct(productId)

    fun alternativesFor(product: ScoredProduct): List<BetterAlternative> =
        TruthInScorer.findBetterAlternatives(product, products.value)

    // --- Scanner Actions ---

    fun setFrontCoverUri(uri: Uri?) {
        _scannerState.update { it.copy(frontCoverUri = uri, errorMessage = null) }
    }

    fun setIngredientsUri(uri: Uri?) {
        _scannerState.update { it.copy(ingredientsUri = uri, errorMessage = null) }
    }

    fun setNutritionUri(uri: Uri?) {
        _scannerState.update { it.copy(nutritionUri = uri, errorMessage = null) }
    }

    fun updateBarcodeInput(value: String) {
        _scannerState.update { it.copy(barcodeInput = value, errorMessage = null) }
    }

    fun clearScannerError() {
        _scannerState.update { it.copy(errorMessage = null) }
    }

    fun consumeNavigatedProduct() {
        _scannerState.update { it.copy(navigatedProductId = null, statusMessage = null) }
    }

    fun lookupBarcode(barcode: String) {
        val clean = barcode.trim()
        if (clean.isEmpty() || _scannerState.value.isAnalyzing) return
        viewModelScope.launch {
            _scannerState.update {
                it.copy(
                    barcodeInput = clean,
                    isAnalyzing = true,
                    statusMessage = "Checking local cache & Open Food Facts for $clean...",
                    errorMessage = null
                )
            }
            val result = repository.scanBarcode(clean)
            result.fold(
                onSuccess = { productId ->
                    _scannerState.update {
                        it.copy(
                            isAnalyzing = false,
                            statusMessage = null,
                            navigatedProductId = productId
                        )
                    }
                },
                onFailure = { err ->
                    _scannerState.update {
                        it.copy(
                            isAnalyzing = false,
                            statusMessage = null,
                            errorMessage = err.message ?: "Could not fetch barcode $clean."
                        )
                    }
                }
            )
        }
    }

    fun analyzeAttachedPhotos() {
        val current = _scannerState.value
        if (current.isAnalyzing) return
        val labeled = buildList {
            current.frontCoverUri?.let { add("STEP 01: FRONT COVER" to it) }
            current.ingredientsUri?.let { add("STEP 02: INGREDIENTS" to it) }
            current.nutritionUri?.let { add("STEP 03: NUTRITION TABLE" to it) }
        }
        if (labeled.isEmpty()) {
            _scannerState.update {
                it.copy(errorMessage = "Attach at least one photo (Front Cover, Ingredients, or Nutrition Table) to analyze.")
            }
            return
        }

        val provider = visionProvider.value
        viewModelScope.launch {
            _scannerState.update {
                it.copy(
                    isAnalyzing = true,
                    statusMessage = "Reading label with ${provider.displayName}...",
                    errorMessage = null
                )
            }
            val result = repository.analyzePackagePhotos(labeled, provider)
            result.fold(
                onSuccess = { productId ->
                    _scannerState.update {
                        ScannerUiState(navigatedProductId = productId)
                    }
                },
                onFailure = { err ->
                    _scannerState.update {
                        it.copy(
                            isAnalyzing = false,
                            statusMessage = null,
                            errorMessage = err.message ?: "Label analysis failed."
                        )
                    }
                }
            )
        }
    }

    fun logProductToToday(product: ScoredProduct) {
        viewModelScope.launch {
            repository.logProductForToday(product)
            _toastMessage.value = "Logged ${product.data.productName} to Today's Macro Board"
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    // --- Health Profile Actions ---

    fun toggleNoAddedSugar() = viewModelScope.launch {
        repository.updateProfile { it.copy(noAddedSugar = !it.noAddedSugar) }
    }

    fun toggleVegOnly() = viewModelScope.launch {
        repository.updateProfile { it.copy(vegOnly = !it.vegOnly) }
    }

    fun toggleLowSodium() = viewModelScope.launch {
        repository.updateProfile { it.copy(lowSodium = !it.lowSodium) }
    }

    fun toggleGlutenFree() = viewModelScope.launch {
        repository.updateProfile { it.copy(glutenFree = !it.glutenFree) }
    }

    fun toggleDairyFree() = viewModelScope.launch {
        repository.updateProfile { it.copy(dairyFree = !it.dairyFree) }
    }

    fun toggleKidsSafe() = viewModelScope.launch {
        repository.updateProfile { it.copy(kidsSafe = !it.kidsSafe) }
    }

    fun toggleCondition(condition: HealthCondition) = viewModelScope.launch {
        repository.toggleCondition(condition)
    }

    fun addBlacklistedIngredient(name: String) = viewModelScope.launch {
        repository.addBlacklistedIngredient(name)
        _toastMessage.value = "Added \"$name\" to your MatchMeter blacklist"
    }

    fun removeBlacklistedIngredient(name: String) = viewModelScope.launch {
        repository.removeBlacklistedIngredient(name)
    }

    // --- TIA Nutrition Assistant Drawer ---

    fun openTiaDrawer(contextProduct: ScoredProduct? = null) {
        val greeting = if (contextProduct != null) {
            "Hi! I'm TIA. Ask me anything about ${contextProduct.data.productName} (${contextProduct.objectiveScore}/100) — front-cover claims, INS additives, or healthier swaps."
        } else {
            "Hi! I'm TIA, your TruthIn nutrition assistant. Ask about food additives, sugar limits, or how your active health rules work."
        }
        _tiaState.update { current ->
            val resetHistory = current.contextProduct?.id != contextProduct?.id || current.messages.isEmpty()
            current.copy(
                isVisible = true,
                contextProduct = contextProduct,
                messages = if (resetHistory) {
                    listOf(TiaMessage(id = UUID.randomUUID().toString(), isUser = false, text = greeting))
                } else {
                    current.messages
                }
            )
        }
    }

    fun closeTiaDrawer() {
        _tiaState.update { it.copy(isVisible = false) }
    }

    fun sendTiaPrompt(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _tiaState.value.isThinking) return

        val userMsg = TiaMessage(id = UUID.randomUUID().toString(), isUser = true, text = clean)
        val historySnapshot = _tiaState.value.messages
        val productSnapshot = _tiaState.value.contextProduct

        _tiaState.update {
            it.copy(messages = it.messages + userMsg, isThinking = true)
        }

        viewModelScope.launch {
            val reply = repository.askTia(clean, productSnapshot, historySnapshot)
            val botMsg = TiaMessage(id = UUID.randomUUID().toString(), isUser = false, text = reply)
            _tiaState.update {
                it.copy(messages = it.messages + botMsg, isThinking = false)
            }
        }
    }
}
