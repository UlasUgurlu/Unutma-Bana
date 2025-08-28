package com.example.unutmabana.ui.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.unutmabana.R

@Composable
fun OnboardingScreen(
    onNavigateToHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.onboarding_welcome),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        
        OnboardingFeature(
            title = stringResource(R.string.onboarding_location_title),
            description = stringResource(R.string.onboarding_location_description)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        OnboardingFeature(
            title = stringResource(R.string.onboarding_qr_nfc_title),
            description = stringResource(R.string.onboarding_qr_nfc_description)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        OnboardingFeature(
            title = stringResource(R.string.onboarding_habits_title),
            description = stringResource(R.string.onboarding_habits_description)
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        Button(
            onClick = onNavigateToHome,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.onboarding_get_started))
        }
    }
}

@Composable
fun OnboardingFeature(
    title: String,
    description: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
