package com.tvphotos.viewer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.tvphotos.viewer.domain.model.Photo

/**
 * Room entity for caching photo metadata
 */
@Entity(tableName = "photos")
data class PhotoEntity(
    @PrimaryKey
    val id: String,
    val baseUrl: String,
    val productUrl: String,
    val mimeType: String,
    val filename: String,
    val creationTime: Long,
    val width: Int,
    val height: Int,
    val description: String?,
    val albumId: String?,
    val cachedAt: Long = System.currentTimeMillis()
) {
    /**
     * Convert entity to domain model
     */
    fun toDomainModel(): Photo {
        return Photo(
            id = id,
            baseUrl = baseUrl,
            productUrl = productUrl,
            mimeType = mimeType,
            filename = filename,
            creationTime = creationTime,
            width = width,
            height = height,
            description = description,
            albumId = albumId
        )
    }
    
    companion object {
        /**
         * Create entity from domain model
         */
        fun fromDomainModel(photo: Photo): PhotoEntity {
            return PhotoEntity(
                id = photo.id,
                baseUrl = photo.baseUrl,
                productUrl = photo.productUrl,
                mimeType = photo.mimeType,
                filename = photo.filename,
                creationTime = photo.creationTime,
                width = photo.width,
                height = photo.height,
                description = photo.description,
                albumId = photo.albumId
            )
        }
    }
}
