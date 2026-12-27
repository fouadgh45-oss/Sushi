package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.OrderWithItems
import com.example.data.model.OrderStatus
import com.example.data.model.OrderType
import com.example.ui.components.GoldDivider
import com.example.ui.components.OrderStatusPill
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.StatusCancelled
import com.example.ui.theme.WhatsAppGreen
import com.example.util.AppStrings
import com.example.util.InvoiceHelper
import com.example.util.label

@Composable
fun OrdersHistoryScreen(
    orders: List<OrderWithItems>,
    strings: AppStrings,
    onOpenInvoice: (OrderWithItems) -> Unit,
    onCancelOrder: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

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
                text = strings.ordersHistoryTitle,
                style = MaterialTheme.typography.headlineLarge,
                color = BrightGold
            )
            Text(
                text = "${orders.size}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        GoldDivider()

        if (orders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ReceiptLong,
                        contentDescription = null,
                        tint = ImperialGold.copy(alpha = 0.4f),
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = strings.noOrdersYet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(orders, key = { it.order.id }) { item ->
                    val o = item.order
                    val status = runCatching { OrderStatus.valueOf(o.status) }.getOrDefault(OrderStatus.NOUVEAU)
                    val type = runCatching { OrderType.valueOf(o.orderType) }.getOrDefault(OrderType.SUR_PLACE)
                    val summary = item.items.joinToString(" • ") { "${it.quantity}× ${it.productName}" }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenInvoice(item) },
                        shape = RoundedCornerShape(16.dp),
                        color = ElevatedCard,
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = o.orderNumber,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = BrightGold
                                    )
                                    Text(
                                        text = "${InvoiceHelper.formatDateTime(o.createdAtMillis)}  •  ${type.label(strings)}${if (o.tableNumber.isNotBlank()) " T${o.tableNumber}" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OrderStatusPill(status = status, strings = strings)
                            }

                            Text(
                                text = summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${o.totalMad} ${strings.currency}",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = BrightGold
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { InvoiceHelper.printInvoice(context, item, strings) }) {
                                        Icon(Icons.Filled.Print, contentDescription = strings.printInvoice, tint = BrightGold)
                                    }
                                    IconButton(onClick = { InvoiceHelper.shareViaWhatsApp(context, item, strings) }) {
                                        Icon(Icons.Filled.Share, contentDescription = strings.shareWhatsApp, tint = WhatsAppGreen)
                                    }
                                    if (status != OrderStatus.ANNULE && status != OrderStatus.LIVRE) {
                                        IconButton(onClick = { onCancelOrder(o.id) }) {
                                            Icon(Icons.Outlined.Cancel, contentDescription = strings.cancelOrder, tint = StatusCancelled)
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
}
