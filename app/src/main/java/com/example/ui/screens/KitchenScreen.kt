package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.OrderWithItems
import com.example.data.model.OrderStatus
import com.example.data.model.OrderType
import com.example.ui.components.GoldDivider
import com.example.ui.components.OrderStatusPill
import com.example.ui.components.accentColor
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.StatusNew
import com.example.ui.theme.StatusPreparing
import com.example.ui.theme.StatusReady
import com.example.util.AppStrings
import com.example.util.InvoiceHelper
import com.example.util.label

@Composable
fun KitchenScreen(
    orders: List<OrderWithItems>,
    strings: AppStrings,
    onUpdateStatus: (Long, OrderStatus) -> Unit,
    onOpenInvoice: (OrderWithItems) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf<OrderStatus?>(null) }

    val kitchenOrders = remember(orders, selectedFilter) {
        orders.filter { it.order.status != OrderStatus.ANNULE.name }
            .filter { selectedFilter == null || it.order.status == selectedFilter!!.name }
    }

    val statusTabs = listOf(
        null to strings.allStatuses,
        OrderStatus.NOUVEAU to strings.statusNew,
        OrderStatus.EN_PREPARATION to strings.statusPreparing,
        OrderStatus.PRET to strings.statusReady,
        OrderStatus.LIVRE to strings.statusDelivered
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = strings.kitchenTitle,
                style = MaterialTheme.typography.headlineLarge,
                color = BrightGold
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = GoldContainer,
                border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "${orders.count { it.order.status == OrderStatus.NOUVEAU.name || it.order.status == OrderStatus.EN_PREPARATION.name }}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = BrightGold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(statusTabs) { (status, label) ->
                val count = if (status == null) {
                    orders.count { it.order.status != OrderStatus.ANNULE.name }
                } else {
                    orders.count { it.order.status == status.name }
                }
                FilterChip(
                    selected = selectedFilter == status,
                    onClick = { selectedFilter = status },
                    label = { Text("$label ($count)", fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldContainer,
                        selectedLabelColor = BrightGold
                    ),
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        GoldDivider(modifier = Modifier.padding(top = 6.dp))

        if (kitchenOrders.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = ImperialGold.copy(alpha = 0.4f),
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = strings.kitchenEmpty,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 310.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(kitchenOrders, key = { it.order.id }) { orderWithItems ->
                    KitchenOrderCard(
                        orderWithItems = orderWithItems,
                        strings = strings,
                        onUpdateStatus = { newStatus -> onUpdateStatus(orderWithItems.order.id, newStatus) },
                        onOpenInvoice = { onOpenInvoice(orderWithItems) }
                    )
                }
            }
        }
    }
}

@Composable
private fun KitchenOrderCard(
    orderWithItems: OrderWithItems,
    strings: AppStrings,
    onUpdateStatus: (OrderStatus) -> Unit,
    onOpenInvoice: () -> Unit
) {
    val o = orderWithItems.order
    val status = runCatching { OrderStatus.valueOf(o.status) }.getOrDefault(OrderStatus.NOUVEAU)
    val type = runCatching { OrderType.valueOf(o.orderType) }.getOrDefault(OrderType.SUR_PLACE)
    val accent = status.accentColor()

    val typeIcon = when (type) {
        OrderType.SUR_PLACE -> Icons.Filled.Restaurant
        OrderType.A_EMPORTER -> Icons.Filled.ShoppingBag
        OrderType.LIVRAISON -> Icons.Filled.DeliveryDining
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ElevatedCard,
        border = BorderStroke(1.3.dp, accent.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = o.orderNumber,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = BrightGold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(typeIcon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        Text(
                            text = "${type.label(strings)}${if (o.tableNumber.isNotBlank()) " • T${o.tableNumber}" else ""}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        Text(
                            text = InvoiceHelper.formatTime(o.createdAtMillis),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                OrderStatusPill(status = status, strings = strings)
            }

            HorizontalDivider(color = HairlineBorder)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                orderWithItems.items.forEach { item ->
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = GoldContainer
                            ) {
                                Text(
                                    text = "${item.quantity}×",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = BrightGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = item.productName,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (item.note.isNotBlank()) {
                            Text(
                                text = "⚠ ${item.note}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = StatusNew,
                                modifier = Modifier.padding(start = 42.dp, top = 2.dp)
                            )
                        }
                    }
                }
            }

            if (o.generalNote.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StatusNew.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, StatusNew.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Note: ${o.generalNote}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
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
                    onClick = onOpenInvoice,
                    modifier = Modifier.height(48.dp),
                    border = BorderStroke(1.dp, HairlineBorder),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.ReceiptLong, contentDescription = strings.viewInvoice, tint = BrightGold, modifier = Modifier.size(18.dp))
                }

                when (status) {
                    OrderStatus.NOUVEAU -> {
                        Button(
                            onClick = { onUpdateStatus(OrderStatus.EN_PREPARATION) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("kitchen_start_${o.id}"),
                            colors = ButtonDefaults.buttonColors(containerColor = StatusPreparing, contentColor = ObsidianBlack),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.startPreparing, fontWeight = FontWeight.Bold)
                        }
                    }
                    OrderStatus.EN_PREPARATION -> {
                        Button(
                            onClick = { onUpdateStatus(OrderStatus.PRET) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("kitchen_ready_${o.id}"),
                            colors = ButtonDefaults.buttonColors(containerColor = StatusReady, contentColor = ObsidianBlack),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.markReady, fontWeight = FontWeight.Bold)
                        }
                    }
                    OrderStatus.PRET -> {
                        Button(
                            onClick = { onUpdateStatus(OrderStatus.LIVRE) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("kitchen_deliver_${o.id}"),
                            colors = ButtonDefaults.buttonColors(containerColor = ImperialGold, contentColor = ObsidianBlack),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.markDelivered, fontWeight = FontWeight.Bold)
                        }
                    }
                    else -> {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
