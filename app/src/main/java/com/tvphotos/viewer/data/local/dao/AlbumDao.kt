package com.tvphotos.viewer.data.local.dao

import androidx.room.*
import com.tvphotos.viewer.data.local.entity.AlbumEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for album operations
 */
@Dao
interface AlbumDao {
    
    /**
     * Get all albums ordered by title
     */
    @Query("SELECT * FROM albums ORDER BY title ASC")
    fun getAllAlbums(): Flow<List<AlbumEntity>>
    
    /**
     * Get a single album by ID
     */
    @Query("SELECT * FROM albums WHERE id = :albumId")
    suspend fun getAlbumById(albumId: String): AlbumEntity?
    
    /**
     * Get albums with photos (count > 0)
     */
    @Query("SELECT * FROM albums WHERE mediaItemsCount > 0 ORDER BY title ASC")
    fun getNonEmptyAlbums(): Flow<List<AlbumEntity>>
    
    /**
     * Insert a single album
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlbum(album: AlbumEntity)
    
    /**
     * Insert multiple albums
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlbums(albums: List<AlbumEntity>)
    
    /**
     * Delete an album
     */
    @Delete
    suspend fun deleteAlbum(album: AlbumEntity)
    
    /**
     * Delete all albums
     */
    @Query("DELETE FROM albums")
    suspend fun deleteAllAlbums()
    
    /**
     * Get total album count
     */
    @Query("SELECT COUNT(*) FROM albums")
    suspend fun getAlbumCount(): Int
    
    /**
     * Search albums by title
     */
    @Query("SELECT * FROM albums WHERE title LIKE '%' || :query || '%' ORDER BY title ASC")
    fun searchAlbums(query: String): Flow<List<AlbumEntity>>
}
