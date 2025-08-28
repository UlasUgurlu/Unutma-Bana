package com.example.unutmabana.ui.screens.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.unutmabana.R
import com.example.unutmabana.data.model.ReminderEntity
import com.example.unutmabana.data.model.ReminderType
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderDetailScreen(
    reminderId: String,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (String) -> Unit,
    viewModel: ReminderDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    LaunchedEffect(reminderId) {
        viewModel.loadReminder(reminderId)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hatırlatıcı Detayı") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigateToEdit(reminderId) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete")
                    }
                }
            )
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            
            uiState.reminder != null -> {
                val reminder = uiState.reminder!!
                ReminderDetailContent(
                    reminder = reminder,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                )
            }
            
            else -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Hatırlatıcı bulunamadı")
                }
            }
        }
    }
    
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.dialog_delete_title)) },
            text = { Text(stringResource(R.string.dialog_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteReminder()
                        showDeleteDialog = false
                        onNavigateBack()
                    }
                ) {
                    Text(stringResource(R.string.dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            }
        )
    }
}

@Composable
private fun ReminderDetailContent(
    reminder: ReminderEntity,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title and type
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.headlineSmall
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                val typeText = when (reminder.type) {
                    ReminderType.TIME -> "Zaman Tabanlı"
                    ReminderType.LOCATION -> "Konum Tabanlı"
                    ReminderType.QR -> "QR Kod"
                    ReminderType.NFC -> "NFC"
                    ReminderType.HABIT -> "Alışkanlık"
                }
                
                AssistChip(
                    onClick = { },
                    label = { Text(typeText) }
                )
            }
        }
        
        // Notes
        if (!reminder.notes.isNullOrBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Notlar",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = reminder.notes,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        
        // Schedule info
        reminder.schedule?.let { schedule ->
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Zamanlama",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Tekrar: ${schedule.repeatType.name}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    schedule.timeOfDay?.let { timeOfDay ->
                        val calendar = Calendar.getInstance().apply {
                            timeInMillis = timeOfDay
                        }
                        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                        Text(
                            text = "Saat: ${timeFormat.format(calendar.time)}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
        
        // Location info
        reminder.geofence?.let { geofence ->
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Konum Bilgileri",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Konum: ${geofence.name}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    if (!geofence.address.isNullOrBlank()) {
                        Text(
                            text = "Adres: ${geofence.address}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    
                    Text(
                        text = "Yarıçap: ${geofence.radius.toInt()} metre",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        
        // Status
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Durum",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                Row {
                    AssistChip(
                        onClick = { },
                        label = { 
                            Text(if (reminder.isActive) "Aktif" else "Pasif")
                        }
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    if (reminder.isCompleted) {
                        AssistChip(
                            onClick = { },
                            label = { Text("Tamamlandı") }
                        )
                    }
                }
                
                // Next trigger
                reminder.nextTriggerAt?.let { nextTrigger ->
                    Spacer(modifier = Modifier.height(8.dp))
                    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                    Text(
                        text = "Sonraki Tetikleme: ${dateFormat.format(Date(nextTrigger))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
