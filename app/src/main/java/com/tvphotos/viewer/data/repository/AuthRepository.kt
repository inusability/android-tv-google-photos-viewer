package com.tvphotos.viewer.data.repository

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.tvphotos.viewer.R
import com.tvphotos.viewer.domain.model.AuthState
import com.tvphotos.viewer.util.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for handling authentication with Google Sign-In
 * Manages OAuth tokens and user session
 */
@Singleton
class AuthRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()
    
    private val encryptedPrefs = EncryptedSharedPreferences.create(
        context,
        Constants.PREFS_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    
    private val googleSignInClient: GoogleSignInClient by lazy {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestServerAuthCode(context.getString(R.string.default_web_client_id))
            .requestScopes(Scope(Constants.PHOTOS_API_SCOPE))
            .build()
        
        GoogleSignIn.getClient(context, gso)
    }
    
    init {
        // Check if user is already signed in
        checkExistingAuth()
    }
    
    /**
     * Get Google Sign-In client for UI
     */
    fun getSignInClient(): GoogleSignInClient = googleSignInClient
    
    /**
     * Check if user is already authenticated
     */
    private fun checkExistingAuth() {
        val lastSignedInAccount = GoogleSignIn.getLastSignedInAccount(context)
        if (lastSignedInAccount != null && hasPhotosScope(lastSignedInAccount)) {
            val email = lastSignedInAccount.email ?: "Unknown"
            _authState.value = AuthState.Authenticated(email)
            saveUserEmail(email)
        } else {
            _authState.value = AuthState.Unauthenticated
        }
    }
    
    /**
     * Handle successful sign-in
     */
    fun handleSignInSuccess(account: GoogleSignInAccount) {
        val email = account.email ?: "Unknown"
        saveUserEmail(email)
        _authState.value = AuthState.Authenticated(email)
        Timber.d("Sign-in successful for: $email")
    }
    
    /**
     * Handle sign-in failure
     */
    fun handleSignInFailure(error: String) {
        _authState.value = AuthState.Error(error)
        Timber.e("Sign-in failed: $error")
    }
    
    /**
     * Sign out the user
     */
    suspend fun signOut() {
        try {
            googleSignInClient.signOut()
            clearUserData()
            _authState.value = AuthState.Unauthenticated
            Timber.d("User signed out successfully")
        } catch (e: Exception) {
            Timber.e(e, "Error signing out")
            _authState.value = AuthState.Error("Failed to sign out")
        }
    }
    
    /**
     * Get Google Sign-In Account for API calls
     */
    fun getGoogleAccount(): GoogleSignInAccount? {
        return GoogleSignIn.getLastSignedInAccount(context)
    }
    
    /**
     * Check if account has required Photos scope
     */
    private fun hasPhotosScope(account: GoogleSignInAccount): Boolean {
        return account.grantedScopes.any { 
            it.scopeUri == Constants.PHOTOS_API_SCOPE 
        }
    }
    
    /**
     * Get current user email
     */
    fun getUserEmail(): String? {
        return encryptedPrefs.getString(Constants.KEY_USER_EMAIL, null)
    }
    
    /**
     * Save user email securely
     */
    private fun saveUserEmail(email: String) {
        encryptedPrefs.edit()
            .putString(Constants.KEY_USER_EMAIL, email)
            .apply()
    }
    
    /**
     * Clear all user data
     */
    private fun clearUserData() {
        encryptedPrefs.edit().clear().apply()
    }
    
    /**
     * Check if user is authenticated
     */
    fun isAuthenticated(): Boolean {
        return _authState.value is AuthState.Authenticated
    }

    /**
     * Enable demo mode (simulated authentication)
     */
    fun enableDemoMode() {
        val demoEmail = "demo@example.com"
        _authState.value = AuthState.Authenticated(demoEmail)
        Timber.d("Demo mode enabled")
    }

    /**
     * Reset auth state to unauthenticated
     */
    fun resetState() {
        _authState.value = AuthState.Unauthenticated
    }
}
