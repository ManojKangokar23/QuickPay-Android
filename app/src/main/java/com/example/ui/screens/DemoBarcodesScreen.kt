package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.components.ProductThumbnailBadge
import com.example.models.AppLanguage
import com.example.models.Product
import com.example.models.ProductCategory
import com.example.ui.theme.BrandElectricBlue
import com.example.ui.theme.BrandError
import com.example.utils.FormatUtils
import com.example.utils.LocalAppStrings
import com.example.utils.QrCodeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class DemoBarcodeFilter {
    COMMON, ALL, PACKAGED, LOOSE
}

@Immutable
private data class DisplayBarcodeItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val barcode: String,
    val category: ProductCategory?,
    val priceLabel: String,
    val isLoose: Boolean,
    val isCommon: Boolean,
    val searchText: String
)

@Composable
fun DemoBarcodesScreen(
    products: List<Product>,
    language: AppLanguage,
    onCopyMessage: (String) -> Unit,
    onTestInScanner: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val clipboard = LocalClipboardManager.current
    var searchQuery by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(DemoBarcodeFilter.COMMON) }
    var displayedItem by remember { mutableStateOf<DisplayBarcodeItem?>(null) }

    val allBarcodeItems = remember(products, language) {
        products.map { p ->
            DisplayBarcodeItem(
                id = p.id,
                title = p.localizedName(language),
                subtitle = "${p.brand} • ${p.unit}",
                barcode = p.barcode,
                category = p.category,
                priceLabel = FormatUtils.formatInr(p.priceInr),
                isLoose = p.isLooseGrocery,
                isCommon = p.isPopular || p.isRecommended,
                searchText = "${p.name.lowercase()} ${p.nameKn.lowercase()} ${p.brand.lowercase()} ${p.barcode}"
            )
        }
    }

    val commonCount = remember(allBarcodeItems) {
        allBarcodeItems.count { it.isCommon }
    }

    val filteredItems = remember(allBarcodeItems, searchQuery, filter) {
        val q = searchQuery.trim().lowercase()
        allBarcodeItems.filter { item ->
            val matchesFilter = when (filter) {
                DemoBarcodeFilter.COMMON -> item.isCommon
                DemoBarcodeFilter.ALL -> true
                DemoBarcodeFilter.PACKAGED -> !item.isLoose
                DemoBarcodeFilter.LOOSE -> item.isLoose
            }
            matchesFilter && (q.isEmpty() || item.searchText.contains(q))
        }
    }

    val unknownTestItem = remember {
        DisplayBarcodeItem(
            id = "unknown_test",
            title = "Unknown Barcode (Negative Test)",
            subtitle = "Tests QuickPay 'Product Not Found' error state",
            barcode = "9999999999999",
            category = null,
            priceLabel = "Not in catalog",
            isLoose = false,
            isCommon = false,
            searchText = "unknown 9999999999999"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.demoBarcodesTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.demoBarcodesSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("demo_barcodes_back_btn")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = strings.closeLabel)
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchProductsHint) },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("demo_barcodes_search_input")
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = filter == DemoBarcodeFilter.COMMON,
                        onClick = { filter = DemoBarcodeFilter.COMMON },
                        label = { Text("Common ($commonCount)") }
                    )
                    FilterChip(
                        selected = filter == DemoBarcodeFilter.ALL,
                        onClick = { filter = DemoBarcodeFilter.ALL },
                        label = { Text("${strings.allCategories} (${products.size})") }
                    )
                    FilterChip(
                        selected = filter == DemoBarcodeFilter.PACKAGED,
                        onClick = { filter = DemoBarcodeFilter.PACKAGED },
                        label = { Text("Packaged") }
                    )
                    FilterChip(
                        selected = filter == DemoBarcodeFilter.LOOSE,
                        onClick = { filter = DemoBarcodeFilter.LOOSE },
                        leadingIcon = { Icon(Icons.Filled.Scale, null, modifier = Modifier.size(16.dp)) },
                        label = { Text(strings.looseFilterLabel) }
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(
                items = filteredItems,
                key = { it.id },
                contentType = { "barcode_card" }
            ) { item ->
                DemoBarcodeCard(
                    item = item,
                    copyLabel = strings.copyBarcodeLabel,
                    displayLabel = strings.displayBarcodeLabel,
                    onCopy = {
                        clipboard.setText(AnnotatedString(item.barcode))
                        onCopyMessage("Copied barcode ${item.barcode}")
                    },
                    onDisplay = { displayedItem = item }
                )
            }

            item(key = "unknown_test_card", contentType = "barcode_card") {
                DemoBarcodeCard(
                    item = unknownTestItem,
                    copyLabel = strings.copyBarcodeLabel,
                    displayLabel = strings.displayBarcodeLabel,
                    isErrorTest = true,
                    onCopy = {
                        clipboard.setText(AnnotatedString(unknownTestItem.barcode))
                        onCopyMessage("Copied test barcode ${unknownTestItem.barcode}")
                    },
                    onDisplay = { displayedItem = unknownTestItem }
                )
            }
        }
    }

    displayedItem?.let { item ->
        val linearBarcode by produceState(
            initialValue = QrCodeUtils.getCachedLinearBarcode(item.barcode),
            key1 = item.barcode
        ) {
            val cached = QrCodeUtils.getCachedLinearBarcode(item.barcode)
            value = cached ?: withContext(Dispatchers.Default) {
                QrCodeUtils.generateLinearBarcodeImageBitmap(item.barcode)
            }
        }
        AlertDialog(
            onDismissRequest = { displayedItem = null },
            modifier = Modifier.testTag("large_barcode_dialog"),
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${item.subtitle} • ${item.priceLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Crisp white high-contrast surface so external device cameras scan cleanly even in dark mode
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.5.dp, Color(0xFFDCD8EB)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val rendered = linearBarcode
                            if (rendered != null) {
                                Image(
                                    bitmap = rendered.bitmap,
                                    contentDescription = "Scannable barcode ${item.barcode}",
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(124.dp)
                                )
                            } else {
                                Spacer(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(124.dp)
                                        .background(Color(0xFFF3EFFB), RoundedCornerShape(8.dp))
                                )
                            }
                            Text(
                                text = item.barcode,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 20.sp,
                                letterSpacing = 2.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF111111),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "${linearBarcode?.formatLabel ?: "BARCODE"} • Scan with another device or QuickPay",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF555068),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(item.barcode))
                                onCopyMessage("Copied barcode ${item.barcode}")
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dialog_copy_barcode_btn")
                        ) {
                            Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.copyBarcodeLabel)
                        }
                        Button(
                            onClick = {
                                val code = item.barcode
                                displayedItem = null
                                onTestInScanner(code)
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("dialog_test_in_scanner_btn")
                        ) {
                            Icon(Icons.Filled.QrCodeScanner, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.testInScannerLabel)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { displayedItem = null }) {
                    Text(strings.closeLabel)
                }
            }
        )
    }
}

@Composable
private fun DemoBarcodeCard(
    item: DisplayBarcodeItem,
    copyLabel: String,
    displayLabel: String,
    isErrorTest: Boolean = false,
    onCopy: () -> Unit,
    onDisplay: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isErrorTest) BrandError.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("demo_barcode_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (item.category != null) {
                    ProductThumbnailBadge(category = item.category, productId = item.id, size = 48.dp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = item.priceLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isErrorTest) BrandError else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = item.barcode,
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (item.isLoose) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = BrandElectricBlue.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "SCALE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandElectricBlue,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCopy,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("copy_barcode_${item.id}")
                ) {
                    Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(copyLabel)
                }
                Button(
                    onClick = onDisplay,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("display_barcode_${item.id}")
                ) {
                    Icon(Icons.Filled.Fullscreen, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(displayLabel)
                }
            }
        }
    }
}
