package com.tvphotos.viewer.domain.model

/**
 * Domain model representing a photo
 */
data class Photo(
    val id: String,
    val baseUrl: String,
    val productUrl: String,
    val mimeType: String,
    val filename: String,
    val creationTime: Long,
    val width: Int,
    val height: Int,
    val description: String? = null,
    val albumId: String? = null
) {
    /**
     * Get thumbnail URL with specified size
     */
    fun getThumbnailUrl(size: Int = 400): String {
        return "$baseUrl=w$size-h$size-c"
    }
    
    /**
     * Get preview URL optimized for TV display
     */
    fun getPreviewUrl(width: Int = 1920, height: Int = 1080): String {
        return "$baseUrl=w$width-h$height"
    }
    
    /**
     * Get full resolution URL (up to 16MP)
     */
    fun getFullResolutionUrl(): String {
        return "$baseUrl=d"
    }
    
    /**
     * Check if this is a video
     */
    fun isVideo(): Boolean {
        return mimeType.startsWith("video/")
    }
}
