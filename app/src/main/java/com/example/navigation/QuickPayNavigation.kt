package com.example.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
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
import com.example.ui.screens.ShoppingListScreen
import com.example.ui.screens.SmartBarcodeScannerScreen
import com.example.ui.screens.SmartWeighingScaleScreen
import com.example.ui.screens.SplashScreen
import com.example.utils.LocalAppStrings
import com.example.viewmodel.QuickPayUiState
import com.example.viewmodel.QuickPayViewModel
import kotlinx.serialization.Serializable

sealed interface QuickPayRoute {
    @Serializable
    data object Splash : QuickPayRoute

    @Serializable
    data object Onboarding : QuickPayRoute

    @Serializable
    data object Login : QuickPayRoute

    @Serializable
    data object Home : QuickPayRoute

    @Serializable
    data object Scan : QuickPayRoute

    @Serializable
    data object Cart : QuickPayRoute

    @Serializable
    data object History : QuickPayRoute

    @Serializable
    data object Profile : QuickPayRoute

    @Serializable
    data object Catalog : QuickPayRoute

    @Serializable
    data object WeighingScale : QuickPayRoute

    @Serializable
    data object Checkout : QuickPayRoute

    @Serializable
    data class ExitPass(val txId: String) : QuickPayRoute

    @Serializable
    data object ExitVerification : QuickPayRoute

    @Serializable
    data class DigitalReceipt(val txId: String) : QuickPayRoute

    @Serializable
    data object DemoBarcodes : QuickPayRoute

    @Serializable
    data object ShoppingList : QuickPayRoute
}

private data class MainTabItem(
    val route: QuickPayRoute,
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
    val currentDestination = navBackStackEntry?.destination

    val isAuthOrSplash = remember(currentDestination) {
        currentDestination?.let { dest ->
            dest.hasRoute<QuickPayRoute.Splash>() ||
                dest.hasRoute<QuickPayRoute.Onboarding>() ||
                dest.hasRoute<QuickPayRoute.Login>()
        } ?: true
    }

    val showMainNav = remember(currentDestination) {
        currentDestination?.let { dest ->
            dest.hasRoute<QuickPayRoute.Home>() ||
                dest.hasRoute<QuickPayRoute.Scan>() ||
                dest.hasRoute<QuickPayRoute.Cart>() ||
                dest.hasRoute<QuickPayRoute.History>() ||
                dest.hasRoute<QuickPayRoute.Profile>()
        } ?: false
    }

    LaunchedEffect(uiState.snackbarMessage, uiState.snackbarActionLabel) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.currentSnackbarData?.dismiss()
            val actionLabel = uiState.snackbarActionLabel
            val localizedAction = if (actionLabel == "Undo") strings.undoLabel else actionLabel
            val result = snackbarHostState.showSnackbar(
                message = msg,
                actionLabel = localizedAction,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed && actionLabel == "Undo") {
                viewModel.undoLastCartRemoval()
            } else {
                viewModel.clearMessage()
            }
        }
    }

    val wasLoggedIn = remember { mutableStateOf(false) }
    LaunchedEffect(uiState.isReady, uiState.preferences.profile.isLoggedIn) {
        val loggedIn = uiState.preferences.profile.isLoggedIn
        if (uiState.isReady &&
            wasLoggedIn.value &&
            !loggedIn &&
            currentDestination != null &&
            !isAuthOrSplash
        ) {
            navController.navigate(QuickPayRoute.Login) {
                popUpTo(0) { inclusive = true }
            }
        }
        if (uiState.isReady) {
            wasLoggedIn.value = loggedIn
        }
    }

    val mainTabs = remember(strings) {
        listOf(
            MainTabItem(QuickPayRoute.Home, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "tab_home"),
            MainTabItem(QuickPayRoute.Scan, strings.navScan, Icons.Filled.QrCodeScanner, Icons.Outlined.QrCodeScanner, "tab_scan"),
            MainTabItem(QuickPayRoute.Cart, strings.navCart, Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart, "tab_cart"),
            MainTabItem(QuickPayRoute.History, strings.navHistory, Icons.Filled.History, Icons.Outlined.History, "tab_history"),
            MainTabItem(QuickPayRoute.Profile, strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person, "tab_profile")
        )
    }

    fun navigateToTab(route: QuickPayRoute) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun isTabSelected(tab: MainTabItem): Boolean {
        val hierarchy = currentDestination?.hierarchy ?: return false
        return when (tab.route) {
            QuickPayRoute.Home -> hierarchy.any { it.hasRoute<QuickPayRoute.Home>() }
            QuickPayRoute.Scan -> hierarchy.any { it.hasRoute<QuickPayRoute.Scan>() }
            QuickPayRoute.Cart -> hierarchy.any { it.hasRoute<QuickPayRoute.Cart>() }
            QuickPayRoute.History -> hierarchy.any { it.hasRoute<QuickPayRoute.History>() }
            QuickPayRoute.Profile -> hierarchy.any { it.hasRoute<QuickPayRoute.Profile>() }
            else -> false
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showMainNav && !useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        mainTabs.forEach { tab ->
                            val selected = isTabSelected(tab)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    MainTabIcon(
                                        tab = tab,
                                        selected = selected,
                                        cartCount = uiState.cartSummary.totalItemCount
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            val outerModifier = if (isAuthOrSplash) {
                Modifier.fillMaxSize()
            } else {
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(innerPadding)
                    .let { mod ->
                        if (!showMainNav || useNavRail) {
                            mod.windowInsetsPadding(WindowInsets.navigationBars)
                        } else {
                            mod
                        }
                    }
            }

            Row(modifier = outerModifier) {
                if (showMainNav && useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .testTag("adaptive_nav_rail")
                    ) {
                        mainTabs.forEach { tab ->
                            val selected = isTabSelected(tab)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    MainTabIcon(
                                        tab = tab,
                                        selected = selected,
                                        cartCount = uiState.cartSummary.totalItemCount
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                    VerticalDivider()
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val hostModifier = if (useNavRail && !isAuthOrSplash) {
                        Modifier
                            .fillMaxHeight()
                            .widthIn(max = 860.dp)
                    } else {
                        Modifier.fillMaxSize()
                    }

                    NavHost(
                        navController = navController,
                        startDestination = QuickPayRoute.Splash,
                        enterTransition = { fadeIn() },
                        exitTransition = { fadeOut() },
                        modifier = hostModifier
                    ) {
                        composable<QuickPayRoute.Splash> {
                            SplashScreen(
                                isDataReady = uiState.isReady,
                                onSplashFinished = {
                                    val target: QuickPayRoute = when {
                                        !uiState.preferences.onboardingCompleted -> QuickPayRoute.Onboarding
                                        !uiState.preferences.profile.isLoggedIn -> QuickPayRoute.Login
                                        else -> QuickPayRoute.Home
                                    }
                                    navController.navigate(target) {
                                        popUpTo<QuickPayRoute.Splash> { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable<QuickPayRoute.Onboarding> {
                            OnboardingScreen(
                                onFinished = {
                                    viewModel.completeOnboarding()
                                    navController.navigate(QuickPayRoute.Login) {
                                        popUpTo<QuickPayRoute.Onboarding> { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable<QuickPayRoute.Login> {
                            LoginScreen(
                                onLoginSuccess = { name, mobile, email, isDemo ->
                                    viewModel.loginWithProfile(name, mobile, email, isDemo)
                                    navController.navigate(QuickPayRoute.Home) {
                                        popUpTo<QuickPayRoute.Login> { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable<QuickPayRoute.Home> {
                            HomeDashboardScreen(
                                uiState = uiState,
                                onOpenScan = { navigateToTab(QuickPayRoute.Scan) },
                                onOpenCart = { navigateToTab(QuickPayRoute.Cart) },
                                onOpenWeighingScale = { navController.navigate(QuickPayRoute.WeighingScale) },
                                onOpenCatalog = { navController.navigate(QuickPayRoute.Catalog) },
                                onOpenExitVerify = { navController.navigate(QuickPayRoute.ExitVerification) },
                                onOpenShoppingList = { navController.navigate(QuickPayRoute.ShoppingList) },
                                onOpenProfile = { navigateToTab(QuickPayRoute.Profile) },
                                onOpenReceipt = { txId -> navController.navigate(QuickPayRoute.DigitalReceipt(txId)) },
                                onSelectStore = viewModel::selectStore,
                                onEditBudget = viewModel::setBudget,
                                onAddProduct = { viewModel.addPackagedToCart(it) },
                                onApplyPromo = viewModel::applyPromoCode,
                                onMarkNotificationsRead = viewModel::markNotificationsRead
                            )
                        }

                        composable<QuickPayRoute.Scan> {
                            SmartBarcodeScannerScreen(
                                uiState = uiState,
                                onCameraBarcodeDetected = viewModel::onBarcodeScannedFromCamera,
                                onManualBarcodeLookup = viewModel::lookupBarcode,
                                onAddScannedProduct = { viewModel.addPackagedToCart(it) },
                                onClearScanResult = viewModel::clearScanResult,
                                onOpenWeighingScale = { navController.navigate(QuickPayRoute.WeighingScale) },
                                onOpenDemoBarcodes = { navController.navigate(QuickPayRoute.DemoBarcodes) },
                                onEditBudget = viewModel::setBudget,
                                onCancel = { navigateToTab(QuickPayRoute.Home) }
                            )
                        }

                        composable<QuickPayRoute.Cart> {
                            DigitalCartScreen(
                                uiState = uiState,
                                onUpdateQuantity = viewModel::updateCartQuantity,
                                onAdjustLooseWeight = viewModel::adjustLooseCartWeight,
                                onRemoveItem = viewModel::removeCartItem,
                                onClearCart = viewModel::clearCart,
                                onApplyPromo = viewModel::applyPromoCode,
                                onEditBudget = viewModel::setBudget,
                                onContinueShopping = { navController.navigate(QuickPayRoute.Catalog) },
                                onOpenScale = { navController.navigate(QuickPayRoute.WeighingScale) },
                                onProceedToCheckout = { navController.navigate(QuickPayRoute.Checkout) }
                            )
                        }

                        composable<QuickPayRoute.History> {
                            PurchaseHistoryScreen(
                                transactions = uiState.transactions,
                                language = uiState.preferences.language,
                                onOpenReceipt = { txId -> navController.navigate(QuickPayRoute.DigitalReceipt(txId)) },
                                onReorder = { tx ->
                                    viewModel.reorderFromTransaction(tx) {
                                        navigateToTab(QuickPayRoute.Cart)
                                    }
                                },
                                onOpenExitVerification = { navController.navigate(QuickPayRoute.ExitVerification) },
                                onStartShopping = { navController.navigate(QuickPayRoute.Catalog) }
                            )
                        }

                        composable<QuickPayRoute.Profile> {
                            ProfileAndSettingsScreen(
                                uiState = uiState,
                                onSetThemeMode = viewModel::setThemeMode,
                                onSetLanguage = viewModel::setLanguage,
                                onToggleNotifications = viewModel::setNotificationsEnabled,
                                onToggleScanFeedback = viewModel::setScanFeedbackEnabled,
                                onOpenDemoBarcodes = { navController.navigate(QuickPayRoute.DemoBarcodes) },
                                onResetDemo = viewModel::resetDemoData,
                                onLogout = viewModel::logout
                            )
                        }

                        composable<QuickPayRoute.Catalog> {
                            ProductCatalogScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateSearchQuery,
                                onSelectCategory = viewModel::selectCategory,
                                onToggleLooseFilter = viewModel::toggleLooseFilter,
                                onSortOrderChange = viewModel::setSortOrder,
                                onAddPackaged = { viewModel.addPackagedToCart(it) },
                                onUpdateCartQty = viewModel::updateCartQuantity,
                                onOpenWeighingScale = { navController.navigate(QuickPayRoute.WeighingScale) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<QuickPayRoute.WeighingScale> {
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

                        composable<QuickPayRoute.Checkout> {
                            CheckoutPaymentScreen(
                                uiState = uiState,
                                onSimulatePaymentSuccess = { method ->
                                    viewModel.simulatePayment(method) { txId ->
                                        navController.navigate(QuickPayRoute.ExitPass(txId)) {
                                            popUpTo<QuickPayRoute.Cart> { inclusive = false }
                                        }
                                    }
                                },
                                onCancel = { navController.popBackStack() }
                            )
                        }

                        composable<QuickPayRoute.ExitPass> { backStackEntry ->
                            val route = backStackEntry.toRoute<QuickPayRoute.ExitPass>()
                            val tx = uiState.transactions.firstOrNull { it.txId == route.txId } ?: uiState.activeExitPass
                            QrExitPassScreen(
                                transaction = tx,
                                language = uiState.preferences.language,
                                onOpenExitVerification = { navController.navigate(QuickPayRoute.ExitVerification) },
                                onViewReceipt = { id -> navController.navigate(QuickPayRoute.DigitalReceipt(id)) },
                                onDoneHome = {
                                    navController.navigate(QuickPayRoute.Home) {
                                        popUpTo<QuickPayRoute.Home> { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable<QuickPayRoute.ExitVerification> {
                            ExitVerificationScreen(
                                transactions = uiState.transactions,
                                verificationOutcome = uiState.verificationOutcome,
                                onVerifyPayload = viewModel::verifyExitQrOrTxId,
                                onClearOutcome = viewModel::clearVerificationOutcome,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<QuickPayRoute.DigitalReceipt> { backStackEntry ->
                            val route = backStackEntry.toRoute<QuickPayRoute.DigitalReceipt>()
                            val tx = uiState.transactions.firstOrNull { it.txId == route.txId }
                            DigitalReceiptScreen(
                                transaction = tx,
                                language = uiState.preferences.language,
                                onOpenExitPass = { id ->
                                    viewModel.openExitPass(id)
                                    navController.navigate(QuickPayRoute.ExitPass(id))
                                },
                                onReorder = { selectedTx ->
                                    viewModel.reorderFromTransaction(selectedTx) {
                                        navigateToTab(QuickPayRoute.Cart)
                                    }
                                },
                                onShowMessage = viewModel::showMessage,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<QuickPayRoute.DemoBarcodes> {
                            DemoBarcodesScreen(
                                products = uiState.products,
                                language = uiState.preferences.language,
                                onCopyMessage = viewModel::showMessage,
                                onTestInScanner = { code ->
                                    viewModel.lookupBarcode(code)
                                    if (!navController.popBackStack<QuickPayRoute.Scan>(inclusive = false)) {
                                        navController.popBackStack()
                                        navigateToTab(QuickPayRoute.Scan)
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<QuickPayRoute.ShoppingList> {
                            ShoppingListScreen(
                                items = uiState.shoppingList,
                                catalog = uiState.products,
                                language = uiState.preferences.language,
                                onAddItem = viewModel::addShoppingListItem,
                                onToggleItem = viewModel::toggleShoppingListItem,
                                onDeleteItem = viewModel::deleteShoppingListItem,
                                onClearChecked = viewModel::clearCheckedShoppingListItems,
                                onOpenScanner = { navigateToTab(QuickPayRoute.Scan) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MainTabIcon(
    tab: MainTabItem,
    selected: Boolean,
    cartCount: Int
) {
    if (tab.route == QuickPayRoute.Cart && cartCount > 0) {
        BadgedBox(
            badge = {
                Badge(modifier = Modifier.testTag("cart_badge_count")) {
                    Text("$cartCount")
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
}
