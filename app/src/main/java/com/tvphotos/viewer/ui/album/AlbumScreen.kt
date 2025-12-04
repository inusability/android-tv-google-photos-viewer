package com.tvphotos.viewer.ui.album

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.tvphotos.viewer.R
import com.tvphotos.viewer.ui.components.*

/**
 * Album detail screen with photo grid
 * Optimized for TV with D-pad navigation
 */
@Composable
fun AlbumScreen(
    onPhotoClick: (String, String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AlbumViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    when {
        uiState.isLoading && uiState.photos.isEmpty() -> {
            LoadingScreen(message = stringResource(R.string.loading_albums))
        }
        
        uiState.error != null && uiState.photos.isEmpty() -> {
            ErrorScreen(
                message = uiState.error ?: stringResource(R.string.error_generic),
                onRetry = { viewModel.refreshPhotos() }
            )
        }
        
        else -> {
            AlbumContent(
                uiState = uiState,
                onPhotoClick = onPhotoClick,
                onBackClick = onBackClick,
                onRefresh = { viewModel.refreshPhotos() },
                modifier = modifier
            )
        }
    }
}

@Composable
private fun AlbumContent(
    uiState: AlbumUiState,
    onPhotoClick: (String, String) -> Unit,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                Column {
                    Text(
                        text = uiState.album?.title ?: "",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    Text(
                        text = uiState.album?.getFormattedCount() ?: "",
                        fontSize = 16.sp,
                        color = Color(0xFFB3B3B3),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Photo grid
        if (uiState.photos.isNotEmpty()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 48.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(uiState.photos) { photo ->
                    PhotoCard(
                        photo = photo,
                        onClick = { 
                            uiState.album?.let { album ->
                                onPhotoClick(photo.id, album.id)
                            }
                        }
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.album_empty),
                    fontSize = 24.sp,
                    color = Color(0xFFB3B3B3)
                )
            }
        }
    }
}
