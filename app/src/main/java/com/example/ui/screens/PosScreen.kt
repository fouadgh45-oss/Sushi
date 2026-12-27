package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CartLine
import com.example.data.local.CategoryEntity
import com.example.data.local.ProductEntity
import com.example.data.model.AppLanguage
import com.example.data.model.OrderType
import com.example.ui.components.CartPanel
import com.example.ui.components.GoldDivider
import com.example.ui.components.YanisushiAssetImage
import com.example.ui.components.YanisushiLogoHeader
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.StatusNew
import com.example.util.AppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(
    categories: List<CategoryEntity>,
    products: List<ProductEntity>,
    selectedCategoryId: Long?,
    searchQuery: String,
    cart: List<CartLine>,
    orderType: OrderType,
    tableNumber: String,
    customerName: String,
    customerPhone: String,
    generalNote: String,
    language: AppLanguage,
    strings: AppStrings,
    onSelectCategory: (Long?) -> Unit,
    onSearchChange: (String) -> Unit,
    onAddProduct: (ProductEntity) -> Unit,
    onSelectOrderType: (OrderType) -> Unit,
    onTableChange: (String) -> Unit,
    onCustomerNameChange: (String) -> Unit,
    onCustomerPhoneChange: (String) -> Unit,
    onGeneralNoteChange: (String) -> Unit,
    onIncrementCart: (String) -> Unit,
    onDecrementCart: (String) -> Unit,
    onRemoveCart: (String) -> Unit,
    onSaveCartNote: (String, String) -> Unit,
    onClearCart: () -> Unit,
    onConfirmOrder: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCartSheet by remember { mutableStateOf(false) }

    val visibleCategories = remember(categories) {
        categories.filter { it.isVisible }
    }

    val filteredProducts by remember(products, visibleCategories, selectedCategoryId, searchQuery) {
        derivedStateOf {
            val allowedCatIds = visibleCategories.map { it.id }.toSet()
            val q = searchQuery.trim()
            products.filter { p ->
                p.isAvailable &&
                    p.categoryId in allowedCatIds &&
                    (selectedCategoryId == null || p.categoryId == selectedCategoryId) &&
                    (q.isEmpty() ||
                        p.nameFr.contains(q, ignoreCase = true) ||
                        p.nameAr.contains(q, ignoreCase = true) ||
                        p.descriptionFr.contains(q, ignoreCase = true))
            }
        }
    }

    val qtyByProductId by remember(cart) {
        derivedStateOf {
            cart.groupBy { it.product.id }.mapValues { entry -> entry.value.sumOf { it.quantity } }
        }
    }
    val cartTotal by remember(cart) { derivedStateOf { cart.sumOf { it.lineTotalMad } } }
    val cartCount by remember(cart) { derivedStateOf { cart.sumOf { it.quantity } } }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val availableWidth = maxWidth
        val isWide = availableWidth >= 820.dp

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isWide) 12.dp else 0.dp),
            horizontalArrangement = Arrangement.spacedBy(if (isWide) 12.dp else 0.dp)
        ) {
            // LEFT / MAIN ZONE: Header + Search + Categories + Products Grid
            Column(
                modifier = Modifier
                    .weight(if (isWide) 0.64f else 1f)
                    .fillMaxHeight()
            ) {
                // Brand Header + Search Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    YanisushiLogoHeader(
                        subtitle = if (language == AppLanguage.AR) "يانيسوشي • بنجرير" else "Benguerir • Eat Clean, Roll Fresh",
                        logoSize = 42.dp
                    )
                    if (isWide) {
                        Spacer(Modifier.width(8.dp))
                        SearchBar(
                            query = searchQuery,
                            placeholder = strings.searchPlaceholder,
                            onQueryChange = onSearchChange,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (!isWide) {
                    SearchBar(
                        query = searchQuery,
                        placeholder = strings.searchPlaceholder,
                        onQueryChange = onSearchChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 2.dp)
                    )
                }

                // Category Horizontal Strip
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "all_cats") {
                        CategoryChipCard(
                            title = strings.allCategories,
                            count = products.count { it.isAvailable },
                            imagePath = "asset:menu/yanisushi_logo.jpg",
                            selected = selectedCategoryId == null,
                            onClick = { onSelectCategory(null) },
                            modifier = Modifier.testTag("category_chip_all")
                        )
                    }
                    items(visibleCategories, key = { it.id }) { cat ->
                        val catCount = products.count { it.categoryId == cat.id && it.isAvailable }
                        val label = if (language == AppLanguage.AR && cat.nameAr.isNotBlank()) cat.nameAr else cat.nameFr
                        CategoryChipCard(
                            title = label,
                            count = catCount,
                            imagePath = cat.heroImagePath,
                            selected = selectedCategoryId == cat.id,
                            onClick = { onSelectCategory(cat.id) },
                            modifier = Modifier.testTag("category_chip_${cat.slug}")
                        )
                    }
                }

                GoldDivider()

                // Active category subtitle / count strip
                val activeCategory = visibleCategories.firstOrNull { it.id == selectedCategoryId }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when {
                            activeCategory != null -> {
                                val title = if (language == AppLanguage.AR && activeCategory.nameAr.isNotBlank()) activeCategory.nameAr else activeCategory.nameFr
                                if (activeCategory.subtitleFr.isNotBlank()) "$title  •  ${activeCategory.subtitleFr}" else title
                            }
                            else -> strings.allCategories
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = BrightGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${filteredProducts.size}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Products Grid
                if (filteredProducts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RestaurantMenu,
                                contentDescription = null,
                                tint = ImperialGold.copy(alpha = 0.4f),
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = strings.noSearchResults,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    val columns = when {
                        isWide && availableWidth >= 1150.dp -> 4
                        isWide -> 3
                        availableWidth >= 560.dp -> 3
                        else -> 2
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            start = 14.dp,
                            end = 14.dp,
                            top = 4.dp,
                            bottom = if (!isWide && cartCount > 0) 92.dp else 18.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredProducts, key = { it.id }) { product ->
                            ProductPosCard(
                                product = product,
                                qtyInCart = qtyByProductId[product.id] ?: 0,
                                language = language,
                                strings = strings,
                                onAdd = { onAddProduct(product) }
                            )
                        }
                    }
                }
            }

            // RIGHT ZONE (Tablets / Wide screens): Always-visible Cart Panel
            if (isWide) {
                CartPanel(
                    cart = cart,
                    orderType = orderType,
                    tableNumber = tableNumber,
                    customerName = customerName,
                    customerPhone = customerPhone,
                    generalNote = generalNote,
                    strings = strings,
                    onSelectOrderType = onSelectOrderType,
                    onTableChange = onTableChange,
                    onCustomerNameChange = onCustomerNameChange,
                    onCustomerPhoneChange = onCustomerPhoneChange,
                    onGeneralNoteChange = onGeneralNoteChange,
                    onIncrement = onIncrementCart,
                    onDecrement = onDecrementCart,
                    onRemove = onRemoveCart,
                    onSaveNote = onSaveCartNote,
                    onClearCart = onClearCart,
                    onConfirmOrder = onConfirmOrder,
                    modifier = Modifier
                        .weight(0.36f)
                        .fillMaxHeight()
                        .padding(vertical = 8.dp)
                )
            }
        }

        // PHONE Floating Sticky Cart Bar
        if (!isWide) {
            AnimatedVisibility(
                visible = cartCount > 0,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Surface(
                    onClick = { showCartSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .testTag("open_cart_bar"),
                    shape = RoundedCornerShape(18.dp),
                    color = ImperialGold,
                    shadowElevation = 10.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(ObsidianBlack, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$cartCount",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = BrightGold
                                )
                            }
                            Text(
                                text = strings.viewCart,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = ObsidianBlack
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "$cartTotal ${strings.currency}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = ObsidianBlack
                            )
                            Icon(
                                imageVector = Icons.Filled.ShoppingBag,
                                contentDescription = null,
                                tint = ObsidianBlack,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCartSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCartSheet = false },
            sheetState = sheetState,
            containerColor = CharcoalSurface,
            dragHandle = null
        ) {
            CartPanel(
                cart = cart,
                orderType = orderType,
                tableNumber = tableNumber,
                customerName = customerName,
                customerPhone = customerPhone,
                generalNote = generalNote,
                strings = strings,
                onSelectOrderType = onSelectOrderType,
                onTableChange = onTableChange,
                onCustomerNameChange = onCustomerNameChange,
                onCustomerPhoneChange = onCustomerPhoneChange,
                onGeneralNoteChange = onGeneralNoteChange,
                onIncrement = onIncrementCart,
                onDecrement = onDecrementCart,
                onRemove = onRemoveCart,
                onSaveNote = onSaveCartNote,
                onClearCart = onClearCart,
                onConfirmOrder = {
                    onConfirmOrder()
                    showCartSheet = false
                },
                onCloseSheet = { showCartSheet = false },
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.88f)
            )
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = placeholder,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = ImperialGold
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ImperialGold,
            unfocusedBorderColor = HairlineBorder,
            focusedContainerColor = CharcoalSurface,
            unfocusedContainerColor = CharcoalSurface,
            cursorColor = ImperialGold
        ),
        modifier = modifier.testTag("pos_search_input")
    )
}

@Composable
private fun CategoryChipCard(
    title: String,
    count: Int,
    imagePath: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) GoldContainer else ElevatedCard,
        border = BorderStroke(if (selected) 1.4.dp else 1.dp, if (selected) ImperialGold else HairlineBorder)
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            YanisushiAssetImage(
                imagePath = imagePath,
                contentDescription = title,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) BrightGold else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) ImperialGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ProductPosCard(
    product: ProductEntity,
    qtyInCart: Int,
    language: AppLanguage,
    strings: AppStrings,
    onAdd: () -> Unit
) {
    val displayName = if (language == AppLanguage.AR && product.nameAr.isNotBlank()) product.nameAr else product.nameFr

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAdd)
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(16.dp),
        color = ElevatedCard,
        border = BorderStroke(
            width = if (qtyInCart > 0) 1.5.dp else 1.dp,
            color = if (qtyInCart > 0) ImperialGold else HairlineBorder
        )
    ) {
        Column {
            // Original Food Photo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.18f)
                    .background(ObsidianBlack)
            ) {
                YanisushiAssetImage(
                    imagePath = product.imagePath,
                    contentDescription = displayName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Subtle bottom gradient vignette
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.85f))
                            )
                        )
                )

                // Portion badge (top-start)
                if (product.portionLabel.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ObsidianBlack.copy(alpha = 0.82f),
                        border = BorderStroke(0.8.dp, ImperialGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = product.portionLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = BrightGold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Review warning icon (top-end if flagged and not in cart)
                if (qtyInCart > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(28.dp)
                            .background(ImperialGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$qtyInCart",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianBlack
                        )
                    }
                } else if (product.needsReview) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .background(ObsidianBlack.copy(alpha = 0.82f), CircleShape)
                            .padding(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = strings.needsReviewBadge,
                            tint = StatusNew,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Text Info + Price + Quick Add
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 1
                )
                if (product.descriptionFr.isNotBlank()) {
                    Text(
                        text = product.descriptionFr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${product.priceMad} ${strings.currency}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = BrightGold
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ImperialGold
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = strings.add,
                            tint = ObsidianBlack,
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
