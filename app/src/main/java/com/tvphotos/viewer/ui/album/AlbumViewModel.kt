package com.tvphotos.viewer.ui.album

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tvphotos.viewer.data.repository.PhotosRepository
import com.tvphotos.viewer.domain.model.Album
import com.tvphotos.viewer.domain.model.Photo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * UI state for album screen
 */
data class AlbumUiState(
    val isLoading: Boolean = false,
    val album: Album? = null,
    val photos: List<Photo> = emptyList(),
    val error: String? = null
)

/**
 * ViewModel for album detail screen
 * Displays photos within a specific album
 */
@HiltViewModel
class AlbumViewModel @Inject constructor(
    private val photosRepository: PhotosRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val albumId: String = checkNotNull(savedStateHandle["albumId"])
    
    private val _uiState = MutableStateFlow(AlbumUiState())
    val uiState: StateFlow<AlbumUiState> = _uiState.asStateFlow()
    
    init {
        loadAlbumData()
    }
    
    /**
     * Load album and its photos
     */
    private fun loadAlbumData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                // Get album details
                val album = photosRepository.getAlbumById(albumId)
                
                if (album == null) {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = "Album not found"
                        )
                    }
                    return@launch
                }
                
                // Observe photos in this album
                photosRepository.getPhotosByAlbum(albumId).collect { photos ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            album = album,
                            photos = photos
                        )
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error loading album data")
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = "Failed to load album: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Refresh album photos from API
     */
    fun refreshPhotos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            photosRepository.syncAlbumPhotos(albumId).fold(
                onSuccess = {
                    Timber.d("Album photos refreshed")
                    _uiState.update { it.copy(isLoading = false) }
                },
                onFailure = { error ->
                    Timber.e(error, "Failed to refresh album photos")
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = "Failed to refresh: ${error.message}"
                        )
                    }
                }
            )
        }
    }
    
    /**
     * Clear error state
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
