package com.example.nearbycart.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.alpha
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import android.widget.Toast
import androidx.compose.animation.animateColor
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import com.example.nearbycart.App
import com.example.nearbycart.R
import com.example.nearbycart.viewmodel.HomeViewModel
import com.example.nearbycart.viewmodel.ViewModelFactory
import com.example.nearbycart.ui.theme.ThemeState
import com.example.nearbycart.ui.components.AnimatedBackground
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onSearchClick: (String, Double, Double) -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: HomeViewModel = viewModel(
        factory = ViewModelFactory(LocalContext.current.applicationContext as App)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var currentLat by remember { mutableStateOf<Double?>(null) }
    var currentLng by remember { mutableStateOf<Double?>(null) }

    LaunchedEffect(Unit) {
        val svc = com.example.nearbycart.service.LocationService(context)
        val loc = svc.getCurrentLocation()
        currentLat = loc?.latitude
        currentLng = loc?.longitude
    }

    fun launchSearch(query: String) {
        coroutineScope.launch {
            try {
                isSearching = true
                
                // First try to get cached data for recent searches
                val cachedStores = viewModel.getCachedStoresForRecentSearch(query)
                
                // Cached data is used only as a fallback inside the ViewModel
                
                // No cached data, proceed with normal search
                var latLocal = currentLat
                var lngLocal = currentLng
                
                if (latLocal == null || lngLocal == null) {
                    val svc = com.example.nearbycart.service.LocationService(context)
                    val loc = svc.getCurrentLocation()
                    latLocal = loc?.latitude
                    lngLocal = loc?.longitude
                    currentLat = latLocal
                    currentLng = lngLocal
                }
                if (latLocal == null || lngLocal == null) {
                    // Fallback to a safe default (Bengaluru city center) and inform user
                    Toast.makeText(context, "Using default location", Toast.LENGTH_SHORT).show()
                    latLocal = 12.9352
                    lngLocal = 77.6145
                }
                onSearchClick(query, latLocal!!, lngLocal!!)
                isSearching = false
            } catch (e: Exception) {
                isSearching = false
                Toast.makeText(context, "Search failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(uiState.searchQuery) {
        if (uiState.searchQuery.isNotEmpty()) {
            launchSearch(uiState.searchQuery)
            viewModel.clearSearch()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "NearByCart",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineSmall,
                        color = PureWhite
                    )
                },
                actions = {
                    // Theme toggle buttons
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = { ThemeState.isDark = false },
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    if (!ThemeState.isDark) PureWhite.copy(alpha = 0.2f) else Color.Transparent,
                                    RoundedCornerShape(20.dp)
                                )
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_sun),
                                contentDescription = "Light Theme",
                                tint = if (!ThemeState.isDark) PureWhite else PureWhite.copy(alpha = 0.6f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { ThemeState.isDark = true },
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    if (ThemeState.isDark) PureWhite.copy(alpha = 0.2f) else Color.Transparent,
                                    RoundedCornerShape(20.dp)
                                )
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_moon),
                                contentDescription = "Dark Theme",
                                tint = if (ThemeState.isDark) PureWhite else PureWhite.copy(alpha = 0.6f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onSettingsClick) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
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
        ) {
            AnimatedBackground()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Banner (separate from main content)
                AnimatedVisibility(
                    visible = uiState.bannerMessage.isNotEmpty(),
                    enter = fadeIn(tween(1000)) + slideInHorizontally(tween(1000)) { -100 } + scaleIn(tween(1000)),
                    exit = fadeOut(tween(500)) + slideOutHorizontally(tween(500)) { -100 } + scaleOut(tween(500))
                ) {
                    val infiniteTransition = rememberInfiniteTransition(label = "banner_animation")
                    
                    // Scale animation for pulsing effect
                    val scale by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = 1.05f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "banner_scale"
                    )
                    
                    // Animated gradient colors for shimmer effect
                    val gradientColor1 by infiniteTransition.animateColor(
                        initialValue = PrimaryBlue,
                        targetValue = SecondaryBlue,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 3000 , easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "gradient_color_1"
                    )
                    
                    val gradientColor2 by infiniteTransition.animateColor(
                        initialValue = SecondaryBlue,
                        targetValue = PrimaryBlueLight,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 2500, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "gradient_color_2"
                    )
                    
                    val gradientColor3 by infiniteTransition.animateColor(
                        initialValue = PrimaryBlueLight,
                        targetValue = AccentBlue,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 2800, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "gradient_color_3"
                    )
                    
                    // Shimmer overlay effect
                    val shimmerAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.3f,
                        targetValue = 0.7f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "shimmer_alpha"
                    )
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(scale)
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.Transparent
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(gradientColor1, gradientColor2, gradientColor3)
                                        ),
                                        RoundedCornerShape(20.dp)
                                    )
                            ) {
                                // Shimmer overlay
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .alpha(shimmerAlpha)
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    PureWhite.copy(alpha = 0.4f),
                                                    Color.Transparent
                                                ),
                                                startX = 0f,
                                                endX = Float.POSITIVE_INFINITY
                                            ),
                                            RoundedCornerShape(20.dp)
                                        )
                                )
                                
                                Text(
                                    text = uiState.bannerMessage,
                                    modifier = Modifier.padding(20.dp),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = PureWhite
                                )
                            }
                        }
                    }
                }

                // Main content in single column
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (ThemeState.isDark) SurfaceDark else PureWhite
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Find Nearby Stores",
                            modifier = Modifier.padding(vertical = 4.dp),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight
                        )

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search for products or stores", color = DarkGray) },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null, tint = PrimaryBlue)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryBlue,
                                unfocusedBorderColor = MediumGray,
                                focusedContainerColor = if (ThemeState.isDark) SurfaceDark else PureWhite,
                                unfocusedContainerColor = if (ThemeState.isDark) SurfaceDark else PureWhite,
                                focusedTextColor = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight,
                                unfocusedTextColor = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight,
                                focusedLabelColor = PrimaryBlue,
                                unfocusedLabelColor = DarkGray
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )

                        Button(
                            onClick = { if (searchQuery.isNotEmpty()) launchSearch(searchQuery) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .padding(vertical = 4.dp),
                            enabled = searchQuery.isNotEmpty() && !isSearching,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (searchQuery.isNotEmpty() && !isSearching) PrimaryBlue else MediumGray,
                                disabledContainerColor = MediumGray
                            ),
                            shape = RoundedCornerShape(16.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                        ) {
                            Text(
                                text = if (isSearching) "Searching..." else "Search Nearby",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Featured Category (inside main card)
                        AnimatedVisibility(
                            visible = uiState.featuredCategory.isNotEmpty(),
                            enter = fadeIn(tween(800)),
                            exit = fadeOut(tween(300))
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Featured Category",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { launchSearch(uiState.featuredCategory) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SecondaryBlue
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                                ) {
                                    Text(
                                        text = "Explore ${uiState.featuredCategory.replaceFirstChar { it.uppercase() }}",
                                        fontWeight = FontWeight.Medium,
                                        color = PureWhite
                                    )
                                }
                            }
                        }

                        // Recent Searches (inside main card)
                        AnimatedVisibility(
                            visible = uiState.recentSearches.isNotEmpty(),
                            enter = fadeIn(tween(1000)),
                            exit = fadeOut(tween(300))
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_history),
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        tint = PrimaryBlue
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Recent Searches",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    items(uiState.recentSearches) { search ->
                                        Card(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(20.dp))
                                                .clickable { launchSearch(search.query) },
                                            colors = CardDefaults.cardColors(
                                                containerColor = PrimaryBlueLight
                                            ),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                            shape = RoundedCornerShape(20.dp)
                                        ) {
                                            Text(
                                                text = search.query,
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (ThemeState.isDark) OnSurfaceDark else OnSurfaceLight
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
