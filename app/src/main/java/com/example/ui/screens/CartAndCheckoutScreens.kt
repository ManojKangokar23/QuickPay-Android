package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import java.util.Locale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.components.BudgetTrackerCard
import com.example.components.CameraBarcodePreview
import com.example.components.EmptyStateView
import com.example.components.ProductThumbnailBadge
import com.example.components.QR_ONLY_FORMATS
import com.example.components.QrCodeMatrixCard
import com.example.components.QuickPayLogoMark
import com.example.data.SeedCatalog
import com.example.models.AppLanguage
import com.example.models.ExitPassStatus
import com.example.models.PaymentMethod
import com.example.models.PurchaseTransaction
import com.example.repository.ExitVerificationOutcome
import com.example.ui.theme.BrandDeepPurple
import com.example.ui.theme.BrandElectricBlue
import com.example.ui.theme.BrandError
import com.example.ui.theme.BrandSuccess
import com.example.ui.theme.BrandWarning
import com.example.utils.FormatUtils
import com.example.utils.LocalAppStrings
import com.example.viewmodel.QuickPayUiState
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalCartScreen(
    uiState: QuickPayUiState,
    onUpdateQuantity: (String, Int) -> Unit,
    onAdjustLooseWeight: (String, Double) -> Unit,
    onRemoveItem: (String) -> Unit,
    onClearCart: () -> Unit,
    onApplyPromo: (String?) -> Unit,
    onEditBudget: (Double) -> Unit,
    onContinueShopping: () -> Unit,
    onOpenScale: () -> Unit,
    onProceedToCheckout: () -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = uiState.preferences.language
    val summary = uiState.cartSummary
    var promoInput by remember(uiState.appliedPromoCode) {
        mutableStateOf(uiState.appliedPromoCode ?: "")
    }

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
                    Text(
                        text = "${strings.digitalCartTitle} (${summary.totalItemCount})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = uiState.selectedStore.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onOpenScale) {
                        Icon(Icons.Filled.Scale, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.weighButtonLabel)
                    }
                    if (uiState.cartItems.isNotEmpty()) {
                        TextButton(
                            onClick = onClearCart,
                            modifier = Modifier.testTag("clear_cart_btn")
                        ) {
                            Text(strings.clearCart, color = BrandError)
                        }
                    }
                }
            }
        }

        if (uiState.cartItems.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    EmptyStateView(
                        icon = Icons.Filled.ShoppingCart,
                        title = strings.emptyCartTitle,
                        subtitle = strings.emptyCartSubtitle,
                        actionLabel = strings.continueShopping,
                        onAction = onContinueShopping
                    )
                    BudgetTrackerCard(
                        spentInr = 0.0,
                        budgetInr = uiState.preferences.shoppingBudgetInr,
                        onEditBudget = onEditBudget
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                item(key = "budget_tracker", contentType = "budget") {
                    BudgetTrackerCard(
                        spentInr = summary.finalPayableInr,
                        budgetInr = uiState.preferences.shoppingBudgetInr,
                        onEditBudget = onEditBudget
                    )
                }

                items(
                    items = uiState.cartItems,
                    key = { it.id },
                    contentType = { if (it.isLooseGrocery) "cart_loose" else "cart_packaged" }
                ) { item ->
                    val currentOnRemoveItem by rememberUpdatedState(onRemoveItem)
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { target ->
                            if (target == SwipeToDismissBoxValue.EndToStart) {
                                currentOnRemoveItem(item.id)
                                true
                            } else {
                                false
                            }
                        }
                    )
                    SwipeToDismissBox(
                        state = dismissState,
                        enableDismissFromStartToEnd = false,
                        backgroundContent = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(BrandError.copy(alpha = 0.9f))
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Swipe to remove",
                                    tint = Color.White
                                )
                            }
                        }
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (item.isLooseGrocery) BrandElectricBlue.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ProductThumbnailBadge(category = item.category, productId = item.productId, size = 50.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.localizedName(lang),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = item.unitLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (item.isLooseGrocery) BrandElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Unit: ${FormatUtils.formatInr(item.unitPriceInr)} • Subtotal: ${FormatUtils.formatInr(item.subtotalInr)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { onUpdateQuantity(item.id, -1) }
                                            ) {
                                                Icon(Icons.Filled.Remove, "Decrease quantity", modifier = Modifier.size(18.dp))
                                            }
                                            Text(
                                                text = "${item.quantity}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            IconButton(
                                                onClick = { onUpdateQuantity(item.id, 1) }
                                            ) {
                                                Icon(Icons.Filled.Add, "Increase quantity", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        TextButton(
                                            onClick = { onRemoveItem(item.id) },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                            modifier = Modifier.testTag("remove_cart_item_${item.productId}")
                                        ) {
                                            Icon(Icons.Filled.DeleteOutline, null, tint = BrandError, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(2.dp))
                                            Text(strings.removePromoLabel, style = MaterialTheme.typography.labelSmall, color = BrandError)
                                        }
                                    }
                                }

                                // Direct loose grocery weight fine-tuning (-0.25 kg / +0.25 kg)
                                if (item.isLooseGrocery) {
                                    HorizontalDivider()
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Weight: ${FormatUtils.formatWeightDisplay(item.weightKg ?: 1.0)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BrandElectricBlue,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { onAdjustLooseWeight(item.id, -0.25) },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                shape = RoundedCornerShape(50),
                                                modifier = Modifier.testTag("loose_weight_minus_${item.productId}")
                                            ) {
                                                Text("-0.25 kg", style = MaterialTheme.typography.labelSmall)
                                            }
                                            OutlinedButton(
                                                onClick = { onAdjustLooseWeight(item.id, 0.25) },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                shape = RoundedCornerShape(50),
                                                modifier = Modifier.testTag("loose_weight_plus_${item.productId}")
                                            ) {
                                                Text("+0.25 kg", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Interactive Promo Code Card
                item(key = "promo_code_card", contentType = "promo") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.LocalOffer, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Text(strings.promoCodeLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                if (uiState.appliedPromoCode != null) {
                                    TextButton(onClick = { onApplyPromo(null) }) {
                                        Text("${uiState.appliedPromoCode} • ${strings.removePromoLabel}", color = BrandError)
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = promoInput,
                                    onValueChange = { promoInput = it.uppercase() },
                                    placeholder = { Text(strings.promoInputHint) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("cart_promo_input")
                                )
                                Button(
                                    onClick = { onApplyPromo(promoInput) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(52.dp)
                                        .testTag("cart_promo_apply_btn")
                                ) {
                                    Text(strings.applyPromoLabel)
                                }
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SeedCatalog.promoCodes.forEach { promo ->
                                    val active = uiState.appliedPromoCode.equals(promo.code, ignoreCase = true)
                                    AssistChip(
                                        onClick = {
                                            promoInput = promo.code
                                            onApplyPromo(if (active) null else promo.code)
                                        },
                                        label = {
                                            Text(if (active) "${promo.code} ✓" else "${promo.code} (₹${promo.minSubtotalInr.toInt()}+)")
                                        },
                                        modifier = Modifier.testTag("promo_chip_${promo.code}")
                                    )
                                }
                            }
                        }
                    }
                }

                // Order Summary Card
                item(key = "order_summary_card", contentType = "summary") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Order Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            BillRow(strings.itemSubtotal, FormatUtils.formatInr(summary.subtotalInr))
                            BillRow(strings.demoTaxLabel, FormatUtils.formatInr(summary.taxInr))
                            if (summary.autoDiscountInr > 0) {
                                BillRow(
                                    strings.offerDiscount,
                                    "-${FormatUtils.formatInr(summary.autoDiscountInr)}",
                                    valueColor = BrandSuccess
                                )
                            }
                            if (summary.promoDiscountInr > 0 && summary.appliedPromoCode != null) {
                                BillRow(
                                    "${strings.promoCodeLabel} (${summary.appliedPromoCode})",
                                    "-${FormatUtils.formatInr(summary.promoDiscountInr)}",
                                    valueColor = BrandSuccess
                                )
                            }
                            HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(strings.finalPayable, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = FormatUtils.formatInr(summary.finalPayableInr),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.testTag("cart_final_payable")
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onContinueShopping,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(0.9f)
                            .height(50.dp)
                    ) {
                        Text(strings.continueShopping, maxLines = 1)
                    }
                    Button(
                        onClick = onProceedToCheckout,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(50.dp)
                            .testTag("cart_checkout_btn")
                    ) {
                        Text(strings.checkoutButton, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BillRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}

@Composable
fun CheckoutPaymentScreen(
    uiState: QuickPayUiState,
    onSimulatePaymentSuccess: (PaymentMethod) -> Unit,
    onCancel: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isKannada = uiState.preferences.language == AppLanguage.KANNADA
    val summary = uiState.cartSummary
    var selectedMethod by remember { mutableStateOf(PaymentMethod.UPI) }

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
            Text(strings.digitalPaymentTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            IconButton(onClick = onCancel) { Icon(Icons.Filled.Close, "Back to cart") }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = BrandWarning.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, BrandWarning),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = strings.demoPaymentDisclaimer,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp)
            )
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${uiState.selectedStore.name} • ${summary.totalItemCount} items", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                BillRow(strings.itemSubtotal, FormatUtils.formatInr(summary.subtotalInr))
                BillRow(strings.demoTaxLabel, FormatUtils.formatInr(summary.taxInr))
                if (summary.autoDiscountInr > 0) {
                    BillRow(strings.offerDiscount, "-${FormatUtils.formatInr(summary.autoDiscountInr)}", BrandSuccess)
                }
                if (summary.promoDiscountInr > 0 && summary.appliedPromoCode != null) {
                    BillRow("${strings.promoCodeLabel} (${summary.appliedPromoCode})", "-${FormatUtils.formatInr(summary.promoDiscountInr)}", BrandSuccess)
                }
                HorizontalDivider()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.finalPayable, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(FormatUtils.formatInr(summary.finalPayableInr), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }

        Text("Select Demo Payment Method", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        PaymentMethod.entries.forEach { method ->
            val selected = selectedMethod == method
            val icon = when (method) {
                PaymentMethod.UPI -> Icons.Filled.QrCode2
                PaymentMethod.CARD -> Icons.Filled.CreditCard
                PaymentMethod.DEMO_WALLET -> Icons.Filled.AccountBalanceWallet
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { selectedMethod = method }
                    .testTag("payment_method_${method.name}")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = selected, onClick = { selectedMethod = method })
                    Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(if (isKannada) method.titleKn else method.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(method.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        if (selectedMethod == PaymentMethod.UPI) {
            val upiPayload = remember(summary.finalPayableInr) {
                "upi://pay?pa=quickmart.demo@upi&pn=QuickMart%20Demo&am=${String.format(Locale.ROOT, "%.2f", summary.finalPayableInr)}&cu=INR"
            }
            val upiCaption = remember(summary.finalPayableInr) {
                "Fictional Demo UPI QR • Amount ${FormatUtils.formatInr(summary.finalPayableInr)}"
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                QrCodeMatrixCard(
                    payload = upiPayload,
                    caption = upiCaption,
                    qrSize = 160.dp
                )
            }
        }

        Text(
            text = "Architecture note: PaymentGatewayAdapter ready for licensed UPI / PSP SDKs.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { onSimulatePaymentSuccess(selectedMethod) },
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = BrandSuccess, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("simulate_payment_success_btn")
        ) {
            Icon(Icons.Filled.CheckCircle, null)
            Spacer(Modifier.width(8.dp))
            Text(strings.simulatePaymentSuccess, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun QrExitPassScreen(
    transaction: PurchaseTransaction?,
    language: AppLanguage,
    onOpenExitVerification: () -> Unit,
    onViewReceipt: (String) -> Unit,
    onDoneHome: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isKannada = language == AppLanguage.KANNADA

    if (transaction == null) {
        EmptyStateView(
            icon = Icons.Filled.QrCode2,
            title = "No Active Exit Pass",
            subtitle = "Complete a demo checkout to generate your QR exit pass.",
            actionLabel = "Go Home",
            onAction = onDoneHome
        )
        return
    }

    val statusColor = when (transaction.exitStatus) {
        ExitPassStatus.ACTIVE -> BrandElectricBlue
        ExitPassStatus.VERIFIED -> BrandSuccess
        ExitPassStatus.INVALID, ExitPassStatus.EXPIRED -> BrandError
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn()) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = BrandDeepPurple,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickPayLogoMark(size = 32.dp)
                        Text(strings.appName, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Surface(shape = RoundedCornerShape(50), color = BrandSuccess) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(strings.paymentSuccessful, style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }
                    Text(transaction.storeName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(
                        text = "${transaction.txId} • ${FormatUtils.formatDateTime(transaction.timestampMillis)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.14f)) {
                        Text(
                            text = strings.signedPassBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF93E5FF),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        QrCodeMatrixCard(
            payload = transaction.qrPayload,
            caption = "Exit Pass Ref: ${transaction.txId} • ${transaction.totalItemCount} Items • ${FormatUtils.formatInr(transaction.finalTotalInr)}",
            qrSize = 210.dp,
            modifier = Modifier.testTag("qr_exit_pass_card")
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = statusColor.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, statusColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("EXIT PASS STATUS", style = MaterialTheme.typography.labelSmall, color = statusColor)
                    Text(
                        text = if (isKannada) transaction.exitStatus.labelKn else transaction.exitStatus.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.testTag("exit_pass_status_text")
                    )
                }
                ExitPassCountdownText(
                    txId = transaction.txId,
                    expiresAtMillis = transaction.expiresAtMillis,
                    isActive = transaction.exitStatus == ExitPassStatus.ACTIVE,
                    color = statusColor
                )
            }
        }

        Button(
            onClick = onOpenExitVerification,
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("open_exit_verification_btn")
        ) {
            Icon(Icons.Filled.VerifiedUser, null)
            Spacer(Modifier.width(8.dp))
            Text(strings.verifyAtExitGate)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { onViewReceipt(transaction.txId) },
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.AutoMirrored.Filled.ReceiptLong, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.viewReceiptLabel)
            }
            OutlinedButton(
                onClick = onDoneHome,
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f)
            ) {
                Text(strings.backHomeLabel)
            }
        }
    }
}

@Composable
private fun ExitPassCountdownText(
    txId: String,
    expiresAtMillis: Long,
    isActive: Boolean,
    color: Color
) {
    var nowMillis by remember(txId) { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(txId, expiresAtMillis, isActive) {
        if (!isActive) return@LaunchedEffect
        while (nowMillis < expiresAtMillis) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val remainingSecs = ((expiresAtMillis - nowMillis) / 1000L).coerceAtLeast(0L)
    val mins = remainingSecs / 60
    val secs = remainingSecs % 60
    val minStr = if (mins < 10) "0$mins" else "$mins"
    val secStr = if (secs < 10) "0$secs" else "$secs"

    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Timer, null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = "$minStr:$secStr",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
fun ExitVerificationScreen(
    transactions: List<PurchaseTransaction>,
    verificationOutcome: ExitVerificationOutcome?,
    onVerifyPayload: (String) -> Unit,
    onClearOutcome: () -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var manualRef by remember(transactions.firstOrNull()?.txId) {
        mutableStateOf(transactions.firstOrNull()?.qrPayload ?: transactions.firstOrNull()?.txId ?: "")
    }
    var showLiveQrCamera by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted) showLiveQrCamera = true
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
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.exitVerificationTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Simulated Store Gate & Security Staff QR Scanner", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onBack) { Icon(Icons.Filled.Close, "Close verification") }
        }

        // Optional Live Camera QR Scanner for Gate / Guard Role
        OutlinedButton(
            onClick = {
                if (showLiveQrCamera) {
                    showLiveQrCamera = false
                } else if (hasCameraPermission) {
                    cameraError = null
                    showLiveQrCamera = true
                } else {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("exit_live_camera_btn")
        ) {
            Icon(Icons.Filled.CameraAlt, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (showLiveQrCamera) strings.stopCameraLabel else strings.liveQrCameraLabel)
        }

        if (showLiveQrCamera) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF140D2D)),
                contentAlignment = Alignment.Center
            ) {
                if (hasCameraPermission && cameraError == null) {
                    CameraBarcodePreview(
                        formats = QR_ONLY_FORMATS,
                        onBarcodeDetected = { qr ->
                            manualRef = qr
                            showLiveQrCamera = false
                            onVerifyPayload(qr)
                        },
                        onError = { err -> cameraError = err }
                    )
                } else {
                    Text(
                        text = "Emulator Camera Unavailable — Use Manual Entry or Demo Chips below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Scan or Enter Signed QR Pass / Transaction ID", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = manualRef,
                    onValueChange = { manualRef = it; onClearOutcome() },
                    label = { Text("Transaction ID or Signed QR Payload") },
                    leadingIcon = { Icon(Icons.Filled.QrCodeScanner, null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exit_verify_input")
                )
                Button(
                    onClick = { onVerifyPayload(manualRef) },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("verify_pass_submit_btn")
                ) {
                    Text(strings.verifyPassButton)
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    transactions.take(2).forEach { tx ->
                        AssistChip(
                            onClick = {
                                manualRef = tx.qrPayload
                                onVerifyPayload(tx.qrPayload)
                            },
                            label = { Text("Scan ${tx.txId} (${tx.exitStatus.name})") }
                        )
                    }
                    transactions.firstOrNull()?.let { tx ->
                        AssistChip(
                            onClick = {
                                val tampered = tx.qrPayload.replaceAfterLast("SIG=", "DEADBEEF")
                                manualRef = tampered
                                onVerifyPayload(tampered)
                            },
                            label = { Text("Test Tampered QR") },
                            modifier = Modifier.testTag("test_tampered_qr_btn")
                        )
                    }
                    AssistChip(
                        onClick = {
                            manualRef = "QP-FAKE-9999"
                            onVerifyPayload("QP-FAKE-9999")
                        },
                        label = { Text("Test Invalid Pass") }
                    )
                }
            }
        }

        verificationOutcome?.let { outcome ->
            val display = when (outcome) {
                is ExitVerificationOutcome.Verified -> VerificationDisplay(
                    bg = BrandSuccess.copy(alpha = 0.14f),
                    border = BrandSuccess,
                    icon = Icons.Filled.CheckCircle,
                    title = "VERIFIED • EXIT CLEARED",
                    subtitle = "Signed pass ${outcome.transaction.txId} validated for ${outcome.transaction.totalItemCount} items (${FormatUtils.formatInr(outcome.transaction.finalTotalInr)}). Marked redeemed."
                )
                is ExitVerificationOutcome.AlreadyRedeemed -> VerificationDisplay(
                    bg = BrandWarning.copy(alpha = 0.14f),
                    border = BrandWarning,
                    icon = Icons.Filled.Block,
                    title = "REJECTED • ALREADY REDEEMED",
                    subtitle = "Pass ${outcome.transaction.txId} was already verified and cannot be reused."
                )
                is ExitVerificationOutcome.Expired -> VerificationDisplay(
                    bg = BrandError.copy(alpha = 0.12f),
                    border = BrandError,
                    icon = Icons.Filled.Timer,
                    title = "INVALID • PASS EXPIRED",
                    subtitle = "Pass ${outcome.transaction.txId} exceeded its demo validity window."
                )
                is ExitVerificationOutcome.TamperedSignature -> VerificationDisplay(
                    bg = BrandError.copy(alpha = 0.12f),
                    border = BrandError,
                    icon = Icons.Filled.Security,
                    title = "REJECTED • TAMPERED QR SIGNATURE",
                    subtitle = "Cryptographic HMAC signature check failed. This QR payload was altered or forged — staff audit required."
                )
                is ExitVerificationOutcome.Invalid -> VerificationDisplay(
                    bg = BrandError.copy(alpha = 0.12f),
                    border = BrandError,
                    icon = Icons.Filled.ErrorOutline,
                    title = "INVALID • UNPAID OR UNKNOWN",
                    subtitle = "Reference \"${outcome.scannedReference}\" has no paid record. Staff intervention required."
                )
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = display.bg,
                border = BorderStroke(1.5.dp, display.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("exit_verification_result_card")
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                    Icon(display.icon, null, tint = display.border, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(display.title, style = MaterialTheme.typography.titleMedium, color = display.border, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(display.subtitle, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.exitArchTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                SecurityLayerLine(Icons.Filled.QrCode2, strings.exitLayerQrTitle, strings.exitLayerQrDesc)
                SecurityLayerLine(Icons.Filled.Sensors, strings.exitLayerEasTitle, strings.exitLayerEasDesc)
                SecurityLayerLine(Icons.Filled.Memory, strings.exitLayerRfidTitle, strings.exitLayerRfidDesc)
                SecurityLayerLine(Icons.AutoMirrored.Filled.FactCheck, strings.exitLayerAuditTitle, strings.exitLayerAuditDesc)
                SecurityLayerLine(Icons.Filled.NotificationsActive, strings.exitLayerStaffTitle, strings.exitLayerStaffDesc)

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrandWarning.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, BrandWarning.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.Warning, null, tint = BrandWarning, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.exitTechLimitations,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

private data class VerificationDisplay(
    val bg: Color,
    val border: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val title: String,
    val subtitle: String
)

@Composable
private fun SecurityLayerLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
