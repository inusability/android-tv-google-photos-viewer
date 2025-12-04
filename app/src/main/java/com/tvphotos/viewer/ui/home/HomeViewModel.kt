package com.tvphotos.viewer.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tvphotos.viewer.data.remote.GooglePhotosService
import com.tvphotos.viewer.data.repository.AuthRepository
import com.tvphotos.viewer.data.repository.PhotosRepository
import com.tvphotos.viewer.domain.model.Album
import com.tvphotos.viewer.domain.model.Photo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * UI state for home screen
 */
data class HomeUiState(
    val isLoading: Boolean = false,
    val isSyncing: Boolean = false,
    val recentPhotos: List<Photo> = emptyList(),
    val albums: List<Album> = emptyList(),
    val error: String? = null,
    val userEmail: String? = null
)

/**
 * ViewModel for home screen
 * Manages photo and album loading with sync functionality
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val photosRepository: PhotosRepository,
    private val authRepository: AuthRepository,
    private val photosService: GooglePhotosService
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    init {
        loadData()
        initializePhotosService()
    }
    
    /**
     * Initialize Google Photos service with credentials
     */
    private fun initializePhotosService() {
        viewModelScope.launch {
            try {
                val account = authRepository.getGoogleAccount()
                photosService.initialize(account)
                Timber.d("Photos service initialized")
            } catch (e: Exception) {
                Timber.e(e, "Error initializing photos service")
            }
        }
    }
    
    /**
     * Load data from local cache and trigger sync if needed
     */
    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                // Get user email
                val email = authRepository.getUserEmail()
                
                // Observe local data
                combine(
                    photosRepository.getRecentPhotos(),
                    photosRepository.getNonEmptyAlbums()
                ) { photos, albums ->
                    HomeUiState(
                        isLoading = false,
                        recentPhotos = photos,
                        albums = albums,
                        userEmail = email
                    )
                }.collect { state ->
                    _uiState.value = state
                }
            } catch (e: Exception) {
                Timber.e(e, "Error loading data")
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = "Failed to load data: ${e.message}"
                    )
                }
            }
        }
        
        // Trigger initial sync if cache is empty
        viewModelScope.launch {
            val (photoCount, albumCount) = photosRepository.getCacheStats()
            if (photoCount == 0 || albumCount == 0) {
                Timber.d("Cache is empty, triggering initial sync")
                syncData()
            }
        }
    }
    
    /**
     * Sync data from Google Photos
     */
    fun syncData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, error = null) }
            
            try {
                // Sync albums first
                photosRepository.syncAlbums().fold(
                    onSuccess = {
                        Timber.d("Albums synced successfully")
                    },
                    onFailure = { error ->
                        Timber.e(error, "Album sync failed")
                        _uiState.update { 
                            it.copy(
                                isSyncing = false,
                                error = "Failed to sync albums: ${error.message}"
                            )
                        }
                        return@launch
                    }
                )
                
                // Then sync photos
                photosRepository.syncPhotos().fold(
                    onSuccess = {
                        Timber.d("Photos synced successfully")
                        _uiState.update { it.copy(isSyncing = false) }
                    },
                    onFailure = { error ->
                        Timber.e(error, "Photo sync failed")
                        _uiState.update { 
                            it.copy(
                                isSyncing = false,
                                error = "Failed to sync photos: ${error.message}"
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                Timber.e(e, "Sync failed")
                _uiState.update { 
                    it.copy(
                        isSyncing = false,
                        error = "Sync failed: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Sign out user
     */
    fun signOut() {
        viewModelScope.launch {
            try {
                authRepository.signOut()
                photosRepository.clearCache()
                Timber.d("User signed out and cache cleared")
            } catch (e: Exception) {
                Timber.e(e, "Error during sign out")
                _uiState.update { 
                    it.copy(error = "Failed to sign out: ${e.message}")
                }
            }
        }
    }
    
    /**
     * Clear error state
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
