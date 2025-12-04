package com.tvphotos.viewer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.tvphotos.viewer.domain.model.AuthState
import com.tvphotos.viewer.ui.album.AlbumScreen
import com.tvphotos.viewer.ui.home.HomeScreen
import com.tvphotos.viewer.ui.login.LoginScreen
import com.tvphotos.viewer.ui.login.LoginViewModel
import com.tvphotos.viewer.ui.viewer.PhotoViewerScreen

/**
 * Navigation graph for the app
 * Handles routing between all screens
 */
@Composable
fun AppNavigation(
    navController: NavHostController,
    loginViewModel: LoginViewModel = hiltViewModel()
) {
    val authState by loginViewModel.authState.collectAsState()
    
    // Determine start destination based on auth state
    val startDestination = if (authState is AuthState.Authenticated) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }
    
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Login screen
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        
        // Home screen
        composable(Screen.Home.route) {
            HomeScreen(
                onPhotoClick = { photoId, albumId ->
                    navController.navigate(Screen.PhotoViewer.createRoute(photoId, albumId))
                },
                onAlbumClick = { albumId ->
                    navController.navigate(Screen.Album.createRoute(albumId))
                },
                onSignOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        // Album detail screen
        composable(
            route = Screen.Album.route,
            arguments = listOf(
                navArgument("albumId") { type = NavType.StringType }
            )
        ) {
            AlbumScreen(
                onPhotoClick = { photoId, albumId ->
                    navController.navigate(Screen.PhotoViewer.createRoute(photoId, albumId))
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        
        // Photo viewer screen
        composable(
            route = Screen.PhotoViewer.route,
            arguments = listOf(
                navArgument("photoId") { type = NavType.StringType },
                navArgument("albumId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            PhotoViewerScreen(
                onClose = {
                    navController.popBackStack()
                }
            )
        }
    }
}
