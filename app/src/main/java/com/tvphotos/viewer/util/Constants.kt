package com.tvphotos.viewer.util

/**
 * Application-wide constants
 */
object Constants {
    // Google Photos API
    const val PHOTOS_API_SCOPE = "https://www.googleapis.com/auth/photoslibrary.readonly"
    const val PHOTOS_API_PAGE_SIZE = 50
    
    // Database
    const val DATABASE_NAME = "tv_photos_db"
    const val DATABASE_VERSION = 1
    
    // Preferences
    const val PREFS_NAME = "tv_photos_prefs"
    const val KEY_ACCESS_TOKEN = "access_token"
    const val KEY_REFRESH_TOKEN = "refresh_token"
    const val KEY_TOKEN_EXPIRY = "token_expiry"
    const val KEY_USER_EMAIL = "user_email"
    const val KEY_LAST_SYNC = "last_sync"
    
    // WorkManager
    const val SYNC_WORK_NAME = "photo_sync_work"
    const val SYNC_INTERVAL_HOURS = 6L
    
    // Image Loading
    const val IMAGE_CACHE_SIZE_MB = 250
    const val THUMBNAIL_SIZE = 400
    const val PREVIEW_SIZE = 1920
    
    // Pagination
    const val INITIAL_LOAD_SIZE = 30
    const val PAGE_SIZE = 20
    
    // Network
    const val NETWORK_TIMEOUT_SECONDS = 30L
    const val MAX_RETRY_ATTEMPTS = 3
    
    // UI
    const val PHOTO_GRID_COLUMNS = 4
    const val ALBUM_GRID_COLUMNS = 3
    const val ANIMATION_DURATION_MS = 300
}
