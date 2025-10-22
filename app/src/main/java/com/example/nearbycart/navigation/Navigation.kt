package com.example.nearbycart.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.nearbycart.App
import com.example.nearbycart.manager.SessionManager
import com.example.nearbycart.repository.AuthRepository
import com.example.nearbycart.ui.auth.AuthScreen
import com.example.nearbycart.ui.favorites.FavoritesScreen
import com.example.nearbycart.ui.home.HomeScreen
import com.example.nearbycart.ui.map.MapResultsScreen
import com.example.nearbycart.ui.map.TestMapScreen
import com.example.nearbycart.ui.profile.EditProfileScreen
import com.example.nearbycart.ui.saved.SavedStoresScreen
import com.example.nearbycart.ui.search.SearchScreen
import com.example.nearbycart.ui.settings.SettingsScreen
import com.example.nearbycart.ui.splash.SplashScreen
import com.example.nearbycart.viewmodel.SearchViewModel
import com.example.nearbycart.viewmodel.ViewModelFactory
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val sessionManager = remember {
        SessionManager(
            authRepository = AuthRepository(
                userDao = (context.applicationContext as App).database.userDao()
            ),
            context = context
        )
    }
    
    val sessionState by sessionManager.sessionState.collectAsStateWithLifecycle()
    var startDestination by remember { mutableStateOf("splash") }
    
    LaunchedEffect(sessionState.isLoading) {
        if (!sessionState.isLoading) {
            startDestination = if (sessionState.isLoggedIn) "home" else "auth"
        }
    }
    
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideInHorizontally(
                animationSpec = tween(300),
                initialOffsetX = { it }
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutHorizontally(
                animationSpec = tween(300),
                targetOffsetX = { -it }
            ) + fadeOut(animationSpec = tween(300))
        },
        popEnterTransition = {
            slideInHorizontally(
                animationSpec = tween(300),
                initialOffsetX = { -it }
            ) + fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutHorizontally(
                animationSpec = tween(300),
                targetOffsetX = { it }
            ) + fadeOut(animationSpec = tween(300))
        }
    ) {
        composable("splash") {
            SplashScreen()
        }
        
        composable("auth") {
            AuthScreen(
                onAuthSuccess = {
                    navController.navigate("home") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }

        composable("home") {
            HomeScreen(
                onSearchClick = { query, lat, lng ->
                    navController.navigate("search/$query/$lat/$lng")
                },
                onSettingsClick = {
                    navController.navigate("settings")
                }
            )
        }

        composable("search/{query}/{lat}/{lng}") { backStackEntry ->
            val query = backStackEntry.arguments?.getString("query") ?: ""
            val lat = backStackEntry.arguments?.getString("lat")?.toDoubleOrNull() ?: 12.9352
            val lng = backStackEntry.arguments?.getString("lng")?.toDoubleOrNull() ?: 77.6145
            
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("search/$query/$lat/$lng")
            }
            val searchViewModel: SearchViewModel = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = ViewModelFactory(context.applicationContext as App)
            )
            
            SearchScreen(
                query = query,
                lat = lat,
                lng = lng,
                apiKey = "AIzaSyAEvfhzbLi8iJFL8jtXwGwNasEts6ElAFc",
                onBackClick = {
                    navController.popBackStack()
                },
                onMapClick = {
                    navController.navigate("mapResults")
                },
                viewModel = searchViewModel
            )
        }
        

        composable("settings") {
            SettingsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onSignOutClick = {
                    sessionManager.signOut()
                    navController.navigate("auth") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onEditProfileClick = {
                    navController.navigate("editProfile")
                },
                onFavoritesClick = {
                    navController.navigate("favorites")
                },
                onSavedStoresClick = {
                    navController.navigate("savedStores")
                }
            )
        }
        
        composable("editProfile") {
            EditProfileScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        
        composable("favorites") {
            FavoritesScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable("savedStores") {
            SavedStoresScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable("mapResults") { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry("search/{query}/{lat}/{lng}")
            }
            val searchViewModel: SearchViewModel = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = ViewModelFactory(context.applicationContext as App)
            )
            val searchUiState by searchViewModel.uiState.collectAsStateWithLifecycle()
            
            MapResultsScreen(
                stores = searchUiState.stores,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable("testMap") {
            TestMapScreen()
        }
    }
}
