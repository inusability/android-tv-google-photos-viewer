package com.tvphotos.viewer.ui.home

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.tvphotos.viewer.data.remote.GooglePhotosService
import com.tvphotos.viewer.data.repository.AuthRepository
import com.tvphotos.viewer.data.repository.PhotosRepository
import com.tvphotos.viewer.domain.model.Album
import com.tvphotos.viewer.domain.model.Photo
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Unit tests for HomeViewModel
 * Tests data loading and sync functionality
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()
    
    private val testDispatcher = StandardTestDispatcher()
    
    private lateinit var viewModel: HomeViewModel
    private lateinit var photosRepository: PhotosRepository
    private lateinit var authRepository: AuthRepository
    private lateinit var photosService: GooglePhotosService
    
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        
        photosRepository = mockk(relaxed = true)
        authRepository = mockk(relaxed = true)
        photosService = mockk(relaxed = true)
        
        // Setup default mocks
        every { authRepository.getUserEmail() } returns "test@example.com"
        every { authRepository.getCredential() } returns mockk(relaxed = true)
        every { photosRepository.getRecentPhotos() } returns flowOf(emptyList())
        every { photosRepository.getNonEmptyAlbums() } returns flowOf(emptyList())
        coEvery { photosRepository.getCacheStats() } returns Pair(0, 0)
    }
    
    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }
    
    @Test
    fun `initial state is loading`() = runTest {
        // When
        viewModel = HomeViewModel(photosRepository, authRepository, photosService)
        
        // Then
        assertTrue(viewModel.uiState.value.isLoading)
    }
    
    @Test
    fun `loads photos and albums from repository`() = runTest {
        // Given
        val mockPhotos = listOf(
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
        
        val mockAlbums = listOf(
            Album(
                id = "1",
                title = "Test Album",
                productUrl = "https://photos.google.com/album1",
                coverPhotoBaseUrl = "https://example.com/cover1",
                mediaItemsCount = 10
            )
        )
        
        every { photosRepository.getRecentPhotos() } returns flowOf(mockPhotos)
        every { photosRepository.getNonEmptyAlbums() } returns flowOf(mockAlbums)
        
        // When
        viewModel = HomeViewModel(photosRepository, authRepository, photosService)
        advanceUntilIdle()
        
        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(1, state.recentPhotos.size)
        assertEquals(1, state.albums.size)
        assertEquals("test@example.com", state.userEmail)
    }
    
    @Test
    fun `syncData triggers repository sync`() = runTest {
        // Given
        viewModel = HomeViewModel(photosRepository, authRepository, photosService)
        coEvery { photosRepository.syncAlbums() } returns Result.success(Unit)
        coEvery { photosRepository.syncPhotos() } returns Result.success(Unit)
        
        // When
        viewModel.syncData()
        advanceUntilIdle()
        
        // Then
        coVerify { photosRepository.syncAlbums() }
        coVerify { photosRepository.syncPhotos() }
    }
    
    @Test
    fun `signOut clears cache and signs out`() = runTest {
        // Given
        viewModel = HomeViewModel(photosRepository, authRepository, photosService)
        coEvery { authRepository.signOut() } just Runs
        coEvery { photosRepository.clearCache() } just Runs
        
        // When
        viewModel.signOut()
        advanceUntilIdle()
        
        // Then
        coVerify { authRepository.signOut() }
        coVerify { photosRepository.clearCache() }
    }
}
