package com.example.unutmabana.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.example.unutmabana.ui.navigation.UnutmaBanaNavHost
import com.example.unutmabana.ui.navigation.UnutmaBanaNavBar
import com.example.unutmabana.ui.navigation.UnutmaBanaRoutes

@Composable
fun UnutmaBanaApp(
    appViewModel: AppViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val appState by appViewModel.appState.collectAsStateWithLifecycle()
    
    LaunchedEffect(Unit) {
        appViewModel.checkInitialState()
    }
    
    val startDestination = when {
        appState.isLoading -> UnutmaBanaRoutes.Home.route // Show home while loading for now
        appState.hasCurrentUser -> UnutmaBanaRoutes.Home.route
        else -> UnutmaBanaRoutes.Home.route // Always show home for testing
    }
    
    Scaffold(
        bottomBar = {
            UnutmaBanaNavBar(navController = navController)
        }
    ) { innerPadding ->
        UnutmaBanaNavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        )
    }
}