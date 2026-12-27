package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppLanguage
import com.example.data.model.AppTab
import com.example.data.model.OrderStatus
import com.example.ui.components.InvoiceDialog
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.KitchenScreen
import com.example.ui.screens.OrdersHistoryScreen
import com.example.ui.screens.PosScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.YanisushiTheme
import com.example.util.stringsFor
import com.example.viewmodel.PosViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YanisushiPosRoot()
        }
    }
}

@Composable
private fun YanisushiPosRoot(viewModel: PosViewModel = viewModel()) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val reviewProducts by viewModel.reviewProducts.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val topProducts by viewModel.topProducts.collectAsStateWithLifecycle()
    val dailyStats by viewModel.dailyStats.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val cart by viewModel.cart.collectAsStateWithLifecycle()
    val orderType by viewModel.orderType.collectAsStateWithLifecycle()
    val tableNumber by viewModel.tableNumber.collectAsStateWithLifecycle()
    val customerName by viewModel.customerName.collectAsStateWithLifecycle()
    val customerPhone by viewModel.customerPhone.collectAsStateWithLifecycle()
    val generalNote by viewModel.generalNote.collectAsStateWithLifecycle()
    val activeInvoice by viewModel.activeInvoice.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AppTab.POS) }
    val strings = remember(language) { stringsFor(language) }
    val layoutDirection = if (language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    if (currentTab != AppTab.POS) {
        BackHandler { currentTab = AppTab.POS }
    }

    val pendingKitchenCount = remember(orders) {
        orders.count { it.order.status == OrderStatus.NOUVEAU.name || it.order.status == OrderStatus.EN_PREPARATION.name }
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        YanisushiTheme(isArabic = language == AppLanguage.AR) {
            activeInvoice?.let { invoice ->
                InvoiceDialog(
                    orderWithItems = invoice,
                    strings = strings,
                    onDismiss = viewModel::dismissInvoice
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack)
            ) {
                val useRail = maxWidth >= 820.dp

                val navItems = listOf(
                    Triple(AppTab.POS, strings.navPos, Icons.Filled.PointOfSale to Icons.Outlined.PointOfSale),
                    Triple(AppTab.KITCHEN, strings.navKitchen, Icons.Filled.LocalFireDepartment to Icons.Outlined.LocalFireDepartment),
                    Triple(AppTab.ORDERS, strings.navOrders, Icons.Filled.ReceiptLong to Icons.Outlined.ReceiptLong),
                    Triple(AppTab.ADMIN, strings.navAdmin, Icons.Filled.AdminPanelSettings to Icons.Outlined.AdminPanelSettings),
                    Triple(AppTab.SETTINGS, strings.navSettings, Icons.Filled.Settings to Icons.Outlined.Settings)
                )

                val mainContent: @Composable (Modifier) -> Unit = { contentModifier ->
                    when (currentTab) {
                        AppTab.POS -> PosScreen(
                            categories = categories,
                            products = products,
                            selectedCategoryId = selectedCategoryId,
                            searchQuery = searchQuery,
                            cart = cart,
                            orderType = orderType,
                            tableNumber = tableNumber,
                            customerName = customerName,
                            customerPhone = customerPhone,
                            generalNote = generalNote,
                            language = language,
                            strings = strings,
                            onSelectCategory = viewModel::selectCategory,
                            onSearchChange = viewModel::updateSearch,
                            onAddProduct = viewModel::addProductToCart,
                            onSelectOrderType = viewModel::setOrderType,
                            onTableChange = viewModel::setTableNumber,
                            onCustomerNameChange = viewModel::setCustomerName,
                            onCustomerPhoneChange = viewModel::setCustomerPhone,
                            onGeneralNoteChange = viewModel::setGeneralNote,
                            onIncrementCart = viewModel::incrementCartLine,
                            onDecrementCart = viewModel::decrementCartLine,
                            onRemoveCart = viewModel::removeCartLine,
                            onSaveCartNote = viewModel::updateCartLineNote,
                            onClearCart = viewModel::clearCart,
                            onConfirmOrder = {
                                viewModel.confirmOrder(successToast = strings.orderConfirmedToast)
                            },
                            modifier = contentModifier
                        )

                        AppTab.KITCHEN -> KitchenScreen(
                            orders = orders,
                            strings = strings,
                            onUpdateStatus = viewModel::updateOrderStatus,
                            onOpenInvoice = viewModel::openInvoice,
                            modifier = contentModifier
                        )

                        AppTab.ORDERS -> OrdersHistoryScreen(
                            orders = orders,
                            strings = strings,
                            onOpenInvoice = viewModel::openInvoice,
                            onCancelOrder = { id -> viewModel.updateOrderStatus(id, OrderStatus.ANNULE) },
                            modifier = contentModifier
                        )

                        AppTab.ADMIN -> AdminScreen(
                            categories = categories,
                            products = products,
                            reviewProducts = reviewProducts,
                            dailyStats = dailyStats,
                            topProducts = topProducts,
                            strings = strings,
                            onSaveProduct = viewModel::saveProduct,
                            onDeleteProduct = viewModel::deleteProduct,
                            onToggleAvailability = viewModel::toggleProductAvailability,
                            onMarkReviewed = viewModel::markReviewed,
                            onSaveCategory = viewModel::saveCategory,
                            onDeleteCategory = viewModel::deleteCategory,
                            onImportImage = viewModel::importPickedImage,
                            modifier = contentModifier
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            language = language,
                            totalCategories = categories.size,
                            totalProducts = products.size,
                            totalOrders = orders.size,
                            strings = strings,
                            onSelectLanguage = viewModel::setLanguage,
                            onExportBackup = viewModel::buildBackupJson,
                            modifier = contentModifier
                        )
                    }
                }

                Scaffold(
                    containerColor = ObsidianBlack,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = GoldContainer,
                                contentColor = BrightGold
                            )
                        }
                    },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = CharcoalSurface,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                navItems.forEach { (tab, label, icons) ->
                                    val selected = currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            val iconVector = if (selected) icons.first else icons.second
                                            if (tab == AppTab.KITCHEN && pendingKitchenCount > 0) {
                                                BadgedBox(badge = { Badge(containerColor = ImperialGold, contentColor = ObsidianBlack) { Text("$pendingKitchenCount") } }) {
                                                    Icon(iconVector, contentDescription = label)
                                                }
                                            } else if (tab == AppTab.ADMIN && reviewProducts.isNotEmpty()) {
                                                BadgedBox(badge = { Badge(containerColor = MaterialTheme.colorScheme.tertiary) { Text("${reviewProducts.size}") } }) {
                                                    Icon(iconVector, contentDescription = label)
                                                }
                                            } else {
                                                Icon(iconVector, contentDescription = label)
                                            }
                                        },
                                        label = { Text(label, maxLines = 1) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = BrightGold,
                                            selectedTextColor = BrightGold,
                                            indicatorColor = GoldContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    if (useRail) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            NavigationRail(
                                containerColor = CharcoalSurface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                navItems.forEach { (tab, label, icons) ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            val iconVector = if (selected) icons.first else icons.second
                                            if (tab == AppTab.KITCHEN && pendingKitchenCount > 0) {
                                                BadgedBox(badge = { Badge(containerColor = ImperialGold, contentColor = ObsidianBlack) { Text("$pendingKitchenCount") } }) {
                                                    Icon(iconVector, contentDescription = label)
                                                }
                                            } else if (tab == AppTab.ADMIN && reviewProducts.isNotEmpty()) {
                                                BadgedBox(badge = { Badge(containerColor = MaterialTheme.colorScheme.tertiary) { Text("${reviewProducts.size}") } }) {
                                                    Icon(iconVector, contentDescription = label)
                                                }
                                            } else {
                                                Icon(iconVector, contentDescription = label)
                                            }
                                        },
                                        label = { Text(label, maxLines = 1) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = BrightGold,
                                            selectedTextColor = BrightGold,
                                            indicatorColor = GoldContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier
                                            .padding(vertical = 4.dp)
                                            .testTag("rail_${tab.name.lowercase()}")
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                mainContent(Modifier.fillMaxSize())
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            mainContent(Modifier.fillMaxSize())
                        }
                    }
                }
            }
        }
    }
}
