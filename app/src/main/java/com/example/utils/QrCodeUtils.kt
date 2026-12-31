package com.example.utils

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.util.LruCache
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.security.MessageDigest
import java.util.Locale
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

@Immutable
data class ParsedExitPass(
    val txId: String,
    val signatureValid: Boolean,
    val isSignedPayload: Boolean
)

@Immutable
data class LinearBarcodeBitmap(
    val bitmap: ImageBitmap,
    val formatLabel: String
)

object QrCodeUtils {

    private const val PASS_PREFIX = "QUICKPAY_EXIT_V2"
    private const val LEGACY_PREFIX = "QUICKPAY_EXIT_V1"

    // Prototype demonstration HMAC key (in production, signing happens exclusively on QuickPay backend)
    private const val DEMO_HMAC_SECRET = "QUICKPAY_DEMO_MYSURU_2026_VERIFY_KEY"

    private val hmacKeySpec by lazy {
        SecretKeySpec(DEMO_HMAC_SECRET.toByteArray(Charsets.UTF_8), "HmacSHA256")
    }

    private val hmacThreadLocal = object : ThreadLocal<Mac>() {
        override fun initialValue(): Mac = Mac.getInstance("HmacSHA256").apply {
            init(hmacKeySpec)
        }
    }

    private val hexChars = "0123456789ABCDEF".toCharArray()

    private val qrBitmapCache = LruCache<String, ImageBitmap>(16)
    private val linearBarcodeCache = LruCache<String, LinearBarcodeBitmap>(24)

    fun getCachedQrImageBitmap(
        content: String,
        sizePx: Int = 420,
        darkColor: Int = "#191627".toColorInt(),
        lightColor: Int = AndroidColor.WHITE
    ): ImageBitmap? = qrBitmapCache.get("$content|$sizePx|$darkColor|$lightColor")

    fun getCachedLinearBarcode(
        content: String,
        widthPx: Int = 720,
        heightPx: Int = 220,
        darkColor: Int = "#111111".toColorInt(),
        lightColor: Int = AndroidColor.WHITE
    ): LinearBarcodeBitmap? = linearBarcodeCache.get("$content|$widthPx|$heightPx|$darkColor|$lightColor")

    fun computeDemoSignature(basePayload: String): String {
        val mac = hmacThreadLocal.get() ?: Mac.getInstance("HmacSHA256").apply { init(hmacKeySpec) }
        val digest = mac.doFinal(basePayload.toByteArray(Charsets.UTF_8))
        val out = CharArray(16)
        for (i in 0 until 8) {
            val v = digest[i].toInt() and 0xFF
            out[i * 2] = hexChars[v ushr 4]
            out[i * 2 + 1] = hexChars[v and 0x0F]
        }
        return String(out)
    }

    fun buildExitPassPayload(
        txId: String,
        storeName: String,
        itemCount: Int,
        totalInr: Double,
        expiresAtMillis: Long = 0L
    ): String {
        val safeStore = storeName.replace("|", " ")
        val core = "$PASS_PREFIX|TX=$txId|STORE=$safeStore|ITEMS=$itemCount|AMT=${String.format(Locale.ROOT, "%.2f", totalInr)}|EXP=$expiresAtMillis"
        val sig = computeDemoSignature(core)
        return "$core|SIG=$sig"
    }

    fun parseAndVerifyPayload(rawInput: String): ParsedExitPass {
        val trimmed = rawInput.trim()
        return when {
            trimmed.startsWith(PASS_PREFIX) -> {
                val parts = trimmed.split("|")
                val txId = parts.firstOrNull { it.startsWith("TX=") }?.removePrefix("TX=")?.trim().orEmpty()
                val sigPart = parts.firstOrNull { it.startsWith("SIG=") }?.removePrefix("SIG=")?.trim().orEmpty()
                val coreWithoutSig = parts.filterNot { it.startsWith("SIG=") }.joinToString("|")
                val expectedSig = computeDemoSignature(coreWithoutSig)
                val sigValid = sigPart.isNotEmpty() && MessageDigest.isEqual(
                    sigPart.uppercase(Locale.ROOT).toByteArray(Charsets.US_ASCII),
                    expectedSig.toByteArray(Charsets.US_ASCII)
                )
                ParsedExitPass(
                    txId = txId,
                    signatureValid = sigValid,
                    isSignedPayload = true
                )
            }
            trimmed.startsWith(LEGACY_PREFIX) -> {
                val txId = trimmed.split("|").firstOrNull { it.startsWith("TX=") }?.removePrefix("TX=")?.trim().orEmpty()
                ParsedExitPass(txId = txId, signatureValid = true, isSignedPayload = false)
            }
            else -> {
                ParsedExitPass(txId = trimmed, signatureValid = true, isSignedPayload = false)
            }
        }
    }

    fun extractTxIdFromPayload(rawInput: String): String = parseAndVerifyPayload(rawInput).txId

    fun encodeMatrix(content: String, sizePx: Int = 360): Array<BooleanArray> {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 1
        )
        val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        return Array(bitMatrix.height) { y ->
            BooleanArray(bitMatrix.width) { x ->
                bitMatrix.get(x, y)
            }
        }
    }

    fun generateQrImageBitmap(
        content: String,
        sizePx: Int = 420,
        darkColor: Int = "#191627".toColorInt(),
        lightColor: Int = AndroidColor.WHITE
    ): ImageBitmap {
        val cacheKey = "$content|$sizePx|$darkColor|$lightColor"
        qrBitmapCache.get(cacheKey)?.let { return it }

        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 1
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val width = matrix.width
        val height = matrix.height
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            val offset = y * width
            for (x in 0 until width) {
                pixels[offset + x] = if (matrix.get(x, y)) darkColor else lightColor
            }
        }
        val bitmap = createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        return bitmap.asImageBitmap().also { qrBitmapCache.put(cacheKey, it) }
    }

    /**
     * Generates a scannable 1D barcode ImageBitmap. Uses EAN-13 when the 13-digit payload
     * satisfies the EAN-13 check digit, and seamlessly falls back to Code 128 otherwise so
     * all catalog codes render cleanly and scan via ML Kit or external cameras.
     */
    fun generateLinearBarcodeImageBitmap(
        content: String,
        widthPx: Int = 720,
        heightPx: Int = 220,
        darkColor: Int = "#111111".toColorInt(),
        lightColor: Int = AndroidColor.WHITE
    ): LinearBarcodeBitmap {
        val cacheKey = "$content|$widthPx|$heightPx|$darkColor|$lightColor"
        linearBarcodeCache.get(cacheKey)?.let { return it }

        val writer = MultiFormatWriter()
        val hints = mapOf(EncodeHintType.MARGIN to 8)
        val (matrix, formatLabel) = runCatching {
            if (content.length == 13 && content.all { it.isDigit() }) {
                writer.encode(content, BarcodeFormat.EAN_13, widthPx, heightPx, hints) to "EAN-13"
            } else {
                writer.encode(content, BarcodeFormat.CODE_128, widthPx, heightPx, hints) to "CODE-128"
            }
        }.getOrElse {
            writer.encode(content, BarcodeFormat.CODE_128, widthPx, heightPx, hints) to "CODE-128"
        }

        val width = matrix.width
        val height = matrix.height
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            val offset = y * width
            for (x in 0 until width) {
                pixels[offset + x] = if (matrix.get(x, y)) darkColor else lightColor
            }
        }
        val bitmap = createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        return LinearBarcodeBitmap(bitmap = bitmap.asImageBitmap(), formatLabel = formatLabel)
            .also { linearBarcodeCache.put(cacheKey, it) }
    }
}
