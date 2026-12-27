package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.MenuSeeder
import com.example.data.model.AppLanguage
import com.example.ui.components.GoldDivider
import com.example.ui.components.YanisushiLogoHeader
import com.example.ui.theme.BrightGold
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.StatusReady
import com.example.util.AppStrings
import com.example.util.InvoiceHelper
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    language: AppLanguage,
    totalCategories: Int,
    totalProducts: Int,
    totalOrders: Int,
    strings: AppStrings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onExportBackup: suspend () -> String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Text(
            text = strings.settingsTitle,
            style = MaterialTheme.typography.headlineLarge,
            color = BrightGold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        )
        GoldDivider()

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Language selector
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ElevatedCard,
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Language, contentDescription = null, tint = ImperialGold)
                            Text(
                                text = strings.languageLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = BrightGold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(AppLanguage.FR to strings.french, AppLanguage.AR to strings.arabic).forEach { (lang, label) ->
                                val selected = language == lang
                                Surface(
                                    onClick = { onSelectLanguage(lang) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("lang_${lang.code}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) GoldContainer else ObsidianBlack,
                                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) ImperialGold else HairlineBorder)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        if (selected) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                        }
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) BrightGold else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Offline status + Backup export
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ElevatedCard,
                    border = BorderStroke(1.dp, StatusReady.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.CloudOff, contentDescription = null, tint = StatusReady)
                            Text(
                                text = strings.offlineStorageTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = StatusReady
                            )
                        }
                        Text(
                            text = strings.offlineStorageDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$totalCategories ${strings.adminCategories}  •  $totalProducts ${strings.adminProducts}  •  $totalOrders ${strings.navOrders}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = BrightGold
                        )
                        Button(
                            onClick = {
                                scope.launch {
                                    val json = onExportBackup()
                                    InvoiceHelper.shareTextBackup(context, json, strings.exportBackup)
                                    Toast.makeText(context, strings.backupShared, Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("export_backup_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ImperialGold, contentColor = ObsidianBlack),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.exportBackup, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Restaurant info from Merci image
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ElevatedCard,
                    border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        YanisushiLogoHeader(subtitle = strings.restaurantInfo, logoSize = 48.dp)
                        GoldDivider()
                        InfoRow(Icons.Filled.LocationOn, MenuSeeder.RESTAURANT_ADDRESS)
                        InfoRow(Icons.Filled.Phone, "WhatsApp: ${MenuSeeder.RESTAURANT_WHATSAPP}")
                        InfoRow(Icons.Filled.Phone, "Fix: ${MenuSeeder.RESTAURANT_PHONE}")
                        InfoRow(Icons.Filled.Email, MenuSeeder.RESTAURANT_EMAIL)
                        Text(
                            text = "@${MenuSeeder.RESTAURANT_SOCIAL}",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrightGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = ImperialGold, modifier = Modifier.size(18.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
