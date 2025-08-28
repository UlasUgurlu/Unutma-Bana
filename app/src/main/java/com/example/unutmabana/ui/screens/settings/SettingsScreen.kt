package com.example.unutmabana.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.unutmabana.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
        
        item {
            SettingsSection(title = "Bildirimler") {
                SettingsItem(
                    title = stringResource(R.string.settings_notifications),
                    subtitle = "Bildirim ayarlarını yönet",
                    icon = Icons.Default.Notifications,
                    onClick = { viewModel.openNotificationSettings(context) }
                )
                
                SettingsItemWithSwitch(
                    title = "Bildirim Sesleri",
                    subtitle = "Hatırlatıcı bildirimlerinde ses çal",
                    icon = Icons.Default.VolumeUp,
                    checked = uiState.notificationSoundsEnabled,
                    onCheckedChange = { viewModel.toggleNotificationSounds() }
                )
                
                SettingsItemWithSwitch(
                    title = "Titreşim",
                    subtitle = "Bildirim geldiğinde titreşim",
                    icon = Icons.Default.Vibration,
                    checked = uiState.vibrationEnabled,
                    onCheckedChange = { viewModel.toggleVibration() }
                )
            }
        }
        
        item {
            SettingsSection(title = "Zamanlama") {
                SettingsItem(
                    title = stringResource(R.string.settings_default_snooze_time),
                    subtitle = "${uiState.defaultSnoozeMinutes} dakika",
                    icon = Icons.Default.Schedule,
                    onClick = { viewModel.showSnoozeTimeDialog() }
                )
                
                SettingsItemWithSwitch(
                    title = "Akıllı Zamanlama",
                    subtitle = "Optimal hatırlatma zamanları öner",
                    icon = Icons.Default.Psychology,
                    checked = uiState.smartSchedulingEnabled,
                    onCheckedChange = { viewModel.toggleSmartScheduling() }
                )
            }
        }
        
        item {
            SettingsSection(title = "Görünüm") {
                SettingsItem(
                    title = stringResource(R.string.settings_dark_mode),
                    subtitle = when (uiState.themeMode) {
                        "light" -> "Açık tema"
                        "dark" -> "Koyu tema"
                        else -> "Sistem ayarlarını takip et"
                    },
                    icon = Icons.Default.DarkMode,
                    onClick = { viewModel.showThemeDialog() }
                )
                
                SettingsItem(
                    title = stringResource(R.string.settings_language),
                    subtitle = if (uiState.language == "tr") "Türkçe" else "English",
                    icon = Icons.Default.Language,
                    onClick = { viewModel.showLanguageDialog() }
                )
            }
        }
        
        item {
            SettingsSection(title = "Veri") {
                SettingsItem(
                    title = stringResource(R.string.settings_export_data),
                    subtitle = "Hatırlatıcıları dışa aktar",
                    icon = Icons.Default.FileUpload,
                    onClick = { viewModel.exportData() }
                )
                
                SettingsItem(
                    title = stringResource(R.string.settings_import_data),
                    subtitle = "Yedek dosyasından geri yükle",
                    icon = Icons.Default.FileDownload,
                    onClick = { viewModel.importData() }
                )
                
                SettingsItem(
                    title = "Verileri Temizle",
                    subtitle = "Tüm hatırlatıcıları sil",
                    icon = Icons.Default.DeleteSweep,
                    onClick = { viewModel.showClearDataDialog() },
                    isDestructive = true
                )
            }
        }
        
        item {
            SettingsSection(title = "İstatistikler") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Kullanım İstatistikleri",
                            style = MaterialTheme.typography.titleMedium
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        StatsRow("Toplam Hatırlatıcı", uiState.totalReminders.toString())
                        StatsRow("Tamamlanan", uiState.completedReminders.toString())
                        StatsRow("Başarı Oranı", "%${String.format("%.1f", uiState.successRate)}")
                        StatsRow("Günlük Ortalama", String.format("%.1f", uiState.dailyAverage))
                    }
                }
            }
        }
        
        item {
            SettingsSection(title = "Hakkında") {
                SettingsItem(
                    title = "Uygulama Versiyonu",
                    subtitle = "1.0.0",
                    icon = Icons.Default.Info,
                    onClick = { }
                )
                
                SettingsItem(
                    title = stringResource(R.string.settings_privacy),
                    subtitle = "Gizlilik politikasını görüntüle",
                    icon = Icons.Default.PrivacyTip,
                    onClick = { viewModel.openPrivacyPolicy() }
                )
                
                SettingsItem(
                    title = "Lisanslar",
                    subtitle = "Açık kaynak lisanslarını görüntüle",
                    icon = Icons.Default.Description,
                    onClick = { viewModel.openLicenses() }
                )
            }
        }
    }
    
    // Dialogs
    if (uiState.showSnoozeDialog) {
        SnoozeTimeDialog(
            currentValue = uiState.defaultSnoozeMinutes,
            onValueChange = { viewModel.setSnoozeTime(it) },
            onDismiss = { viewModel.hideSnoozeTimeDialog() }
        )
    }
    
    if (uiState.showThemeDialog) {
        ThemeSelectionDialog(
            currentTheme = uiState.themeMode,
            onThemeSelected = { viewModel.setTheme(it) },
            onDismiss = { viewModel.hideThemeDialog() }
        )
    }
    
    if (uiState.showClearDataDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.hideClearDataDialog() },
            title = { Text("Tüm Verileri Sil") },
            text = { Text("Bu işlem geri alınamaz. Tüm hatırlatıcılarınız silinecek.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAllData()
                        viewModel.hideClearDataDialog()
                    }
                ) {
                    Text("Sil", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.hideClearDataDialog() }) {
                    Text("İptal")
                }
            }
        )
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
        )
        
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsItem(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isDestructive) 
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f)
            else 
                MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (isDestructive) 
                    MaterialTheme.colorScheme.error 
                else 
                    MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isDestructive) 
                        MaterialTheme.colorScheme.error 
                    else 
                        MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SettingsItemWithSwitch(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun StatsRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun SnoozeTimeDialog(
    currentValue: Int,
    onValueChange: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedValue by remember { mutableIntStateOf(currentValue) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Erteleme Süresi") },
        text = {
            Column {
                Text("Varsayılan erteleme süresi: $selectedValue dakika")
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Slider(
                    value = selectedValue.toFloat(),
                    onValueChange = { selectedValue = it.toInt() },
                    valueRange = 5f..60f,
                    steps = 11
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onValueChange(selectedValue)
                    onDismiss()
                }
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

@Composable
fun ThemeSelectionDialog(
    currentTheme: String,
    onThemeSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val themes = listOf(
        "system" to "Sistem",
        "light" to "Açık",
        "dark" to "Koyu"
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tema Seçin") },
        text = {
            Column {
                themes.forEach { (value, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = currentTheme == value,
                            onClick = { 
                                onThemeSelected(value)
                                onDismiss()
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(label)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tamam")
            }
        }
    )
}
