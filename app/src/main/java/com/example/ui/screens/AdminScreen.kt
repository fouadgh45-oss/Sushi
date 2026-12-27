package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CategoryEntity
import com.example.data.local.ProductEntity
import com.example.data.local.TopProductStat
import com.example.data.model.AdminSubTab
import com.example.ui.components.GoldDivider
import com.example.ui.components.GoldKpiCard
import com.example.ui.components.YanisushiAssetImage
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.StatusCancelled
import com.example.ui.theme.StatusNew
import com.example.ui.theme.StatusReady
import com.example.util.AppStrings
import com.example.viewmodel.DailyStats

@Composable
fun AdminScreen(
    categories: List<CategoryEntity>,
    products: List<ProductEntity>,
    reviewProducts: List<ProductEntity>,
    dailyStats: DailyStats,
    topProducts: List<TopProductStat>,
    strings: AppStrings,
    onSaveProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    onToggleAvailability: (ProductEntity) -> Unit,
    onMarkReviewed: (Long) -> Unit,
    onSaveCategory: (CategoryEntity) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    onImportImage: suspend (Uri) -> String?,
    modifier: Modifier = Modifier
) {
    var subTab by remember { mutableStateOf(AdminSubTab.DASHBOARD) }
    var productSearch by remember { mutableStateOf("") }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showNewProductDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var showNewCategoryDialog by remember { mutableStateOf(false) }

    val categoryNameById = remember(categories) { categories.associate { it.id to it.nameFr } }

    if (showNewProductDialog || editingProduct != null) {
        ProductEditorDialog(
            initial = editingProduct,
            categories = categories,
            strings = strings,
            onImportImage = onImportImage,
            onDismiss = {
                showNewProductDialog = false
                editingProduct = null
            },
            onSave = { updated ->
                onSaveProduct(updated)
                showNewProductDialog = false
                editingProduct = null
            }
        )
    }

    if (showNewCategoryDialog || editingCategory != null) {
        CategoryEditorDialog(
            initial = editingCategory,
            nextOrder = (categories.maxOfOrNull { it.sortOrder } ?: 0) + 1,
            strings = strings,
            onDismiss = {
                showNewCategoryDialog = false
                editingCategory = null
            },
            onSave = { updated ->
                onSaveCategory(updated)
                showNewCategoryDialog = false
                editingCategory = null
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.adminTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = BrightGold
                )
                if (reviewProducts.isNotEmpty()) {
                    Surface(
                        onClick = { subTab = AdminSubTab.REVIEW },
                        shape = RoundedCornerShape(999.dp),
                        color = StatusNew.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, StatusNew.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = StatusNew, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${reviewProducts.size} ${strings.adminReview}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = StatusNew
                            )
                        }
                    }
                }
            }

            // Sub-tab selector
            val tabs = listOf(
                Triple(AdminSubTab.DASHBOARD, strings.adminDashboard, Icons.Outlined.BarChart),
                Triple(AdminSubTab.PRODUCTS, "${strings.adminProducts} (${products.size})", Icons.Outlined.RestaurantMenu),
                Triple(AdminSubTab.CATEGORIES, "${strings.adminCategories} (${categories.size})", Icons.Outlined.Category),
                Triple(AdminSubTab.REVIEW, "${strings.adminReview} (${reviewProducts.size})", Icons.Outlined.WarningAmber)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabs) { (tab, label, icon) ->
                    FilterChip(
                        selected = subTab == tab,
                        onClick = { subTab = tab },
                        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        label = { Text(label, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldContainer,
                            selectedLabelColor = BrightGold,
                            selectedLeadingIconColor = BrightGold
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            GoldDivider(modifier = Modifier.padding(top = 6.dp))

            when (subTab) {
                AdminSubTab.DASHBOARD -> DashboardContent(
                    dailyStats = dailyStats,
                    reviewCount = reviewProducts.size,
                    topProducts = topProducts,
                    strings = strings,
                    onJumpReview = { subTab = AdminSubTab.REVIEW }
                )

                AdminSubTab.PRODUCTS -> {
                    val filtered = remember(products, productSearch) {
                        val q = productSearch.trim()
                        if (q.isEmpty()) products
                        else products.filter {
                            it.nameFr.contains(q, ignoreCase = true) ||
                                (categoryNameById[it.categoryId]?.contains(q, ignoreCase = true) == true)
                        }
                    }
                    Column(modifier = Modifier.fillMaxSize()) {
                        OutlinedTextField(
                            value = productSearch,
                            onValueChange = { productSearch = it },
                            placeholder = { Text(strings.searchPlaceholder) },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = ImperialGold) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ImperialGold,
                                unfocusedBorderColor = HairlineBorder,
                                focusedContainerColor = CharcoalSurface,
                                unfocusedContainerColor = CharcoalSurface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filtered, key = { it.id }) { prod ->
                                AdminProductRow(
                                    product = prod,
                                    categoryName = categoryNameById[prod.categoryId] ?: "",
                                    strings = strings,
                                    onEdit = { editingProduct = prod },
                                    onToggleAvailability = { onToggleAvailability(prod) },
                                    onDelete = { onDeleteProduct(prod) }
                                )
                            }
                        }
                    }
                }

                AdminSubTab.CATEGORIES -> {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(categories, key = { it.id }) { cat ->
                            val count = products.count { it.categoryId == cat.id }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ElevatedCard,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    YanisushiAssetImage(
                                        imagePath = cat.heroImagePath,
                                        contentDescription = cat.nameFr,
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = cat.nameFr,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (cat.isVisible) BrightGold else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${cat.nameAr} • $count ${strings.itemsCount}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(onClick = { editingCategory = cat }) {
                                        Icon(Icons.Filled.Edit, contentDescription = strings.edit, tint = BrightGold)
                                    }
                                    IconButton(onClick = { onDeleteCategory(cat) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = strings.delete, tint = StatusCancelled)
                                    }
                                }
                            }
                        }
                    }
                }

                AdminSubTab.REVIEW -> {
                    if (reviewProducts.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = strings.reviewQueueEmpty,
                                style = MaterialTheme.typography.titleMedium,
                                color = StatusReady
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(reviewProducts, key = { it.id }) { prod ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = ElevatedCard,
                                    border = BorderStroke(1.dp, StatusNew.copy(alpha = 0.55f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            YanisushiAssetImage(
                                                imagePath = prod.imagePath,
                                                contentDescription = prod.nameFr,
                                                modifier = Modifier
                                                    .size(54.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = prod.nameFr,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = BrightGold
                                                )
                                                Text(
                                                    text = "${categoryNameById[prod.categoryId] ?: ""} • ${prod.priceMad} ${strings.currency}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        if (prod.reviewNote.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = StatusNew.copy(alpha = 0.14f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "⚠ ${prod.reviewNote}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = StatusNew,
                                                    modifier = Modifier.padding(8.dp)
                                                )
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { editingProduct = prod },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp),
                                                border = BorderStroke(1.dp, ImperialGold)
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp), tint = BrightGold)
                                                Spacer(Modifier.width(4.dp))
                                                Text(strings.edit, color = BrightGold)
                                            }
                                            Button(
                                                onClick = { onMarkReviewed(prod.id) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = StatusReady, contentColor = ObsidianBlack)
                                            ) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(strings.markVerified, fontWeight = FontWeight.Bold)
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

        if (subTab == AdminSubTab.PRODUCTS || subTab == AdminSubTab.CATEGORIES) {
            FloatingActionButton(
                onClick = {
                    if (subTab == AdminSubTab.PRODUCTS) showNewProductDialog = true
                    else showNewCategoryDialog = true
                },
                containerColor = ImperialGold,
                contentColor = ObsidianBlack,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp)
                    .testTag("admin_add_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = if (subTab == AdminSubTab.PRODUCTS) strings.addProduct else strings.addCategory)
            }
        }
    }
}

@Composable
private fun DashboardContent(
    dailyStats: DailyStats,
    reviewCount: Int,
    topProducts: List<TopProductStat>,
    strings: AppStrings,
    onJumpReview: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                GoldKpiCard(
                    label = strings.dailySales,
                    value = "${dailyStats.revenueMad} ${strings.currency}",
                    modifier = Modifier.weight(1f)
                )
                GoldKpiCard(
                    label = strings.ordersToday,
                    value = "${dailyStats.ordersCount}",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                GoldKpiCard(
                    label = strings.avgTicket,
                    value = "${dailyStats.averageTicketMad} ${strings.currency}",
                    modifier = Modifier.weight(1f)
                )
                GoldKpiCard(
                    label = strings.toReview,
                    value = "$reviewCount",
                    accent = if (reviewCount > 0) StatusNew else StatusReady,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (reviewCount > 0) {
            item {
                OutlinedButton(
                    onClick = onJumpReview,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    border = BorderStroke(1.dp, StatusNew.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = StatusNew, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("${strings.adminReview} ($reviewCount)", color = StatusNew, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.topProducts,
                style = MaterialTheme.typography.titleLarge,
                color = BrightGold
            )
        }

        if (topProducts.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ElevatedCard,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.noSalesYet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            val maxQty = topProducts.maxOf { it.totalQty }.coerceAtLeast(1)
            items(topProducts) { stat ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ElevatedCard,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stat.productName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${stat.totalQty}×  •  ${stat.totalRevenue} ${strings.currency}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = BrightGold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { stat.totalQty.toFloat() / maxQty.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = ImperialGold,
                            trackColor = CharcoalSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminProductRow(
    product: ProductEntity,
    categoryName: String,
    strings: AppStrings,
    onEdit: () -> Unit,
    onToggleAvailability: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ElevatedCard,
        border = BorderStroke(1.dp, if (product.needsReview) StatusNew.copy(alpha = 0.5f) else HairlineBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            YanisushiAssetImage(
                imagePath = product.imagePath,
                contentDescription = product.nameFr,
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.nameFr,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (product.isAvailable) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$categoryName • ${product.priceMad} ${strings.currency}${if (!product.isAvailable) " (${strings.hidden})" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (product.isAvailable) BrightGold else StatusCancelled,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onToggleAvailability) {
                Icon(
                    imageVector = if (product.isAvailable) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                    contentDescription = if (product.isAvailable) strings.available else strings.hidden,
                    tint = if (product.isAvailable) StatusReady else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = strings.edit, tint = BrightGold)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = strings.delete, tint = StatusCancelled.copy(alpha = 0.85f))
            }
        }
    }
}
