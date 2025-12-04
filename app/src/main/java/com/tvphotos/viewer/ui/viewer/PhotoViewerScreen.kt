package com.tvphotos.viewer.ui.viewer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.tvphotos.viewer.R
import com.tvphotos.viewer.ui.components.ErrorScreen
import com.tvphotos.viewer.ui.components.LoadingScreen
import java.text.SimpleDateFormat
import java.util.*

/**
 * Full-screen photo viewer
 * Optimized for TV with D-pad navigation between photos
 */
@Composable
fun PhotoViewerScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PhotoViewerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    when {
        uiState.isLoading -> {
            LoadingScreen(message = stringResource(R.string.photo_loading))
        }
        
        uiState.error != null -> {
            ErrorScreen(
                message = uiState.error ?: stringResource(R.string.error_photo_load_failed),
                onRetry = null
            )
        }
        
        uiState.currentPhoto != null -> {
            PhotoViewerContent(
                uiState = uiState,
                onClose = onClose,
                onPrevious = { viewModel.previousPhoto() },
                onNext = { viewModel.nextPhoto() },
                modifier = modifier
            )
        }
    }
}

@Composable
private fun PhotoViewerContent(
    uiState: PhotoViewerUiState,
    onClose: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val photo = uiState.currentPhoto ?: return
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Full-screen photo
        AsyncImage(
            model = photo.getPreviewUrl(1920, 1080),
            contentDescription = photo.filename,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
        
        // Top bar with close button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopStart)
                .background(Color(0x80000000))
                .padding(24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = photo.filename,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                
                Text(
                    text = formatDate(photo.creationTime),
                    fontSize = 16.sp,
                    color = Color(0xFFB3B3B3),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.close),
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        
        // Navigation controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color(0x80000000))
                .padding(24.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Previous button
            IconButton(
                onClick = onPrevious,
                enabled = uiState.hasPrevious,
                modifier = Modifier.size(64.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = stringResource(R.string.photo_previous),
                    tint = if (uiState.hasPrevious) Color.White else Color.Gray,
                    modifier = Modifier.size(40.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(48.dp))
            
            // Photo counter
            Text(
                text = "${uiState.currentIndex + 1} / ${uiState.allPhotos.size}",
                fontSize = 20.sp,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
            
            Spacer(modifier = Modifier.width(48.dp))
            
            // Next button
            IconButton(
                onClick = onNext,
                enabled = uiState.hasNext,
                modifier = Modifier.size(64.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = stringResource(R.string.photo_next),
                    tint = if (uiState.hasNext) Color.White else Color.Gray,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val dateFormat = SimpleDateFormat("MMMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
    return dateFormat.format(Date(timestamp))
}
