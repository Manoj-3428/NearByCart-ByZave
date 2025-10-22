package com.example.nearbycart.ui.map

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nearbycart.App
import com.example.nearbycart.data.Store
import com.example.nearbycart.ui.theme.*
import com.example.nearbycart.viewmodel.MapResultsViewModel
import com.example.nearbycart.viewmodel.ViewModelFactory
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapResultsScreen(
    stores: List<Store>,
    onBackClick: () -> Unit,
    viewModel: MapResultsViewModel = viewModel(
        factory = ViewModelFactory(LocalContext.current.applicationContext as App)
    )
) {
    // Removed unused variables
    
    // Limit to top 10 stores for better performance and clarity
    val topStores = stores.take(10)
    
    // Debug log to track data
    LaunchedEffect(topStores) {
        println("MapResultsScreen: Received ${stores.size} stores, showing top ${topStores.size}")
        topStores.forEachIndexed { index, store ->
            println("MapResultsScreen: Store $index - ${store.name} at (${store.lat}, ${store.lng})")
        }
    }
    
    // Animation states
    var showMap by remember { mutableStateOf(false) }
    var animationPhase by remember { mutableIntStateOf(0) } // 0: India, 1: District, 2: Stores
    var isAnimating by remember { mutableStateOf(false) }
    
    // Colors for different stores
    val storeColors = listOf(
        Color(0xFFE91E63), // Pink
        Color(0xFF2196F3), // Blue
        Color(0xFF4CAF50), // Green
        Color(0xFFFF9800), // Orange
        Color(0xFF9C27B0), // Purple
        Color(0xFFF44336), // Red
        Color(0xFF00BCD4), // Cyan
        Color(0xFFFFEB3B)  // Yellow
    )
    
    // India center coordinates
    val indiaCenter = LatLng(20.5937, 78.9629)
    
    // Calculate bounds for top 10 stores
    val storeBounds = if (topStores.isNotEmpty()) {
        val lats = topStores.map { it.lat }
        val lngs = topStores.map { it.lng }
        val minLat = lats.minOrNull() ?: 0.0
        val maxLat = lats.maxOrNull() ?: 0.0
        val minLng = lngs.minOrNull() ?: 0.0
        val maxLng = lngs.maxOrNull() ?: 0.0
        LatLngBounds(
            LatLng(minLat - 0.005, minLng - 0.005),
            LatLng(maxLat + 0.005, maxLng + 0.005)
        )
    } else null
    
    // Camera positions for animation
    val indiaCameraPosition = CameraPosition.Builder()
        .target(indiaCenter)
        .zoom(4f)
        .build()
    
    val districtCameraPosition = storeBounds?.let { bounds ->
        CameraPosition.Builder()
            .target(LatLng(
                (bounds.southwest.latitude + bounds.northeast.latitude) / 2,
                (bounds.southwest.longitude + bounds.northeast.longitude) / 2
            ))
            .zoom(8f)
            .build()
    }
    
    val storesCameraPosition = storeBounds?.let { bounds ->
        CameraPosition.Builder()
            .target(LatLng(
                (bounds.southwest.latitude + bounds.northeast.latitude) / 2,
                (bounds.southwest.longitude + bounds.northeast.longitude) / 2
            ))
            .zoom(12f)
            .build()
    }
    
    // Enhanced animation coroutine with beautiful transitions
    LaunchedEffect(topStores) {
        println("MapResultsScreen: LaunchedEffect triggered with ${topStores.size} stores")
        if (topStores.isNotEmpty()) {
            println("MapResultsScreen: Starting beautiful map animation sequence")
            showMap = true
            isAnimating = true
            
            // Phase 0: Initial setup
            delay(800) // Smooth initial delay
            
            // Phase 1: Show India with smooth zoom
            animationPhase = 1
            println("MapResultsScreen: Phase 1 - Beautiful India view")
            delay(3000) // Longer duration for India view
            
            // Phase 2: Smooth transition to district
            animationPhase = 2
            println("MapResultsScreen: Phase 2 - Smooth transition to district")
            delay(2500) // Smooth district transition
            
            // Phase 3: Final zoom to stores with bounce effect
            animationPhase = 3
            println("MapResultsScreen: Phase 3 - Final zoom to stores")
            delay(2000) // Final store view
            
            // Phase 4: Animation complete
            animationPhase = 4
            isAnimating = false
            println("MapResultsScreen: Animation complete - showing ${topStores.size} stores")
        } else {
            println("MapResultsScreen: No stores available, map will not show")
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Store Locations",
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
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
            if (showMap && topStores.isNotEmpty()) {
                val cameraPositionState = rememberCameraPositionState {
                    position = indiaCameraPosition
                }
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(
                        isMyLocationEnabled = true,
                        mapType = MapType.NORMAL
                    ),
                    uiSettings = MapUiSettings(
                        zoomControlsEnabled = true,
                        compassEnabled = true,
                        myLocationButtonEnabled = true
                    ),
                    onMapLoaded = {
                        println("MapResultsScreen: GoogleMap loaded successfully")
                    }
                ) {
                    // Enhanced camera animation with smooth transitions
                    LaunchedEffect(animationPhase) {
                        when (animationPhase) {
                            1 -> {
                                cameraPositionState.animate(
                                    CameraUpdateFactory.newCameraPosition(indiaCameraPosition),
                                    3000
                                )
                            }
                            2 -> {
                                districtCameraPosition?.let { position ->
                                    cameraPositionState.animate(
                                        CameraUpdateFactory.newCameraPosition(position),
                                        2500
                                    )
                                }
                            }
                            3 -> {
                                storesCameraPosition?.let { position ->
                                    cameraPositionState.animate(
                                        CameraUpdateFactory.newCameraPosition(position),
                                        2000
                                    )
                                }
                            }
                        }
                    }

                    topStores.forEachIndexed { index, store ->
                        val storeColor = storeColors[index % storeColors.size]
                        val storePosition = LatLng(store.lat, store.lng)
                        val markerColor = when (index % storeColors.size) {
                            0 -> BitmapDescriptorFactory.HUE_RED
                            1 -> BitmapDescriptorFactory.HUE_BLUE
                            2 -> BitmapDescriptorFactory.HUE_GREEN
                            3 -> BitmapDescriptorFactory.HUE_ORANGE
                            4 -> BitmapDescriptorFactory.HUE_VIOLET
                            5 -> BitmapDescriptorFactory.HUE_YELLOW
                            6 -> BitmapDescriptorFactory.HUE_CYAN
                            7 -> BitmapDescriptorFactory.HUE_MAGENTA
                            else -> BitmapDescriptorFactory.HUE_RED
                        }
                        
                        Marker(
                            state = MarkerState(position = storePosition),
                            title = store.name,
                            snippet = "${store.vicinity}\nRating: ${store.rating ?: "N/A"}\nDistance: ${store.distance?.let { String.format(Locale.getDefault(), "%.1f km", it) } ?: "N/A"}",
                            icon = BitmapDescriptorFactory.defaultMarker(markerColor)
                        )
                        
                        // Add custom colored circle with store number
                        Circle(
                            center = storePosition,
                            radius = 150.0, // 150 meters
                            fillColor = storeColor.copy(alpha = 0.2f),
                            strokeColor = storeColor,
                            strokeWidth = 4f
                        )
                    }
                }

            } else {
                // Beautiful loading state with animation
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
                            animationSpec = tween(2000, easing = LinearEasing),
                            label = "rotation"
                        )
                        
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .graphicsLayer { rotationZ = rotation }
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            PrimaryBlue.copy(alpha = 0.3f),
                                            Color(0xFF4CAF50).copy(alpha = 0.8f)
                                        )
                                    ),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 4.dp,
                                modifier = Modifier.size(60.dp)
                            )
                        }
                        
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (topStores.isEmpty()) "No stores to display on map" else "Preparing beautiful map animation...",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight
                            )
                            if (topStores.isEmpty()) {
                                Text(
                                    text = "Please search for stores first",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight
                                )
                            } else {
                                Text(
                                    text = "Loading ${topStores.size} store locations with smooth animations",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight
                                )
                            }
                        }
                    }
                }
            }
            
            // Beautiful animated progress indicator
            if (showMap) {
                Card(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.95f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = PrimaryBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = when (animationPhase) {
                                    0 -> "Preparing map..."
                                    1 -> "Showing India view"
                                    2 -> "Moving to district"
                                    3 -> "Zooming to stores"
                                    4 -> "Map ready - Top ${topStores.size} stores"
                                    else -> "Map ready - Top ${topStores.size} stores"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight
                            )
                        }
                        
                        // Animated progress bar
                        if (isAnimating) {
                            val progress by animateFloatAsState(
                                targetValue = when (animationPhase) {
                                    0 -> 0.1f
                                    1 -> 0.3f
                                    2 -> 0.6f
                                    3 -> 0.9f
                                    4 -> 1.0f
                                    else -> 1.0f
                                },
                                animationSpec = spring(dampingRatio = 0.8f),
                                label = "progress"
                            )
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .background(
                                        Color.Gray.copy(alpha = 0.3f),
                                        CircleShape
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(progress)
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    PrimaryBlue,
                                                    Color(0xFF4CAF50)
                                                )
                                            ),
                                            CircleShape
                                        )
                                )
                            }
                        }
                    }
                }
            }
            
            
            // Floating Action Button to restart animation
            if (showMap && !isAnimating && topStores.isNotEmpty()) {
                var restartAnimation by remember { mutableStateOf(false) }
                
                // Handle restart animation
                LaunchedEffect(restartAnimation) {
                    if (restartAnimation) {
                        animationPhase = 0
                        isAnimating = true
                        delay(800)
                        animationPhase = 1
                        delay(3000)
                        animationPhase = 2
                        delay(2500)
                        animationPhase = 3
                        delay(2000)
                        animationPhase = 4
                        isAnimating = false
                        restartAnimation = false
                    }
                }
                
                FloatingActionButton(
                    onClick = {
                        restartAnimation = true
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    containerColor = PrimaryBlue,
                    contentColor = Color.White
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Restart Animation"
                    )
                }
            }
        }
    }
}



