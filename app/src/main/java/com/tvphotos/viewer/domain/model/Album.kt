package com.tvphotos.viewer.domain.model

/**
 * Domain model representing an album
 */
data class Album(
    val id: String,
    val title: String,
    val productUrl: String,
    val coverPhotoBaseUrl: String?,
    val mediaItemsCount: Long,
    val isWriteable: Boolean = false
) {
    /**
     * Get album cover thumbnail URL
     */
    fun getCoverThumbnailUrl(size: Int = 400): String {
        return coverPhotoBaseUrl?.let { "$it=w$size-h$size-c" } ?: ""
    }
    
    /**
     * Format media items count for display
     */
    fun getFormattedCount(): String {
        return when {
            mediaItemsCount == 0L -> "Empty"
            mediaItemsCount == 1L -> "1 photo"
            else -> "$mediaItemsCount photos"
        }
    }
}
