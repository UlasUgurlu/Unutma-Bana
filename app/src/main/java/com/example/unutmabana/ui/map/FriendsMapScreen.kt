package com.example.unutmabana.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.unutmabana.data.model.ConnectionStatus
import com.example.unutmabana.data.model.UserEntity
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendsMapScreen(
    onNavigateBack: () -> Unit,
    viewModel: FriendsMapViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadFriendsWithLocations()
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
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
                IconButton(onClick = { viewModel.toggleMyLocationSharing() }) {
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
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                // Mock Map View (In real app, use Google Maps or similar)
                MockMapView(
                    friends = uiState.friendsWithLocation,
                    currentUser = uiState.currentUser,
                    modifier = Modifier.fillMaxSize()
                )

                // Location sharing status
                if (!uiState.isLocationSharingEnabled) {
                    LocationSharingWarning(
                        onEnableSharing = { viewModel.toggleMyLocationSharing() },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(16.dp)
                    )
                }

                // Friends list overlay
                FriendsLocationList(
                    friends = uiState.friendsWithLocation,
                    onFriendClick = { friend ->
                        viewModel.focusOnFriend(friend.id)
                    },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                )
            }
        }
    }

    // Error handling
    uiState.error?.let { error ->
        LaunchedEffect(error) {
            // Show snackbar
        }
    }
}

@Composable
private fun MockMapView(
    friends: List<UserEntity>,
    currentUser: UserEntity?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color(0xFFE8F5E8)) // Light green background to simulate map
    ) {
        // Center icon to represent current location
        currentUser?.let {
            Icon(
                Icons.Default.MyLocation,
                contentDescription = "Benim Konumum",
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(32.dp),
                tint = Color(0xFF1976D2) // Blue for current user
            )
        }

        // Mock friend locations around the center
        friends.forEachIndexed { index, friend ->
            val angle = (index * 45.0) * Math.PI / 180.0 // Distribute around circle
            val radius = 100.dp
            val offsetX = (radius.value * Math.cos(angle)).dp
            val offsetY = (radius.value * Math.sin(angle)).dp
            
            Box(
                modifier = Modifier
                    .offset(x = offsetX, y = offsetY)
                    .align(Alignment.Center)
            ) {
                FriendLocationMarker(friend = friend)
            }
        }

        // Map legend
        Card(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = "Harita Açıklaması",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.MyLocation,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color(0xFF1976D2)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Sen",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Arkadaşlar",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun FriendLocationMarker(friend: UserEntity) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            if (friend.profileImageUrl != null) {
                // In real app, load image from URL
                Icon(
                    Icons.Default.Person,
                    contentDescription = friend.name,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Text(
                    text = friend.name.take(1).uppercase(),
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        // Connection status indicator
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(getStatusColor(friend.connectionStatus))
        )
        
        // Name label
        Card(
            modifier = Modifier.padding(top = 4.dp),
            shape = RoundedCornerShape(4.dp)
        ) {
            Text(
                text = friend.name,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                maxLines = 1
            )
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
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.LocationOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Konum paylaşımınız kapalı",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onEnableSharing) {
                Text("Aç")
            }
        }
    }
}

@Composable
private fun FriendsLocationList(
    friends: List<UserEntity>,
    onFriendClick: (UserEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    if (friends.isNotEmpty()) {
        Card(
            modifier = modifier.width(200.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = "Çevrimiçi Arkadaşlar",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                friends.take(5).forEach { friend ->
                    FriendLocationItem(
                        friend = friend,
                        onClick = { onFriendClick(friend) }
                    )
                    if (friend != friends.last()) {
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
                
                if (friends.size > 5) {
                    Text(
                        text = "+${friends.size - 5} diğer",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FriendLocationItem(
    friend: UserEntity,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = friend.name.take(1).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.width(8.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = friend.name,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
            friend.lastLocationUpdate?.let { timestamp ->
                Text(
                    text = getTimeAgo(timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(getStatusColor(friend.connectionStatus))
        )
    }
}

private fun getStatusColor(status: ConnectionStatus?): Color {
    return when (status) {
        ConnectionStatus.ONLINE -> Color(0xFF4CAF50)
        ConnectionStatus.AWAY -> Color(0xFFFF9800)
        ConnectionStatus.BUSY -> Color(0xFFF44336)
        ConnectionStatus.OFFLINE, null -> Color(0xFF9E9E9E)
    }
}

private fun getTimeAgo(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < 60_000 -> "Az önce"
        diff < 3600_000 -> "${diff / 60_000}dk önce"
        diff < 86400_000 -> "${diff / 3600_000}sa önce"
        else -> SimpleDateFormat("dd/MM", Locale.getDefault()).format(Date(timestamp))
    }
}
