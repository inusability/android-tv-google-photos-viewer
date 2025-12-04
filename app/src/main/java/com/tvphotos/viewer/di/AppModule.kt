package com.tvphotos.viewer.di

import android.content.Context
import androidx.room.Room
import com.tvphotos.viewer.data.local.AppDatabase
import com.tvphotos.viewer.data.local.dao.AlbumDao
import com.tvphotos.viewer.data.local.dao.PhotoDao
import com.tvphotos.viewer.data.remote.GooglePhotosService
import com.tvphotos.viewer.data.repository.AuthRepository
import com.tvphotos.viewer.data.repository.PhotosRepository
import com.tvphotos.viewer.util.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module providing application-level dependencies
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    /**
     * Provide Room database instance
     */
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            Constants.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }
    
    /**
     * Provide PhotoDao
     */
    @Provides
    @Singleton
    fun providePhotoDao(database: AppDatabase): PhotoDao {
        return database.photoDao()
    }
    
    /**
     * Provide AlbumDao
     */
    @Provides
    @Singleton
    fun provideAlbumDao(database: AppDatabase): AlbumDao {
        return database.albumDao()
    }
    

    
    /**
     * Provide AuthRepository
     */
    @Provides
    @Singleton
    fun provideAuthRepository(
        @ApplicationContext context: Context
    ): AuthRepository {
        return AuthRepository(context)
    }
    
    /**
     * Provide PhotosRepository
     */
    @Provides
    @Singleton
    fun providePhotosRepository(
        photoDao: PhotoDao,
        albumDao: AlbumDao,
        photosService: GooglePhotosService
    ): PhotosRepository {
        return PhotosRepository(photoDao, albumDao, photosService)
    }
}
