package com.example.unutmabana.ui.friends

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.unutmabana.R
import com.example.unutmabana.data.model.ConnectionStatus
import com.example.unutmabana.data.model.ConnectionType
import com.example.unutmabana.data.model.UserEntity
import com.example.unutmabana.data.model.UserConnectionEntity
import com.example.unutmabana.data.model.UserWithConnection
import kotlin.math.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendsScreen(
    onNavigateToMap: () -> Unit,
    onNavigateToSharedReminders: () -> Unit,
    viewModel: FriendsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddFriendDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Arkadaşlarım",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Row {
                IconButton(onClick = onNavigateToMap) {
                    Icon(Icons.Default.LocationOn, contentDescription = "Harita")
                }
                IconButton(onClick = { showAddFriendDialog = true }) {
                    Icon(Icons.Default.PersonAdd, contentDescription = "Arkadaş Ekle")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Actions
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                QuickActionCard(
                    title = "Harita",
                    subtitle = "${uiState.friendsWithLocation.size} kişi görünür",
                    icon = Icons.Default.LocationOn,
                    onClick = onNavigateToMap
                )
            }
            item {
                QuickActionCard(
                    title = "Paylaşılan",
                    subtitle = "${uiState.sharedReminders.size} hatırlatıcı",
                    icon = Icons.Default.Share,
                    onClick = onNavigateToSharedReminders
                )
            }
            item {
                QuickActionCard(
                    title = "Bekleyen",
                    subtitle = "${uiState.pendingRequests.size} istek",
                    icon = Icons.Default.Notifications,
                    onClick = { /* Handle pending requests */ }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Friends List
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.friends.isEmpty()) {
            EmptyFriendsState(
                onAddFriend = { showAddFriendDialog = true }
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.friends) { user ->
                    FriendCard(
                        user = user,
                        onLocationClick = { 
                            if (user.shareLocation == true) {
                                onNavigateToMap()
                            }
                        },
                        onRemindersClick = {
                            if (user.shareReminders == true) {
                                onNavigateToSharedReminders()
                            }
                        },
                        onMoreClick = {
                            viewModel.showUserDetails(user.id)
                        }
                    )
                }
            }
        }
    }

    // Add Friend Dialog
    if (showAddFriendDialog) {
        AddFriendDialog(
            onDismiss = { showAddFriendDialog = false },
            onAddFriend = { email, message ->
                viewModel.sendFriendRequest(email, message)
                showAddFriendDialog = false
            }
        )
    }

    // Error handling
    uiState.error?.let { error ->
        LaunchedEffect(error) {
            // Show snackbar or error dialog
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FriendCard(
    user: UserEntity,
    onLocationClick: () -> Unit,
    onRemindersClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile Image
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                if (user.profileImageUrl != null) {
                    // Load image from URL
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(
                        text = user.name.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // User Info
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = user.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ConnectionStatusIndicator(
                        status = user.connectionStatus ?: ConnectionStatus.OFFLINE
                    )
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Friend", // Simplified for now
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    user.lastKnownLatitude?.let { lat ->
                        user.lastKnownLongitude?.let { lng ->
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "• ${getDistanceText(lat, lng)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Action Buttons
            Row {
                if (user.shareLocation == true) {
                    IconButton(onClick = onLocationClick) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = "Konumu Gör",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                
                if (user.shareReminders == true) {
                    IconButton(onClick = onRemindersClick) {
                        Icon(
                            Icons.Default.NotificationsActive,
                            contentDescription = "Hatırlatıcıları Gör",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                
                IconButton(onClick = onMoreClick) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "Daha Fazla"
                    )
                }
            }
        }
    }
}

@Composable
private fun ConnectionStatusIndicator(status: ConnectionStatus) {
    val color = when (status) {
        ConnectionStatus.ONLINE -> Color(0xFF4CAF50)
        ConnectionStatus.OFFLINE -> Color(0xFF9E9E9E)
        ConnectionStatus.AWAY -> Color(0xFFFF9800)
        ConnectionStatus.BUSY -> Color(0xFFF44336)
    }
    
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun EmptyFriendsState(onAddFriend: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.People,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Henüz arkadaşınız yok",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Arkadaş ekleyerek konumlarını ve hatırlatıcılarını paylaşın",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onAddFriend,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.PersonAdd, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Arkadaş Ekle")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddFriendDialog(
    onDismiss: () -> Unit,
    onAddFriend: (String, String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Arkadaş Ekle") },
        text = {
            Column {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("E-posta") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Mesaj (İsteğe bağlı)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onAddFriend(email, message) },
                enabled = email.isNotBlank()
            ) {
                Text("Gönder")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

private fun getConnectionTypeText(type: ConnectionType?): String {
    return when (type) {
        ConnectionType.FRIEND -> "Arkadaş"
        ConnectionType.FAMILY -> "Aile"
        ConnectionType.COLLEAGUE -> "Meslektaş"
        ConnectionType.ROOMMATE -> "Ev arkadaşı"
        null -> "Bağlantı"
    }
}

private fun getDistanceText(lat: Double, lng: Double): String {
    // Mock calculation - in real app, calculate distance from current user
    val distance = (50..5000).random()
    return if (distance < 1000) {
        "${distance}m uzakta"
    } else {
        "${distance / 1000}km uzakta"
    }
}
