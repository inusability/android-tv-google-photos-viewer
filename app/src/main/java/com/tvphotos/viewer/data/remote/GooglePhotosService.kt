package com.tvphotos.viewer.data.remote

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.tvphotos.viewer.domain.model.Album
import com.tvphotos.viewer.domain.model.Photo
import com.tvphotos.viewer.util.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import timber.log.Timber
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Service for interacting with Google Photos Library API using Retrofit
 */
@Singleton
class GooglePhotosService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private var apiService: PhotosApiService? = null
    private var credential: GoogleAccountCredential? = null
    
    /**
     * Initialize the Photos API client with access token
     */
    fun initialize(account: GoogleSignInAccount?) {
        if (account == null) {
            Timber.e("Cannot initialize service with null account")
            return
        }

        try {
            // Store the account for token refresh
            credential = GoogleAccountCredential.usingOAuth2(
                context,
                listOf(Constants.PHOTOS_API_SCOPE)
            ).apply {
                selectedAccount = account.account
            }
            
            val authInterceptor = Interceptor { chain ->
                val originalRequest = chain.request()
                
                try {
                    // Get fresh token using GoogleAuthUtil
                    val token = com.google.android.gms.auth.GoogleAuthUtil.getToken(
                        context,
                        account.account!!,
                        "oauth2:${Constants.PHOTOS_API_SCOPE}"
                    )
                    
                    if (token != null && token.isNotEmpty()) {
                        Timber.d("Using access token: ${token.take(20)}...")
                        val newRequest = originalRequest.newBuilder()
                            .header("Authorization", "Bearer $token")
                            .build()
                        chain.proceed(newRequest)
                    } else {
                        Timber.e("Access token is NULL or empty! Cannot authenticate API request")
                        chain.proceed(originalRequest)
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Error getting access token: ${e.message}")
                    chain.proceed(originalRequest)
                }
            }

            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            
            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(loggingInterceptor)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()
            
            val retrofit = Retrofit.Builder()
                .baseUrl("https://photoslibrary.googleapis.com/")
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            
            apiService = retrofit.create(PhotosApiService::class.java)
            Timber.d("Google Photos API service initialized")
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize Google Photos service")
        }
    }
    
    /**
     * Fetch albums from Google Photos
     */
    suspend fun fetchAlbums(pageToken: String? = null): Result<Pair<List<Album>, String?>> = withContext(Dispatchers.IO) {
        try {
            val service = apiService ?: return@withContext Result.failure(
                IllegalStateException("API service not initialized")
            )
            
            val response = service.listAlbums(
                pageSize = Constants.PHOTOS_API_PAGE_SIZE,
                pageToken = pageToken
            )
            
            val albums = response.albums?.mapNotNull { albumResponse ->
                try {
                    Album(
                        id = albumResponse.id ?: return@mapNotNull null,
                        title = albumResponse.title ?: "Untitled",
                        productUrl = albumResponse.productUrl ?: "",
                        coverPhotoBaseUrl = albumResponse.coverPhotoBaseUrl,
                        mediaItemsCount = albumResponse.mediaItemsCount?.toLongOrNull() ?: 0L,
                        isWriteable = albumResponse.isWriteable ?: false
                    )
                } catch (e: Exception) {
                    Timber.w(e, "Error parsing album")
                    null
                }
            } ?: emptyList()
            
            Result.success(Pair(albums, response.nextPageToken))
        } catch (e: Exception) {
            Timber.e(e, "Error fetching albums")
            Result.failure(e)
        }
    }
    
    /**
     * Fetch all media items (photos and videos)
     */
    suspend fun fetchMediaItems(
        pageToken: String? = null,
        albumId: String? = null
    ): Result<Pair<List<Photo>, String?>> = withContext(Dispatchers.IO) {
        try {
            val service = apiService ?: return@withContext Result.failure(
                IllegalStateException("API service not initialized")
            )
            
            val response = if (albumId != null) {
                // Search in specific album
                service.searchMediaItems(
                    request = SearchMediaItemsRequest(
                        pageSize = Constants.PHOTOS_API_PAGE_SIZE,
                        pageToken = pageToken,
                        albumId = albumId
                    )
                )
            } else {
                // List all media items
                service.listMediaItems(
                    pageSize = Constants.PHOTOS_API_PAGE_SIZE,
                    pageToken = pageToken
                )
            }
            
            val photos = response.mediaItems?.mapNotNull { item ->
                try {
                    Photo(
                        id = item.id ?: return@mapNotNull null,
                        baseUrl = item.baseUrl ?: return@mapNotNull null,
                        productUrl = item.productUrl ?: "",
                        mimeType = item.mimeType ?: "image/jpeg",
                        filename = item.filename ?: "Unknown",
                        creationTime = parseTimestamp(item.mediaMetadata?.creationTime),
                        width = item.mediaMetadata?.width?.toIntOrNull() ?: 0,
                        height = item.mediaMetadata?.height?.toIntOrNull() ?: 0,
                        description = item.description,
                        albumId = albumId
                    )
                } catch (e: Exception) {
                    Timber.w(e, "Error parsing media item")
                    null
                }
            } ?: emptyList()
            
            Result.success(Pair(photos, response.nextPageToken))
        } catch (e: Exception) {
            Timber.e(e, "Error fetching media items")
            Result.failure(e)
        }
    }
    
    /**
     * Parse timestamp string to milliseconds
     */
    private fun parseTimestamp(timestamp: String?): Long {
        return try {
            timestamp?.let {
                java.time.Instant.parse(it).toEpochMilli()
            } ?: System.currentTimeMillis()
        } catch (e: Exception) {
            Timber.w(e, "Error parsing timestamp: $timestamp")
            System.currentTimeMillis()
        }
    }
}
