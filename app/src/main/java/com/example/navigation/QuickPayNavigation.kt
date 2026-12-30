package com.example.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.CheckoutPaymentScreen
import com.example.ui.screens.DemoBarcodesScreen
import com.example.ui.screens.DigitalCartScreen
import com.example.ui.screens.DigitalReceiptScreen
import com.example.ui.screens.ExitVerificationScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProductCatalogScreen
import com.example.ui.screens.ProfileAndSettingsScreen
import com.example.ui.screens.PurchaseHistoryScreen
import com.example.ui.screens.QrExitPassScreen
import com.example.ui.screens.SmartBarcodeScannerScreen
import com.example.ui.screens.SmartWeighingScaleScreen
import com.example.ui.screens.SplashScreen
import com.example.utils.LocalAppStrings
import com.example.viewmodel.QuickPayUiState
import com.example.viewmodel.QuickPayViewModel

object QuickPayRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val HOME = "home"
    const val SCAN = "scan"
    const val CART = "cart"
    const val HISTORY = "history"
    const val PROFILE = "profile"
    const val CATALOG = "catalog"
    const val WEIGHING_SCALE = "weighing_scale"
    const val CHECKOUT = "checkout"
    const val EXIT_PASS = "exit_pass/{txId}"
    const val EXIT_VERIFICATION = "exit_verification"
    const val DIGITAL_RECEIPT = "receipt/{txId}"
    const val DEMO_BARCODES = "demo_barcodes"

    fun exitPassRoute(txId: String): String = "exit_pass/$txId"
    fun receiptRoute(txId: String): String = "receipt/$txId"
}

private data class BottomTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun QuickPayAppScaffold(
    uiState: QuickPayUiState,
    viewModel: QuickPayViewModel
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val strings = LocalAppStrings.current

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val mainTabRoutes = remember {
        setOf(
            QuickPayRoutes.HOME,
            QuickPayRoutes.SCAN,
            QuickPayRoutes.CART,
            QuickPayRoutes.HISTORY,
            QuickPayRoutes.PROFILE
        )
    }
    val showBottomBar = currentRoute in mainTabRoutes

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val wasLoggedIn = remember { androidx.compose.runtime.mutableStateOf(false) }
    LaunchedEffect(uiState.isReady, uiState.preferences.profile.isLoggedIn) {
        val loggedIn = uiState.preferences.profile.isLoggedIn
        if (uiState.isReady &&
            wasLoggedIn.value &&
            !loggedIn &&
            currentRoute != null &&
            currentRoute != QuickPayRoutes.SPLASH &&
            currentRoute != QuickPayRoutes.ONBOARDING &&
            currentRoute != QuickPayRoutes.LOGIN
        ) {
            navController.navigate(QuickPayRoutes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
        if (uiState.isReady) {
            wasLoggedIn.value = loggedIn
        }
    }

    val bottomTabs = remember(strings) {
        listOf(
            BottomTabItem(QuickPayRoutes.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "tab_home"),
            BottomTabItem(QuickPayRoutes.SCAN, strings.navScan, Icons.Filled.QrCodeScanner, Icons.Outlined.QrCodeScanner, "tab_scan"),
            BottomTabItem(QuickPayRoutes.CART, strings.navCart, Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart, "tab_cart"),
            BottomTabItem(QuickPayRoutes.HISTORY, strings.navHistory, Icons.Filled.History, Icons.Outlined.History, "tab_history"),
            BottomTabItem(QuickPayRoutes.PROFILE, strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person, "tab_profile")
        )
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    val currentDestination = navBackStackEntry?.destination
                    bottomTabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = {
                                if (tab.route == QuickPayRoutes.CART && uiState.cartSummary.totalItemCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(modifier = Modifier.testTag("cart_badge_count")) {
                                                Text("${uiState.cartSummary.totalItemCount}")
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                }
                            },
                            label = { Text(tab.label, maxLines = 1) },
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        val contentModifier = if (currentRoute == QuickPayRoutes.SPLASH || currentRoute == QuickPayRoutes.ONBOARDING || currentRoute == QuickPayRoutes.LOGIN) {
            Modifier.fillMaxSize()
        } else {
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(innerPadding)
                .let { mod ->
                    if (!showBottomBar) mod.windowInsetsPadding(WindowInsets.navigationBars) else mod
                }
        }

        Box(modifier = contentModifier) {
            NavHost(
                navController = navController,
                startDestination = QuickPayRoutes.SPLASH,
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() }
            ) {
                composable(QuickPayRoutes.SPLASH) {
                    SplashScreen(
                        isDataReady = uiState.isReady,
                        onSplashFinished = {
                            val target = when {
                                !uiState.preferences.onboardingCompleted -> QuickPayRoutes.ONBOARDING
                                !uiState.preferences.profile.isLoggedIn -> QuickPayRoutes.LOGIN
                                else -> QuickPayRoutes.HOME
                            }
                            navController.navigate(target) {
                                popUpTo(QuickPayRoutes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(QuickPayRoutes.ONBOARDING) {
                    OnboardingScreen(
                        onFinished = {
                            viewModel.completeOnboarding()
                            navController.navigate(QuickPayRoutes.LOGIN) {
                                popUpTo(QuickPayRoutes.ONBOARDING) { inclusive = true }
                            }
                        }
                    )
                }

                composable(QuickPayRoutes.LOGIN) {
                    LoginScreen(
                        onLoginSuccess = { name, mobile, email, isDemo ->
                            viewModel.loginWithProfile(name, mobile, email, isDemo)
                            navController.navigate(QuickPayRoutes.HOME) {
                                popUpTo(QuickPayRoutes.LOGIN) { inclusive = true }
                            }
                        }
                    )
                }

                composable(QuickPayRoutes.HOME) {
                    HomeDashboardScreen(
                        uiState = uiState,
                        onOpenScan = { navigateToTab(QuickPayRoutes.SCAN) },
                        onOpenCart = { navigateToTab(QuickPayRoutes.CART) },
                        onOpenWeighingScale = { navController.navigate(QuickPayRoutes.WEIGHING_SCALE) },
                        onOpenCatalog = { navController.navigate(QuickPayRoutes.CATALOG) },
                        onOpenExitVerify = { navController.navigate(QuickPayRoutes.EXIT_VERIFICATION) },
                        onOpenProfile = { navigateToTab(QuickPayRoutes.PROFILE) },
                        onOpenReceipt = { txId -> navController.navigate(QuickPayRoutes.receiptRoute(txId)) },
                        onSelectStore = viewModel::selectStore,
                        onEditBudget = viewModel::setBudget,
                        onAddProduct = { viewModel.addPackagedToCart(it) },
                        onApplyPromo = viewModel::applyPromoCode,
                        onMarkNotificationsRead = viewModel::markNotificationsRead
                    )
                }

                composable(QuickPayRoutes.SCAN) {
                    SmartBarcodeScannerScreen(
                        uiState = uiState,
                        onCameraBarcodeDetected = viewModel::onBarcodeScannedFromCamera,
                        onManualBarcodeLookup = viewModel::lookupBarcode,
                        onAddScannedProduct = { viewModel.addPackagedToCart(it) },
                        onClearScanResult = viewModel::clearScanResult,
                        onOpenWeighingScale = { navController.navigate(QuickPayRoutes.WEIGHING_SCALE) },
                        onOpenDemoBarcodes = { navController.navigate(QuickPayRoutes.DEMO_BARCODES) },
                        onCancel = { navigateToTab(QuickPayRoutes.HOME) }
                    )
                }

                composable(QuickPayRoutes.CART) {
                    DigitalCartScreen(
                        uiState = uiState,
                        onUpdateQuantity = viewModel::updateCartQuantity,
                        onAdjustLooseWeight = viewModel::adjustLooseCartWeight,
                        onRemoveItem = viewModel::removeCartItem,
                        onClearCart = viewModel::clearCart,
                        onApplyPromo = viewModel::applyPromoCode,
                        onEditBudget = viewModel::setBudget,
                        onContinueShopping = { navController.navigate(QuickPayRoutes.CATALOG) },
                        onOpenScale = { navController.navigate(QuickPayRoutes.WEIGHING_SCALE) },
                        onProceedToCheckout = { navController.navigate(QuickPayRoutes.CHECKOUT) }
                    )
                }

                composable(QuickPayRoutes.HISTORY) {
                    PurchaseHistoryScreen(
                        transactions = uiState.transactions,
                        language = uiState.preferences.language,
                        onOpenReceipt = { txId -> navController.navigate(QuickPayRoutes.receiptRoute(txId)) },
                        onReorder = { tx ->
                            viewModel.reorderFromTransaction(tx) {
                                navigateToTab(QuickPayRoutes.CART)
                            }
                        },
                        onOpenExitVerification = { navController.navigate(QuickPayRoutes.EXIT_VERIFICATION) },
                        onStartShopping = { navController.navigate(QuickPayRoutes.CATALOG) }
                    )
                }

                composable(QuickPayRoutes.PROFILE) {
                    ProfileAndSettingsScreen(
                        uiState = uiState,
                        onSetThemeMode = viewModel::setThemeMode,
                        onSetLanguage = viewModel::setLanguage,
                        onToggleNotifications = viewModel::setNotificationsEnabled,
                        onOpenDemoBarcodes = { navController.navigate(QuickPayRoutes.DEMO_BARCODES) },
                        onResetDemo = viewModel::resetDemoData,
                        onLogout = viewModel::logout
                    )
                }

                composable(QuickPayRoutes.CATALOG) {
                    ProductCatalogScreen(
                        uiState = uiState,
                        onSearchChange = viewModel::updateSearchQuery,
                        onSelectCategory = viewModel::selectCategory,
                        onToggleLooseFilter = viewModel::toggleLooseFilter,
                        onSortOrderChange = viewModel::setSortOrder,
                        onAddPackaged = { viewModel.addPackagedToCart(it) },
                        onUpdateCartQty = viewModel::updateCartQuantity,
                        onOpenWeighingScale = { navController.navigate(QuickPayRoutes.WEIGHING_SCALE) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(QuickPayRoutes.WEIGHING_SCALE) {
                    SmartWeighingScaleScreen(
                        products = uiState.products,
                        language = uiState.preferences.language,
                        availableDevices = uiState.availableScaleDevices,
                        selectedDeviceId = uiState.selectedScaleDeviceId,
                        onSelectDevice = viewModel::selectScaleDevice,
                        onAddLooseToCart = { prod, weight ->
                            viewModel.addLooseGroceryToCart(prod, weight)
                            navController.popBackStack()
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(QuickPayRoutes.CHECKOUT) {
                    CheckoutPaymentScreen(
                        uiState = uiState,
                        onSimulatePaymentSuccess = { method ->
                            viewModel.simulatePayment(method) { txId ->
                                navController.navigate(QuickPayRoutes.exitPassRoute(txId)) {
                                    popUpTo(QuickPayRoutes.CART) { inclusive = false }
                                }
                            }
                        },
                        onCancel = { navController.popBackStack() }
                    )
                }

                composable(
                    route = QuickPayRoutes.EXIT_PASS,
                    arguments = listOf(navArgument("txId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val txId = backStackEntry.arguments?.getString("txId")
                    val tx = uiState.transactions.firstOrNull { it.txId == txId } ?: uiState.activeExitPass
                    QrExitPassScreen(
                        transaction = tx,
                        language = uiState.preferences.language,
                        onOpenExitVerification = { navController.navigate(QuickPayRoutes.EXIT_VERIFICATION) },
                        onViewReceipt = { id -> navController.navigate(QuickPayRoutes.receiptRoute(id)) },
                        onDoneHome = {
                            navController.navigate(QuickPayRoutes.HOME) {
                                popUpTo(QuickPayRoutes.HOME) { inclusive = true }
                            }
                        }
                    )
                }

                composable(QuickPayRoutes.EXIT_VERIFICATION) {
                    ExitVerificationScreen(
                        transactions = uiState.transactions,
                        verificationOutcome = uiState.verificationOutcome,
                        onVerifyPayload = viewModel::verifyExitQrOrTxId,
                        onClearOutcome = viewModel::clearVerificationOutcome,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = QuickPayRoutes.DIGITAL_RECEIPT,
                    arguments = listOf(navArgument("txId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val txId = backStackEntry.arguments?.getString("txId")
                    val tx = uiState.transactions.firstOrNull { it.txId == txId }
                    DigitalReceiptScreen(
                        transaction = tx,
                        language = uiState.preferences.language,
                        onOpenExitPass = { id ->
                            viewModel.openExitPass(id)
                            navController.navigate(QuickPayRoutes.exitPassRoute(id))
                        },
                        onReorder = { selectedTx ->
                            viewModel.reorderFromTransaction(selectedTx) {
                                navigateToTab(QuickPayRoutes.CART)
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(QuickPayRoutes.DEMO_BARCODES) {
                    DemoBarcodesScreen(
                        products = uiState.products,
                        language = uiState.preferences.language,
                        onCopyMessage = viewModel::showMessage,
                        onTestInScanner = { code ->
                            viewModel.lookupBarcode(code)
                            if (!navController.popBackStack(QuickPayRoutes.SCAN, inclusive = false)) {
                                navController.popBackStack()
                                navigateToTab(QuickPayRoutes.SCAN)
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
