package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import com.example.utils.PdfReceiptGenerator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.components.EmptyStateView
import com.example.components.QrCodeMatrixCard
import com.example.components.QuickPayLogoMark
import com.example.models.AppLanguage
import com.example.models.ExitPassStatus
import com.example.models.PurchaseTransaction
import com.example.models.ThemeMode
import com.example.ui.theme.BrandElectricBlue
import com.example.ui.theme.BrandError
import com.example.ui.theme.BrandSuccess
import com.example.utils.FormatUtils
import com.example.utils.LocalAppStrings
import com.example.viewmodel.QuickPayUiState

@Composable
fun PurchaseHistoryScreen(
    transactions: List<PurchaseTransaction>,
    language: AppLanguage,
    onOpenReceipt: (String) -> Unit,
    onReorder: (PurchaseTransaction) -> Unit,
    onOpenExitVerification: () -> Unit,
    onStartShopping: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isKannada = language == AppLanguage.KANNADA

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(strings.purchaseHistoryTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("${transactions.size} completed demo order(s)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onOpenExitVerification) {
                    Icon(Icons.Filled.VerifiedUser, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.exitVerify)
                }
            }
        }

        if (transactions.isEmpty()) {
            EmptyStateView(
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                title = strings.noPurchasesTitle,
                subtitle = strings.noPurchasesSubtitle,
                actionLabel = strings.startShopping,
                onAction = onStartShopping
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = transactions,
                    key = { it.txId },
                    contentType = { "tx_card" }
                ) { tx ->
                    val statusColor = when (tx.exitStatus) {
                        ExitPassStatus.VERIFIED -> BrandSuccess
                        ExitPassStatus.ACTIVE -> BrandElectricBlue
                        ExitPassStatus.EXPIRED, ExitPassStatus.INVALID -> BrandError
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenReceipt(tx.txId) }
                            .testTag("history_tx_${tx.txId}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(tx.storeName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(FormatUtils.formatDateTime(tx.timestampMillis), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = FormatUtils.formatInr(tx.finalTotalInr),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${tx.txId} • ${tx.totalItemCount} items • Paid via ${if (isKannada) tx.paymentMethod.titleKn else tx.paymentMethod.title}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = statusColor.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = tx.exitStatus.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusColor,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = { onReorder(tx) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.testTag("buy_again_${tx.txId}")
                                    ) {
                                        Icon(Icons.Filled.Replay, null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.buyAgainLabel, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Receipt", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DigitalReceiptScreen(
    transaction: PurchaseTransaction?,
    language: AppLanguage,
    onOpenExitPass: (String) -> Unit,
    onReorder: (PurchaseTransaction) -> Unit,
    onShowMessage: (String) -> Unit = {},
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isKannada = language == AppLanguage.KANNADA
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isGeneratingPdf by remember { mutableStateOf(false) }

    if (transaction == null) {
        EmptyStateView(
            icon = Icons.AutoMirrored.Filled.ReceiptLong,
            title = strings.receiptNotFoundTitle,
            subtitle = strings.receiptNotFoundSubtitle,
            actionLabel = "Back",
            onAction = onBack
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(strings.digitalReceiptTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            IconButton(onClick = onBack) { Icon(Icons.Filled.Close, "Close receipt") }
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        QuickPayLogoMark(size = 38.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(strings.appName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Digital Tax & Demo Receipt", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Surface(shape = RoundedCornerShape(50), color = BrandSuccess.copy(alpha = 0.14f)) {
                        Text(
                            text = "PAID (DEMO)",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandSuccess,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                HorizontalDivider()

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(transaction.storeName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(transaction.storeLocation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Transaction ID: ${transaction.txId}", style = MaterialTheme.typography.bodySmall)
                    Text("Date: ${FormatUtils.formatDateTime(transaction.timestampMillis)}", style = MaterialTheme.typography.bodySmall)
                    Text("Payment: ${if (isKannada) transaction.paymentMethod.titleKn else transaction.paymentMethod.title}", style = MaterialTheme.typography.bodySmall)
                    Text("Exit Status: ${if (isKannada) transaction.exitStatus.labelKn else transaction.exitStatus.label}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }

                HorizontalDivider()

                Text("ITEMISED PRODUCTS (${transaction.totalItemCount})", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                transaction.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("${item.unitLabel} × ${item.quantity}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(FormatUtils.formatInr(item.lineTotalInr), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                }

                HorizontalDivider()

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.itemSubtotal, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(FormatUtils.formatInr(transaction.subtotalInr), style = MaterialTheme.typography.bodySmall)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.demoTaxLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(FormatUtils.formatInr(transaction.taxInr), style = MaterialTheme.typography.bodySmall)
                }
                if (transaction.discountInr > 0) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.offerDiscount, style = MaterialTheme.typography.bodySmall, color = BrandSuccess)
                        Text("-${FormatUtils.formatInr(transaction.discountInr)}", style = MaterialTheme.typography.bodySmall, color = BrandSuccess)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.finalPayable, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(FormatUtils.formatInr(transaction.finalTotalInr), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    QrCodeMatrixCard(
                        payload = transaction.qrPayload,
                        caption = "Ref: ${transaction.txId}",
                        qrSize = 140.dp
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = {
                    val receiptText = buildString {
                        appendLine("QUICKPAY DIGITAL RECEIPT (DEMO)")
                        appendLine("${transaction.storeName} — ${transaction.storeLocation}")
                        appendLine("Transaction ID: ${transaction.txId}")
                        appendLine("Date: ${FormatUtils.formatDateTime(transaction.timestampMillis)}")
                        appendLine("--------------------------------")
                        transaction.items.forEach {
                            appendLine("${it.name} (${it.unitLabel} x ${it.quantity}): ${FormatUtils.formatInr(it.lineTotalInr)}")
                        }
                        appendLine("--------------------------------")
                        appendLine("Subtotal: ${FormatUtils.formatInr(transaction.subtotalInr)}")
                        appendLine("Demo Tax: ${FormatUtils.formatInr(transaction.taxInr)}")
                        appendLine("Discount: -${FormatUtils.formatInr(transaction.discountInr)}")
                        appendLine("TOTAL PAID: ${FormatUtils.formatInr(transaction.finalTotalInr)}")
                        appendLine("QR Ref: ${transaction.qrPayload}")
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "QuickPay Receipt ${transaction.txId}")
                        putExtra(Intent.EXTRA_TEXT, receiptText)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share QuickPay Receipt"))
                },
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(Icons.Filled.Share, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.shareReceipt)
            }
            Button(
                onClick = { onOpenExitPass(transaction.txId) },
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(Icons.Filled.QrCode2, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("QR Pass")
            }
        }

        Button(
            onClick = {
                if (isGeneratingPdf) return@Button
                isGeneratingPdf = true
                coroutineScope.launch {
                    val result = runCatching {
                        val file = withContext(Dispatchers.IO) {
                            PdfReceiptGenerator.generateReceiptPdf(context, transaction)
                        }
                        PdfReceiptGenerator.launchShareIntent(context, transaction, file).getOrThrow()
                    }
                    isGeneratingPdf = false
                    if (result.isFailure) {
                        onShowMessage("Could not export PDF receipt. Please try again.")
                    }
                }
            },
            enabled = !isGeneratingPdf,
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("receipt_share_pdf_btn")
        ) {
            if (isGeneratingPdf) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Icon(Icons.Filled.PictureAsPdf, null, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(strings.sharePdfReceipt)
        }

        OutlinedButton(
            onClick = { onReorder(transaction) },
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("receipt_buy_again_btn")
        ) {
            Icon(Icons.Filled.Replay, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("${strings.buyAgainLabel} (${transaction.items.size} items)")
        }
    }
}

@Composable
fun ProfileAndSettingsScreen(
    uiState: QuickPayUiState,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleScanFeedback: (Boolean) -> Unit,
    onOpenDemoBarcodes: () -> Unit,
    onResetDemo: () -> Unit,
    onLogout: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isKannada = uiState.preferences.language == AppLanguage.KANNADA
    val profile = uiState.preferences.profile
    var infoDialogContent by remember { mutableStateOf<Pair<String, String>?>(null) }

    val estimatedQueueMinutesSaved = (uiState.totalPurchasesCount * 12).coerceAtLeast(12)
    val estimatedPaperReceiptsSaved = uiState.totalPurchasesCount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(strings.profileSettingsTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(62.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Person, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(profile.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(profile.mobile, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(profile.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(strings.totalPurchasesLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${uiState.totalPurchasesCount}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(strings.totalSpentLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(FormatUtils.formatInr(uiState.totalAmountSpentInr), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = BrandSuccess)
                }
            }
        }

        // B2B Store Impact Preview Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable {
                    infoDialogContent = strings.b2bImpactTitle to
                        "Projected Store Partner Impact (Illustrative Prototype Metrics):\n\n• Customer Queue Time Saved: ~$estimatedQueueMinutesSaved mins (avg 12 mins/trip)\n• Thermal Paper Receipts Avoided: $estimatedPaperReceiptsSaved\n• Peak-Hour Lane Throughput Boost: 2.8x via aisle self-scanning\n• Active Store Adapter: ${uiState.selectedStore.posAdapterName}\n• Catalog Cache: ${uiState.posSyncStatus}"
                }
                .testTag("b2b_impact_card")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Insights, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(strings.b2bImpactTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${strings.b2bImpactSubtitle} • ~$estimatedQueueMinutesSaved mins saved",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
            }
        }

        // Theme Settings
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.appearanceTheme, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = uiState.preferences.themeMode == mode,
                            onClick = { onSetThemeMode(mode) },
                            label = { Text(if (isKannada) mode.labelKn else mode.label) },
                            modifier = Modifier.testTag("theme_chip_${mode.name}")
                        )
                    }
                }
            }
        }

        // Regional Language Switch
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = uiState.preferences.language == lang,
                            onClick = { onSetLanguage(lang) },
                            label = { Text(lang.displayName) },
                            modifier = Modifier.testTag("lang_chip_${lang.name}")
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.notificationsLabel, style = MaterialTheme.typography.titleSmall)
                    Switch(
                        checked = uiState.preferences.notificationsEnabled,
                        onCheckedChange = onToggleNotifications
                    )
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.scanFeedbackLabel, style = MaterialTheme.typography.titleSmall)
                    Switch(
                        checked = uiState.preferences.scanFeedbackEnabled,
                        onCheckedChange = onToggleScanFeedback,
                        modifier = Modifier.testTag("scan_feedback_switch")
                    )
                }
                HorizontalDivider()
                InfoActionRow(Icons.Filled.PrivacyTip, strings.privacyInfoLabel) {
                    infoDialogContent = strings.privacyInfoLabel to "QuickPay prototype stores sample cart, budget, and demo receipt records locally on your device using Room and DataStore. No real payment credentials, UPI PINs, or SMS OTPs are collected."
                }
                InfoActionRow(Icons.Filled.Info, strings.aboutQuickPayLabel) {
                    infoDialogContent = strings.aboutQuickPayLabel to "QUICKPAY — Shop More. Wait Less.\nCategory: Retail Technology / Smart Self-Checkout (B2B2C).\nInitial Demonstration Focus: Mysuru & Karnataka supermarkets.\nNote: This is an early-stage demonstration prototype."
                }
                InfoActionRow(
                    icon = Icons.Filled.QrCodeScanner,
                    label = strings.demoBarcodesTitle,
                    modifier = Modifier.testTag("profile_demo_barcodes_btn"),
                    onClick = onOpenDemoBarcodes
                )
                InfoActionRow(Icons.AutoMirrored.Filled.HelpOutline, strings.demoGuideLabel) {
                    infoDialogContent = strings.demoGuideLabel to "1. Home -> Scan & Shop (camera or demo barcode presets).\n2. Add packaged items + weigh loose Rice/Tomatoes on Smart Scale.\n3. Open Cart -> edit loose weight (-0.25/+0.25 kg), apply MYSURU10 or QUICK50.\n4. Checkout -> Simulate UPI Payment -> view HMAC-signed QR Exit Pass.\n5. Open Exit Verification -> validate pass with Live QR Camera or demo buttons (test Anti-Reuse & Tampered QR detection)!"
                }
            }
        }

        OutlinedButton(
            onClick = onResetDemo,
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("reset_demo_btn")
        ) {
            Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(strings.resetDemoLabel)
        }

        Button(
            onClick = onLogout,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = BrandError, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("logout_btn")
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(strings.logoutLabel)
        }
    }

    infoDialogContent?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { infoDialogContent = null },
            title = { Text(title) },
            text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = { infoDialogContent = null }) { Text(strings.closeLabel) }
            }
        )
    }
}

@Composable
private fun InfoActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
