package com.tvphotos.viewer.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.tvphotos.viewer.data.remote.GooglePhotosService
import com.tvphotos.viewer.data.repository.AuthRepository
import com.tvphotos.viewer.data.repository.PhotosRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber

/**
 * Background worker for periodic photo synchronization
 * Runs every 6 hours to keep local cache up to date
 */
@HiltWorker
class PhotoSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val photosRepository: PhotosRepository,
    private val authRepository: AuthRepository,
    private val photosService: GooglePhotosService
) : CoroutineWorker(appContext, workerParams) {
    
    override suspend fun doWork(): Result {
        return try {
            Timber.d("Starting background photo sync")
            
            // Check if user is authenticated
            if (!authRepository.isAuthenticated()) {
                Timber.w("User not authenticated, skipping sync")
                return Result.success()
            }
            
            // Initialize photos service with credentials
            val account = authRepository.getGoogleAccount()
            photosService.initialize(account)
            
            // Sync albums
            photosRepository.syncAlbums().fold(
                onSuccess = {
                    Timber.d("Background album sync successful")
                },
                onFailure = { error ->
                    Timber.e(error, "Background album sync failed")
                    return Result.retry()
                }
            )
            
            // Sync photos
            photosRepository.syncPhotos().fold(
                onSuccess = {
                    Timber.d("Background photo sync successful")
                },
                onFailure = { error ->
                    Timber.e(error, "Background photo sync failed")
                    return Result.retry()
                }
            )
            
            Timber.i("Background sync completed successfully")
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "Background sync failed with exception")
            Result.retry()
        }
    }
}
