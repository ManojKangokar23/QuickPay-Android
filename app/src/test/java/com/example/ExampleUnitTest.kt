package com.example

import com.example.data.SeedCatalog
import com.example.models.CartItem
import com.example.models.ProductCategory
import com.example.repository.QuickPayRepository
import com.example.utils.FormatUtils
import com.example.utils.QrCodeUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun catalog_hasAtLeast30ProductsAcrossAll10Categories_withKannadaTranslations() {
        val products = SeedCatalog.products
        assertTrue(products.size >= 30)
        assertEquals(10, products.map { it.category }.distinct().size)
        assertEquals(products.size, products.map { it.barcode }.distinct().size)
        assertTrue(products.all { it.nameKn.isNotBlank() && it.descriptionKn.isNotBlank() })
    }

    @Test
    fun looseGroceryAndCartSummaryCalculations_areAccurate() {
        val rice = SeedCatalog.products.first { it.id == "p_rice_loose" }
        val atta = SeedCatalog.products.first { it.id == "p_atta" }

        val cartItems = listOf(
            CartItem(
                id = "line_rice",
                productId = rice.id,
                name = rice.name,
                nameKn = rice.nameKn,
                brand = rice.brand,
                barcode = rice.barcode,
                category = ProductCategory.RICE_GRAINS,
                unitLabel = "2.50 kg @ ₹65/kg",
                unitPriceInr = 65.0,
                mrpInr = 72.0,
                quantity = 1,
                isLooseGrocery = true,
                weightKg = 2.5
            ),
            CartItem(
                id = "line_atta",
                productId = atta.id,
                name = atta.name,
                nameKn = atta.nameKn,
                brand = atta.brand,
                barcode = atta.barcode,
                category = ProductCategory.RICE_GRAINS,
                unitLabel = atta.unit,
                unitPriceInr = 280.0,
                mrpInr = 310.0,
                quantity = 2,
                isLooseGrocery = false,
                weightKg = null
            )
        )

        // Rice: 2.5 * 65 = 162.50; Atta: 2 * 280 = 560.00 -> Subtotal = 722.50
        assertEquals(162.50, cartItems[0].subtotalInr, 0.001)
        val summary = QuickPayRepository.calculateCartSummary(cartItems)
        assertEquals(722.50, summary.subtotalInr, 0.001)
        assertEquals(36.13, summary.taxInr, 0.01) // 5% of 722.50 = 36.125 -> 36.13
        assertEquals(50.0, summary.discountInr, 0.001) // >= 600 unlocks ₹50 off
        assertEquals(708.63, summary.finalPayableInr, 0.01)

        // Applying MYSURU10 stacks 10% (72.25) promo discount on top of auto ₹50
        val promoSummary = QuickPayRepository.calculateCartSummary(cartItems, "MYSURU10")
        assertEquals("MYSURU10", promoSummary.appliedPromoCode)
        assertEquals(50.0, promoSummary.autoDiscountInr, 0.001)
        assertEquals(72.25, promoSummary.promoDiscountInr, 0.01)
        assertEquals(122.25, promoSummary.discountInr, 0.01)
        assertEquals(636.38, promoSummary.finalPayableInr, 0.01)
    }

    @Test
    fun qrCodeUtils_signsPayloadAndDetectsTampering() {
        val payload = QrCodeUtils.buildExitPassPayload(
            txId = "QP-123456",
            storeName = "QuickMart Supermarket",
            itemCount = 4,
            totalInr = 450.0,
            expiresAtMillis = 1_900_000_000_000L
        )
        val validParsed = QrCodeUtils.parseAndVerifyPayload(payload)
        assertEquals("QP-123456", validParsed.txId)
        assertTrue(validParsed.isSignedPayload)
        assertTrue(validParsed.signatureValid)

        val tampered = payload.replaceAfterLast("SIG=", "DEADBEEF")
        val tamperedParsed = QrCodeUtils.parseAndVerifyPayload(tampered)
        assertEquals("QP-123456", tamperedParsed.txId)
        assertTrue(tamperedParsed.isSignedPayload)
        assertFalse(tamperedParsed.signatureValid)

        val matrix = QrCodeUtils.encodeMatrix(payload, 120)
        assertTrue(matrix.isNotEmpty() && matrix[0].isNotEmpty())
    }

    @Test
    fun formatUtils_formatsInrAndWeightAccurately() {
        assertEquals("₹0", FormatUtils.formatInr(0.0))
        assertEquals("₹450", FormatUtils.formatInr(450.0))
        assertEquals("₹708.63", FormatUtils.formatInr(708.63))
        assertEquals("₹1,250", FormatUtils.formatInr(1250.0))
        assertEquals("2.50 kg (2500 g)", FormatUtils.formatWeightDisplay(2.5))
        assertEquals("0.25 kg (250 g)", FormatUtils.formatWeightDisplay(0.25))
    }
}
