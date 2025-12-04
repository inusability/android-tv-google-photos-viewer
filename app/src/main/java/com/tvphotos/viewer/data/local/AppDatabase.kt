package com.tvphotos.viewer.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.tvphotos.viewer.data.local.dao.AlbumDao
import com.tvphotos.viewer.data.local.dao.PhotoDao
import com.tvphotos.viewer.data.local.entity.AlbumEntity
import com.tvphotos.viewer.data.local.entity.PhotoEntity

/**
 * Room database for caching photos and albums
 */
@Database(
    entities = [PhotoEntity::class, AlbumEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun photoDao(): PhotoDao
    abstract fun albumDao(): AlbumDao
}
