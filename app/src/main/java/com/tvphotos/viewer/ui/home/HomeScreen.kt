package com.tvphotos.viewer.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.tv.foundation.lazy.list.TvLazyColumn
import com.tvphotos.viewer.R
import com.tvphotos.viewer.ui.components.*
import timber.log.Timber

/**
 * Home screen with browsable rows of photos and albums
 * Optimized for TV with horizontal scrolling
 */
@Composable
fun HomeScreen(
    onPhotoClick: (String, String?) -> Unit,
    onAlbumClick: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    when {
        uiState.isLoading && uiState.recentPhotos.isEmpty() -> {
            LoadingScreen(message = stringResource(R.string.loading_photos))
        }
        
        uiState.error != null && uiState.recentPhotos.isEmpty() -> {
            ErrorScreen(
                message = uiState.error ?: stringResource(R.string.error_generic),
                onRetry = { viewModel.syncData() }
            )
        }
        
        else -> {
            HomeContent(
                uiState = uiState,
                onPhotoClick = onPhotoClick,
                onAlbumClick = onAlbumClick,
                onRefresh = { viewModel.syncData() },
                onSignOut = {
                    viewModel.signOut()
                    onSignOut()
                },
                modifier = modifier
            )
        }
    }
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onPhotoClick: (String, String?) -> Unit,
    onAlbumClick: (String) -> Unit,
    onRefresh: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(vertical = 32.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 48.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.home_title),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                
                uiState.userEmail?.let { email ->
                    Text(
                        text = email,
                        fontSize = 16.sp,
                        color = Color(0xFFB3B3B3),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Refresh button
                IconButton(
                    onClick = onRefresh,
                    enabled = !uiState.isSyncing
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                // Sign out button
                IconButton(
                    onClick = onSignOut
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = stringResource(R.string.logout),
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
        
        // Syncing indicator
        if (uiState.isSyncing) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp),
                color = Color(0xFF4285F4)
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Content rows
        TvLazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            // Recent photos row
            if (uiState.recentPhotos.isNotEmpty()) {
                item {
                    PhotoRow(
                        title = stringResource(R.string.recent_photos),
                        photos = uiState.recentPhotos.take(20),
                        onPhotoClick = { photo -> onPhotoClick(photo.id, null) }
                    )
                }
            }
            
            // Albums row
            if (uiState.albums.isNotEmpty()) {
                item {
                    AlbumRow(
                        title = stringResource(R.string.albums),
                        albums = uiState.albums,
                        onAlbumClick = { album -> onAlbumClick(album.id) }
                    )
                }
            }
            
            // Empty state
            if (uiState.recentPhotos.isEmpty() && uiState.albums.isEmpty() && !uiState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(400.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.empty_photos_title),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = stringResource(R.string.empty_photos_message),
                                fontSize = 18.sp,
                                color = Color(0xFFB3B3B3)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoRow(
    title: String,
    photos: List<com.tvphotos.viewer.domain.model.Photo>,
    onPhotoClick: (com.tvphotos.viewer.domain.model.Photo) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 48.dp, vertical = 8.dp)
        )
        
        LazyRow(
            contentPadding = PaddingValues(horizontal = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(photos) { photo ->
                PhotoCard(
                    photo = photo,
                    onClick = { onPhotoClick(photo) }
                )
            }
        }
    }
}

@Composable
private fun AlbumRow(
    title: String,
    albums: List<com.tvphotos.viewer.domain.model.Album>,
    onAlbumClick: (com.tvphotos.viewer.domain.model.Album) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 48.dp, vertical = 8.dp)
        )
        
        LazyRow(
            contentPadding = PaddingValues(horizontal = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(albums) { album ->
                AlbumCard(
                    album = album,
                    onClick = { onAlbumClick(album) }
                )
            }
        }
    }
}
