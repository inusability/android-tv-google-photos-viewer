package com.tvphotos.viewer.ui.viewer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tvphotos.viewer.data.repository.PhotosRepository
import com.tvphotos.viewer.domain.model.Photo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * UI state for photo viewer
 */
data class PhotoViewerUiState(
    val isLoading: Boolean = false,
    val currentPhoto: Photo? = null,
    val allPhotos: List<Photo> = emptyList(),
    val currentIndex: Int = 0,
    val error: String? = null
) {
    val hasPrevious: Boolean get() = currentIndex > 0
    val hasNext: Boolean get() = currentIndex < allPhotos.size - 1
}

/**
 * ViewModel for full-screen photo viewer
 * Handles navigation between photos
 */
@HiltViewModel
class PhotoViewerViewModel @Inject constructor(
    private val photosRepository: PhotosRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val photoId: String = checkNotNull(savedStateHandle["photoId"])
    private val albumId: String? = savedStateHandle["albumId"]
    
    private val _uiState = MutableStateFlow(PhotoViewerUiState())
    val uiState: StateFlow<PhotoViewerUiState> = _uiState.asStateFlow()
    
    init {
        loadPhoto()
    }
    
    /**
     * Load photo and surrounding photos for navigation
     */
    private fun loadPhoto() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                // Get the current photo
                val photo = photosRepository.getPhotoById(photoId)
                
                if (photo == null) {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = "Photo not found"
                        )
                    }
                    return@launch
                }
                
                // Get all photos (from album or all photos)
                val photosFlow = if (albumId != null) {
                    photosRepository.getPhotosByAlbum(albumId)
                } else {
                    photosRepository.getRecentPhotos()
                }
                
                photosFlow.collect { photos ->
                    val currentIndex = photos.indexOfFirst { it.id == photoId }
                    
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            currentPhoto = photo,
                            allPhotos = photos,
                            currentIndex = if (currentIndex >= 0) currentIndex else 0
                        )
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error loading photo")
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = "Failed to load photo: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Navigate to previous photo
     */
    fun previousPhoto() {
        val state = _uiState.value
        if (state.hasPrevious) {
            val newIndex = state.currentIndex - 1
            val newPhoto = state.allPhotos[newIndex]
            
            _uiState.update { 
                it.copy(
                    currentPhoto = newPhoto,
                    currentIndex = newIndex
                )
            }
        }
    }
    
    /**
     * Navigate to next photo
     */
    fun nextPhoto() {
        val state = _uiState.value
        if (state.hasNext) {
            val newIndex = state.currentIndex + 1
            val newPhoto = state.allPhotos[newIndex]
            
            _uiState.update { 
                it.copy(
                    currentPhoto = newPhoto,
                    currentIndex = newIndex
                )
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
