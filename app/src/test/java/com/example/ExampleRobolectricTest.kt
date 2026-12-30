package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.SeedCatalog
import com.example.data.UserPreferencesDataStore
import com.example.database.QuickPayDatabase
import com.example.models.ExitPassStatus
import com.example.models.PaymentMethod
import com.example.repository.ExitVerificationOutcome
import com.example.repository.QuickPayRepository
import com.example.utils.QrCodeUtils
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: QuickPayDatabase
    private lateinit var repository: QuickPayRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, QuickPayDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = QuickPayRepository(
            productDao = db.productDao(),
            cartDao = db.cartDao(),
            transactionDao = db.transactionDao(),
            notificationDao = db.notificationDao(),
            preferencesDataStore = UserPreferencesDataStore(context)
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun appName_matchesQuickPay() {
        assertEquals("QuickPay", context.getString(R.string.app_name))
    }

    @Test
    fun endToEndShopping_looseWeightEdit_tamperDetection_andReorder_work() = runTest {
        repository.ensureSeeded()
        val products = repository.productsFlow.first()
        assertTrue(products.size >= 30)

        val atta = repository.findProductByBarcode("8901725121105")!!
        val riceLoose = SeedCatalog.products.first { it.id == "p_rice_loose" }

        repository.addPackagedProductToCart(atta, 1)
        repository.addLooseGroceryToCart(riceLoose, 2.5)

        val initialCart = repository.cartItemsFlow.first()
        assertEquals(2, initialCart.size)

        // Adjust loose grocery weight in cart (+0.50 kg -> 3.00 kg)
        val looseLine = initialCart.first { it.isLooseGrocery }
        repository.updateLooseCartWeight(looseLine.id, 0.50)

        val updatedCart = repository.cartItemsFlow.first()
        assertEquals(3.00, updatedCart.first { it.isLooseGrocery }.weightKg ?: 0.0, 0.01)

        val summary = QuickPayRepository.calculateCartSummary(updatedCart, "QUICK50")
        assertEquals(475.0, summary.subtotalInr, 0.01) // 280 + (3.0 * 65 = 195)
        assertEquals(25.0, summary.discountInr, 0.01) // QUICK50 needs 500+, auto 25 applies

        val tx = repository.completeSimulatedPayment(
            cartItems = updatedCart,
            summary = summary,
            storeName = "QuickMart Supermarket",
            storeLocation = "Gokulam, Mysuru, Karnataka",
            paymentMethod = PaymentMethod.UPI
        )
        assertEquals(ExitPassStatus.ACTIVE, tx.exitStatus)
        assertTrue(repository.cartItemsFlow.first().isEmpty())

        // Tampered HMAC signature is rejected before redemption
        val tamperedPayload = tx.qrPayload.replaceAfterLast("SIG=", "0000FFFF")
        val tamperedOutcome = repository.verifyExitPass(tamperedPayload)
        assertTrue(tamperedOutcome is ExitVerificationOutcome.TamperedSignature)

        // First valid QR verification clears exit
        val firstScan = repository.verifyExitPass(tx.qrPayload)
        assertTrue(firstScan is ExitVerificationOutcome.Verified)

        // Second QR verification rejects reuse
        val secondScan = repository.verifyExitPass(tx.qrPayload)
        assertTrue(secondScan is ExitVerificationOutcome.AlreadyRedeemed)

        // Unknown pass rejects as Invalid
        val invalidScan = repository.verifyExitPass("QP-UNKNOWN-0000")
        assertTrue(invalidScan is ExitVerificationOutcome.Invalid)

        // Reorder / Buy Again re-populates Room cart
        val reorderedCount = repository.reorderTransactionItems(tx)
        assertEquals(2, reorderedCount)
        assertEquals(2, repository.cartItemsFlow.first().size)
    }

    @Test
    fun linearBarcodes_renderForAllCatalogProductsAndUnknownCode() {
        SeedCatalog.products.forEach { product ->
            val generated = QrCodeUtils.generateLinearBarcodeImageBitmap(product.barcode)
            assertTrue(generated.bitmap.width > 0 && generated.bitmap.height > 0)
            assertTrue(generated.formatLabel == "EAN-13" || generated.formatLabel == "CODE-128")
        }
        val unknown = QrCodeUtils.generateLinearBarcodeImageBitmap("9999999999999")
        assertTrue(unknown.bitmap.width > 0 && unknown.bitmap.height > 0)
    }
}
