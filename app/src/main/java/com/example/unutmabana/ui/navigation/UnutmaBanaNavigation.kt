package com.example.unutmabana.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.unutmabana.R
import com.example.unutmabana.ui.auth.UserRegistrationScreen
import com.example.unutmabana.ui.screens.friends.FriendsScreen
import com.example.unutmabana.ui.map.RealFriendsMapScreen
import com.example.unutmabana.ui.screens.create.CreateReminderScreen
import com.example.unutmabana.ui.screens.detail.ReminderDetailScreen
import com.example.unutmabana.ui.screens.home.HomeScreen
import com.example.unutmabana.ui.screens.location.LocationPickerScreen
import com.example.unutmabana.ui.screens.nfc.NfcScannerScreen
import com.example.unutmabana.ui.screens.onboarding.OnboardingScreen
import com.example.unutmabana.ui.screens.qr.QrScannerScreen
import com.example.unutmabana.ui.screens.settings.SettingsScreen

/**
 * Uygulamanın ana ekranları için navigasyon öğeleri
 */
enum class UnutmaBanaScreens(val route: String) {
    HOME("home"),
    FRIENDS("friends"),
    CREATE("create"),
    SETTINGS("settings")
}

/**
 * Uygulamanın tüm navigasyon rotaları
 */
sealed class UnutmaBanaRoutes(val route: String) {
    object Onboarding : UnutmaBanaRoutes("onboarding")
    object UserRegistration : UnutmaBanaRoutes("user_registration")
    object Home : UnutmaBanaRoutes(UnutmaBanaScreens.HOME.route)
    object Friends : UnutmaBanaRoutes(UnutmaBanaScreens.FRIENDS.route)
    object Create : UnutmaBanaRoutes(UnutmaBanaScreens.CREATE.route)
    object Settings : UnutmaBanaRoutes(UnutmaBanaScreens.SETTINGS.route)
    object FriendsMap : UnutmaBanaRoutes("friends_map")
    object SharedReminders : UnutmaBanaRoutes("shared_reminders")
    object ReminderDetail : UnutmaBanaRoutes("reminder/{reminderId}") {
        fun createRoute(reminderId: String) = "reminder/$reminderId"
    }
    object QrScanner : UnutmaBanaRoutes("qr_scanner")
    object NfcScanner : UnutmaBanaRoutes("nfc_scanner")
    object LocationPicker : UnutmaBanaRoutes("location_picker")
}

/**
 * Alt navigasyon çubuğu için ekran öğeleri
 */
val bottomNavItems = listOf(
    BottomNavItem(
        route = UnutmaBanaScreens.HOME.route,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        titleResId = R.string.home_title
    ),
    BottomNavItem(
        route = UnutmaBanaScreens.FRIENDS.route,
        selectedIcon = Icons.Filled.People,
        unselectedIcon = Icons.Outlined.People,
        titleResId = R.string.friends_title
    ),
    BottomNavItem(
        route = UnutmaBanaScreens.CREATE.route,
        selectedIcon = Icons.Outlined.Add,
        unselectedIcon = Icons.Outlined.Add,
        titleResId = R.string.home_add_reminder
    ),
    BottomNavItem(
        route = UnutmaBanaScreens.SETTINGS.route,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        titleResId = R.string.settings_title
    )
)

/**
 * Alt navigasyon çubuğu için veri sınıfı
 */
data class BottomNavItem(
    val route: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val titleResId: Int
)

/**
 * Ana navigasyon yapısı
 */
@Composable
fun UnutmaBanaNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = UnutmaBanaRoutes.Onboarding.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(UnutmaBanaRoutes.Onboarding.route) {
            OnboardingScreen(
                onNavigateToHome = {
                    navController.navigate(UnutmaBanaRoutes.UserRegistration.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(UnutmaBanaRoutes.UserRegistration.route) {
            UserRegistrationScreen(
                onRegistrationComplete = {
                    navController.navigate(UnutmaBanaRoutes.Home.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            inclusive = true
                        }
                    }
                }
            )
        }
        
        composable(UnutmaBanaRoutes.Home.route) {
            HomeScreen(
                onNavigateToReminderDetail = { reminderId ->
                    navController.navigate(UnutmaBanaRoutes.ReminderDetail.createRoute(reminderId))
                },
                onNavigateToCreateReminder = {
                    navController.navigate(UnutmaBanaRoutes.Create.route)
                }
            )
        }

        composable(UnutmaBanaRoutes.Friends.route) {
            FriendsScreen(
                onNavigateToMap = {
                    navController.navigate(UnutmaBanaRoutes.FriendsMap.route)
                },
                onNavigateToSharedReminders = {
                    navController.navigate(UnutmaBanaRoutes.SharedReminders.route)
                }
            )
        }

        composable(UnutmaBanaRoutes.FriendsMap.route) {
            RealFriendsMapScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }

        composable(UnutmaBanaRoutes.SharedReminders.route) {
            // SharedRemindersScreen - will be implemented
            // For now, navigate back
            navController.navigateUp()
        }
        
        composable(UnutmaBanaRoutes.Create.route) {
            CreateReminderScreen(
                onNavigateUp = { navController.navigateUp() },
                onNavigateToQrScanner = { navController.navigate(UnutmaBanaRoutes.QrScanner.route) },
                onNavigateToNfcScanner = { navController.navigate(UnutmaBanaRoutes.NfcScanner.route) },
                onNavigateToLocationPicker = { navController.navigate(UnutmaBanaRoutes.LocationPicker.route) },
                onCreateSuccess = { navController.navigate(UnutmaBanaRoutes.Home.route) }
            )
        }
        
        composable(UnutmaBanaRoutes.Settings.route) {
            SettingsScreen()
        }
        
        composable(UnutmaBanaRoutes.ReminderDetail.route) { backStackEntry ->
            val reminderId = backStackEntry.arguments?.getString("reminderId") ?: ""
            ReminderDetailScreen(
                reminderId = reminderId,
                onNavigateBack = { navController.navigateUp() },
                onNavigateToEdit = { id ->
                    // Navigate to edit screen - can be implemented later
                }
            )
        }
        
        composable(UnutmaBanaRoutes.QrScanner.route) {
            QrScannerScreen(
                onNavigateBack = { navController.navigateUp() },
                onQrCodeDetected = { qrCode ->
                    // Handle QR code detection
                    navController.navigateUp()
                }
            )
        }
        
        composable(UnutmaBanaRoutes.LocationPicker.route) {
            LocationPickerScreen(
                onNavigateBack = { navController.navigateUp() },
                onLocationSelected = { lat, lng, name ->
                    // Handle location selection
                    navController.navigateUp()
                }
            )
        }
        
        composable(UnutmaBanaRoutes.NfcScanner.route) {
            NfcScannerScreen(
                onNavigateBack = { navController.navigateUp() },
                onNfcTagDetected = { tagId ->
                    // Handle NFC tag detection
                    navController.navigateUp()
                }
            )
        }
    }
}

/**
 * Alt navigasyon çubuğu
 */
@Composable
fun UnutmaBanaNavBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    // Bazı ekranlarda navigasyon çubuğunu göstermiyoruz
    val routes = listOf(
        UnutmaBanaRoutes.Onboarding.route,
        UnutmaBanaRoutes.UserRegistration.route, 
        UnutmaBanaRoutes.QrScanner.route,
        UnutmaBanaRoutes.NfcScanner.route,
        UnutmaBanaRoutes.LocationPicker.route,
        UnutmaBanaRoutes.FriendsMap.route,
        UnutmaBanaRoutes.SharedReminders.route
    )
    
    if (currentDestination?.route in routes) {
        return
    }
    
    NavigationBar {
        bottomNavItems.forEach { item ->
            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
            
            NavigationBarItem(
                icon = { 
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = stringResource(id = item.titleResId)
                    )
                },
                label = { Text(stringResource(id = item.titleResId)) },
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}