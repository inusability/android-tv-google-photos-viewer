package com.tvphotos.viewer.data.repository

import com.tvphotos.viewer.data.local.dao.AlbumDao
import com.tvphotos.viewer.data.local.dao.PhotoDao
import com.tvphotos.viewer.data.local.entity.PhotoEntity
import com.tvphotos.viewer.data.remote.GooglePhotosService
import com.tvphotos.viewer.domain.model.Photo
import io.mockk.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Unit tests for PhotosRepository
 * Tests offline-first caching and sync logic
 */
class PhotosRepositoryTest {
    
    private lateinit var repository: PhotosRepository
    private lateinit var photoDao: PhotoDao
    private lateinit var albumDao: AlbumDao
    private lateinit var photosService: GooglePhotosService
    
    @Before
    fun setup() {
        photoDao = mockk(relaxed = true)
        albumDao = mockk(relaxed = true)
        photosService = mockk(relaxed = true)
        
        repository = PhotosRepository(photoDao, albumDao, photosService)
    }
    
    @After
    fun tearDown() {
        unmockkAll()
    }
    
    @Test
    fun `getPhotos returns photos from local cache`() = runTest {
        // Given
        val mockPhotos = listOf(
            PhotoEntity(
                id = "1",
                baseUrl = "https://example.com/photo1",
                productUrl = "https://photos.google.com/photo1",
                mimeType = "image/jpeg",
                filename = "photo1.jpg",
                creationTime = System.currentTimeMillis(),
                width = 1920,
                height = 1080,
                description = null,
                albumId = null
            )
        )
        
        every { photoDao.getAllPhotos() } returns flowOf(mockPhotos)
        
        // When
        val result = repository.getPhotos().first()
        
        // Then
        assertEquals(1, result.size)
        assertEquals("1", result[0].id)
        assertEquals("photo1.jpg", result[0].filename)
    }
    
    @Test
    fun `syncPhotos fetches from API and caches locally`() = runTest {
        // Given
        val mockApiPhotos = listOf(
            Photo(
                id = "1",
                baseUrl = "https://example.com/photo1",
                productUrl = "https://photos.google.com/photo1",
                mimeType = "image/jpeg",
                filename = "photo1.jpg",
                creationTime = System.currentTimeMillis(),
                width = 1920,
                height = 1080
            )
        )
        
        coEvery { photosService.fetchMediaItems(any(), any()) } returns 
            Result.success(Pair(mockApiPhotos, null))
        
        // When
        val result = repository.syncPhotos()
        
        // Then
        assertTrue(result.isSuccess)
        coVerify { photoDao.insertPhotos(any()) }
    }
    
    @Test
    fun `syncPhotos handles API failure gracefully`() = runTest {
        // Given
        val exception = Exception("Network error")
        coEvery { photosService.fetchMediaItems(any(), any()) } returns 
            Result.failure(exception)
        
        // When
        val result = repository.syncPhotos()
        
        // Then
        assertTrue(result.isFailure)
        coVerify(exactly = 0) { photoDao.insertPhotos(any()) }
    }
    
    @Test
    fun `clearCache deletes all photos and albums`() = runTest {
        // When
        repository.clearCache()
        
        // Then
        coVerify { photoDao.deleteAllPhotos() }
        coVerify { albumDao.deleteAllAlbums() }
    }
}
