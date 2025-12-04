package com.tvphotos.viewer.data.local.dao

import androidx.room.*
import com.tvphotos.viewer.data.local.entity.PhotoEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for photo operations
 */
@Dao
interface PhotoDao {
    
    /**
     * Get all photos ordered by creation time (newest first)
     */
    @Query("SELECT * FROM photos ORDER BY creationTime DESC")
    fun getAllPhotos(): Flow<List<PhotoEntity>>
    
    /**
     * Get photos with pagination
     */
    @Query("SELECT * FROM photos ORDER BY creationTime DESC LIMIT :limit OFFSET :offset")
    suspend fun getPhotosPaged(limit: Int, offset: Int): List<PhotoEntity>
    
    /**
     * Get photos by album ID
     */
    @Query("SELECT * FROM photos WHERE albumId = :albumId ORDER BY creationTime DESC")
    fun getPhotosByAlbum(albumId: String): Flow<List<PhotoEntity>>
    
    /**
     * Get a single photo by ID
     */
    @Query("SELECT * FROM photos WHERE id = :photoId")
    suspend fun getPhotoById(photoId: String): PhotoEntity?
    
    /**
     * Get recent photos (last 100)
     */
    @Query("SELECT * FROM photos ORDER BY creationTime DESC LIMIT 100")
    fun getRecentPhotos(): Flow<List<PhotoEntity>>
    
    /**
     * Insert a single photo
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: PhotoEntity)
    
    /**
     * Insert multiple photos
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhotos(photos: List<PhotoEntity>)
    
    /**
     * Delete a photo
     */
    @Delete
    suspend fun deletePhoto(photo: PhotoEntity)
    
    /**
     * Delete all photos
     */
    @Query("DELETE FROM photos")
    suspend fun deleteAllPhotos()
    
    /**
     * Delete photos older than specified timestamp
     */
    @Query("DELETE FROM photos WHERE cachedAt < :timestamp")
    suspend fun deleteOldPhotos(timestamp: Long)
    
    /**
     * Get total photo count
     */
    @Query("SELECT COUNT(*) FROM photos")
    suspend fun getPhotoCount(): Int
    
    /**
     * Search photos by filename
     */
    @Query("SELECT * FROM photos WHERE filename LIKE '%' || :query || '%' ORDER BY creationTime DESC")
    fun searchPhotos(query: String): Flow<List<PhotoEntity>>
}
