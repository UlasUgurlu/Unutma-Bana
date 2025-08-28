package com.example.unutmabana.ui.map

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.unutmabana.data.model.UserEntity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun RealFriendsMapScreen(
    onNavigateBack: () -> Unit,
    viewModel: FriendsMapViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Location permissions
    val locationPermissions = rememberMultiplePermissionsState(
        permissions = listOf(
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    LaunchedEffect(Unit) {
        viewModel.loadFriendsWithLocations()
    }

    LaunchedEffect(locationPermissions.allPermissionsGranted) {
        if (locationPermissions.allPermissionsGranted) {
            viewModel.updateLocationPermissions()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top App Bar
        TopAppBar(
            title = { Text("Arkadaş Konumları") },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                }
            },
            actions = {
                IconButton(onClick = { viewModel.refreshLocations() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Yenile")
                }
                IconButton(onClick = { 
                    if (locationPermissions.allPermissionsGranted) {
                        viewModel.toggleMyLocationSharing()
                    } else {
                        locationPermissions.launchMultiplePermissionRequest()
                    }
                }) {
                    Icon(
                        if (uiState.isLocationSharingEnabled) Icons.Default.LocationOn else Icons.Default.LocationOff,
                        contentDescription = if (uiState.isLocationSharingEnabled) "Konum Paylaşımını Kapat" else "Konum Paylaşımını Aç",
                        tint = if (uiState.isLocationSharingEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (!locationPermissions.allPermissionsGranted) {
            // Permission request UI
            PermissionRequestScreen(
                onRequestPermission = { locationPermissions.launchMultiplePermissionRequest() }
            )
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                // Google Maps
                GoogleMapView(
                    friends = uiState.friendsWithLocation,
                    currentUser = uiState.currentUser,
                    focusedFriendId = uiState.focusedFriendId,
                    modifier = Modifier.fillMaxSize()
                )

                // Location sharing warning
                if (!uiState.isLocationSharingEnabled) {
                    LocationSharingWarning(
                        onEnableSharing = { viewModel.toggleMyLocationSharing() },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(16.dp)
                    )
                }

                // Friends overlay
                if (uiState.friendsWithLocation.isNotEmpty()) {
                    FriendsOverlay(
                        friends = uiState.friendsWithLocation,
                        onFriendClick = { friend -> viewModel.focusOnFriend(friend.id) },
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    )
                }
            }
        }
    }

    // Handle errors
    uiState.error?.let { error ->
        LaunchedEffect(error) {
            // Show snackbar or handle error
        }
    }
}

@Composable
private fun GoogleMapView(
    friends: List<UserEntity>,
    currentUser: UserEntity?,
    focusedFriendId: String?,
    modifier: Modifier = Modifier
) {
    // Default camera position (Istanbul)
    val defaultPosition = LatLng(41.0082, 28.9784)
    
    // Calculate initial camera position based on current user or default
    val initialPosition = currentUser?.let { user ->
        if (user.lastKnownLatitude != null && user.lastKnownLongitude != null) {
            LatLng(user.lastKnownLatitude, user.lastKnownLongitude)
        } else defaultPosition
    } ?: defaultPosition

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(initialPosition, 12f)
    }

    // Handle focused friend
    LaunchedEffect(focusedFriendId) {
        focusedFriendId?.let { friendId ->
            friends.find { it.id == friendId }?.let { friend ->
                if (friend.lastKnownLatitude != null && friend.lastKnownLongitude != null) {
                    val friendPosition = LatLng(friend.lastKnownLatitude, friend.lastKnownLongitude)
                    cameraPositionState.animate(
                        CameraUpdateFactory.newLatLngZoom(friendPosition, 15f),
                        durationMs = 1000
                    )
                }
            }
        }
    }

    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        properties = MapProperties(
            isMyLocationEnabled = currentUser?.lastKnownLatitude != null,
            mapType = MapType.NORMAL
        ),
        uiSettings = MapUiSettings(
            myLocationButtonEnabled = true,
            compassEnabled = true,
            zoomControlsEnabled = false
        )
    ) {
        // Current user marker
        currentUser?.let { user ->
            if (user.lastKnownLatitude != null && user.lastKnownLongitude != null) {
                Marker(
                    state = MarkerState(position = LatLng(user.lastKnownLatitude, user.lastKnownLongitude)),
                    title = "Sen",
                    snippet = "Mevcut konumunuz",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)
                )
            }
        }

        // Friend markers
        friends.forEach { friend ->
            if (friend.lastKnownLatitude != null && friend.lastKnownLongitude != null) {
                Marker(
                    state = MarkerState(
                        position = LatLng(friend.lastKnownLatitude, friend.lastKnownLongitude)
                    ),
                    title = friend.name,
                    snippet = getLastSeenText(friend.lastLocationUpdate),
                    icon = BitmapDescriptorFactory.defaultMarker(
                        when (friend.connectionStatus) {
                            com.example.unutmabana.data.model.ConnectionStatus.ONLINE -> BitmapDescriptorFactory.HUE_GREEN
                            com.example.unutmabana.data.model.ConnectionStatus.AWAY -> BitmapDescriptorFactory.HUE_ORANGE
                            com.example.unutmabana.data.model.ConnectionStatus.BUSY -> BitmapDescriptorFactory.HUE_RED
                            else -> BitmapDescriptorFactory.HUE_VIOLET
                        }
                    )
                )
            }
        }
    }
}

@Composable
private fun PermissionRequestScreen(onRequestPermission: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.LocationOff,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Konum İzni Gerekli",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Text(
            text = "Arkadaşlarınızın konumlarını görmek ve kendi konumunuzu paylaşmak için konum izni vermeniz gerekiyor.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        
        Button(
            onClick = onRequestPermission,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("İzin Ver")
        }
    }
}

@Composable
private fun LocationSharingWarning(
    onEnableSharing: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.LocationOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Konum paylaşımınız kapalı",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onEnableSharing) {
                Text("Aç", color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
    }
}

@Composable
private fun FriendsOverlay(
    friends: List<UserEntity>,
    onFriendClick: (UserEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.width(200.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Yakındaki Arkadaşlar",
                style = MaterialTheme.typography.titleSmall
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            friends.take(3).forEach { friend ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                when (friend.connectionStatus) {
                                    com.example.unutmabana.data.model.ConnectionStatus.ONLINE -> Color.Green
                                    com.example.unutmabana.data.model.ConnectionStatus.AWAY -> Color(0xFFFF9800)
                                    com.example.unutmabana.data.model.ConnectionStatus.BUSY -> Color.Red
                                    else -> Color.Gray
                                }
                            )
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Text(
                        text = friend.name,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            if (friends.size > 3) {
                Text(
                    text = "+${friends.size - 3} diğer",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun getLastSeenText(timestamp: Long?): String {
    if (timestamp == null) return "Konum bilinmiyor"
    
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < 60_000 -> "Az önce"
        diff < 3600_000 -> "${diff / 60_000} dakika önce"
        diff < 86400_000 -> "${diff / 3600_000} saat önce"
        else -> "${diff / 86400_000} gün önce"
    }
}
