package com.example.unutmabana.ui.screens.create

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.unutmabana.R
import com.example.unutmabana.data.model.ReminderType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReminderScreen(
    onNavigateUp: () -> Unit,
    onNavigateToQrScanner: () -> Unit,
    onNavigateToNfcScanner: () -> Unit,
    onNavigateToLocationPicker: () -> Unit,
    onCreateSuccess: () -> Unit,
    viewModel: CreateReminderViewModel = hiltViewModel()
) {
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<ReminderType?>(null) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = stringResource(R.string.home_add_reminder),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Title input
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text(stringResource(R.string.reminder_title_hint)) },
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Notes input
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text(stringResource(R.string.reminder_notes_hint)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Type selection
        Text(
            text = stringResource(R.string.reminder_select_type),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ReminderTypeCard(
                type = ReminderType.TIME,
                isSelected = selectedType == ReminderType.TIME,
                onClick = { selectedType = ReminderType.TIME }
            )
            
            ReminderTypeCard(
                type = ReminderType.LOCATION,
                isSelected = selectedType == ReminderType.LOCATION,
                onClick = { 
                    selectedType = ReminderType.LOCATION
                    onNavigateToLocationPicker()
                }
            )
            
            ReminderTypeCard(
                type = ReminderType.QR,
                isSelected = selectedType == ReminderType.QR,
                onClick = { 
                    selectedType = ReminderType.QR
                    onNavigateToQrScanner()
                }
            )
            
            ReminderTypeCard(
                type = ReminderType.NFC,
                isSelected = selectedType == ReminderType.NFC,
                onClick = { 
                    selectedType = ReminderType.NFC
                    onNavigateToNfcScanner()
                }
            )
            
            ReminderTypeCard(
                type = ReminderType.HABIT,
                isSelected = selectedType == ReminderType.HABIT,
                onClick = { selectedType = ReminderType.HABIT }
            )
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onNavigateUp,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.reminder_cancel))
            }
            
            Button(
                onClick = {
                    if (title.isNotBlank() && selectedType != null) {
                        viewModel.createReminder(
                            title = title,
                            notes = notes.ifBlank { null },
                            type = selectedType!!
                        )
                        onCreateSuccess()
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = title.isNotBlank() && selectedType != null
            ) {
                Text(stringResource(R.string.reminder_save))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderTypeCard(
    type: ReminderType,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val typeNameRes = when (type) {
        ReminderType.TIME -> R.string.reminder_type_time
        ReminderType.LOCATION -> R.string.reminder_type_location
        ReminderType.QR -> R.string.reminder_type_qr
        ReminderType.NFC -> R.string.reminder_type_nfc
        ReminderType.HABIT -> R.string.reminder_type_habit
    }
    
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                MaterialTheme.colorScheme.primaryContainer 
            else 
                MaterialTheme.colorScheme.surface
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(typeNameRes),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
