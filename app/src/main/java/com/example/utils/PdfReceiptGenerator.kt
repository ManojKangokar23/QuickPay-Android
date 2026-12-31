package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt
import com.example.models.PurchaseTransaction
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

/**
 * Generates a branded QuickPay PDF receipt with itemized table, totals, and scannable QR exit pass.
 */
object PdfReceiptGenerator {

    private const val PAGE_WIDTH = 595 // A4 width in points (72 dpi)
    private const val PAGE_HEIGHT = 842 // A4 height in points

    private const val MAX_CACHED_RECEIPTS = 10

    fun generateReceiptPdf(
        context: Context,
        transaction: PurchaseTransaction
    ): File {
        val receiptsDir = File(context.cacheDir, "receipts").apply { mkdirs() }
        pruneOldReceipts(receiptsDir, MAX_CACHED_RECEIPTS - 1)
        val safeTxId = transaction.txId.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val outputFile = File(receiptsDir, "quickpay_receipt_$safeTxId.pdf")

        val nativeResult = runCatching {
            val document = PdfDocument()
            try {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
                val page = document.startPage(pageInfo)
                drawReceiptPage(page.canvas, transaction)
                document.finishPage(page)

                FileOutputStream(outputFile).use { stream ->
                    document.writeTo(stream)
                }
            } finally {
                runCatching { document.close() }
            }
        }
        if (nativeResult.isFailure) {
            writeFallbackPdf14(outputFile, transaction)
        }
        return outputFile
    }

    private fun pruneOldReceipts(dir: File, maxToKeep: Int) {
        runCatching {
            val files = dir.listFiles { file -> file.isFile && file.extension.equals("pdf", ignoreCase = true) }
                ?: return
            if (files.size <= maxToKeep) return
            files.sortedByDescending { it.lastModified() }
                .drop(maxToKeep)
                .forEach { it.delete() }
        }
    }

    private fun writeFallbackPdf14(outputFile: File, tx: PurchaseTransaction) {
        val lines = buildList {
            add("QUICKPAY - Shop More. Wait Less.")
            add("Digital Self-Checkout Receipt (DEMO)")
            add("${tx.storeName} - ${tx.storeLocation}")
            add("Transaction ID: ${tx.txId}")
            add("Date: ${FormatUtils.formatDateTime(tx.timestampMillis)}")
            add("Payment: ${tx.paymentMethod.title}")
            add("----------------------------------------")
            tx.items.take(20).forEach { item ->
                add("${item.name} (${item.unitLabel} x ${item.quantity}) : INR ${String.format(Locale.ROOT, "%.2f", item.lineTotalInr)}")
            }
            add("----------------------------------------")
            add("Subtotal: INR ${String.format(Locale.ROOT, "%.2f", tx.subtotalInr)}")
            add("Demo GST (5%): INR ${String.format(Locale.ROOT, "%.2f", tx.taxInr)}")
            add("Discount: -INR ${String.format(Locale.ROOT, "%.2f", tx.discountInr)}")
            add("TOTAL PAID: INR ${String.format(Locale.ROOT, "%.2f", tx.finalTotalInr)}")
            add("Exit Pass Status: ${tx.exitStatus.label}")
            add("QR Ref: ${tx.qrPayload.take(72)}")
        }
        val escapedStream = buildString {
            appendLine("BT")
            appendLine("/F1 11 Tf")
            appendLine("40 790 Td")
            appendLine("16 TL")
            lines.forEachIndexed { idx, raw ->
                val clean = raw
                    .replace("\\", "\\\\")
                    .replace("(", "\\(")
                    .replace(")", "\\)")
                    .replace(Regex("[^\\x20-\\x7E]"), "")
                if (idx == 0) appendLine("($clean) Tj") else appendLine("T* ($clean) Tj")
            }
            appendLine("ET")
        }
        val streamBytes = escapedStream.toByteArray(Charsets.US_ASCII)
        val objects = listOf(
            "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n",
            "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n",
            "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 $PAGE_WIDTH $PAGE_HEIGHT] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>\nendobj\n",
            "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n",
            "5 0 obj\n<< /Length ${streamBytes.size} >>\nstream\n${escapedStream}endstream\nendobj\n"
        )
        val pdfBytes = buildString {
            append("%PDF-1.4\n")
            val offsets = mutableListOf<Int>()
            objects.forEach { obj ->
                offsets.add(length)
                append(obj)
            }
            val xrefStart = length
            append("xref\n0 ${objects.size + 1}\n")
            append("0000000000 65535 f \n")
            offsets.forEach { offset ->
                append(String.format(Locale.ROOT, "%010d 00000 n \n", offset))
            }
            append("trailer\n<< /Size ${objects.size + 1} /Root 1 0 R >>\nstartxref\n$xrefStart\n%%EOF\n")
        }
        outputFile.writeBytes(pdfBytes.toByteArray(Charsets.US_ASCII))
    }

    fun launchShareIntent(
        context: Context,
        transaction: PurchaseTransaction,
        pdfFile: File
    ): Result<Unit> = runCatching {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_SUBJECT, "QuickPay Receipt ${transaction.txId}")
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share QuickPay PDF Receipt"))
    }

    fun shareReceiptPdf(
        context: Context,
        transaction: PurchaseTransaction
    ): Result<Unit> = runCatching {
        val pdfFile = generateReceiptPdf(context, transaction)
        launchShareIntent(context, transaction, pdfFile).getOrThrow()
    }

    private fun drawReceiptPage(canvas: Canvas, tx: PurchaseTransaction) {
        val purple = "#5426B8".toColorInt()
        val darkText = "#191627".toColorInt()
        val mutedText = "#646175".toColorInt()
        val borderLight = "#DEDAE8".toColorInt()
        val successGreen = "#20B879".toColorInt()

        canvas.drawColor(Color.WHITE)

        // Branded Header Banner
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = purple }
        canvas.drawRoundRect(RectF(32f, 28f, PAGE_WIDTH - 32f, 118f), 16f, 16f, headerPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = "#DCE7FF".toColorInt()
            textSize = 11f
        }
        canvas.drawText("QUICKPAY", 52f, 62f, titlePaint)
        canvas.drawText("Shop More. Wait Less. • Digital Self-Checkout Receipt (DEMO)", 52f, 82f, subtitlePaint)
        canvas.drawText("${tx.storeName} — ${tx.storeLocation}", 52f, 100f, subtitlePaint)

        // Transaction Metadata
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedText
            textSize = 10f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkText
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        var y = 148f
        canvas.drawText("TRANSACTION ID", 36f, y, labelPaint)
        canvas.drawText("DATE & TIME", 220f, y, labelPaint)
        canvas.drawText("PAYMENT", 420f, y, labelPaint)
        y += 16f
        canvas.drawText(tx.txId, 36f, y, valuePaint)
        canvas.drawText(FormatUtils.formatDateTime(tx.timestampMillis), 220f, y, valuePaint)
        canvas.drawText(tx.paymentMethod.title, 420f, y, valuePaint)

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderLight
            strokeWidth = 1f
        }
        y += 16f
        canvas.drawLine(36f, y, PAGE_WIDTH - 36f, y, linePaint)

        // Table Header
        y += 22f
        val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = purple
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("ITEM", 36f, y, headPaint)
        canvas.drawText("UNIT / QTY", 315f, y, headPaint)
        headPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("AMOUNT", PAGE_WIDTH - 36f, y, headPaint)
        y += 10f
        canvas.drawLine(36f, y, PAGE_WIDTH - 36f, y, linePaint)

        // Item Rows (cap gracefully to stay on 1 crisp A4 page)
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkText
            textSize = 10.5f
        }
        val rightBodyPaint = Paint(bodyPaint).apply { textAlign = Paint.Align.RIGHT }

        val maxRows = 16
        val visibleItems = tx.items.take(maxRows)
        for (item in visibleItems) {
            y += 20f
            val clippedName = if (item.name.length > 38) "${item.name.take(35)}..." else item.name
            val clippedQty = "${item.unitLabel} x ${item.quantity}".let {
                if (it.length > 26) "${it.take(23)}..." else it
            }
            canvas.drawText(clippedName, 36f, y, bodyPaint)
            canvas.drawText(clippedQty, 315f, y, labelPaint)
            canvas.drawText(FormatUtils.formatInr(item.lineTotalInr), PAGE_WIDTH - 36f, y, rightBodyPaint)
        }
        if (tx.items.size > maxRows) {
            y += 18f
            canvas.drawText("+ ${tx.items.size - maxRows} additional item(s)", 36f, y, labelPaint)
        }

        // Totals Block
        y += 20f
        canvas.drawLine(36f, y, PAGE_WIDTH - 36f, y, linePaint)
        y += 20f
        canvas.drawText("Subtotal (${tx.totalItemCount} items)", 36f, y, bodyPaint)
        canvas.drawText(FormatUtils.formatInr(tx.subtotalInr), PAGE_WIDTH - 36f, y, rightBodyPaint)
        y += 18f
        canvas.drawText("Demo GST (5% Illustrative)", 36f, y, bodyPaint)
        canvas.drawText(FormatUtils.formatInr(tx.taxInr), PAGE_WIDTH - 36f, y, rightBodyPaint)
        if (tx.discountInr > 0) {
            y += 18f
            val discPaint = Paint(rightBodyPaint).apply { color = successGreen }
            canvas.drawText("Discounts & Promo Savings", 36f, y, bodyPaint)
            canvas.drawText("-${FormatUtils.formatInr(tx.discountInr)}", PAGE_WIDTH - 36f, y, discPaint)
        }
        y += 16f
        canvas.drawLine(36f, y, PAGE_WIDTH - 36f, y, linePaint)
        y += 26f

        val totalLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkText
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val totalValuePaint = Paint(totalLabelPaint).apply {
            color = purple
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("TOTAL PAID (DEMO)", 36f, y, totalLabelPaint)
        canvas.drawText(FormatUtils.formatInr(tx.finalTotalInr), PAGE_WIDTH - 36f, y, totalValuePaint)

        // Embedded QR Exit Pass Card
        val qrBoxTop = (y + 30f).coerceAtMost(PAGE_HEIGHT - 220f)
        val qrCardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = "#F7F6FC".toColorInt() }
        val qrBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderLight
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
        }
        val cardRect = RectF(36f, qrBoxTop, PAGE_WIDTH - 36f, qrBoxTop + 148f)
        canvas.drawRoundRect(cardRect, 14f, 14f, qrCardPaint)
        canvas.drawRoundRect(cardRect, 14f, 14f, qrBorderPaint)

        runCatching { createQrAndroidBitmap(tx.qrPayload, 118) }.getOrNull()?.let { qrBmp ->
            canvas.drawBitmap(qrBmp, 52f, qrBoxTop + 15f, null)
            qrBmp.recycle()
        }

        val qrTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = purple
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("QR EXIT PASS VERIFICATION", 190f, qrBoxTop + 42f, qrTitlePaint)
        canvas.drawText("Status: ${tx.exitStatus.label}", 190f, qrBoxTop + 62f, valuePaint)
        canvas.drawText("Present this QR code at the supermarket exit gate.", 190f, qrBoxTop + 82f, bodyPaint)
        canvas.drawText("Ref: ${tx.txId} • Single-use demo pass", 190f, qrBoxTop + 102f, labelPaint)

        // Footer Disclaimer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedText
            textSize = 9f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "Prototype demonstration receipt generated by QuickPay. No real payment or tax filing is represented.",
            PAGE_WIDTH / 2f,
            PAGE_HEIGHT - 28f,
            footerPaint
        )
    }

    private fun createQrAndroidBitmap(content: String, sizePx: Int): Bitmap {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 1
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val width = matrix.width
        val height = matrix.height
        val dark = "#191627".toColorInt()
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            val offset = y * width
            for (x in 0 until width) {
                pixels[offset + x] = if (matrix.get(x, y)) dark else Color.WHITE
            }
        }
        return createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, width, 0, 0, width, height)
        }
    }
}
