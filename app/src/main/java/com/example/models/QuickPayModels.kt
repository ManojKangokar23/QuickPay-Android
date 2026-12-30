package com.example.models

import androidx.compose.runtime.Immutable

enum class ThemeMode(val label: String, val labelKn: String) {
    SYSTEM("System", "ಸಿಸ್ಟಮ್"),
    LIGHT("Light", "ಲೈಟ್"),
    DARK("Dark", "ಡಾರ್ಕ್")
}

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    KANNADA("kn", "ಕನ್ನಡ (Kannada)")
}

enum class ProductCategory(val title: String, val titleKn: String) {
    FRUITS_VEGETABLES("Fruits and Vegetables", "ಹಣ್ಣು ಮತ್ತು ತರಕಾರಿಗಳು"),
    DAIRY("Dairy Products", "ಹಾಲಿನ ಉತ್ಪನ್ನಗಳು"),
    RICE_GRAINS("Rice and Grains", "ಅಕ್ಕಿ ಮತ್ತು ಧಾನ್ಯಗಳು"),
    PULSES("Pulses", "ಬೇಳೆಕಾಳುಗಳು"),
    SNACKS("Snacks", "ತಿಂಡಿಗಳು"),
    BEVERAGES("Beverages", "ಪಾನೀಯಗಳು"),
    PERSONAL_CARE("Personal Care", "ವೈಯಕ್ತಿಕ ಆರೈಕೆ"),
    HOUSEHOLD("Household Products", "ಗೃಹೋಪಯೋಗಿ ವಸ್ತುಗಳು"),
    BAKERY("Bakery", "ಬೇಕರಿ"),
    FROZEN_FOODS("Frozen Foods", "ಫ್ರೋಜನ್ ಆಹಾರಗಳು")
}

enum class PriceSortOrder(val label: String, val labelKn: String) {
    FEATURED("Featured", "ವಿಶೇಷ"),
    PRICE_LOW_HIGH("Price: Low to High", "ಬೆಲೆ: ಕಡಿಮೆ ಇಂದ ಹೆಚ್ಚು"),
    PRICE_HIGH_LOW("Price: High to Low", "ಬೆಲೆ: ಹೆಚ್ಚು ಇಂದ ಕಡಿಮೆ")
}

enum class PaymentMethod(val title: String, val titleKn: String, val subtitle: String) {
    UPI("UPI Instant Pay", "UPI ತಕ್ಷಣದ ಪಾವತಿ", "Simulated UPI QR / App Intent (Demo)"),
    CARD("Debit / Credit Card", "ಡೆಬಿಟ್ / ಕ್ರೆಡಿಟ್ ಕಾರ್ಡ್", "Simulated Card Authorization (Demo)"),
    DEMO_WALLET("QuickPay Demo Wallet", "QuickPay ಡೆಮೋ ವ್ಯಾಲೆಟ್", "Instant Prototype Balance (Demo)")
}

enum class ExitPassStatus(val label: String, val labelKn: String) {
    ACTIVE("ACTIVE • READY FOR EXIT SCAN", "ಸಕ್ರಿಯ • ನಿರ್ಗಮನ ಸ್ಕ್ಯಾನ್‌ಗೆ ಸಿದ್ಧ"),
    VERIFIED("VERIFIED • EXIT CLEARED", "ಪರಿಶೀಲಿಸಲಾಗಿದೆ • ನಿರ್ಗಮನ ಅನುಮತಿ"),
    INVALID("INVALID • UNPAID OR UNKNOWN", "ಅಮಾನ್ಯ • ಪಾವತಿಯಾಗಿಲ್ಲ ಅಥವಾ ತಿಳಿದಿಲ್ಲ"),
    EXPIRED("EXPIRED", "ಅವಧಿ ಮುಗಿದಿದೆ")
}

enum class NotificationType {
    PAYMENT,
    OFFER,
    CART_REMINDER,
    BUDGET_WARNING,
    SHOPPING_COMPLETE
}

@Immutable
data class StoreInfo(
    val id: String,
    val name: String,
    val location: String,
    val status: String,
    val isDemoStore: Boolean = true,
    val posAdapterName: String = "QuickBridge POS Sync v1.2 (Demo)"
)

@Immutable
data class CustomerProfile(
    val name: String,
    val mobile: String,
    val email: String,
    val isLoggedIn: Boolean,
    val isDemoUser: Boolean
)

@Immutable
data class Product(
    val id: String,
    val name: String,
    val nameKn: String,
    val brand: String,
    val barcode: String,
    val category: ProductCategory,
    val unit: String,
    val priceInr: Double,
    val stock: Int,
    val description: String,
    val descriptionKn: String,
    val isLooseGrocery: Boolean = false,
    val mrpInr: Double = priceInr,
    val isPopular: Boolean = false,
    val isRecommended: Boolean = false
) {
    fun localizedName(language: AppLanguage): String =
        if (language == AppLanguage.KANNADA) nameKn else name

    fun localizedDescription(language: AppLanguage): String =
        if (language == AppLanguage.KANNADA) descriptionKn else description
}

@Immutable
data class CartItem(
    val id: String,
    val productId: String,
    val name: String,
    val nameKn: String,
    val brand: String,
    val barcode: String,
    val category: ProductCategory,
    val unitLabel: String,
    val unitPriceInr: Double,
    val mrpInr: Double,
    val quantity: Int,
    val isLooseGrocery: Boolean = false,
    val weightKg: Double? = null
) {
    fun localizedName(language: AppLanguage): String =
        if (language == AppLanguage.KANNADA && nameKn.isNotBlank()) nameKn else name

    val subtotalInr: Double
        get() = if (isLooseGrocery && weightKg != null) {
            unitPriceInr * weightKg * quantity
        } else {
            unitPriceInr * quantity
        }

    val mrpTotalInr: Double
        get() = if (isLooseGrocery && weightKg != null) {
            mrpInr * weightKg * quantity
        } else {
            mrpInr * quantity
        }
}

@Immutable
data class PromoCode(
    val code: String,
    val title: String,
    val titleKn: String,
    val description: String,
    val minSubtotalInr: Double,
    val flatDiscountInr: Double,
    val percentDiscount: Double = 0.0,
    val maxDiscountInr: Double = flatDiscountInr
)

@Immutable
data class CartSummary(
    val totalItemCount: Int,
    val distinctLineCount: Int,
    val subtotalInr: Double,
    val taxInr: Double,
    val autoDiscountInr: Double,
    val promoDiscountInr: Double,
    val appliedPromoCode: String?,
    val discountInr: Double,
    val discountReason: String,
    val finalPayableInr: Double,
    val estimatedSavingsInr: Double
)

@Immutable
data class OfferDeal(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val promoCode: String?,
    val minOrderInr: Double,
    val discountAmountInr: Double
)

@Immutable
data class ReceiptLineItem(
    val productId: String,
    val name: String,
    val unitLabel: String,
    val quantity: Int,
    val unitPriceInr: Double,
    val lineTotalInr: Double,
    val isLooseGrocery: Boolean
)

@Immutable
data class PurchaseTransaction(
    val txId: String,
    val storeName: String,
    val storeLocation: String,
    val timestampMillis: Long,
    val expiresAtMillis: Long,
    val items: List<ReceiptLineItem>,
    val subtotalInr: Double,
    val taxInr: Double,
    val discountInr: Double,
    val finalTotalInr: Double,
    val totalItemCount: Int,
    val paymentMethod: PaymentMethod,
    val exitStatus: ExitPassStatus,
    val qrPayload: String
)

@Immutable
data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timestampMillis: Long,
    val type: NotificationType,
    val isRead: Boolean = false
)

@Immutable
data class ShoppingListItem(
    val id: String,
    val name: String,
    val linkedProductId: String? = null,
    val quantityHint: String = "1",
    val isChecked: Boolean = false,
    val createdAtMillis: Long = 0L
)
