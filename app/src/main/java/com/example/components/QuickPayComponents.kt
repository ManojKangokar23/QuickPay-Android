package com.example.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SeedCatalog
import com.example.models.ProductCategory
import com.example.models.StoreInfo
import com.example.ui.theme.BrandDeepPurple
import com.example.ui.theme.BrandElectricBlue
import com.example.ui.theme.BrandError
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandSuccess
import com.example.ui.theme.BrandWarning
import com.example.utils.FormatUtils
import com.example.utils.LocalAppStrings
import com.example.utils.QrCodeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Custom QuickPay vector emblem combining a shopping basket, laser scan line, and lightning bolt.
 */
@Composable
fun QuickPayLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val desc = stringResource(R.string.cd_quickpay_logo)
    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = desc }
            .drawWithCache {
                val w = this.size.width
                val h = this.size.height
                val bgBrush = Brush.linearGradient(
                    colors = listOf(BrandIndigo, BrandDeepPurple, BrandElectricBlue)
                )
                val corner = CornerRadius(w * 0.28f, w * 0.28f)
                val stroke = Stroke(width = w * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                val handleColor = Color.White.copy(alpha = 0.92f)
                val boltColor = Color(0xFF93E5FF)
                val basket = Path().apply {
                    moveTo(w * 0.24f, h * 0.42f)
                    lineTo(w * 0.76f, h * 0.42f)
                    lineTo(w * 0.69f, h * 0.73f)
                    lineTo(w * 0.31f, h * 0.73f)
                    close()
                }
                val bolt = Path().apply {
                    moveTo(w * 0.54f, h * 0.35f)
                    lineTo(w * 0.42f, h * 0.55f)
                    lineTo(w * 0.51f, h * 0.55f)
                    lineTo(w * 0.46f, h * 0.68f)
                    lineTo(w * 0.59f, h * 0.49f)
                    lineTo(w * 0.50f, h * 0.49f)
                    close()
                }
                onDrawBehind {
                    drawRoundRect(brush = bgBrush, cornerRadius = corner, size = this.size)
                    drawPath(basket, color = handleColor, style = stroke)
                    drawLine(
                        color = handleColor,
                        start = Offset(w * 0.36f, h * 0.42f),
                        end = Offset(w * 0.44f, h * 0.26f),
                        strokeWidth = w * 0.06f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = handleColor,
                        start = Offset(w * 0.64f, h * 0.42f),
                        end = Offset(w * 0.56f, h * 0.26f),
                        strokeWidth = w * 0.06f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = BrandElectricBlue,
                        start = Offset(w * 0.16f, h * 0.56f),
                        end = Offset(w * 0.84f, h * 0.56f),
                        strokeWidth = w * 0.055f,
                        cap = StrokeCap.Round
                    )
                    drawPath(bolt, color = boltColor)
                }
            }
    )
}

fun categoryVisualStyle(category: ProductCategory): Pair<ImageVector, Color> = when (category) {
    ProductCategory.FRUITS_VEGETABLES -> Icons.Filled.Eco to Color(0xFF1E9E68)
    ProductCategory.DAIRY -> Icons.Filled.LocalDrink to Color(0xFF2B7BF0)
    ProductCategory.RICE_GRAINS -> Icons.Filled.Grain to Color(0xFFC57B27)
    ProductCategory.PULSES -> Icons.Filled.Grain to Color(0xFF9C4E1B)
    ProductCategory.SNACKS -> Icons.Filled.Fastfood to Color(0xFFD9534F)
    ProductCategory.BEVERAGES -> Icons.Filled.LocalCafe to Color(0xFF6B3EC4)
    ProductCategory.PERSONAL_CARE -> Icons.Filled.Spa to Color(0xFF0E9AA7)
    ProductCategory.HOUSEHOLD -> Icons.Filled.CleaningServices to Color(0xFF3E5CE6)
    ProductCategory.BAKERY -> Icons.Filled.BakeryDining to Color(0xFFB76E28)
    ProductCategory.FROZEN_FOODS -> Icons.Filled.AcUnit to Color(0xFF2589BD)
}

@Composable
fun ProductThumbnailBadge(
    category: ProductCategory,
    productId: String = "",
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    val (icon, tint) = remember(category) { categoryVisualStyle(category) }
    val accentShift = remember(productId) { (abs(productId.hashCode()) % 3) * 0.08f }
    val bgColor = remember(tint) { tint.copy(alpha = 0.12f) }
    val borderStroke = remember(tint) { BorderStroke(1.dp, tint.copy(alpha = 0.32f)) }
    val pillColor = remember(tint) { tint.copy(alpha = 0.14f) }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = borderStroke,
        modifier = modifier.size(size)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = this.size.width
                    val h = this.size.height
                    val radial = Brush.radialGradient(
                        colors = listOf(tint.copy(alpha = 0.24f + accentShift), Color.Transparent),
                        center = Offset(w * 0.78f, h * 0.22f),
                        radius = w * 0.65f
                    )
                    val topLeft = Offset(w * 0.12f, h * 0.72f)
                    val rectSize = Size(w * 0.76f, h * 0.16f)
                    val corner = CornerRadius(w * 0.08f, w * 0.08f)
                    onDrawBehind {
                        drawCircle(brush = radial)
                        drawRoundRect(
                            color = pillColor,
                            topLeft = topLeft,
                            size = rectSize,
                            cornerRadius = corner
                        )
                    }
                }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = category.title,
                tint = tint,
                modifier = Modifier.size(size * 0.5f)
            )
        }
    }
}

@Composable
fun BudgetTrackerCard(
    spentInr: Double,
    budgetInr: Double,
    onEditBudget: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val ratio = if (budgetInr > 0) (spentInr / budgetInr).toFloat().coerceIn(0f, 1f) else 0f
    val pct = if (budgetInr > 0) ((spentInr / budgetInr) * 100.0).roundToInt() else 0
    val remaining = budgetInr - spentInr
    val isExceeded = remaining < 0.0
    var showDialog by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isExceeded) BrandWarning else MaterialTheme.colorScheme.outline
        ),
        tonalElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = strings.shoppingBudget,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${FormatUtils.formatInr(spentInr)} / ${FormatUtils.formatInr(budgetInr)} ($pct%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { showDialog = true },
                    modifier = Modifier.testTag("edit_budget_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit budget",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            LinearProgressIndicator(
                progress = { ratio },
                color = when {
                    isExceeded -> BrandError
                    pct >= 85 -> BrandWarning
                    else -> BrandSuccess
                },
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isExceeded) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = BrandWarning,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${strings.budgetExceededWarning} (+${FormatUtils.formatInr(-remaining)})",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrandError
                        )
                    }
                } else {
                    Text(
                        text = "${strings.budgetRemaining}: ${FormatUtils.formatInr(remaining)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrandSuccess
                    )
                }
            }
        }
    }

    if (showDialog) {
        var inputText by remember { mutableStateOf(budgetInr.roundToInt().toString()) }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Set Shopping Budget (INR)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Budget Amount (₹)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1000, 2000, 3500, 5000).forEach { preset ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { inputText = preset.toString() }
                            ) {
                                Text(
                                    text = "₹$preset",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = inputText.toDoubleOrNull()
                        if (parsed != null && parsed >= 100.0) {
                            onEditBudget(parsed)
                        }
                        showDialog = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun QrCodeMatrixCard(
    payload: String,
    caption: String,
    modifier: Modifier = Modifier,
    qrSize: Dp = 200.dp
) {
    val qrBitmap by produceState(
        initialValue = QrCodeUtils.getCachedQrImageBitmap(payload, sizePx = 420),
        key1 = payload
    ) {
        val cached = QrCodeUtils.getCachedQrImageBitmap(payload, sizePx = 420)
        value = cached ?: withContext(Dispatchers.Default) {
            QrCodeUtils.generateQrImageBitmap(payload, sizePx = 420)
        }
    }
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, BrandDeepPurple.copy(alpha = 0.25f)),
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val rendered = qrBitmap
            if (rendered != null) {
                Image(
                    bitmap = rendered,
                    contentDescription = caption,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(qrSize)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(qrSize)
                        .background(Color(0xFFF3EFFB), RoundedCornerShape(12.dp))
                )
            }
            Text(
                text = caption,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF191627),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(72.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(34.dp)
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Button(onClick = onAction, shape = RoundedCornerShape(50)) {
                Text(actionLabel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorePickerSheet(
    selectedStore: StoreInfo,
    onSelectStore: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Select Demo Supermarket",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "All stores below operate in prototype demonstration mode.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SeedCatalog.demoStores.forEach { store ->
                val isSelected = store.id == selectedStore.id
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            onSelectStore(store.id)
                            onDismiss()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Storefront,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = store.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = store.location,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = store.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandSuccess
                                )
                            }
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Selected store",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OffersHubSheet(
    appliedPromoCode: String?,
    currentSubtotalInr: Double,
    isKannada: Boolean,
    onApplyPromo: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = strings.featuredOffers,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tap any demo promo code below to apply or unlock it in your shopping cart.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SeedCatalog.promoCodes.forEach { promo ->
                val isApplied = appliedPromoCode.equals(promo.code, ignoreCase = true)
                val unlocked = currentSubtotalInr >= promo.minSubtotalInr
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isApplied) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, if (isApplied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.LocalOffer, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Text(promo.code, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(if (isKannada) promo.titleKn else promo.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(promo.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (!unlocked) {
                                Text(
                                    text = "Min. cart ₹${promo.minSubtotalInr.toInt()} (current ${FormatUtils.formatInr(currentSubtotalInr)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandWarning
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        if (isApplied) {
                            OutlinedButton(
                                onClick = {
                                    onApplyPromo(null)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(strings.removePromoLabel)
                            }
                        } else {
                            Button(
                                onClick = {
                                    onApplyPromo(promo.code)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(strings.applyPromoLabel)
                            }
                        }
                    }
                }
            }
        }
    }
}
