package com.tvphotos.viewer.data.repository

import com.tvphotos.viewer.data.local.dao.AlbumDao
import com.tvphotos.viewer.data.local.dao.PhotoDao
import com.tvphotos.viewer.data.local.entity.AlbumEntity
import com.tvphotos.viewer.data.local.entity.PhotoEntity
import com.tvphotos.viewer.data.remote.GooglePhotosService
import com.tvphotos.viewer.domain.model.Album
import com.tvphotos.viewer.domain.model.Photo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for photos and albums
 * Implements offline-first strategy with Room caching
 */
@Singleton
class PhotosRepository @Inject constructor(
    private val photoDao: PhotoDao,
    private val albumDao: AlbumDao,
    private val photosService: GooglePhotosService
) {
    
    /**
     * Get all photos from local cache
     */
    fun getPhotos(): Flow<List<Photo>> {
        return photoDao.getAllPhotos().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }
    
    /**
     * Get recent photos (last 100)
     */
    fun getRecentPhotos(): Flow<List<Photo>> {
        return photoDao.getRecentPhotos().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }
    
    /**
     * Get photos by album ID
     */
    fun getPhotosByAlbum(albumId: String): Flow<List<Photo>> {
        return photoDao.getPhotosByAlbum(albumId).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }
    
    /**
     * Get all albums from local cache
     */
    fun getAlbums(): Flow<List<Album>> {
        return albumDao.getAllAlbums().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }
    
    /**
     * Get non-empty albums
     */
    fun getNonEmptyAlbums(): Flow<List<Album>> {
        return albumDao.getNonEmptyAlbums().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }
    
    /**
     * Sync photos from Google Photos API
     * Fetches all pages and caches locally
     */
    suspend fun syncPhotos(): Result<Unit> {
        return try {
            var pageToken: String? = null
            var totalSynced = 0
            
            do {
                val result = photosService.fetchMediaItems(pageToken)
                
                result.fold(
                    onSuccess = { (photos, nextToken) ->
                        // Cache photos locally
                        val entities = photos.map { PhotoEntity.fromDomainModel(it) }
                        photoDao.insertPhotos(entities)
                        
                        totalSynced += photos.size
                        pageToken = nextToken
                        
                        Timber.d("Synced ${photos.size} photos, total: $totalSynced")
                    },
                    onFailure = { error ->
                        Timber.e(error, "Error syncing photos")
                        return Result.failure(error)
                    }
                )
            } while (pageToken != null)
            
            Timber.i("Photo sync completed: $totalSynced photos")
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Photo sync failed")
            Result.failure(e)
        }
    }
    
    /**
     * Sync albums from Google Photos API
     */
    suspend fun syncAlbums(): Result<Unit> {
        return try {
            var pageToken: String? = null
            var totalSynced = 0
            
            do {
                val result = photosService.fetchAlbums(pageToken)
                
                result.fold(
                    onSuccess = { (albums, nextToken) ->
                        // Cache albums locally
                        val entities = albums.map { AlbumEntity.fromDomainModel(it) }
                        albumDao.insertAlbums(entities)
                        
                        totalSynced += albums.size
                        pageToken = nextToken
                        
                        Timber.d("Synced ${albums.size} albums, total: $totalSynced")
                    },
                    onFailure = { error ->
                        Timber.e(error, "Error syncing albums")
                        return Result.failure(error)
                    }
                )
            } while (pageToken != null)
            
            Timber.i("Album sync completed: $totalSynced albums")
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Album sync failed")
            Result.failure(e)
        }
    }
    
    /**
     * Sync photos for a specific album
     */
    suspend fun syncAlbumPhotos(albumId: String): Result<Unit> {
        return try {
            var pageToken: String? = null
            var totalSynced = 0
            
            do {
                val result = photosService.fetchMediaItems(pageToken, albumId)
                
                result.fold(
                    onSuccess = { (photos, nextToken) ->
                        val entities = photos.map { PhotoEntity.fromDomainModel(it) }
                        photoDao.insertPhotos(entities)
                        
                        totalSynced += photos.size
                        pageToken = nextToken
                    },
                    onFailure = { error ->
                        Timber.e(error, "Error syncing album photos")
                        return Result.failure(error)
                    }
                )
            } while (pageToken != null)
            
            Timber.i("Album photos sync completed: $totalSynced photos")
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Album photos sync failed")
            Result.failure(e)
        }
    }
    
    /**
     * Get photo by ID
     */
    suspend fun getPhotoById(photoId: String): Photo? {
        return photoDao.getPhotoById(photoId)?.toDomainModel()
    }
    
    /**
     * Get album by ID
     */
    suspend fun getAlbumById(albumId: String): Album? {
        return albumDao.getAlbumById(albumId)?.toDomainModel()
    }
    
    /**
     * Clear all cached data
     */
    suspend fun clearCache() {
        photoDao.deleteAllPhotos()
        albumDao.deleteAllAlbums()
        Timber.i("Cache cleared")
    }
    
    /**
     * Get cache statistics
     */
    suspend fun getCacheStats(): Pair<Int, Int> {
        val photoCount = photoDao.getPhotoCount()
        val albumCount = albumDao.getAlbumCount()
        return Pair(photoCount, albumCount)
    }

    /**
     * Load mock data for demo mode
     */
    suspend fun loadMockData() {
        try {
            clearCache()
            
            val mockAlbums = com.tvphotos.viewer.data.MockDataProvider.getMockAlbums()
            val mockPhotos = com.tvphotos.viewer.data.MockDataProvider.getMockPhotos()
            
            val albumEntities = mockAlbums.map { AlbumEntity.fromDomainModel(it) }
            val photoEntities = mockPhotos.map { PhotoEntity.fromDomainModel(it) }
            
            albumDao.insertAlbums(albumEntities)
            photoDao.insertPhotos(photoEntities)
            
            Timber.i("Mock data loaded: ${mockAlbums.size} albums, ${mockPhotos.size} photos")
        } catch (e: Exception) {
            Timber.e(e, "Failed to load mock data")
            throw e
        }
    }
}
