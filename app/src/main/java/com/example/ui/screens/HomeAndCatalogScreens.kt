package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.components.BudgetTrackerCard
import com.example.components.EmptyStateView
import com.example.components.OffersHubSheet
import com.example.components.ProductThumbnailBadge
import com.example.components.QuickPayLogoMark
import com.example.components.StorePickerSheet
import com.example.data.SeedCatalog
import com.example.models.AppLanguage
import com.example.models.AppNotification
import com.example.models.CartItem
import com.example.models.PriceSortOrder
import com.example.models.Product
import com.example.models.ProductCategory
import com.example.ui.theme.BrandDeepPurple
import com.example.ui.theme.BrandElectricBlue
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandSuccess
import com.example.ui.theme.BrandWarning
import com.example.utils.FormatUtils
import com.example.utils.LocalAppStrings
import com.example.viewmodel.QuickPayUiState

@Composable
fun HomeDashboardScreen(
    uiState: QuickPayUiState,
    onOpenScan: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenWeighingScale: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenExitVerify: () -> Unit,
    onOpenShoppingList: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenReceipt: (String) -> Unit,
    onSelectStore: (String) -> Unit,
    onEditBudget: (Double) -> Unit,
    onAddProduct: (Product) -> Unit,
    onApplyPromo: (String?) -> Unit,
    onMarkNotificationsRead: () -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = uiState.preferences.language
    val isKannada = lang == AppLanguage.KANNADA
    var showStoreSheet by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showOffersHubSheet by remember { mutableStateOf(false) }
    var selectedProductForDetail by remember { mutableStateOf<Product?>(null) }

    val popularProducts = remember(uiState.products) { uiState.products.filter { it.isPopular } }
    val recommendedProducts = remember(uiState.products) { uiState.products.filter { it.isRecommended } }
    val greetingText = remember(isKannada) { FormatUtils.timeOfDayGreeting(isKannada) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Greeting Header
        item(key = "home_header", contentType = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    QuickPayLogoMark(size = 40.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = greetingText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = uiState.preferences.profile.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            onMarkNotificationsRead()
                            showNotificationsSheet = true
                        },
                        modifier = Modifier.testTag("home_notifications_btn")
                    ) {
                        BadgedBox(
                            badge = {
                                if (uiState.unreadNotificationsCount > 0) {
                                    Badge { Text("${uiState.unreadNotificationsCount}") }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications"
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenProfile,
                        modifier = Modifier.testTag("home_profile_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Profile"
                        )
                    }
                }
            }
        }

        // Demo Store Card
        item(key = "home_store_card", contentType = "store_card") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Storefront,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = uiState.selectedStore.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = BrandWarning.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = strings.demoStoreBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandWarning,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = uiState.selectedStore.location,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = uiState.posSyncStatus,
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandSuccess
                            )
                        }
                    }
                    TextButton(
                        onClick = { showStoreSheet = true },
                        modifier = Modifier.testTag("change_store_btn")
                    ) {
                        Text(strings.changeStore)
                    }
                }
            }
        }

        // Main Hero Banner
        item(key = "home_hero_banner", contentType = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(174.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenCatalog)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_supermarket),
                    contentDescription = stringResource(R.string.cd_hero_visual),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xEE180D3E),
                                    BrandIndigo.copy(alpha = 0.78f),
                                    BrandDeepPurple.copy(alpha = 0.35f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "${strings.appName} • ${strings.tagline}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF93E5FF)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.heroBannerTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = onOpenCatalog,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandElectricBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("hero_start_shopping_btn")
                    ) {
                        Text(strings.startShopping, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // 4 Quick Action Shortcuts
        item(key = "home_shortcuts", contentType = "shortcuts") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickShortcutTile(
                    icon = Icons.Filled.QrCodeScanner,
                    label = strings.scanAndShop,
                    tint = BrandDeepPurple,
                    onClick = onOpenScan,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shortcut_scan")
                )
                QuickShortcutTile(
                    icon = Icons.Filled.Scale,
                    label = strings.smartScale,
                    tint = BrandElectricBlue,
                    onClick = onOpenWeighingScale,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shortcut_scale")
                )
                QuickShortcutTile(
                    icon = Icons.Filled.ShoppingCart,
                    label = strings.viewCart,
                    tint = BrandIndigo,
                    onClick = onOpenCart,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shortcut_cart")
                )
                QuickShortcutTile(
                    icon = Icons.Filled.VerifiedUser,
                    label = strings.exitVerify,
                    tint = BrandSuccess,
                    onClick = onOpenExitVerify,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shortcut_exit_verify")
                )
            }
        }

        // Pre-trip Shopping List Shortcut Card
        item(key = "home_shopping_list_card", contentType = "shopping_list_banner") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenShoppingList)
                    .testTag("home_shopping_list_card")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Checklist,
                                    contentDescription = strings.shoppingListTitle,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = strings.shoppingListTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            val countText = if (uiState.pendingShoppingListCount > 0) {
                                "${uiState.pendingShoppingListCount} pending • ${strings.autoCheckedBadge}"
                            } else {
                                strings.shoppingListSubtitle
                            }
                            Text(
                                text = countText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = strings.shoppingListTitle)
                }
            }
        }

        // Live Shopping Progress Card
        item(key = "home_progress_card", contentType = "progress") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = BrandDeepPurple,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.shoppingProgress,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = onOpenCatalog) {
                            Text(strings.browseCatalogue, color = Color(0xFF93E5FF))
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProgressMetricBox(
                            label = strings.productsScanned,
                            value = "${uiState.cartSummary.totalItemCount}",
                            modifier = Modifier.weight(1f)
                        )
                        ProgressMetricBox(
                            label = strings.cartTotal,
                            value = FormatUtils.formatInr(uiState.cartSummary.finalPayableInr),
                            modifier = Modifier.weight(1.2f)
                        )
                        ProgressMetricBox(
                            label = strings.estimatedSavings,
                            value = FormatUtils.formatInr(uiState.cartSummary.estimatedSavingsInr),
                            valueColor = Color(0xFF6FF7C0),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Budget Tracker Card
        item(key = "home_budget_card", contentType = "budget") {
            BudgetTrackerCard(
                spentInr = uiState.cartSummary.finalPayableInr,
                budgetInr = uiState.preferences.shoppingBudgetInr,
                onEditBudget = onEditBudget
            )
        }

        // Loose Grocery Smart Weighing Feature Banner
        item(key = "home_loose_banner", contentType = "loose_banner") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenWeighingScale)
                    .testTag("home_loose_staples_banner")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_grocery_staples),
                    contentDescription = strings.smartScale,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xE6140C2B), Color(0x99231854))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.smartScale,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Sona Masoori Rice • Toor Dal • Onions • Tomatoes",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF93E5FF)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = BrandElectricBlue
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Scale, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.weighButtonLabel, style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Featured Offers & Interactive Promo Hub
        item(key = "home_offers_row", contentType = "offers_row") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.featuredOffers,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = { showOffersHubSheet = true },
                        modifier = Modifier.testTag("open_offers_hub_btn")
                    ) {
                        Text(strings.applyPromoLabel)
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(
                        items = SeedCatalog.featuredOffers,
                        key = { it.id },
                        contentType = { "offer_card" }
                    ) { offer ->
                        val isApplied = offer.promoCode != null &&
                            uiState.appliedPromoCode.equals(offer.promoCode, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isApplied) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, if (isApplied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .width(248.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    if (offer.promoCode != null) {
                                        onApplyPromo(offer.promoCode)
                                    } else {
                                        showOffersHubSheet = true
                                    }
                                }
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalOffer,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isApplied) "${offer.badge} • APPLIED" else offer.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = offer.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = offer.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Popular Products
        item(key = "home_popular_row", contentType = "product_row") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.popularProducts,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onOpenCatalog) { Text(strings.allCategories) }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(
                        items = popularProducts,
                        key = { it.id },
                        contentType = { "compact_product" }
                    ) { product ->
                        CompactProductCard(
                            product = product,
                            language = lang,
                            onCardClick = { selectedProductForDetail = product },
                            onAddClick = {
                                if (product.isLooseGrocery) onOpenWeighingScale()
                                else onAddProduct(product)
                            }
                        )
                    }
                }
            }
        }

        // Recommended Products
        item(key = "home_recommended_row", contentType = "product_row") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.recommendedForYou,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(
                        items = recommendedProducts,
                        key = { it.id },
                        contentType = { "compact_product" }
                    ) { product ->
                        CompactProductCard(
                            product = product,
                            language = lang,
                            onCardClick = { selectedProductForDetail = product },
                            onAddClick = {
                                if (product.isLooseGrocery) onOpenWeighingScale()
                                else onAddProduct(product)
                            }
                        )
                    }
                }
            }
        }

        // Recent Purchases Preview
        if (uiState.transactions.isNotEmpty()) {
            val latest = uiState.transactions.first()
            item(key = "home_recent_tx", contentType = "recent_tx") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenReceipt(latest.txId) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.AutoMirrored.Filled.ReceiptLong, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Recent Purchase • ${latest.txId}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${latest.totalItemCount} items • ${FormatUtils.formatInr(latest.finalTotalInr)} • ${latest.exitStatus.name}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "View receipt")
                    }
                }
            }
        }
    }

    if (showStoreSheet) {
        StorePickerSheet(
            selectedStore = uiState.selectedStore,
            onSelectStore = onSelectStore,
            onDismiss = { showStoreSheet = false }
        )
    }

    if (showNotificationsSheet) {
        NotificationsAndOffersSheet(
            notifications = uiState.notifications,
            onDismiss = { showNotificationsSheet = false }
        )
    }

    if (showOffersHubSheet) {
        OffersHubSheet(
            appliedPromoCode = uiState.appliedPromoCode,
            currentSubtotalInr = uiState.cartSummary.subtotalInr,
            isKannada = isKannada,
            onApplyPromo = onApplyPromo,
            onDismiss = { showOffersHubSheet = false }
        )
    }

    selectedProductForDetail?.let { product ->
        ProductDetailSheet(
            product = product,
            language = lang,
            onAddPackaged = {
                onAddProduct(product)
                selectedProductForDetail = null
            },
            onOpenScale = {
                selectedProductForDetail = null
                onOpenWeighingScale()
            },
            onDismiss = { selectedProductForDetail = null }
        )
    }
}

@Composable
private fun QuickShortcutTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = tint.copy(alpha = 0.14f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProgressMetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = Color.White
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.12f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
            Text(value, style = MaterialTheme.typography.titleMedium, color = valueColor, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CompactProductCard(
    product: Product,
    language: AppLanguage,
    onCardClick: () -> Unit,
    onAddClick: () -> Unit
) {
    val displayName = product.localizedName(language)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .width(164.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onCardClick)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                ProductThumbnailBadge(category = product.category, productId = product.id, size = 44.dp)
                if (product.isLooseGrocery) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = BrandElectricBlue.copy(alpha = 0.15f)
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
            Text(
                text = displayName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(36.dp)
            )
            Text(
                text = "${product.brand} • ${product.unit}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = FormatUtils.formatInr(product.priceInr),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (product.mrpInr > product.priceInr) {
                        Text(
                            text = FormatUtils.formatInr(product.mrpInr),
                            style = MaterialTheme.typography.labelSmall,
                            textDecoration = TextDecoration.LineThrough,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onAddClick)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (product.isLooseGrocery) Icons.Filled.Scale else Icons.Filled.Add,
                            contentDescription = "Add $displayName",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCatalogScreen(
    uiState: QuickPayUiState,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (ProductCategory?) -> Unit,
    onToggleLooseFilter: (Boolean) -> Unit,
    onSortOrderChange: (PriceSortOrder) -> Unit,
    onAddPackaged: (Product) -> Unit,
    onUpdateCartQty: (String, Int) -> Unit,
    onOpenWeighingScale: () -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = uiState.preferences.language
    val isKannada = lang == AppLanguage.KANNADA
    var showSortMenu by remember { mutableStateOf(false) }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }

    val searchableCatalog = remember(uiState.products) {
        uiState.products.map { p ->
            p to buildString {
                append(p.name.lowercase()).append(' ')
                append(p.nameKn.lowercase()).append(' ')
                append(p.brand.lowercase()).append(' ')
                append(p.barcode).append(' ')
                append(p.category.title.lowercase()).append(' ')
                append(p.category.titleKn.lowercase())
            }
        }
    }

    val filteredProducts = remember(
        searchableCatalog,
        uiState.searchQuery,
        uiState.selectedCategory,
        uiState.onlyLooseFilter,
        uiState.sortOrder
    ) {
        val query = uiState.searchQuery.trim().lowercase()
        val list = searchableCatalog.mapNotNull { (p, indexText) ->
            val matchesCat = uiState.selectedCategory == null || p.category == uiState.selectedCategory
            val matchesLoose = !uiState.onlyLooseFilter || p.isLooseGrocery
            if (matchesCat && matchesLoose && (query.isEmpty() || indexText.contains(query))) p else null
        }
        when (uiState.sortOrder) {
            PriceSortOrder.FEATURED -> list
            PriceSortOrder.PRICE_LOW_HIGH -> list.sortedBy { it.priceInr }
            PriceSortOrder.PRICE_HIGH_LOW -> list.sortedByDescending { it.priceInr }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.browseCatalogue} (${filteredProducts.size})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Row {
                        Box {
                            TextButton(onClick = { showSortMenu = true }) {
                                Icon(Icons.AutoMirrored.Filled.Sort, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isKannada) uiState.sortOrder.labelKn else uiState.sortOrder.label)
                            }
                            DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                                PriceSortOrder.entries.forEach { order ->
                                    DropdownMenuItem(
                                        text = { Text(if (isKannada) order.labelKn else order.label) },
                                        onClick = {
                                            onSortOrderChange(order)
                                            showSortMenu = false
                                        }
                                    )
                                }
                            }
                        }
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.Close, contentDescription = "Close catalogue")
                        }
                    }
                }

                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(strings.searchProductsHint) },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Filled.Close, "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("catalog_search_input")
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.selectedCategory == null && !uiState.onlyLooseFilter,
                        onClick = {
                            onSelectCategory(null)
                            onToggleLooseFilter(false)
                        },
                        label = { Text(strings.allCategories) }
                    )
                    FilterChip(
                        selected = uiState.onlyLooseFilter,
                        onClick = { onToggleLooseFilter(!uiState.onlyLooseFilter) },
                        leadingIcon = { Icon(Icons.Filled.Scale, null, modifier = Modifier.size(16.dp)) },
                        label = { Text(strings.looseFilterLabel) },
                        modifier = Modifier.testTag("catalog_loose_filter_chip")
                    )
                    ProductCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = uiState.selectedCategory == cat,
                            onClick = {
                                onSelectCategory(if (uiState.selectedCategory == cat) null else cat)
                            },
                            label = { Text(if (isKannada) cat.titleKn else cat.title) }
                        )
                    }
                }
            }
        }

        if (filteredProducts.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.Search,
                title = "No matching products",
                subtitle = "Try another keyword, clear filters, or scan a barcode directly.",
                actionLabel = "Clear Filters",
                onAction = {
                    onSearchChange("")
                    onSelectCategory(null)
                    onToggleLooseFilter(false)
                }
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = filteredProducts,
                    key = { it.id },
                    contentType = { if (it.isLooseGrocery) "catalog_loose" else "catalog_packaged" }
                ) { product ->
                    val cartLine: CartItem? = uiState.packagedCartByProductId[product.id]
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { selectedProduct = product }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ProductThumbnailBadge(category = product.category, productId = product.id, size = 58.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.localizedName(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${product.brand} • ${product.unit} • Stock: ${product.stock}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Barcode: ${product.barcode}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = FormatUtils.formatInr(product.priceInr),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (product.mrpInr > product.priceInr) {
                                        Text(
                                            text = FormatUtils.formatInr(product.mrpInr),
                                            style = MaterialTheme.typography.bodySmall,
                                            textDecoration = TextDecoration.LineThrough,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            if (product.isLooseGrocery) {
                                Button(
                                    onClick = onOpenWeighingScale,
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Filled.Scale, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.weighButtonLabel, style = MaterialTheme.typography.labelMedium)
                                }
                            } else if (cartLine != null) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onUpdateCartQty(cartLine.id, -1) }) {
                                        Icon(Icons.Filled.Remove, "Decrease")
                                    }
                                    Text(
                                        text = "${cartLine.quantity}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(onClick = { onUpdateCartQty(cartLine.id, 1) }) {
                                        Icon(Icons.Filled.Add, "Increase")
                                    }
                                }
                            } else {
                                Button(
                                    onClick = { onAddPackaged(product) },
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text("Add", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedProduct?.let { product ->
        ProductDetailSheet(
            product = product,
            language = lang,
            onAddPackaged = {
                onAddPackaged(product)
                selectedProduct = null
            },
            onOpenScale = {
                selectedProduct = null
                onOpenWeighingScale()
            },
            onDismiss = { selectedProduct = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailSheet(
    product: Product,
    language: AppLanguage,
    onAddPackaged: () -> Unit,
    onOpenScale: () -> Unit,
    onDismiss: () -> Unit
) {
    val isKannada = language == AppLanguage.KANNADA
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                ProductThumbnailBadge(category = product.category, productId = product.id, size = 66.dp)
                Column {
                    Text(product.brand, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(product.localizedName(language), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${if (isKannada) product.category.titleKn else product.category.title} • ${product.unit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(product.localizedDescription(language), style = MaterialTheme.typography.bodyMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Demo Price", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(FormatUtils.formatInr(product.priceInr), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Barcode & Stock", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${product.barcode} • ${product.stock} left", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
            }
            Text(
                text = "Note: Sample demonstration pricing only, not live supermarket inventory.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = if (product.isLooseGrocery) onOpenScale else onAddPackaged,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(if (product.isLooseGrocery) "Weigh on Smart Scale" else "Add to Digital Cart")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsAndOffersSheet(
    notifications: List<AppNotification>,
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
            Text("Notifications & Demo Alerts", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (notifications.isEmpty()) {
                Text("No notifications yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                notifications.take(10).forEach { notif ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(notif.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(FormatUtils.formatShortTime(notif.timestampMillis), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(notif.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
