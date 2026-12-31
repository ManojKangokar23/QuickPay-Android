package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DemoPosCatalogSyncAdapter
import com.example.data.PosCatalogSyncAdapter
import com.example.data.ScaleDeviceInfo
import com.example.data.SeedCatalog
import com.example.data.SimulatedScaleBridge
import com.example.data.SimulatedUpiGatewayAdapter
import com.example.data.SmartWeighingScaleBridge
import com.example.data.UserPreferencesDataStore
import com.example.data.UserPreferencesState
import com.example.database.QuickPayDatabase
import com.example.models.AppLanguage
import com.example.models.AppNotification
import com.example.models.CartItem
import com.example.models.CartSummary
import com.example.models.NotificationType
import com.example.models.PaymentMethod
import com.example.models.PriceSortOrder
import com.example.models.Product
import com.example.models.ProductCategory
import com.example.models.PurchaseTransaction
import com.example.models.ShoppingListItem
import com.example.models.StoreInfo
import com.example.models.ThemeMode
import com.example.repository.ExitVerificationOutcome
import com.example.repository.QuickPayRepository
import androidx.compose.runtime.Immutable
import com.example.utils.FormatUtils
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class QuickPayUiState(
    val isReady: Boolean = false,
    val preferences: UserPreferencesState = UserPreferencesState(),
    val selectedStore: StoreInfo = SeedCatalog.demoStores.first(),
    val products: List<Product> = emptyList(),
    val cartItems: List<CartItem> = emptyList(),
    val packagedCartByProductId: Map<String, CartItem> = emptyMap(),
    val cartSummary: CartSummary = QuickPayRepository.calculateCartSummary(emptyList()),
    val transactions: List<PurchaseTransaction> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val shoppingList: List<ShoppingListItem> = emptyList(),
    val pendingShoppingListCount: Int = 0,
    val unreadNotificationsCount: Int = 0,
    val totalPurchasesCount: Int = 0,
    val totalAmountSpentInr: Double = 0.0,
    val searchQuery: String = "",
    val selectedCategory: ProductCategory? = null,
    val onlyLooseFilter: Boolean = false,
    val sortOrder: PriceSortOrder = PriceSortOrder.FEATURED,
    val appliedPromoCode: String? = null,
    val availableScaleDevices: List<ScaleDeviceInfo> = emptyList(),
    val selectedScaleDeviceId: String = "BLE-SCALE-04",
    val selectedScaleDevice: ScaleDeviceInfo? = null,
    val posSyncStatus: String = "Local POS Sync Active",
    val lastScannedProduct: Product? = null,
    val lastScannedBarcodeNotFound: String? = null,
    val activeExitPassTxId: String? = null,
    val activeExitPass: PurchaseTransaction? = null,
    val verificationOutcome: ExitVerificationOutcome? = null,
    val snackbarMessage: String? = null,
    val snackbarActionLabel: String? = null,
    val canUndoCartRemoval: Boolean = false
)

private data class TransientUiState(
    val isReady: Boolean = false,
    val searchQuery: String = "",
    val selectedCategory: ProductCategory? = null,
    val onlyLooseFilter: Boolean = false,
    val sortOrder: PriceSortOrder = PriceSortOrder.FEATURED,
    val appliedPromoCode: String? = null,
    val selectedScaleDeviceId: String = "BLE-SCALE-04",
    val lastScannedProduct: Product? = null,
    val lastScannedBarcodeNotFound: String? = null,
    val activeExitPassTxId: String? = null,
    val verificationOutcome: ExitVerificationOutcome? = null,
    val snackbarMessage: String? = null,
    val snackbarActionLabel: String? = null,
    val lastRemovedCartItem: CartItem? = null
)

class QuickPayViewModel(application: Application) : AndroidViewModel(application) {

    private val database = QuickPayDatabase.getInstance(application)
    private val preferencesDataStore = UserPreferencesDataStore(application)
    private val scaleBridge: SmartWeighingScaleBridge = SimulatedScaleBridge()
    private val posSyncAdapter: PosCatalogSyncAdapter = DemoPosCatalogSyncAdapter()
    private val repository = QuickPayRepository(
        productDao = database.productDao(),
        cartDao = database.cartDao(),
        transactionDao = database.transactionDao(),
        notificationDao = database.notificationDao(),
        shoppingListDao = database.shoppingListDao(),
        preferencesDataStore = preferencesDataStore,
        paymentGateway = SimulatedUpiGatewayAdapter(),
        database = database
    )

    private val transientState = MutableStateFlow(TransientUiState())
    private val cachedScaleDevices = scaleBridge.listAvailableScales()

    private var lastBarcodeValue: String = ""
    private var lastBarcodeTimestamp: Long = 0L
    private var budgetWarningNotifiedForAmount: Double = -1.0

    // Lightweight memoization caches to skip recomputation on unrelated UI events (e.g. search typing)
    private var prevCartRef: List<CartItem>? = null
    private var prevPromoRef: String? = null
    private var cachedCartSummary: CartSummary = QuickPayRepository.calculateCartSummary(emptyList())
    private var cachedPackagedCartMap: Map<String, CartItem> = emptyMap()

    private var prevStoreIdForSync: String? = null
    private var prevProductsSizeForSync: Int = -1
    private var cachedPosSyncStatus: String = "Local POS Sync Active"

    private var prevTxRef: List<PurchaseTransaction>? = null
    private var cachedTotalSpent: Double = 0.0

    private var prevNotifsRef: List<AppNotification>? = null
    private var cachedUnreadCount: Int = 0

    private var prevShoppingListRef: List<ShoppingListItem>? = null
    private var cachedPendingShoppingCount: Int = 0

    val uiState: StateFlow<QuickPayUiState> = combine(
        repository.preferencesFlow,
        repository.productsFlow,
        repository.cartItemsFlow,
        repository.transactionsFlow,
        repository.notificationsFlow,
        repository.shoppingListFlow,
        transientState
    ) { arr ->
        val prefs = arr[0] as UserPreferencesState
        @Suppress("UNCHECKED_CAST")
        val products = arr[1] as List<Product>
        @Suppress("UNCHECKED_CAST")
        val cart = arr[2] as List<CartItem>
        @Suppress("UNCHECKED_CAST")
        val txs = arr[3] as List<PurchaseTransaction>
        @Suppress("UNCHECKED_CAST")
        val notifs = arr[4] as List<AppNotification>
        @Suppress("UNCHECKED_CAST")
        val shoppingList = arr[5] as List<ShoppingListItem>
        val local = arr[6] as TransientUiState

        val store = SeedCatalog.storesById[prefs.selectedStoreId]
            ?: SeedCatalog.demoStores.first()

        if (cart !== prevCartRef) {
            cachedPackagedCartMap = buildMap(cart.size) {
                for (item in cart) {
                    if (!item.isLooseGrocery) put(item.productId, item)
                }
            }
        }
        if (cart !== prevCartRef || local.appliedPromoCode != prevPromoRef) {
            cachedCartSummary = QuickPayRepository.calculateCartSummary(cart, local.appliedPromoCode)
            prevCartRef = cart
            prevPromoRef = local.appliedPromoCode
        }

        if (store.id != prevStoreIdForSync || products.size != prevProductsSizeForSync) {
            cachedPosSyncStatus = posSyncAdapter.syncStatusSummary(store.id, products)
            prevStoreIdForSync = store.id
            prevProductsSizeForSync = products.size
        }

        if (txs !== prevTxRef) {
            cachedTotalSpent = txs.sumOf { it.finalTotalInr }
            prevTxRef = txs
        }

        if (notifs !== prevNotifsRef) {
            cachedUnreadCount = notifs.count { !it.isRead }
            prevNotifsRef = notifs
        }

        if (shoppingList !== prevShoppingListRef) {
            cachedPendingShoppingCount = shoppingList.count { !it.isChecked }
            prevShoppingListRef = shoppingList
        }

        val activePass = txs.firstOrNull { it.txId == local.activeExitPassTxId } ?: txs.firstOrNull()
        val selectedScale = cachedScaleDevices.firstOrNull { it.deviceId == local.selectedScaleDeviceId }
            ?: cachedScaleDevices.firstOrNull()

        QuickPayUiState(
            isReady = local.isReady,
            preferences = prefs,
            selectedStore = store,
            products = products,
            cartItems = cart,
            packagedCartByProductId = cachedPackagedCartMap,
            cartSummary = cachedCartSummary,
            transactions = txs,
            notifications = notifs,
            shoppingList = shoppingList,
            pendingShoppingListCount = cachedPendingShoppingCount,
            unreadNotificationsCount = cachedUnreadCount,
            totalPurchasesCount = txs.size,
            totalAmountSpentInr = cachedTotalSpent,
            searchQuery = local.searchQuery,
            selectedCategory = local.selectedCategory,
            onlyLooseFilter = local.onlyLooseFilter,
            sortOrder = local.sortOrder,
            appliedPromoCode = local.appliedPromoCode,
            availableScaleDevices = cachedScaleDevices,
            selectedScaleDeviceId = local.selectedScaleDeviceId,
            selectedScaleDevice = selectedScale,
            posSyncStatus = cachedPosSyncStatus,
            lastScannedProduct = local.lastScannedProduct,
            lastScannedBarcodeNotFound = local.lastScannedBarcodeNotFound,
            activeExitPassTxId = local.activeExitPassTxId,
            activeExitPass = activePass,
            verificationOutcome = local.verificationOutcome,
            snackbarMessage = local.snackbarMessage,
            snackbarActionLabel = local.snackbarActionLabel,
            canUndoCartRemoval = local.lastRemovedCartItem != null
        )
    }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = QuickPayUiState(
                availableScaleDevices = cachedScaleDevices,
                selectedScaleDevice = cachedScaleDevices.firstOrNull()
            )
        )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            transientState.update { it.copy(isReady = true) }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            repository.setOnboardingCompleted(true)
        }
    }

    fun loginWithProfile(name: String, mobile: String, email: String, isDemo: Boolean) {
        viewModelScope.launch {
            repository.login(
                name = name.ifBlank { "Aarav Gowda" },
                mobile = mobile.ifBlank { "+91 98450 12345" },
                email = email.ifBlank { "aarav.demo@quickpay.in" },
                isDemo = isDemo
            )
            showMessage("Welcome to QuickPay, ${name.ifBlank { "Aarav" }}!")
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }

    fun selectStore(storeId: String) {
        viewModelScope.launch {
            repository.setSelectedStore(storeId)
            val store = SeedCatalog.storesById[storeId]
            if (store != null) {
                showMessage("Switched to ${store.name} (${store.location})")
            }
        }
    }

    fun updateSearchQuery(query: String) {
        transientState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: ProductCategory?) {
        transientState.update { it.copy(selectedCategory = category) }
    }

    fun toggleLooseFilter(onlyLoose: Boolean) {
        transientState.update { it.copy(onlyLooseFilter = onlyLoose) }
    }

    fun setSortOrder(order: PriceSortOrder) {
        transientState.update { it.copy(sortOrder = order) }
    }

    fun selectScaleDevice(deviceId: String) {
        transientState.update { it.copy(selectedScaleDeviceId = deviceId) }
        val dev = cachedScaleDevices.firstOrNull { it.deviceId == deviceId }
        if (dev != null) {
            showMessage("Scale paired: ${dev.displayName}")
        }
    }

    fun applyPromoCode(code: String?) {
        val clean = code?.trim()?.uppercase()
        if (clean.isNullOrBlank()) {
            transientState.update { it.copy(appliedPromoCode = null) }
            showMessage("Promo code removed")
            return
        }
        val promo = SeedCatalog.promoCodesByCode[clean]
        if (promo == null) {
            showMessage("Unknown promo code \"$clean\". Try MYSURU10, QUICK50, or FRESH20.")
            return
        }
        transientState.update { it.copy(appliedPromoCode = promo.code) }
        val subtotal = uiState.value.cartItems.sumOf { it.subtotalInr }
        if (subtotal < promo.minSubtotalInr) {
            showMessage("Promo ${promo.code} saved! Add ${FormatUtils.formatInr(promo.minSubtotalInr - subtotal)} more to unlock.")
        } else {
            showMessage("Promo ${promo.code} applied!")
        }
    }

    fun onBarcodeScannedFromCamera(barcode: String) {
        val clean = barcode.trim()
        val now = System.currentTimeMillis()
        if (clean == lastBarcodeValue && now - lastBarcodeTimestamp < 2200L) {
            return
        }
        lastBarcodeValue = clean
        lastBarcodeTimestamp = now
        lookupBarcode(clean)
    }

    fun lookupBarcode(barcode: String) {
        val clean = barcode.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val found = repository.findProductByBarcode(clean)
            if (found != null) {
                transientState.update {
                    it.copy(
                        lastScannedProduct = found,
                        lastScannedBarcodeNotFound = null
                    )
                }
            } else {
                transientState.update {
                    it.copy(
                        lastScannedProduct = null,
                        lastScannedBarcodeNotFound = clean
                    )
                }
            }
        }
    }

    fun clearScanResult() {
        lastBarcodeValue = ""
        transientState.update {
            it.copy(lastScannedProduct = null, lastScannedBarcodeNotFound = null)
        }
    }

    fun addPackagedToCart(product: Product, quantity: Int = 1) {
        viewModelScope.launch {
            repository.addPackagedProductToCart(product, quantity)
            checkBudgetExceededAfterMutation()
            val name = product.localizedName(uiState.value.preferences.language)
            showMessage("Added $name")
        }
    }

    fun addLooseGroceryToCart(product: Product, weightKg: Double) {
        viewModelScope.launch {
            val measured = scaleBridge.readSimulatedWeightKg(weightKg)
            repository.addLooseGroceryToCart(product, measured)
            checkBudgetExceededAfterMutation()
            val name = product.localizedName(uiState.value.preferences.language)
            val amt = FormatUtils.formatInr(product.priceInr * measured)
            showMessage("Weighed ${String.format(Locale.ROOT, "%.2f", measured)} kg $name ($amt)")
        }
    }

    fun updateCartQuantity(cartItemId: String, delta: Int) {
        viewModelScope.launch {
            repository.updateCartItemQuantity(cartItemId, delta)
            checkBudgetExceededAfterMutation()
        }
    }

    fun adjustLooseCartWeight(cartItemId: String, deltaKg: Double) {
        viewModelScope.launch {
            repository.updateLooseCartWeight(cartItemId, deltaKg)
            checkBudgetExceededAfterMutation()
        }
    }

    fun reorderFromTransaction(tx: PurchaseTransaction, onDoneNavigateToCart: () -> Unit = {}) {
        viewModelScope.launch {
            val count = repository.reorderTransactionItems(tx)
            if (count > 0) {
                showMessage("Added $count item(s) from ${tx.txId} to cart")
                onDoneNavigateToCart()
            } else {
                showMessage("Could not match items from ${tx.txId}")
            }
        }
    }

    fun removeCartItem(cartItemId: String) {
        viewModelScope.launch {
            val removed = repository.removeCartItem(cartItemId)
            if (removed != null) {
                val label = removed.localizedName(uiState.value.preferences.language)
                transientState.update {
                    it.copy(
                        lastRemovedCartItem = removed,
                        snackbarMessage = "Removed $label",
                        snackbarActionLabel = "Undo"
                    )
                }
            }
        }
    }

    fun undoLastCartRemoval() {
        val removed = transientState.value.lastRemovedCartItem ?: return
        viewModelScope.launch {
            repository.restoreCartItem(removed)
            transientState.update {
                it.copy(
                    lastRemovedCartItem = null,
                    snackbarMessage = "Restored ${removed.localizedName(uiState.value.preferences.language)}",
                    snackbarActionLabel = null
                )
            }
        }
    }

    fun addShoppingListItem(name: String, quantityHint: String = "1", linkedProductId: String? = null) {
        viewModelScope.launch {
            repository.addShoppingListItem(name, quantityHint, linkedProductId)
            showMessage("Added to shopping list")
        }
    }

    fun toggleShoppingListItem(itemId: String, checked: Boolean) {
        viewModelScope.launch {
            repository.toggleShoppingListItem(itemId, checked)
        }
    }

    fun deleteShoppingListItem(itemId: String) {
        viewModelScope.launch {
            repository.deleteShoppingListItem(itemId)
        }
    }

    fun clearCheckedShoppingListItems() {
        viewModelScope.launch {
            repository.clearCheckedShoppingListItems()
            showMessage("Cleared checked items")
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
            transientState.update { it.copy(appliedPromoCode = null) }
            budgetWarningNotifiedForAmount = -1.0
            showMessage("Shopping cart cleared")
        }
    }

    private suspend fun checkBudgetExceededAfterMutation() {
        val curState = uiState.value
        val budget = curState.preferences.shoppingBudgetInr
        val freshSummary = repository.getCurrentCartSummary(curState.appliedPromoCode)
        if (freshSummary.finalPayableInr <= budget) {
            budgetWarningNotifiedForAmount = -1.0
            return
        }
        if (curState.preferences.notificationsEnabled && budgetWarningNotifiedForAmount != budget) {
            budgetWarningNotifiedForAmount = budget
            repository.addNotification(
                title = "Shopping Budget Exceeded",
                message = "Your cart crossed your ${FormatUtils.formatInr(budget)} limit.",
                type = NotificationType.BUDGET_WARNING
            )
        }
    }

    fun setBudget(budgetInr: Double) {
        viewModelScope.launch {
            repository.setBudgetInr(budgetInr)
            budgetWarningNotifiedForAmount = -1.0
            showMessage("Budget updated to ${FormatUtils.formatInr(budgetInr)}")
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.setLanguage(language)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
        }
    }

    fun setScanFeedbackEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setScanFeedbackEnabled(enabled)
        }
    }

    fun markNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }

    fun simulatePayment(method: PaymentMethod, onSuccessNavigateToPass: (String) -> Unit) {
        val current = uiState.value
        if (current.cartItems.isEmpty()) {
            showMessage("Add items to your cart before checkout")
            return
        }
        viewModelScope.launch {
            val tx = repository.completeSimulatedPayment(
                cartItems = current.cartItems,
                summary = current.cartSummary,
                storeName = current.selectedStore.name,
                storeLocation = current.selectedStore.location,
                paymentMethod = method
            )
            transientState.update {
                it.copy(
                    appliedPromoCode = null,
                    activeExitPassTxId = tx.txId,
                    verificationOutcome = null
                )
            }
            onSuccessNavigateToPass(tx.txId)
        }
    }

    fun openExitPass(txId: String) {
        transientState.update { it.copy(activeExitPassTxId = txId) }
    }

    fun verifyExitQrOrTxId(rawInput: String) {
        viewModelScope.launch {
            val outcome = repository.verifyExitPass(rawInput)
            transientState.update { it.copy(verificationOutcome = outcome) }
        }
    }

    fun clearVerificationOutcome() {
        transientState.update { it.copy(verificationOutcome = null) }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetDemoData()
            budgetWarningNotifiedForAmount = -1.0
            transientState.update {
                TransientUiState(isReady = true, snackbarMessage = "Demo environment reset to initial state")
            }
        }
    }

    fun showMessage(message: String) {
        transientState.update { it.copy(snackbarMessage = message, snackbarActionLabel = null) }
    }

    fun clearMessage() {
        transientState.update { it.copy(snackbarMessage = null, snackbarActionLabel = null) }
    }
}
