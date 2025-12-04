package com.tvphotos.viewer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.tvphotos.viewer.domain.model.Album

/**
 * Room entity for caching album information
 */
@Entity(tableName = "albums")
data class AlbumEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val productUrl: String,
    val coverPhotoBaseUrl: String?,
    val mediaItemsCount: Long,
    val isWriteable: Boolean,
    val cachedAt: Long = System.currentTimeMillis()
) {
    /**
     * Convert entity to domain model
     */
    fun toDomainModel(): Album {
        return Album(
            id = id,
            title = title,
            productUrl = productUrl,
            coverPhotoBaseUrl = coverPhotoBaseUrl,
            mediaItemsCount = mediaItemsCount,
            isWriteable = isWriteable
        )
    }
    
    companion object {
        /**
         * Create entity from domain model
         */
        fun fromDomainModel(album: Album): AlbumEntity {
            return AlbumEntity(
                id = album.id,
                title = album.title,
                productUrl = album.productUrl,
                coverPhotoBaseUrl = album.coverPhotoBaseUrl,
                mediaItemsCount = album.mediaItemsCount,
                isWriteable = album.isWriteable
            )
        }
    }
}
