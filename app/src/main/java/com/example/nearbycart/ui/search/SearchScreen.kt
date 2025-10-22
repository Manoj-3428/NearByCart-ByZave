package com.example.nearbycart.ui.search

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.util.Locale
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.request.ImageRequest
import com.example.nearbycart.App
import com.example.nearbycart.R
import com.example.nearbycart.data.Store
import com.example.nearbycart.viewmodel.FavoritesViewModel
import com.example.nearbycart.viewmodel.SavedItemsViewModel
import com.example.nearbycart.viewmodel.SearchViewModel
import com.example.nearbycart.viewmodel.ViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    query: String,
    lat: Double,
    lng: Double,
    apiKey: String,
    onBackClick: () -> Unit,
    onMapClick: () -> Unit = {},
    viewModel: SearchViewModel = viewModel(
        factory = ViewModelFactory(LocalContext.current.applicationContext as App)
    ),
    favoritesViewModel: FavoritesViewModel = viewModel(
        factory = ViewModelFactory(LocalContext.current.applicationContext as App)
    ),
    savedItemsViewModel: SavedItemsViewModel = viewModel(
        factory = ViewModelFactory(LocalContext.current.applicationContext as App)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favoriteStatuses by favoritesViewModel.favoriteStatuses.collectAsStateWithLifecycle()
    val savedStatuses by savedItemsViewModel.savedStatuses.collectAsStateWithLifecycle()
    val context = LocalContext.current
    
    var showFavoriteDialog by remember { mutableStateOf(false) }
    var selectedStore by remember { mutableStateOf<Store?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(query) {
        println("SearchScreen: LaunchedEffect triggered with query: $query, lat: $lat, lng: $lng")
        viewModel.searchStores(query, lat, lng, apiKey)
        println("SearchScreen: searchStores call completed")
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Search Results",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite
                        )
                        if (uiState.isOffline && uiState.stores.isNotEmpty()) {
                            Text(
                                text = "Offline Mode",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Yellow.copy(alpha = 0.9f)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = PureWhite
                        )
                    }
                },
                actions = {
                    if (uiState.stores.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                println("SearchScreen: Navigating to map with ${uiState.stores.size} stores")
                                onMapClick()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "View on Map",
                                tint = PureWhite
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryBlue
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
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    LoadingScreen()
                }
                uiState.stores.isEmpty() -> {
                    EmptyStateScreen(query = query)
                }
                else -> {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Offline mode banner
                        AnimatedVisibility(
                            visible = uiState.isOffline && uiState.stores.isNotEmpty(),
                            enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { -it }
                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFFFA500).copy(alpha = 0.95f)
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_history),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "📱 Offline - Showing cached results",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        
                        // Store list
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(800)) + slideInVertically(tween(800)) { 30 }
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                itemsIndexed(uiState.stores) { _, store ->
                                    AnimatedVisibility(
                                        visible = true,
                                        enter = fadeIn(tween(600)) + 
                                               slideInHorizontally(tween(600)) { 50 }
                                    ) {
                                        EnhancedStoreCard(
                                            store = store,
                                            index = 0,
                                            onDirectionsClick = {
                                                val intent = Intent(
                                                    Intent.ACTION_VIEW,
                                                    Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${store.lat},${store.lng}")
                                                )
                                                context.startActivity(intent)
                                            },
                                            onFavoriteClick = { store ->
                                                if (favoriteStatuses[store.id] == true) {
                                                    // Already favorite, remove directly
                                                    favoritesViewModel.toggleFavorite(store)
                                                } else {
                                                    // Not favorite, show confirmation dialog
                                                    selectedStore = store
                                                    showFavoriteDialog = true
                                                }
                                            },
                                            isFavorite = favoriteStatuses[store.id] ?: false,
                                            onBookmarkClick = { store ->
                                                val wasSaved = savedStatuses[store.id] ?: false
                                                savedItemsViewModel.toggleSavedItem(store)
                                                
                                                // Show SnackBar
                                                if (wasSaved) {
                                                    Toast.makeText(context, "Removed from saved", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    Toast.makeText(context, "Added to saved", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            isSaved = savedStatuses[store.id] ?: false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            uiState.error?.let { error ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { 50 }
                ) {
                    Card(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                            .fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Text(
                            text = error,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
        
        // Favorite confirmation dialog
        if (showFavoriteDialog && selectedStore != null) {
            AlertDialog(
                onDismissRequest = { 
                    showFavoriteDialog = false
                    selectedStore = null
                },
                title = {
                    Text(
                        text = "Add to Favorites",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "Do you want to add \"${selectedStore?.name}\" to your favorites?",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            selectedStore?.let { store ->
                                favoritesViewModel.toggleFavorite(store)
                            }
                            showFavoriteDialog = false
                            selectedStore = null
                        }
                    ) {
                        Text(
                            text = "Add",
                            color = Color(0xFFE91E63),
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showFavoriteDialog = false
                            selectedStore = null
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Animated loading indicator
            val rotation by animateFloatAsState(
                targetValue = 360f,
                animationSpec = tween(1000),
                label = "rotation"
            )
            
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .graphicsLayer { rotationZ = rotation }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.3f),
                                Color(0xFF667eea).copy(alpha = 0.8f)
                            )
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(60.dp)
                )
            }
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Finding nearby stores...",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Searching for the best matches",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun EmptyStateScreen(query: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Animated empty state icon
            AnimatedVisibility(
                visible = true,
                enter = scaleIn(tween(600)) + fadeIn(tween(600))
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.3f),
                                    Color(0xFF667eea).copy(alpha = 0.8f)
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_store),
                        contentDescription = null,
                        modifier = Modifier.size(60.dp),
                        tint = Color.White
                    )
                }
            }
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "No stores in this radius",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Try increasing the radius or searching a broader term",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
                
            }
        }
    }
}

@Composable
fun EnhancedStoreCard(
    store: Store,
    index: Int,
    onDirectionsClick: () -> Unit,
    onFavoriteClick: (Store) -> Unit = {},
    isFavorite: Boolean = false,
    onBookmarkClick: (Store) -> Unit = {},
    isSaved: Boolean = false
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.6f),
        label = "scale"
    )
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { 
                isPressed = !isPressed
                onDirectionsClick()
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (ThemeState.isDark) SurfaceDark else PureWhite
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Image section with geo tag overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                // Store image
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(store.photoUrl ?: store.icon)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Store image",
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF667eea).copy(alpha = 0.3f),
                                            Color(0xFF764ba2).copy(alpha = 0.5f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    },
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF667eea),
                                            Color(0xFF764ba2)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_store),
                                contentDescription = "Store",
                                modifier = Modifier.size(60.dp),
                                tint = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                )
                
                // Gradient overlay at bottom for better text readability
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.4f)
                                )
                            )
                        )
                )
                
                // Geo tag icon in top-right corner
                Box(
                    modifier = Modifier
                        .padding(12.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.95f))
                        .align(Alignment.TopEnd),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_geo_tag),
                        contentDescription = "Location",
                        modifier = Modifier.size(20.dp),
                        tint = Color(0xFF667eea)
                    )
                }
                
                // Favorite icon in top-left corner (Instagram style)
                Box(
                    modifier = Modifier
                        .padding(16.dp)
                        .size(32.dp)
                        .clickable { onFavoriteClick(store) }
                        .align(Alignment.TopStart),
                    contentAlignment = Alignment.Center
                ) {
                    // Black border for visibility
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                        modifier = Modifier.size(30.dp),
                        tint = Color.Black.copy(alpha = 0.8f)
                    )
                    // Main heart icon
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                        modifier = Modifier.size(28.dp),
                        tint = if (isFavorite) Color(0xFFE91E63) else Color.White
                    )
                }
                
                // Bookmark icon in bottom-right corner
                Box(
                    modifier = Modifier
                        .padding(16.dp)
                        .size(32.dp)
                        .clickable { onBookmarkClick(store) }
                        .align(Alignment.BottomEnd),
                    contentAlignment = Alignment.Center
                ) {
                    // Black border for visibility
                    Icon(
                        painter = painterResource(id = R.drawable.ic_bookmark),
                        contentDescription = if (isSaved) "Remove from saved" else "Save item",
                        modifier = Modifier.size(30.dp),
                        tint = Color.Black.copy(alpha = 0.8f)
                    )
                    // Main bookmark icon
                    Icon(
                        painter = painterResource(id = if (isSaved) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark),
                        contentDescription = if (isSaved) "Remove from saved" else "Save item",
                        modifier = Modifier.size(28.dp),
                        tint = if (isSaved) Color(0xFF4CAF50) else Color.White
                    )
                }
            }
            
            // Content section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Store name
                Text(
                    text = store.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                // Location
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = PrimaryBlue
                    )
                    Text(
                        text = store.vicinity,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DarkGray,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                
                // Distance and Rating
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Distance
                    store.distance?.let { distance ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF667eea).copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_geo_tag),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = Color(0xFF667eea)
                                )
                            }
                            Text(
                                text = "${String.format(Locale.getDefault(), "%.1f", distance)} km",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFF667eea),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    
                    // Rating
                    store.rating?.let { rating ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFFD700).copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = Color(0xFFFFD700)
                                )
                            }
                            Text(
                                text = String.format(Locale.getDefault(), "%.1f", rating),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFF2C3E50),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}