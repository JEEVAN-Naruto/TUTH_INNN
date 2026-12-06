package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.TiaAssistantSheet
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProductScoreScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.theme.BrandLime
import com.example.ui.theme.Obsidian
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SageCanvas
import com.example.ui.theme.SoftOnDark
import com.example.ui.theme.TruthInTheme
import com.example.ui.viewmodel.TruthInViewModel

private const val ROUTE_ONBOARDING = "onboarding"
private const val ROUTE_HOME = "home"
private const val ROUTE_CATEGORIES = "categories"
private const val ROUTE_SCANNER = "scanner"
private const val ROUTE_PROFILE = "profile"
private const val ROUTE_PRODUCT = "product/{productId}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TruthInTheme {
                TruthInApp()
            }
        }
    }
}

@Composable
fun TruthInApp(
    viewModel: TruthInViewModel = viewModel()
) {
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val weeklyGoals by viewModel.weeklyGoals.collectAsStateWithLifecycle()
    val macroSummary by viewModel.todayMacroSummary.collectAsStateWithLifecycle()
    val streakDays by viewModel.healthyStreakDays.collectAsStateWithLifecycle()
    val categoryBreakdowns by viewModel.categoryBreakdowns.collectAsStateWithLifecycle()
    val topAlternatives by viewModel.topAlternatives.collectAsStateWithLifecycle()
    val profileCounts by viewModel.profileCounts.collectAsStateWithLifecycle()
    val scannerState by viewModel.scannerState.collectAsStateWithLifecycle()
    val visionProvider by viewModel.visionProvider.collectAsStateWithLifecycle()
    val tiaState by viewModel.tiaState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val done = onboardingCompleted
    if (done == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SageCanvas)
        )
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showFloatingBottomBar = currentRoute in setOf(ROUTE_HOME, ROUTE_CATEGORIES, ROUTE_PROFILE)

    fun openProduct(id: Long) {
        navController.navigate("product/$id")
    }

    Scaffold(
        containerColor = SageCanvas,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = if (done) ROUTE_HOME else ROUTE_ONBOARDING,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(ROUTE_ONBOARDING) {
                    OnboardingScreen(
                        onGetStarted = {
                            viewModel.completeOnboarding()
                            navController.navigate(ROUTE_HOME) {
                                popUpTo(ROUTE_ONBOARDING) { inclusive = true }
                            }
                        }
                    )
                }

                composable(ROUTE_HOME) {
                    HomeDashboardScreen(
                        userName = userName,
                        weeklyGoals = weeklyGoals,
                        streakDays = streakDays,
                        macroSummary = macroSummary,
                        recentProducts = products,
                        onOpenScanner = { navController.navigate(ROUTE_SCANNER) },
                        onOpenProfile = {
                            navController.navigate(ROUTE_PROFILE) {
                                launchSingleTop = true
                            }
                        },
                        onOpenCategories = {
                            navController.navigate(ROUTE_CATEGORIES) {
                                launchSingleTop = true
                            }
                        },
                        onOpenProduct = ::openProduct,
                        onOpenTia = { viewModel.openTiaDrawer(null) },
                        modifier = Modifier.statusBarsPadding()
                    )
                }

                composable(ROUTE_CATEGORIES) {
                    CategoriesScreen(
                        breakdowns = categoryBreakdowns,
                        products = products,
                        topAlternatives = topAlternatives,
                        onOpenProduct = ::openProduct,
                        modifier = Modifier.statusBarsPadding()
                    )
                }

                composable(ROUTE_PROFILE) {
                    ProfileScreen(
                        profile = profile,
                        safeCount = profileCounts.first,
                        moderateCount = profileCounts.second,
                        avoidCount = profileCounts.third,
                        onToggleNoAddedSugar = viewModel::toggleNoAddedSugar,
                        onToggleVegOnly = viewModel::toggleVegOnly,
                        onToggleLowSodium = viewModel::toggleLowSodium,
                        onToggleGlutenFree = viewModel::toggleGlutenFree,
                        onToggleDairyFree = viewModel::toggleDairyFree,
                        onToggleKidsSafe = viewModel::toggleKidsSafe,
                        onToggleCondition = viewModel::toggleCondition,
                        onAddBlacklisted = viewModel::addBlacklistedIngredient,
                        onRemoveBlacklisted = viewModel::removeBlacklistedIngredient,
                        modifier = Modifier.statusBarsPadding()
                    )
                }

                composable(ROUTE_SCANNER) {
                    ScannerScreen(
                        scannerState = scannerState,
                        visionProvider = visionProvider,
                        onSelectVisionProvider = viewModel::selectVisionProvider,
                        onSetFrontUri = viewModel::setFrontCoverUri,
                        onSetIngredientsUri = viewModel::setIngredientsUri,
                        onSetNutritionUri = viewModel::setNutritionUri,
                        onBarcodeInputChange = viewModel::updateBarcodeInput,
                        onLookupBarcode = viewModel::lookupBarcode,
                        onAnalyzePhotos = viewModel::analyzeAttachedPhotos,
                        onBack = { navController.popBackStack() },
                        onProductReady = { productId ->
                            viewModel.consumeNavigatedProduct()
                            navController.navigate("product/$productId") {
                                popUpTo(ROUTE_SCANNER) { inclusive = true }
                            }
                        }
                    )
                }

                composable(
                    route = ROUTE_PRODUCT,
                    arguments = listOf(navArgument("productId") { type = NavType.LongType })
                ) { entry ->
                    val productId = entry.arguments?.getLong("productId") ?: return@composable
                    val productFlow = remember(productId) { viewModel.observeProduct(productId) }
                    val product by productFlow.collectAsStateWithLifecycle(initialValue = null)
                    val alternatives = remember(product, products) {
                        product?.let { viewModel.alternativesFor(it) }.orEmpty()
                    }
                    ProductScoreScreen(
                        product = product,
                        alternatives = alternatives,
                        onBack = { navController.popBackStack() },
                        onOpenScanner = { navController.navigate(ROUTE_SCANNER) },
                        onOpenProduct = ::openProduct,
                        onLogToday = viewModel::logProductToToday,
                        onOpenTia = { viewModel.openTiaDrawer(it) }
                    )
                }
            }

            // Floating Obsidian Capsule Bottom Bar with Central Lime '+' Scan Pill
            if (showFloatingBottomBar) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 22.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 460.dp)
                            .fillMaxWidth()
                            .height(64.dp)
                            .clip(CircleShape)
                            .background(Obsidian)
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomNavIcon(
                            selected = currentRoute == ROUTE_HOME,
                            selectedIcon = Icons.Rounded.Home,
                            unselectedIcon = Icons.Outlined.Home,
                            contentDescription = "Home Dashboard",
                            testTag = "nav_home",
                            onClick = {
                                navController.navigate(ROUTE_HOME) {
                                    popUpTo(ROUTE_HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        )

                        BottomNavIcon(
                            selected = currentRoute == ROUTE_CATEGORIES,
                            selectedIcon = Icons.Rounded.Category,
                            unselectedIcon = Icons.Outlined.Category,
                            contentDescription = "Categories and Compare",
                            testTag = "nav_categories",
                            onClick = {
                                navController.navigate(ROUTE_CATEGORIES) {
                                    launchSingleTop = true
                                }
                            }
                        )

                        // Center Lime '+' Scan Pill CTA
                        Box(
                            modifier = Modifier
                                .size(width = 74.dp, height = 48.dp)
                                .clip(CircleShape)
                                .background(BrandLime)
                                .clickable { navController.navigate(ROUTE_SCANNER) }
                                .testTag("nav_scan_fab"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Scan Package Label or Barcode",
                                tint = Obsidian,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        BottomNavIcon(
                            selected = currentRoute == ROUTE_PROFILE,
                            selectedIcon = Icons.Rounded.Person,
                            unselectedIcon = Icons.Outlined.Person,
                            contentDescription = "Health Profile",
                            testTag = "nav_profile",
                            onClick = {
                                navController.navigate(ROUTE_PROFILE) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    TiaAssistantSheet(
        state = tiaState,
        onDismiss = viewModel::closeTiaDrawer,
        onSendPrompt = viewModel::sendTiaPrompt
    )
}

@Composable
private fun BottomNavIcon(
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(CircleShape)
            .clickable { onClick() }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = contentDescription,
            tint = if (selected) BrandLime else SoftOnDark,
            modifier = Modifier.size(26.dp)
        )
    }
}
