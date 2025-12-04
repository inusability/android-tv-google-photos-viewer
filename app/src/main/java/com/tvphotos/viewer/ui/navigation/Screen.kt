package com.tvphotos.viewer.ui.navigation

/**
 * Sealed class defining all navigation routes in the app
 */
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object Album : Screen("album/{albumId}") {
        fun createRoute(albumId: String) = "album/$albumId"
    }
    object PhotoViewer : Screen("photo/{photoId}?albumId={albumId}") {
        fun createRoute(photoId: String, albumId: String? = null): String {
            return if (albumId != null) {
                "photo/$photoId?albumId=$albumId"
            } else {
                "photo/$photoId"
            }
        }
    }
}
