package com.example.ui.components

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CartLine
import com.example.data.model.OrderType
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.StatusCancelled
import com.example.util.AppStrings
import com.example.util.label

@Composable
fun CartPanel(
    cart: List<CartLine>,
    orderType: OrderType,
    tableNumber: String,
    customerName: String,
    customerPhone: String,
    generalNote: String,
    strings: AppStrings,
    onSelectOrderType: (OrderType) -> Unit,
    onTableChange: (String) -> Unit,
    onCustomerNameChange: (String) -> Unit,
    onCustomerPhoneChange: (String) -> Unit,
    onGeneralNoteChange: (String) -> Unit,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    onRemove: (String) -> Unit,
    onSaveNote: (String, String) -> Unit,
    onClearCart: () -> Unit,
    onConfirmOrder: () -> Unit,
    onCloseSheet: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var editingLine by remember { mutableStateOf<CartLine?>(null) }
    val totalMad = remember(cart) { cart.sumOf { it.lineTotalMad } }
    val totalCount = remember(cart) { cart.sumOf { it.quantity } }

    editingLine?.let { line ->
        ItemNoteDialog(
            productName = line.product.nameFr,
            initialNote = line.note,
            strings = strings,
            onDismiss = { editingLine = null },
            onSave = { newNote ->
                onSaveNote(line.key, newNote)
                editingLine = null
            }
        )
    }

    Surface(
        modifier = modifier,
        color = CharcoalSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        shape = if (onCloseSheet != null) RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp) else RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ShoppingCart,
                        contentDescription = null,
                        tint = ImperialGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = strings.cartTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = BrightGold
                    )
                    if (totalCount > 0) {
                        Surface(
                            shape = CircleShape,
                            color = ImperialGold
                        ) {
                            Text(
                                text = "$totalCount",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = ObsidianBlack,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (cart.isNotEmpty()) {
                        IconButton(
                            onClick = onClearCart,
                            modifier = Modifier.testTag("clear_cart_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteSweep,
                                contentDescription = strings.clearCart,
                                tint = StatusCancelled
                            )
                        }
                    }
                    if (onCloseSheet != null) {
                        IconButton(onClick = onCloseSheet) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = strings.close,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            GoldDivider()

            // Service Type Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OrderType.entries.forEach { type ->
                    val selected = orderType == type
                    val icon = when (type) {
                        OrderType.SUR_PLACE -> Icons.Filled.Restaurant
                        OrderType.A_EMPORTER -> Icons.Filled.ShoppingBag
                        OrderType.LIVRAISON -> Icons.Filled.DeliveryDining
                    }
                    Surface(
                        onClick = { onSelectOrderType(type) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("order_type_${type.name.lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) GoldContainer else ElevatedCard,
                        border = BorderStroke(
                            1.dp,
                            if (selected) ImperialGold else HairlineBorder
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 4.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) BrightGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = type.label(strings),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) BrightGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Items & customer fields
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (cart.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ReceiptLong,
                                contentDescription = null,
                                tint = ImperialGold.copy(alpha = 0.35f),
                                modifier = Modifier.size(54.dp)
                            )
                            Text(
                                text = strings.cartEmptyTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.cartEmptySubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(cart, key = { it.key }) { line ->
                        CartItemRow(
                            line = line,
                            strings = strings,
                            onIncrement = { onIncrement(line.key) },
                            onDecrement = { onDecrement(line.key) },
                            onRemove = { onRemove(line.key) },
                            onEditNote = { editingLine = line }
                        )
                    }

                    item {
                        Spacer(Modifier.height(4.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (orderType == OrderType.SUR_PLACE) {
                                OutlinedTextField(
                                    value = tableNumber,
                                    onValueChange = onTableChange,
                                    label = { Text(strings.tableNumber) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("table_number_input"),
                                    colors = posFieldColors()
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = customerName,
                                    onValueChange = onCustomerNameChange,
                                    label = { Text(strings.customerName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    colors = posFieldColors()
                                )
                                OutlinedTextField(
                                    value = customerPhone,
                                    onValueChange = onCustomerPhoneChange,
                                    label = { Text(strings.customerPhone, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.weight(1f),
                                    colors = posFieldColors()
                                )
                            }
                            OutlinedTextField(
                                value = generalNote,
                                onValueChange = onGeneralNoteChange,
                                label = { Text(strings.generalNoteHint) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                colors = posFieldColors()
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }

            // Footer Total + Action Buttons
            Surface(
                color = ObsidianBlack,
                border = BorderStroke(1.dp, HairlineBorder)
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
                                text = strings.total,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$totalCount ${strings.itemsCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "$totalMad ${strings.currency}",
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                            color = BrightGold,
                            modifier = Modifier.testTag("cart_total_text")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onClearCart,
                            enabled = cart.isNotEmpty(),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("cancel_order_button"),
                            border = BorderStroke(1.dp, if (cart.isNotEmpty()) StatusCancelled.copy(alpha = 0.6f) else HairlineBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusCancelled),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(strings.cancelOrder, maxLines = 1)
                        }
                        Button(
                            onClick = onConfirmOrder,
                            enabled = cart.isNotEmpty(),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("confirm_order_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ImperialGold,
                                contentColor = ObsidianBlack,
                                disabledContainerColor = ElevatedCard,
                                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.confirmOrder,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    line: CartLine,
    strings: AppStrings,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
    onEditNote: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ElevatedCard,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                YanisushiAssetImage(
                    imagePath = line.product.imagePath,
                    contentDescription = line.product.nameFr,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = line.product.nameFr,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${line.product.priceMad} ${strings.currency} × ${line.quantity}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (line.note.isNotBlank()) {
                        Text(
                            text = "↳ ${line.note}",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightGold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(
                    text = "${line.lineTotalMad} ${strings.currency}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = BrightGold
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEditNote) {
                        Icon(
                            imageVector = Icons.Filled.EditNote,
                            contentDescription = strings.itemNoteTitle,
                            tint = if (line.note.isNotBlank()) BrightGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onRemove) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = strings.delete,
                            tint = StatusCancelled.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(CharcoalSurface, RoundedCornerShape(12.dp))
                ) {
                    IconButton(onClick = onDecrement) {
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = "-",
                            tint = BrightGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "${line.quantity}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    IconButton(onClick = onIncrement) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "+",
                            tint = BrightGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun posFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ImperialGold,
    unfocusedBorderColor = HairlineBorder,
    focusedLabelColor = BrightGold,
    cursorColor = ImperialGold
)
