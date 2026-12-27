package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.CategoryEntity
import com.example.data.local.ProductEntity
import com.example.ui.components.YanisushiAssetImage
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBlack
import com.example.util.AppStrings
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductEditorDialog(
    initial: ProductEntity?,
    categories: List<CategoryEntity>,
    strings: AppStrings,
    onImportImage: suspend (Uri) -> String?,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    val scope = rememberCoroutineScope()
    var nameFr by remember(initial) { mutableStateOf(initial?.nameFr ?: "") }
    var nameAr by remember(initial) { mutableStateOf(initial?.nameAr ?: "") }
    var priceText by remember(initial) { mutableStateOf(initial?.priceMad?.toString() ?: "") }
    var desc by remember(initial) { mutableStateOf(initial?.descriptionFr ?: "") }
    var portion by remember(initial) { mutableStateOf(initial?.portionLabel ?: "") }
    var imagePath by remember(initial) {
        mutableStateOf(initial?.imagePath ?: categories.firstOrNull()?.heroImagePath ?: "asset:menu/yanisushi_logo.jpg")
    }
    var isAvailable by remember(initial) { mutableStateOf(initial?.isAvailable ?: true) }
    var selectedCatId by remember(initial, categories) {
        mutableStateOf(initial?.categoryId ?: categories.firstOrNull()?.id ?: 0L)
    }
    var catMenuExpanded by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = onImportImage(uri)
                if (saved != null) imagePath = saved
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(22.dp),
            color = ElevatedCard,
            border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (initial == null) strings.addProduct else strings.editProduct,
                        style = MaterialTheme.typography.titleLarge,
                        color = BrightGold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = strings.close)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        YanisushiAssetImage(
                            imagePath = imagePath,
                            contentDescription = nameFr,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.height(48.dp),
                            border = BorderStroke(1.dp, ImperialGold)
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.pickImage, color = BrightGold)
                        }
                    }

                    OutlinedTextField(
                        value = nameFr,
                        onValueChange = { nameFr = it },
                        label = { Text(strings.productNameFr) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = adminFieldColors()
                    )
                    OutlinedTextField(
                        value = nameAr,
                        onValueChange = { nameAr = it },
                        label = { Text(strings.productNameAr) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = adminFieldColors()
                    )

                    val selectedCatName = categories.firstOrNull { it.id == selectedCatId }?.nameFr ?: ""
                    ExposedDropdownMenuBox(
                        expanded = catMenuExpanded,
                        onExpandedChange = { catMenuExpanded = !catMenuExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCatName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(strings.categoryLabel) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catMenuExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            colors = adminFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded = catMenuExpanded,
                            onDismissRequest = { catMenuExpanded = false }
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.nameFr) },
                                    onClick = {
                                        selectedCatId = cat.id
                                        catMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                            label = { Text(strings.priceMad) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = adminFieldColors()
                        )
                        OutlinedTextField(
                            value = portion,
                            onValueChange = { portion = it },
                            label = { Text(strings.portionLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = adminFieldColors()
                        )
                    }

                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text(strings.descriptionLabel) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        colors = adminFieldColors()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isAvailable) strings.available else strings.hidden,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isAvailable) BrightGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Switch(
                            checked = isAvailable,
                            onCheckedChange = { isAvailable = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = ImperialGold)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(strings.cancel, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val parsedPrice = priceText.toIntOrNull() ?: 0
                            if (nameFr.isNotBlank() && parsedPrice > 0 && selectedCatId > 0L) {
                                onSave(
                                    (initial ?: ProductEntity(categoryId = selectedCatId, nameFr = nameFr, priceMad = parsedPrice)).copy(
                                        categoryId = selectedCatId,
                                        nameFr = nameFr.trim(),
                                        nameAr = nameAr.trim(),
                                        descriptionFr = desc.trim(),
                                        priceMad = parsedPrice,
                                        portionLabel = portion.trim(),
                                        imagePath = imagePath,
                                        isAvailable = isAvailable
                                    )
                                )
                            }
                        },
                        enabled = nameFr.isNotBlank() && (priceText.toIntOrNull() ?: 0) > 0 && selectedCatId > 0L,
                        colors = ButtonDefaults.buttonColors(containerColor = ImperialGold, contentColor = ObsidianBlack)
                    ) {
                        Text(strings.save, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryEditorDialog(
    initial: CategoryEntity?,
    nextOrder: Int,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (CategoryEntity) -> Unit
) {
    var nameFr by remember(initial) { mutableStateOf(initial?.nameFr ?: "") }
    var nameAr by remember(initial) { mutableStateOf(initial?.nameAr ?: "") }
    var subtitle by remember(initial) { mutableStateOf(initial?.subtitleFr ?: "") }
    var isVisible by remember(initial) { mutableStateOf(initial?.isVisible ?: true) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ElevatedCard,
            border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (initial == null) strings.addCategory else strings.editCategory,
                    style = MaterialTheme.typography.titleLarge,
                    color = BrightGold
                )
                OutlinedTextField(
                    value = nameFr,
                    onValueChange = { nameFr = it },
                    label = { Text(strings.categoryNameFr) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = adminFieldColors()
                )
                OutlinedTextField(
                    value = nameAr,
                    onValueChange = { nameAr = it },
                    label = { Text(strings.categoryNameAr) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = adminFieldColors()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text(strings.categorySubtitle) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = adminFieldColors()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(if (isVisible) strings.available else strings.hidden)
                    Switch(
                        checked = isVisible,
                        onCheckedChange = { isVisible = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = ImperialGold)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text(strings.cancel) }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (nameFr.isNotBlank()) {
                                val slug = initial?.slug ?: nameFr.lowercase(Locale.US)
                                    .replace(Regex("[^a-z0-9]+"), "_").trim('_') + "_$nextOrder"
                                onSave(
                                    (initial ?: CategoryEntity(
                                        slug = slug,
                                        nameFr = nameFr.trim(),
                                        nameAr = nameAr.trim(),
                                        heroImagePath = "asset:menu/yanisushi_logo.jpg",
                                        sortOrder = nextOrder
                                    )).copy(
                                        nameFr = nameFr.trim(),
                                        nameAr = nameAr.trim(),
                                        subtitleFr = subtitle.trim(),
                                        isVisible = isVisible
                                    )
                                )
                            }
                        },
                        enabled = nameFr.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = ImperialGold, contentColor = ObsidianBlack)
                    ) {
                        Text(strings.save, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun adminFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ImperialGold,
    unfocusedBorderColor = HairlineBorder,
    focusedLabelColor = BrightGold,
    cursorColor = ImperialGold
)
