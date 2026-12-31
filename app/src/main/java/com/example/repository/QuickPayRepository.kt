package com.example.repository

import com.example.data.PaymentGatewayAdapter
import com.example.data.SeedCatalog
import com.example.data.SimulatedUpiGatewayAdapter
import com.example.data.UserPreferencesDataStore
import com.example.data.UserPreferencesState
import androidx.room.withTransaction
import com.example.database.CartDao
import com.example.database.CartItemEntity
import com.example.database.NotificationDao
import com.example.database.NotificationEntity
import com.example.database.ProductDao
import com.example.database.ProductEntity
import com.example.database.PurchaseTransactionEntity
import com.example.database.QuickPayDatabase
import com.example.database.ShoppingListDao
import com.example.database.ShoppingListItemEntity
import com.example.database.TransactionDao
import java.util.Locale
import com.example.models.AppLanguage
import com.example.models.AppNotification
import com.example.models.CartItem
import com.example.models.CartSummary
import com.example.models.ExitPassStatus
import com.example.models.NotificationType
import com.example.models.PaymentMethod
import com.example.models.Product
import com.example.models.ProductCategory
import com.example.models.PurchaseTransaction
import com.example.models.ReceiptLineItem
import com.example.models.ShoppingListItem
import com.example.models.ThemeMode
import com.example.utils.QrCodeUtils
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

sealed class ExitVerificationOutcome {
    data class Verified(val transaction: PurchaseTransaction) : ExitVerificationOutcome()
    data class AlreadyRedeemed(val transaction: PurchaseTransaction) : ExitVerificationOutcome()
    data class Expired(val transaction: PurchaseTransaction) : ExitVerificationOutcome()
    data class TamperedSignature(val transaction: PurchaseTransaction?, val scannedReference: String) : ExitVerificationOutcome()
    data class Invalid(val scannedReference: String) : ExitVerificationOutcome()
}

class QuickPayRepository(
    private val productDao: ProductDao,
    private val cartDao: CartDao,
    private val transactionDao: TransactionDao,
    private val notificationDao: NotificationDao,
    private val shoppingListDao: ShoppingListDao,
    private val preferencesDataStore: UserPreferencesDataStore,
    private val paymentGateway: PaymentGatewayAdapter = SimulatedUpiGatewayAdapter(),
    private val database: QuickPayDatabase? = null
) {

    private suspend fun <T> runAtomic(block: suspend () -> T): T {
        return database?.withTransaction { block() } ?: block()
    }

    val preferencesFlow: Flow<UserPreferencesState> = preferencesDataStore.preferencesFlow
        .distinctUntilChanged()

    val productsFlow: Flow<List<Product>> = productDao.observeAllProducts()
        .map { list -> list.map { it.toDomain() } }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)

    val cartItemsFlow: Flow<List<CartItem>> = cartDao.observeCartItems()
        .map { list -> list.map { it.toDomain() } }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)

    val transactionsFlow: Flow<List<PurchaseTransaction>> = transactionDao.observeAllTransactions()
        .map { list -> list.map { it.toDomain() } }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)

    val notificationsFlow: Flow<List<AppNotification>> = notificationDao.observeNotifications()
        .map { list -> list.map { it.toDomain() } }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)

    val shoppingListFlow: Flow<List<ShoppingListItem>> = shoppingListDao.observeShoppingList()
        .map { list -> list.map { it.toDomain() } }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)

    suspend fun ensureSeeded() {
        runAtomic {
            if (productDao.countProducts() == 0) {
                productDao.insertAll(SeedCatalog.products.map { it.toEntity() })
                seedInitialDemoData()
            }
        }
    }

    private suspend fun seedInitialDemoData() {
        val now = System.currentTimeMillis()
        val sampleItems = listOf(
            ReceiptLineItem("p_amul_milk", "Amul Taaza Toned Milk", "500 ml", 2, 34.0, 68.0, false),
            ReceiptLineItem("p_atta", "Aashirvaad Whole Wheat Atta", "5 kg", 1, 280.0, 280.0, false),
            ReceiptLineItem("p_rice_loose", "Mysore Sona Masoori Rice (Loose)", "2.00 kg (2000 g) @ ₹65/kg", 1, 65.0, 130.0, true)
        )
        val sampleTxId = "QP-2026-1042"
        val sampleExpiresAt = now - 3_600_000L * 23
        val samplePayload = QrCodeUtils.buildExitPassPayload(
            txId = sampleTxId,
            storeName = "QuickMart Supermarket",
            itemCount = 4,
            totalInr = 476.90,
            expiresAtMillis = sampleExpiresAt
        )
        transactionDao.insertTransaction(
            PurchaseTransactionEntity(
                txId = sampleTxId,
                storeName = "QuickMart Supermarket",
                storeLocation = "Gokulam, Mysuru, Karnataka",
                timestampMillis = now - 3_600_000L * 24,
                expiresAtMillis = sampleExpiresAt,
                itemsJson = encodeReceiptItems(sampleItems),
                subtotalInr = 478.0,
                taxInr = 23.90,
                discountInr = 25.0,
                finalTotalInr = 476.90,
                totalItemCount = 4,
                paymentMethodName = PaymentMethod.UPI.name,
                exitStatusName = ExitPassStatus.VERIFIED.name,
                qrPayload = samplePayload
            )
        )

        notificationDao.insertNotification(
            AppNotification(
                id = "notif_welcome",
                title = "Welcome to QuickMart Mysuru (Demo)",
                message = "Scan barcodes or weigh loose staples on the Smart Scale to skip billing queues.",
                timestampMillis = now - 1_800_000L,
                type = NotificationType.OFFER,
                isRead = false
            ).toEntity()
        )
        notificationDao.insertNotification(
            AppNotification(
                id = "notif_offer",
                title = "Promo MYSURU10 & QUICK50 Active",
                message = "Try promo codes MYSURU10 (10% off ₹300+) or QUICK50 (extra ₹50 off ₹500+) in your cart.",
                timestampMillis = now - 900_000L,
                type = NotificationType.OFFER,
                isRead = false
            ).toEntity()
        )

        val defaultList = listOf(
            ShoppingListItemEntity(
                id = "sl_milk",
                name = "Amul Taaza Toned Milk",
                linkedProductId = "p_amul_milk",
                quantityHint = "2 packs",
                isChecked = false,
                createdAtMillis = now - 300_000L
            ),
            ShoppingListItemEntity(
                id = "sl_atta",
                name = "Aashirvaad Whole Wheat Atta",
                linkedProductId = "p_atta",
                quantityHint = "5 kg",
                isChecked = false,
                createdAtMillis = now - 200_000L
            ),
            ShoppingListItemEntity(
                id = "sl_rice",
                name = "Mysore Sona Masoori Rice (Loose)",
                linkedProductId = "p_rice_loose",
                quantityHint = "2 kg",
                isChecked = false,
                createdAtMillis = now - 100_000L
            )
        )
        shoppingListDao.upsertAll(defaultList)
    }

    suspend fun getCurrentCartSummary(appliedPromoCode: String? = null): CartSummary {
        val currentItems = cartDao.getAllCartItemsOnce().map { it.toDomain() }
        return calculateCartSummary(currentItems, appliedPromoCode)
    }

    suspend fun findProductByBarcode(barcode: String): Product? {
        return productDao.findByBarcode(barcode.trim())?.toDomain()
    }

    suspend fun addPackagedProductToCart(product: Product, quantityToAdd: Int = 1) {
        runAtomic {
            val existing = cartDao.getCartItemById(product.id)
            val newQty = (existing?.quantity ?: 0) + quantityToAdd
            cartDao.upsertCartItem(
                CartItemEntity(
                    id = product.id,
                    productId = product.id,
                    name = product.name,
                    nameKn = product.nameKn,
                    brand = product.brand,
                    barcode = product.barcode,
                    categoryName = product.category.name,
                    unitLabel = product.unit,
                    unitPriceInr = product.priceInr,
                    mrpInr = product.mrpInr,
                    quantity = newQty.coerceAtLeast(1),
                    isLooseGrocery = false,
                    weightKg = null
                )
            )
            autoCheckMatchingShoppingListItems(product)
        }
    }

    suspend fun addLooseGroceryToCart(product: Product, weightKg: Double) {
        val cleanWeight = ((weightKg * 100.0).roundToInt() / 100.0).coerceIn(0.1, 25.0)
        val uniqueLineId = "${product.id}_w_${System.currentTimeMillis()}_${(10..99).random()}"
        val grams = (cleanWeight * 1000).roundToInt()
        runAtomic {
            cartDao.upsertCartItem(
                CartItemEntity(
                    id = uniqueLineId,
                    productId = product.id,
                    name = product.name,
                    nameKn = product.nameKn,
                    brand = product.brand,
                    barcode = product.barcode,
                    categoryName = product.category.name,
                    unitLabel = String.format(Locale.ROOT, "%.2f kg (%d g) @ ₹%.0f/kg", cleanWeight, grams, product.priceInr),
                    unitPriceInr = product.priceInr,
                    mrpInr = product.mrpInr,
                    quantity = 1,
                    isLooseGrocery = true,
                    weightKg = cleanWeight
                )
            )
            autoCheckMatchingShoppingListItems(product)
        }
    }

    private suspend fun autoCheckMatchingShoppingListItems(product: Product) {
        val unchecked = shoppingListDao.getUncheckedItems()
        if (unchecked.isEmpty()) return
        for (item in unchecked) {
            val trimmedItemName = item.name.trim()
            val matchesId = item.linkedProductId != null && item.linkedProductId == product.id
            val matchesName = trimmedItemName.isNotEmpty() &&
                (product.name.contains(trimmedItemName, ignoreCase = true) ||
                    trimmedItemName.contains(product.name, ignoreCase = true))
            if (matchesId || matchesName) {
                shoppingListDao.setChecked(item.id, true)
            }
        }
    }

    suspend fun restoreCartItem(item: CartItem) {
        cartDao.upsertCartItem(
            CartItemEntity(
                id = item.id,
                productId = item.productId,
                name = item.name,
                nameKn = item.nameKn,
                brand = item.brand,
                barcode = item.barcode,
                categoryName = item.category.name,
                unitLabel = item.unitLabel,
                unitPriceInr = item.unitPriceInr,
                mrpInr = item.mrpInr,
                quantity = item.quantity.coerceAtLeast(1),
                isLooseGrocery = item.isLooseGrocery,
                weightKg = item.weightKg
            )
        )
    }

    suspend fun addShoppingListItem(
        name: String,
        quantityHint: String = "1",
        linkedProductId: String? = null
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val entity = ShoppingListItemEntity(
            id = "sl_${System.currentTimeMillis()}_${(100..999).random()}",
            name = cleanName,
            linkedProductId = linkedProductId,
            quantityHint = quantityHint.trim().ifBlank { "1" },
            isChecked = false,
            createdAtMillis = System.currentTimeMillis()
        )
        shoppingListDao.upsertItem(entity)
    }

    suspend fun toggleShoppingListItem(itemId: String, checked: Boolean) {
        shoppingListDao.setChecked(itemId, checked)
    }

    suspend fun deleteShoppingListItem(itemId: String) {
        shoppingListDao.deleteById(itemId)
    }

    suspend fun clearCheckedShoppingListItems() {
        shoppingListDao.clearChecked()
    }

    suspend fun updateCartItemQuantity(cartItemId: String, delta: Int) {
        val existing = cartDao.getCartItemById(cartItemId) ?: return
        val nextQty = existing.quantity + delta
        if (nextQty <= 0) {
            cartDao.deleteById(cartItemId)
        } else {
            cartDao.upsertCartItem(existing.copy(quantity = nextQty))
        }
    }

    suspend fun updateLooseCartWeight(cartItemId: String, deltaKg: Double) {
        val existing = cartDao.getCartItemById(cartItemId) ?: return
        if (!existing.isLooseGrocery) return
        val currentWeight = existing.weightKg ?: 1.0
        val nextWeight = ((currentWeight + deltaKg) * 100.0).roundToInt() / 100.0
        val clamped = nextWeight.coerceIn(0.1, 25.0)
        val grams = (clamped * 1000).roundToInt()
        cartDao.upsertCartItem(
            existing.copy(
                weightKg = clamped,
                unitLabel = String.format(Locale.ROOT, "%.2f kg (%d g) @ ₹%.0f/kg", clamped, grams, existing.unitPriceInr)
            )
        )
    }

    suspend fun reorderTransactionItems(tx: PurchaseTransaction): Int {
        var addedCount = 0
        for (line in tx.items) {
            val product = productDao.findById(line.productId)?.toDomain()
                ?: SeedCatalog.products.firstOrNull {
                    it.id == line.productId || it.name.equals(line.name, ignoreCase = true)
                }
            if (product != null) {
                if (line.isLooseGrocery || product.isLooseGrocery) {
                    val parsedWeight = WEIGHT_KG_REGEX.find(line.unitLabel)
                        ?.groupValues?.getOrNull(1)?.toDoubleOrNull()
                        ?: 1.0
                    addLooseGroceryToCart(product, parsedWeight)
                } else {
                    addPackagedProductToCart(product, line.quantity.coerceAtLeast(1))
                }
                addedCount++
            }
        }
        return addedCount
    }

    suspend fun removeCartItem(cartItemId: String): CartItem? {
        val existing = cartDao.getCartItemById(cartItemId)?.toDomain()
        cartDao.deleteById(cartItemId)
        return existing
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    suspend fun completeSimulatedPayment(
        cartItems: List<CartItem>,
        summary: CartSummary,
        storeName: String,
        storeLocation: String,
        paymentMethod: PaymentMethod
    ): PurchaseTransaction {
        val now = System.currentTimeMillis()
        val gatewayResult = paymentGateway.authorizePayment(summary.finalPayableInr, paymentMethod)
        val txId = gatewayResult.transactionRef
        val expiresAt = now + 15 * 60 * 1000L // 15-minute demo pass validity
        val lineItems = cartItems.map { item ->
            ReceiptLineItem(
                productId = item.productId,
                name = item.name,
                unitLabel = item.unitLabel,
                quantity = item.quantity,
                unitPriceInr = item.unitPriceInr,
                lineTotalInr = roundTwo(item.subtotalInr),
                isLooseGrocery = item.isLooseGrocery
            )
        }
        val payload = QrCodeUtils.buildExitPassPayload(
            txId = txId,
            storeName = storeName,
            itemCount = summary.totalItemCount,
            totalInr = summary.finalPayableInr,
            expiresAtMillis = expiresAt
        )
        val tx = PurchaseTransaction(
            txId = txId,
            storeName = storeName,
            storeLocation = storeLocation,
            timestampMillis = now,
            expiresAtMillis = expiresAt,
            items = lineItems,
            subtotalInr = summary.subtotalInr,
            taxInr = summary.taxInr,
            discountInr = summary.discountInr,
            finalTotalInr = summary.finalPayableInr,
            totalItemCount = summary.totalItemCount,
            paymentMethod = paymentMethod,
            exitStatus = ExitPassStatus.ACTIVE,
            qrPayload = payload
        )
        runAtomic {
            transactionDao.insertTransaction(tx.toEntity())
            cartDao.clearCart()
            notificationDao.insertNotification(
                AppNotification(
                    id = "notif_pay_$txId",
                    title = "Demo Payment Successful ($txId)",
                    message = "Signed QR Exit Pass generated for ${summary.totalItemCount} items. Proceed to Exit Verification.",
                    timestampMillis = now,
                    type = NotificationType.PAYMENT,
                    isRead = false
                ).toEntity()
            )
        }
        return tx
    }

    suspend fun verifyExitPass(rawQrOrTxId: String): ExitVerificationOutcome {
        val parsed = QrCodeUtils.parseAndVerifyPayload(rawQrOrTxId)
        val txId = parsed.txId
        if (txId.isBlank()) {
            return ExitVerificationOutcome.Invalid(rawQrOrTxId)
        }

        return runAtomic {
            val entity = transactionDao.getByTxId(txId)
            if (parsed.isSignedPayload && !parsed.signatureValid) {
                return@runAtomic ExitVerificationOutcome.TamperedSignature(entity?.toDomain(), rawQrOrTxId)
            }

            val domain = entity?.toDomain()
                ?: return@runAtomic ExitVerificationOutcome.Invalid(txId)

            when {
                domain.exitStatus == ExitPassStatus.VERIFIED -> {
                    ExitVerificationOutcome.AlreadyRedeemed(domain)
                }
                System.currentTimeMillis() > domain.expiresAtMillis -> {
                    transactionDao.updateExitStatus(txId, ExitPassStatus.EXPIRED.name)
                    ExitVerificationOutcome.Expired(domain.copy(exitStatus = ExitPassStatus.EXPIRED))
                }
                else -> {
                    transactionDao.updateExitStatus(txId, ExitPassStatus.VERIFIED.name)
                    val verifiedTx = domain.copy(exitStatus = ExitPassStatus.VERIFIED)
                    notificationDao.insertNotification(
                        AppNotification(
                            id = "notif_exit_$txId",
                            title = "Exit Cleared ($txId)",
                            message = "QR exit pass verified at ${domain.storeName}. Thank you for shopping with QuickPay!",
                            timestampMillis = System.currentTimeMillis(),
                            type = NotificationType.SHOPPING_COMPLETE,
                            isRead = false
                        ).toEntity()
                    )
                    ExitVerificationOutcome.Verified(verifiedTx)
                }
            }
        }
    }

    suspend fun addNotification(title: String, message: String, type: NotificationType) {
        notificationDao.insertNotification(
            AppNotification(
                id = "notif_${System.currentTimeMillis()}_${(100..999).random()}",
                title = title,
                message = message,
                timestampMillis = System.currentTimeMillis(),
                type = type,
                isRead = false
            ).toEntity()
        )
    }

    suspend fun markAllNotificationsRead() = notificationDao.markAllRead()

    suspend fun setOnboardingCompleted(done: Boolean) = preferencesDataStore.setOnboardingCompleted(done)
    suspend fun login(name: String, mobile: String, email: String, isDemo: Boolean) =
        preferencesDataStore.saveLoginProfile(name, mobile, email, isDemo)
    suspend fun logout() = preferencesDataStore.logout()
    suspend fun setSelectedStore(storeId: String) = preferencesDataStore.setSelectedStore(storeId)
    suspend fun setThemeMode(mode: ThemeMode) = preferencesDataStore.setThemeMode(mode)
    suspend fun setLanguage(language: AppLanguage) = preferencesDataStore.setLanguage(language)
    suspend fun setBudgetInr(budget: Double) = preferencesDataStore.setBudgetInr(budget)
    suspend fun setNotificationsEnabled(enabled: Boolean) = preferencesDataStore.setNotificationsEnabled(enabled)
    suspend fun setScanFeedbackEnabled(enabled: Boolean) = preferencesDataStore.setScanFeedbackEnabled(enabled)

    suspend fun resetDemoData() {
        runAtomic {
            cartDao.clearCart()
            transactionDao.clearTransactions()
            notificationDao.clearNotifications()
            shoppingListDao.clearAll()
            productDao.insertAll(SeedCatalog.products.map { it.toEntity() })
            seedInitialDemoData()
        }
        preferencesDataStore.resetDemoPreferences()
    }

    companion object {
        fun calculateCartSummary(items: List<CartItem>, appliedPromoCode: String? = null): CartSummary {
            if (items.isEmpty()) {
                return CartSummary(
                    totalItemCount = 0,
                    distinctLineCount = 0,
                    subtotalInr = 0.0,
                    taxInr = 0.0,
                    autoDiscountInr = 0.0,
                    promoDiscountInr = 0.0,
                    appliedPromoCode = null,
                    discountInr = 0.0,
                    discountReason = "",
                    finalPayableInr = 0.0,
                    estimatedSavingsInr = 0.0
                )
            }
            val subtotal = roundTwo(items.sumOf { it.subtotalInr })
            val mrpTotal = roundTwo(items.sumOf { it.mrpTotalInr })
            val mrpSavings = (mrpTotal - subtotal).coerceAtLeast(0.0)
            val tax = roundTwo(subtotal * 0.05) // 5% illustrative demo GST

            val (autoDiscount, autoReason) = when {
                subtotal >= 600.0 -> 50.0 to "Smart Basket (₹50)"
                subtotal >= 250.0 -> 25.0 to "Welcome Offer (₹25)"
                else -> 0.0 to ""
            }

            val promo = appliedPromoCode?.trim()?.uppercase()?.let { code ->
                SeedCatalog.promoCodesByCode[code]
            }
            val promoApplicable = promo != null && subtotal >= promo.minSubtotalInr
            val promoDiscount = if (promoApplicable) {
                val raw = if (promo.percentDiscount > 0.0) {
                    (subtotal * promo.percentDiscount / 100.0).coerceAtMost(promo.maxDiscountInr)
                } else {
                    promo.flatDiscountInr
                }
                roundTwo(raw)
            } else {
                0.0
            }

            val totalDiscount = roundTwo((autoDiscount + promoDiscount).coerceAtMost(subtotal))
            val reasons = buildList {
                if (autoDiscount > 0 && autoReason.isNotBlank()) add(autoReason)
                if (promoDiscount > 0 && promo != null) {
                    add("${promo.code} (-₹${promoDiscount.roundToInt()})")
                }
            }.joinToString(" + ")

            val finalPayable = roundTwo((subtotal + tax - totalDiscount).coerceAtLeast(0.0))
            val totalQty = items.sumOf { it.quantity }
            return CartSummary(
                totalItemCount = totalQty,
                distinctLineCount = items.size,
                subtotalInr = subtotal,
                taxInr = tax,
                autoDiscountInr = autoDiscount,
                promoDiscountInr = promoDiscount,
                appliedPromoCode = if (promoApplicable) promo.code else null,
                discountInr = totalDiscount,
                discountReason = reasons,
                finalPayableInr = finalPayable,
                estimatedSavingsInr = roundTwo(mrpSavings + totalDiscount)
            )
        }

        private val WEIGHT_KG_REGEX = Regex("""(\d+(?:\.\d+)?)\s*kg""")

        private fun roundTwo(value: Double): Double = (value * 100.0).roundToInt() / 100.0

        private fun encodeReceiptItems(items: List<ReceiptLineItem>): String {
            val arr = JSONArray()
            items.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("productId", item.productId)
                        put("name", item.name)
                        put("unitLabel", item.unitLabel)
                        put("quantity", item.quantity)
                        put("unitPriceInr", item.unitPriceInr)
                        put("lineTotalInr", item.lineTotalInr)
                        put("isLooseGrocery", item.isLooseGrocery)
                    }
                )
            }
            return arr.toString()
        }

        private fun decodeReceiptItems(json: String): List<ReceiptLineItem> {
            return runCatching {
                val arr = JSONArray(json)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(
                            ReceiptLineItem(
                                productId = obj.optString("productId", ""),
                                name = obj.getString("name"),
                                unitLabel = obj.getString("unitLabel"),
                                quantity = obj.getInt("quantity"),
                                unitPriceInr = obj.getDouble("unitPriceInr"),
                                lineTotalInr = obj.getDouble("lineTotalInr"),
                                isLooseGrocery = obj.optBoolean("isLooseGrocery", false)
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }
    }

    private fun ProductEntity.toDomain(): Product = Product(
        id = id,
        name = name,
        nameKn = nameKn,
        brand = brand,
        barcode = barcode,
        category = runCatching { ProductCategory.valueOf(categoryName) }.getOrDefault(ProductCategory.HOUSEHOLD),
        unit = unit,
        priceInr = priceInr,
        mrpInr = mrpInr,
        stock = stock,
        description = description,
        descriptionKn = descriptionKn,
        isLooseGrocery = isLooseGrocery,
        isPopular = isPopular,
        isRecommended = isRecommended
    )

    private fun Product.toEntity(): ProductEntity = ProductEntity(
        id = id,
        name = name,
        nameKn = nameKn,
        brand = brand,
        barcode = barcode,
        categoryName = category.name,
        unit = unit,
        priceInr = priceInr,
        mrpInr = mrpInr,
        stock = stock,
        description = description,
        descriptionKn = descriptionKn,
        isLooseGrocery = isLooseGrocery,
        isPopular = isPopular,
        isRecommended = isRecommended
    )

    private fun CartItemEntity.toDomain(): CartItem = CartItem(
        id = id,
        productId = productId,
        name = name,
        nameKn = nameKn,
        brand = brand,
        barcode = barcode,
        category = runCatching { ProductCategory.valueOf(categoryName) }.getOrDefault(ProductCategory.HOUSEHOLD),
        unitLabel = unitLabel,
        unitPriceInr = unitPriceInr,
        mrpInr = mrpInr,
        quantity = quantity,
        isLooseGrocery = isLooseGrocery,
        weightKg = weightKg
    )

    private fun PurchaseTransactionEntity.toDomain(): PurchaseTransaction = PurchaseTransaction(
        txId = txId,
        storeName = storeName,
        storeLocation = storeLocation,
        timestampMillis = timestampMillis,
        expiresAtMillis = expiresAtMillis,
        items = decodeReceiptItems(itemsJson),
        subtotalInr = subtotalInr,
        taxInr = taxInr,
        discountInr = discountInr,
        finalTotalInr = finalTotalInr,
        totalItemCount = totalItemCount,
        paymentMethod = runCatching { PaymentMethod.valueOf(paymentMethodName) }.getOrDefault(PaymentMethod.UPI),
        exitStatus = runCatching { ExitPassStatus.valueOf(exitStatusName) }.getOrDefault(ExitPassStatus.ACTIVE),
        qrPayload = qrPayload
    )

    private fun PurchaseTransaction.toEntity(): PurchaseTransactionEntity = PurchaseTransactionEntity(
        txId = txId,
        storeName = storeName,
        storeLocation = storeLocation,
        timestampMillis = timestampMillis,
        expiresAtMillis = expiresAtMillis,
        itemsJson = encodeReceiptItems(items),
        subtotalInr = subtotalInr,
        taxInr = taxInr,
        discountInr = discountInr,
        finalTotalInr = finalTotalInr,
        totalItemCount = totalItemCount,
        paymentMethodName = paymentMethod.name,
        exitStatusName = exitStatus.name,
        qrPayload = qrPayload
    )

    private fun NotificationEntity.toDomain(): AppNotification = AppNotification(
        id = id,
        title = title,
        message = message,
        timestampMillis = timestampMillis,
        type = runCatching { NotificationType.valueOf(typeName) }.getOrDefault(NotificationType.OFFER),
        isRead = isRead
    )

    private fun AppNotification.toEntity(): NotificationEntity = NotificationEntity(
        id = id,
        title = title,
        message = message,
        timestampMillis = timestampMillis,
        typeName = type.name,
        isRead = isRead
    )

    private fun ShoppingListItemEntity.toDomain(): ShoppingListItem = ShoppingListItem(
        id = id,
        name = name,
        linkedProductId = linkedProductId,
        quantityHint = quantityHint,
        isChecked = isChecked,
        createdAtMillis = createdAtMillis
    )
}
