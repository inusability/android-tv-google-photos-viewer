package com.tvphotos.viewer.data.remote

import retrofit2.http.*

/**
 * Retrofit interface for Google Photos Library API
 */
interface PhotosApiService {
    
    @GET("v1/mediaItems")
    suspend fun listMediaItems(
        @Query("pageSize") pageSize: Int,
        @Query("pageToken") pageToken: String? = null
    ): MediaItemsResponse
    
    @POST("v1/mediaItems:search")
    suspend fun searchMediaItems(
        @Body request: SearchMediaItemsRequest
    ): MediaItemsResponse
    
    @GET("v1/albums")
    suspend fun listAlbums(
        @Query("pageSize") pageSize: Int,
        @Query("pageToken") pageToken: String? = null
    ): AlbumsResponse
}
