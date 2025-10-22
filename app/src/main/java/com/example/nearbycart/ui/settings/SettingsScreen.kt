package com.example.nearbycart.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.nearbycart.ui.theme.AccentBlue
import com.example.nearbycart.ui.theme.DarkGray
import com.example.nearbycart.ui.theme.MediumGray
import com.example.nearbycart.ui.theme.OnSurfaceDark
import com.example.nearbycart.ui.theme.OnSurfaceLight
import com.example.nearbycart.ui.theme.PrimaryBlue
import com.example.nearbycart.ui.theme.PrimaryBlueLight
import com.example.nearbycart.ui.theme.PureWhite
import com.example.nearbycart.ui.theme.SecondaryBlue
import com.example.nearbycart.ui.theme.SurfaceDark
import com.example.nearbycart.ui.theme.SurfaceLight
import com.example.nearbycart.ui.theme.ThemeState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.example.nearbycart.App
import com.example.nearbycart.R
import com.example.nearbycart.viewmodel.SettingsViewModel
import com.example.nearbycart.viewmodel.ViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onSavedStoresClick: () -> Unit,
    viewModel: SettingsViewModel = viewModel(
        factory = ViewModelFactory(LocalContext.current.applicationContext as App)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showSignOutDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showSignOutDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Sign Out",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryBlue,
                    titleContentColor = PureWhite,
                    navigationIconContentColor = PureWhite,
                    actionIconContentColor = PureWhite
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (ThemeState.isDark) SurfaceDark else SurfaceLight
                )
        ) {
            // Animated background
            rememberInfiniteTransition().let { transition ->
                val animatedColor1 by transition.animateColor(
                    initialValue = PrimaryBlue.copy(alpha = 0.03f),
                    targetValue = SecondaryBlue.copy(alpha = 0.08f),
                    animationSpec = infiniteRepeatable(
                        animation = tween(3000),
                        repeatMode = RepeatMode.Reverse
                    )
                )
                val animatedColor2 by transition.animateColor(
                    initialValue = AccentBlue.copy(alpha = 0.05f),
                    targetValue = PrimaryBlue.copy(alpha = 0.02f),
                    animationSpec = infiniteRepeatable(
                        animation = tween(4000),
                        repeatMode = RepeatMode.Reverse
                    )
                )
                
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(animatedColor1, animatedColor2)
                            )
                        )
                )
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(800)) + slideInHorizontally(tween(800)) { -50 },
                        exit = fadeOut(tween(300)) + slideOutHorizontally(tween(300)) { -50 }
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = PrimaryBlue.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = PureWhite.copy(alpha = 0.95f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                        tint = PrimaryBlue
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Search Radius",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight
                                    )
                                }

                                Text(
                                    text = "${uiState.searchRadius.toInt()} km",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = PrimaryBlue,
                                    fontWeight = FontWeight.Medium
                                )

                                Slider(
                                    value = uiState.searchRadius,
                                    onValueChange = { viewModel.setSearchRadius(it) },
                                    valueRange = 1f..10f,
                                    steps = 8,
                                    colors = androidx.compose.material3.SliderDefaults.colors(
                                        thumbColor = PrimaryBlue,
                                        activeTrackColor = PrimaryBlue
                                    )
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "1 km",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DarkGray
                                    )
                                    Text(
                                        text = "10 km",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DarkGray
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(900)) + slideInHorizontally(tween(900)) { 50 },
                        exit = fadeOut(tween(300)) + slideOutHorizontally(tween(300)) { 50 }
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = AccentBlue.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = PureWhite.copy(alpha = 0.95f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                        tint = PrimaryBlue
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Profile",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight
                                    )
                                }

                                Text(
                                    text = "Manage your profile information and preferences",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DarkGray
                                )

                                Button(
                                    onClick = onEditProfileClick,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PrimaryBlue
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "Edit Profile",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = PureWhite
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(1200)) + slideInHorizontally(tween(1200)) { 50 },
                        exit = fadeOut(tween(300)) + slideOutHorizontally(tween(300)) { 50 }
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = AccentBlue.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = PureWhite.copy(alpha = 0.95f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                        tint = Color(0xFFE91E63)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Favorites",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight
                                    )
                                }

                                Text(
                                    text = "View and manage your favorite stores",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DarkGray
                                )

                                Button(
                                    onClick = onFavoritesClick,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFE91E63)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "View Favorites",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = PureWhite
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(1400)) + slideInHorizontally(tween(1400)) { 50 },
                        exit = fadeOut(tween(300)) + slideOutHorizontally(tween(300)) { 50 }
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = Color(0xFF4CAF50).copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = PureWhite.copy(alpha = 0.95f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_bookmark),
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                        tint = Color(0xFF4CAF50)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Saved Stores",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight
                                    )
                                }

                                Text(
                                    text = "View and manage your saved stores",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DarkGray
                                )

                                Button(
                                    onClick = onSavedStoresClick,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF4CAF50)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "View Saved Stores",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = PureWhite
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(1000)) + slideInHorizontally(tween(1000)) { 50 },
                        exit = fadeOut(tween(300)) + slideOutHorizontally(tween(300)) { 50 }
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = SecondaryBlue.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = PureWhite.copy(alpha = 0.95f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Settings,
                                            contentDescription = null,
                                            modifier = Modifier.size(24.dp),
                                            tint = PrimaryBlue
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = "Location Settings",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight
                                        )
                                    }
                                    Switch(
                                        checked = uiState.useLocationAuto,
                                        onCheckedChange = { viewModel.setUseLocationAuto(it) },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            checkedThumbColor = PureWhite,
                                            checkedTrackColor = PrimaryBlue,
                                            uncheckedThumbColor = PureWhite,
                                            uncheckedTrackColor = MediumGray
                                        )
                                    )
                                }

                                Text(
                                    text = "Allow app to access your location for nearby searches",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DarkGray
                                )
                            }
                        }
                    }
                }

                item {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(1200)) + slideInHorizontally(tween(1200)) { -50 },
                        exit = fadeOut(tween(300)) + slideOutHorizontally(tween(300)) { -50 }
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = AccentBlue.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = PureWhite.copy(alpha = 0.95f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                        tint = PrimaryBlue
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Remote Config Debug",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Default Radius:",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight
                                    )
                                    Text(
                                        text = "${uiState.defaultRadius} km",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = PrimaryBlue
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Featured Category:",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight
                                    )
                                    Text(
                                        text = uiState.featuredCategory,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = PrimaryBlue
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Banner Message:",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight
                                    )
                                    Text(
                                        text = uiState.bannerMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = PrimaryBlue,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
                
                item {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(1400)) + slideInHorizontally(tween(1400)) { 50 },
                        exit = fadeOut(tween(300)) + slideOutHorizontally(tween(300)) { 50 }
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = PrimaryBlue.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = PrimaryBlue
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Button(
                                onClick = { /* Save settings logic */ },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .padding(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Transparent
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Save Settings",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                            }
                        }
                    }
                }
                
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            // Sign Out Dialog
            if (showSignOutDialog) {
                AlertDialog(
                    onDismissRequest = { showSignOutDialog = false },
                    title = {
                        Text(
                            text = "Sign Out",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    },
                    text = {
                        Text(
                            text = "Are you sure you want to sign out?",
                            color = Color.White
                        )
                    },
                    containerColor = Color(0xFF2C3E50),
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showSignOutDialog = false
                                onSignOutClick()
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = Color(0xFF667eea)
                            )
                        ) {
                            Text(
                                text = "Sign Out",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showSignOutDialog = false },
                             colors = ButtonDefaults.textButtonColors(
                                 contentColor = Color.White
                             )
                        ) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}
