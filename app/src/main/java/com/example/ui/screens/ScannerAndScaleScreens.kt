package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import java.util.Locale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.components.CameraBarcodePreview
import com.example.components.ProductThumbnailBadge
import com.example.components.RETAIL_BARCODE_FORMATS
import com.example.data.ScaleDeviceInfo
import com.example.models.AppLanguage
import com.example.models.Product
import com.example.ui.theme.BrandDeepPurple
import com.example.ui.theme.BrandElectricBlue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.components.BudgetTrackerCard
import com.example.ui.theme.BrandError
import com.example.ui.theme.BrandSuccess
import com.example.utils.FormatUtils
import com.example.utils.LocalAppStrings
import com.example.utils.ScanFeedbackUtils
import com.example.viewmodel.QuickPayUiState
import kotlin.math.roundToInt

@Composable
fun SmartBarcodeScannerScreen(
    uiState: QuickPayUiState,
    onCameraBarcodeDetected: (String) -> Unit,
    onManualBarcodeLookup: (String) -> Unit,
    onAddScannedProduct: (Product) -> Unit,
    onClearScanResult: () -> Unit,
    onOpenWeighingScale: () -> Unit,
    onOpenDemoBarcodes: () -> Unit,
    onEditBudget: (Double) -> Unit,
    onCancel: () -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = uiState.preferences.language
    val context = LocalContext.current
    val hapticFeedback = LocalHapticFeedback.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var torchEnabled by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var manualBarcode by remember { mutableStateOf("") }
    var addedSuccessBanner by remember { mutableStateOf<String?>(null) }

    val scanFeedbackEnabled = uiState.preferences.scanFeedbackEnabled
    LaunchedEffect(uiState.lastScannedProduct?.id) {
        if (uiState.lastScannedProduct != null) {
            ScanFeedbackUtils.triggerScanFeedback(
                enabled = scanFeedbackEnabled,
                hapticFeedback = hapticFeedback
            )
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val demoPresets = remember(uiState.products) {
        uiState.products.filter { !it.isLooseGrocery }.take(6)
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
            Column {
                Text(
                    text = strings.scannerTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "EAN-13 • EAN-8 • UPC-A • UPC-E • Code 128",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row {
                IconButton(
                    onClick = {
                        torchEnabled = !torchEnabled
                        boundCamera?.cameraControl?.enableTorch(torchEnabled)
                    },
                    enabled = hasCameraPermission && boundCamera != null,
                    modifier = Modifier.testTag("scanner_torch_btn")
                ) {
                    Icon(
                        imageVector = if (torchEnabled) Icons.Filled.FlashlightOn else Icons.Filled.FlashlightOff,
                        contentDescription = "Toggle flashlight"
                    )
                }
                IconButton(
                    onClick = onCancel,
                    modifier = Modifier.testTag("scanner_cancel_btn")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Cancel scan")
                }
            }
        }

        // CameraX + ML Kit Preview Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF140D2D)),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission && cameraError == null) {
                CameraBarcodePreview(
                    formats = RETAIL_BARCODE_FORMATS,
                    onBarcodeDetected = { code ->
                        addedSuccessBanner = null
                        onCameraBarcodeDetected(code)
                    },
                    onCameraBound = { cam -> boundCamera = cam },
                    onError = { err -> cameraError = err }
                )
            } else {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = null,
                        tint = BrandElectricBlue,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = if (cameraError != null) "Emulator Camera Unavailable — Demo Mode Ready"
                        else "Enable Camera for Live Barcode Scanning",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Use Demo Scan Presets or Manual Barcode Entry below anytime.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center
                    )
                    if (!hasCameraPermission) {
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandElectricBlue)
                        ) {
                            Text("Grant Camera Permission")
                        }
                    }
                }
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val left = size.width * 0.16f
                val right = size.width * 0.84f
                val top = size.height * 0.2f
                val bottom = size.height * 0.8f
                val c = 28f
                val stroke = 5f
                drawLine(BrandElectricBlue, Offset(left, top), Offset(left + c, top), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(BrandElectricBlue, Offset(left, top), Offset(left, top + c), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(BrandElectricBlue, Offset(right, top), Offset(right - c, top), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(BrandElectricBlue, Offset(right, top), Offset(right, top + c), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(BrandElectricBlue, Offset(left, bottom), Offset(left + c, bottom), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(BrandElectricBlue, Offset(left, bottom), Offset(left, bottom - c), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(BrandElectricBlue, Offset(right, bottom), Offset(right - c, bottom), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(BrandElectricBlue, Offset(right, bottom), Offset(right, bottom - c), strokeWidth = stroke, cap = StrokeCap.Round)
            }
        }

        Text(
            text = strings.scanInstructions,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        BudgetTrackerCard(
            spentInr = uiState.cartSummary.finalPayableInr,
            budgetInr = uiState.preferences.shoppingBudgetInr,
            onEditBudget = onEditBudget,
            modifier = Modifier.testTag("scanner_budget_tracker")
        )

        if (addedSuccessBanner != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BrandSuccess.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, BrandSuccess),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.CheckCircle, null, tint = BrandSuccess)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = addedSuccessBanner!!,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandSuccess
                    )
                }
            }
        }

        uiState.lastScannedProduct?.let { found ->
            val foundName = found.localizedName(lang)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("scanned_product_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ProductThumbnailBadge(category = found.category, productId = found.id, size = 54.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("BARCODE MATCHED • ${found.barcode}", style = MaterialTheme.typography.labelSmall, color = BrandSuccess, fontWeight = FontWeight.Bold)
                            Text(foundName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${found.brand} • ${found.unit} • ${FormatUtils.formatInr(found.priceInr)}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onClearScanResult,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Scan Another")
                        }
                        Button(
                            onClick = {
                                if (found.isLooseGrocery) {
                                    onOpenWeighingScale()
                                } else {
                                    onAddScannedProduct(found)
                                    ScanFeedbackUtils.triggerScanFeedback(
                                        enabled = scanFeedbackEnabled,
                                        hapticFeedback = hapticFeedback
                                    )
                                    addedSuccessBanner = "$foundName added to cart!"
                                    onClearScanResult()
                                }
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("scanner_add_to_cart_btn")
                        ) {
                            Text(if (found.isLooseGrocery) strings.weighButtonLabel else strings.addToCart)
                        }
                    }
                }
            }
        }

        uiState.lastScannedBarcodeNotFound?.let { missingCode ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = BrandError.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, BrandError),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("barcode_not_found_card")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.ErrorOutline, null, tint = BrandError)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(strings.productNotFound, style = MaterialTheme.typography.titleSmall, color = BrandError, fontWeight = FontWeight.Bold)
                            Text("No catalogue match for \"$missingCode\". Try manual entry or demo presets.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    TextButton(onClick = onClearScanResult) { Text("Dismiss") }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = manualBarcode,
                onValueChange = { manualBarcode = it },
                placeholder = { Text(strings.manualBarcodeHint) },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("manual_barcode_input")
            )
            Button(
                onClick = {
                    addedSuccessBanner = null
                    onManualBarcodeLookup(manualBarcode)
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("manual_barcode_lookup_btn")
            ) {
                Text(strings.lookupBarcode)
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
                    Text(
                        text = strings.demoScanMode,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onOpenWeighingScale) {
                        Icon(Icons.Filled.Scale, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.looseFilterLabel)
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    demoPresets.forEach { prod ->
                        AssistChip(
                            onClick = {
                                addedSuccessBanner = null
                                onManualBarcodeLookup(prod.barcode)
                            },
                            label = {
                                Text("${prod.localizedName(lang).substringBefore(" (")} • ${FormatUtils.formatInr(prod.priceInr)}")
                            },
                            leadingIcon = { Icon(Icons.Filled.QrCodeScanner, null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("demo_scan_${prod.id}")
                        )
                    }
                    AssistChip(
                        onClick = {
                            addedSuccessBanner = null
                            onManualBarcodeLookup("9999999999999")
                        },
                        label = { Text("Test Unknown Barcode") }
                    )
                }
                OutlinedButton(
                    onClick = onOpenDemoBarcodes,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_demo_barcodes_btn")
                ) {
                    Icon(Icons.Filled.QrCodeScanner, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("${strings.demoBarcodesTitle} (${uiState.products.size})")
                }
            }
        }
    }
}

@Composable
fun SmartWeighingScaleScreen(
    products: List<Product>,
    language: AppLanguage,
    availableDevices: List<ScaleDeviceInfo>,
    selectedDeviceId: String,
    onSelectDevice: (String) -> Unit,
    onAddLooseToCart: (Product, Double) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val looseProducts = remember(products) { products.filter { it.isLooseGrocery } }
    var selectedProduct by remember(looseProducts) {
        mutableStateOf(looseProducts.firstOrNull { it.id == "p_rice_loose" } ?: looseProducts.firstOrNull())
    }
    var weightKg by remember { mutableDoubleStateOf(2.5) }
    var manualWeightInput by remember { mutableStateOf("2.50") }

    val currentProd = selectedProduct
    val computedAmount = (currentProd?.priceInr ?: 0.0) * weightKg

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
                Text(
                    text = strings.simulatedWeighingTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Rice • Wheat • Sugar • Dal • Vegetables",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.Close, contentDescription = "Close scale")
            }
        }

        // Honest Simulated Scale Notice + Device Bridge Picker
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = BrandElectricBlue.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, BrandElectricBlue.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.BluetoothConnected, null, tint = BrandElectricBlue)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.simulatedWeighingBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Smartphones cannot weigh physical items directly. This prototype simulates compatible Bluetooth LE / Wi-Fi store scale sync.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (availableDevices.isNotEmpty()) {
                    Text(strings.scaleDeviceLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableDevices.forEach { device ->
                            FilterChip(
                                selected = device.deviceId == selectedDeviceId,
                                onClick = { onSelectDevice(device.deviceId) },
                                label = { Text("${device.deviceId} • ${device.transportType}") }
                            )
                        }
                    }
                }
            }
        }

        Text("1. Select Loose Grocery Item", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            looseProducts.forEach { item ->
                val isSelected = item.id == currentProd?.id
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedProduct = item },
                    label = {
                        Text("${item.localizedName(language).substringBefore(" (")} (${FormatUtils.formatInr(item.priceInr)}/kg)")
                    },
                    modifier = Modifier.testTag("scale_item_${item.id}")
                )
            }
        }

        if (currentProd != null) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = BrandDeepPurple,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = currentProd.localizedName(language),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF140B30),
                        border = BorderStroke(1.5.dp, BrandElectricBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = strings.measuredWeight.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF93E5FF)
                            )
                            Text(
                                text = FormatUtils.formatWeightDisplay(weightKg),
                                style = MaterialTheme.typography.displayMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("scale_weight_readout")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(strings.ratePerKg, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                            Text("${FormatUtils.formatInr(currentProd.priceInr)}/kg", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(strings.calculatedAmount, style = MaterialTheme.typography.labelSmall, color = Color(0xFF93E5FF))
                            Text(
                                text = FormatUtils.formatInr(computedAmount),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFF6FF7C0),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("scale_total_readout")
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("2. Adjust Simulated Weight", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                TextButton(
                    onClick = {
                        weightKg = 0.5
                        manualWeightInput = "0.50"
                    },
                    modifier = Modifier.testTag("scale_tare_btn")
                ) {
                    Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.tareScaleLabel)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(-0.5, -0.1, 0.1, 0.5, 1.0).forEach { delta ->
                    val label = if (delta > 0) "+${delta}kg" else "${delta}kg"
                    OutlinedButton(
                        onClick = {
                            val next = ((weightKg + delta) * 100.0).roundToInt() / 100.0
                            weightKg = next.coerceIn(0.1, 25.0)
                            manualWeightInput = String.format(Locale.ROOT, "%.2f", weightKg)
                        },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(label, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = manualWeightInput,
                    onValueChange = { raw ->
                        manualWeightInput = raw
                        raw.toDoubleOrNull()?.let { parsed ->
                            if (parsed in 0.1..25.0) {
                                weightKg = (parsed * 100.0).roundToInt() / 100.0
                            }
                        }
                    },
                    label = { Text("Manual Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0.5, 1.0, 2.5).forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    weightKg = preset
                                    manualWeightInput = String.format(Locale.ROOT, "%.2f", preset)
                                }
                        ) {
                            Text(
                                text = "${preset}kg",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onAddLooseToCart(currentProd, weightKg)
                },
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("scale_confirm_add_btn")
            ) {
                Icon(Icons.Filled.Scale, null)
                Spacer(Modifier.width(8.dp))
                Text("${strings.addLooseToCart} • ${FormatUtils.formatInr(computedAmount)}")
            }
        }
    }
}
