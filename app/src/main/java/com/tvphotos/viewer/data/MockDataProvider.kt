package com.tvphotos.viewer.data

import com.tvphotos.viewer.domain.model.Album
import com.tvphotos.viewer.domain.model.Photo
import java.util.UUID

object MockDataProvider {

    fun getMockAlbums(): List<Album> {
        return listOf(
            Album(
                id = "album_1",
                title = "Vacation 2023",
                productUrl = "",
                coverPhotoBaseUrl = "https://picsum.photos/id/1015/500/500",
                mediaItemsCount = 15
            ),
            Album(
                id = "album_2",
                title = "Family Reunion",
                productUrl = "",
                coverPhotoBaseUrl = "https://picsum.photos/id/1025/500/500",
                mediaItemsCount = 8
            ),
            Album(
                id = "album_3",
                title = "Nature Shots",
                productUrl = "",
                coverPhotoBaseUrl = "https://picsum.photos/id/1039/500/500",
                mediaItemsCount = 12
            ),
            Album(
                id = "album_4",
                title = "Architecture",
                productUrl = "",
                coverPhotoBaseUrl = "https://picsum.photos/id/1040/500/500",
                mediaItemsCount = 10
            ),
            Album(
                id = "album_5",
                title = "Pets",
                productUrl = "",
                coverPhotoBaseUrl = "https://picsum.photos/id/102/500/500",
                mediaItemsCount = 20
            )
        )
    }

    fun getMockPhotos(): List<Photo> {
        val photos = mutableListOf<Photo>()
        
        // Album 1: Vacation (Landscape/Nature)
        for (i in 1..15) {
            photos.add(
                createMockPhoto(
                    id = "photo_$i",
                    albumId = "album_1",
                    width = 1920,
                    height = 1080,
                    url = "https://picsum.photos/id/${1010 + i}/1920/1080"
                )
            )
        }

        // Album 2: Family (People)
        for (i in 16..23) {
            photos.add(
                createMockPhoto(
                    id = "photo_$i",
                    albumId = "album_2",
                    width = 1920,
                    height = 1080,
                    url = "https://picsum.photos/id/${1025 + (i-16)}/1920/1080"
                )
            )
        }

        // Album 3: Nature
        for (i in 24..35) {
            photos.add(
                createMockPhoto(
                    id = "photo_$i",
                    albumId = "album_3",
                    width = 1920,
                    height = 1080,
                    url = "https://picsum.photos/id/${1040 + (i-24)}/1920/1080"
                )
            )
        }
        
        // Random recent photos
        for (i in 100..120) {
             photos.add(
                createMockPhoto(
                    id = "photo_$i",
                    albumId = null,
                    width = 1920,
                    height = 1080,
                    url = "https://picsum.photos/id/${10 + (i-100)}/1920/1080"
                )
            )
        }

        return photos
    }

    private fun createMockPhoto(
        id: String,
        albumId: String?,
        width: Int,
        height: Int,
        url: String
    ): Photo {
        return Photo(
            id = id,
            baseUrl = url,
            productUrl = url,
            mimeType = "image/jpeg",
            filename = "photo_$id.jpg",
            creationTime = System.currentTimeMillis() - (Math.random() * 10000000000).toLong(),
            width = width,
            height = height,
            description = "Mock photo description",
            albumId = albumId
        )
    }
}
