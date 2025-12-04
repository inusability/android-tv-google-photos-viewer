package com.tvphotos.viewer.data.remote

import com.google.gson.annotations.SerializedName

/**
 * Data models for Google Photos Library API responses
 */

data class MediaItemsResponse(
    @SerializedName("mediaItems")
    val mediaItems: List<MediaItem>?,
    @SerializedName("nextPageToken")
    val nextPageToken: String?
)

data class AlbumsResponse(
    @SerializedName("albums")
    val albums: List<AlbumResponse>?,
    @SerializedName("nextPageToken")
    val nextPageToken: String?
)

data class MediaItem(
    @SerializedName("id")
    val id: String?,
    @SerializedName("baseUrl")
    val baseUrl: String?,
    @SerializedName("productUrl")
    val productUrl: String?,
    @SerializedName("mimeType")
    val mimeType: String?,
    @SerializedName("filename")
    val filename: String?,
    @SerializedName("mediaMetadata")
    val mediaMetadata: MediaMetadata?,
    @SerializedName("description")
    val description: String?
)

data class MediaMetadata(
    @SerializedName("creationTime")
    val creationTime: String?,
    @SerializedName("width")
    val width: String?,
    @SerializedName("height")
    val height: String?
)

data class AlbumResponse(
    @SerializedName("id")
    val id: String?,
    @SerializedName("title")
    val title: String?,
    @SerializedName("productUrl")
    val productUrl: String?,
    @SerializedName("coverPhotoBaseUrl")
    val coverPhotoBaseUrl: String?,
    @SerializedName("mediaItemsCount")
    val mediaItemsCount: String?,
    @SerializedName("isWriteable")
    val isWriteable: Boolean?
)

data class SearchMediaItemsRequest(
    @SerializedName("pageSize")
    val pageSize: Int,
    @SerializedName("pageToken")
    val pageToken: String? = null,
    @SerializedName("albumId")
    val albumId: String? = null
)
