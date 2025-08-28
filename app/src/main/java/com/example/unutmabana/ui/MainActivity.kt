package com.example.unutmabana.ui

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import com.example.unutmabana.ui.theme.UnutmaBanaTheme
import dagger.hilt.android.AndroidEntryPoint

private const val TAG = "MainActivity"

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Global exception handler (activity dışına çıkan hatalar için)
        val defaultExceptionHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.e(TAG, "Yakalanmamış hata: ${throwable.message}", throwable)
            defaultExceptionHandler?.uncaughtException(thread, throwable)
        }

        Log.d(TAG, "MainActivity başlatılıyor")

        // Compose UI başlatma - try catch kullanmıyoruz çünkü Compose bu durumu desteklemiyor
        setContent {
            UnutmaBanaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Ana uygulama composable'ı
                    UnutmaBanaApp()
                }
            }
        }
    }
}

@Composable
private fun FallbackErrorScreen(errorMessage: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Bir hata oluştu: $errorMessage\nLütfen uygulamayı yeniden başlatın.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}