package com.example.unutmabana.ui.screens.nfc

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unutmabana.data.repository.ReminderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NfcScannerUiState(
    val isScanning: Boolean = false,
    val lastScannedTag: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class NfcScannerViewModel @Inject constructor(
    private val reminderRepository: ReminderRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(NfcScannerUiState())
    val uiState: StateFlow<NfcScannerUiState> = _uiState.asStateFlow()
    
    fun processNfcTag(tagId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                lastScannedTag = tagId,
                isScanning = false
            )
            
            try {
                // NFC etiket ile ilişkili hatırlatıcıları bul
                val relatedReminders = reminderRepository.findRemindersByTagId(tagId)
                
                if (relatedReminders.isNotEmpty()) {
                    // Mevcut hatırlatıcıları tetikle
                    // Bu kısım notification manager ile bildirim gösterebilir
                } else {
                    // Yeni hatırlatıcı oluştur seçeneği sunabilir
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "NFC etiketi işlenirken hata: ${e.message}"
                )
            }
        }
    }
    
    fun startScanning() {
        _uiState.value = _uiState.value.copy(
            isScanning = true,
            errorMessage = null
        )
    }
    
    fun stopScanning() {
        _uiState.value = _uiState.value.copy(isScanning = false)
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
