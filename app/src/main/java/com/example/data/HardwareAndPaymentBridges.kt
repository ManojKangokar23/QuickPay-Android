package com.example.data

import androidx.compose.runtime.Immutable
import com.example.models.PaymentMethod
import com.example.models.Product
import java.util.UUID

/**
 * Hardware bridge abstraction for compatible Bluetooth LE / Wi-Fi digital weighing scales.
 * In production, a BLE GATT client implements this interface to stream live gram/kilogram packets.
 */
@Immutable
data class ScaleDeviceInfo(
    val deviceId: String,
    val displayName: String,
    val transportType: String,
    val isSimulated: Boolean = true
)

interface SmartWeighingScaleBridge {
    fun listAvailableScales(): List<ScaleDeviceInfo>
    fun readSimulatedWeightKg(targetWeightKg: Double): Double
}

class SimulatedScaleBridge : SmartWeighingScaleBridge {
    private val cachedDevices = listOf(
        ScaleDeviceInfo("BLE-SCALE-04", "QuickScale BLE-04 (Produce Bay)", "Bluetooth LE (Simulated)"),
        ScaleDeviceInfo("WIFI-SCALE-01", "QuickScale WiFi-01 (Staples Counter)", "Local Wi-Fi (Simulated)")
    )

    override fun listAvailableScales(): List<ScaleDeviceInfo> = cachedDevices

    override fun readSimulatedWeightKg(targetWeightKg: Double): Double =
        targetWeightKg.coerceIn(0.1, 25.0)
}

/**
 * Payment gateway abstraction separating UI/ViewModel from future licensed UPI/PSP SDKs.
 */
data class PaymentGatewayResult(
    val transactionRef: String,
    val method: PaymentMethod,
    val isDemoSimulation: Boolean
)

interface PaymentGatewayAdapter {
    suspend fun authorizePayment(amountInr: Double, method: PaymentMethod): PaymentGatewayResult
}

class SimulatedUpiGatewayAdapter : PaymentGatewayAdapter {
    override suspend fun authorizePayment(amountInr: Double, method: PaymentMethod): PaymentGatewayResult {
        val shortHex = UUID.randomUUID().toString().take(6).uppercase()
        return PaymentGatewayResult(
            transactionRef = "QP-$shortHex",
            method = method,
            isDemoSimulation = true
        )
    }
}

/**
 * Store POS synchronization adapter interface for future ERP/billing middleware hooks.
 */
interface PosCatalogSyncAdapter {
    fun syncStatusSummary(storeId: String, catalog: List<Product>): String
}

class DemoPosCatalogSyncAdapter : PosCatalogSyncAdapter {
    override fun syncStatusSummary(storeId: String, catalog: List<Product>): String =
        "Local POS Sync Active • ${catalog.size} SKUs cached offline"
}

/**
 * Abstraction for QR exit-pass signing and verification.
 * Prototype mode uses a local demo HMAC key; production deployments MUST perform signing
 * server-side with private keys kept off client devices.
 */
interface ExitPassSigner {
    fun isServerBacked(): Boolean
}

class DemoLocalExitPassSigner : ExitPassSigner {
    override fun isServerBacked(): Boolean = false
}
