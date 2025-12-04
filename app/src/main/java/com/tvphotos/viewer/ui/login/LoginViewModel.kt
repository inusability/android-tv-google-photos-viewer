package com.tvphotos.viewer.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.tvphotos.viewer.data.remote.GooglePhotosService
import com.tvphotos.viewer.data.repository.AuthRepository
import com.tvphotos.viewer.data.repository.PhotosRepository
import com.tvphotos.viewer.domain.model.AuthState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * ViewModel for login screen
 * Manages authentication state and Google Sign-In flow
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val photosRepository: PhotosRepository,
    private val photosService: GooglePhotosService
) : ViewModel() {
    
    val authState: StateFlow<AuthState> = authRepository.authState
    
    /**
     * Get Google Sign-In client for launching sign-in intent
     */
    fun getSignInClient() = authRepository.getSignInClient()
    
    /**
     * Handle successful sign-in result
     */
    fun handleSignInSuccess(account: GoogleSignInAccount) {
        authRepository.handleSignInSuccess(account)
        // Initialize Photos API service with the authenticated account
        photosService.initialize(account)
        Timber.d("Photos service initialized after successful sign-in")
    }
    
    /**
     * Handle sign-in failure
     */
    fun handleSignInFailure(errorMessage: String) {
        authRepository.handleSignInFailure(errorMessage)
    }
    
    /**
     * Enter demo mode
     */
    fun enterDemoMode() {
        viewModelScope.launch {
            try {
                // Load mock data first
                photosRepository.loadMockData()
                // Then enable auth state
                authRepository.enableDemoMode()
            } catch (e: Exception) {
                handleSignInFailure("Failed to load demo mode: ${e.message}")
            }
        }
    }
    
    /**
     * Reset error state
     */
    fun resetError() {
        authRepository.resetState()
    }
}
