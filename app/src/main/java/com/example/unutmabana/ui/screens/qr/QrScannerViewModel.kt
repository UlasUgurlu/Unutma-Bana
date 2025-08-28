package com.example.unutmabana.ui.screens.qr

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unutmabana.data.repository.ReminderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QrScannerUiState(
    val isScanning: Boolean = false,
    val lastScannedCode: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class QrScannerViewModel @Inject constructor(
    private val reminderRepository: ReminderRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(QrScannerUiState())
    val uiState: StateFlow<QrScannerUiState> = _uiState.asStateFlow()
    
    fun processQrCode(qrCode: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                lastScannedCode = qrCode,
                isScanning = false
            )
            
            // QR kod ile ilişkili hatırlatıcıları bul
            val relatedReminders = reminderRepository.findRemindersByTagId(qrCode)
            
            // İlgili hatırlatıcıları tetikle veya yeni hatırlatıcı oluştur
            if (relatedReminders.isNotEmpty()) {
                // Mevcut hatırlatıcıları tetikle
                // Bu kısım notification manager ile bildirim gösterebilir
            }
        }
    }
    
    fun startScanning() {
        _uiState.value = _uiState.value.copy(isScanning = true)
    }
    
    fun stopScanning() {
        _uiState.value = _uiState.value.copy(isScanning = false)
    }
}
