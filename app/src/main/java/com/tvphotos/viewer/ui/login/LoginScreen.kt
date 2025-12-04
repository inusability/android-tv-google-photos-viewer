package com.tvphotos.viewer.ui.login

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import com.tvphotos.viewer.R
import com.tvphotos.viewer.domain.model.AuthState
import com.tvphotos.viewer.ui.components.ErrorScreen
import com.tvphotos.viewer.ui.components.LoadingScreen
import timber.log.Timber

/**
 * Login screen with Google Sign-In
 * Optimized for TV with D-pad navigation
 */
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val authState by viewModel.authState.collectAsState()
    
    // Google Sign-In launcher
    val signInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                viewModel.handleSignInSuccess(account)
            } catch (e: ApiException) {
                Timber.e(e, "Sign-in failed with status code: ${e.statusCode}")
                viewModel.handleSignInFailure("Sign-in failed: ${e.message}")
            }
        } else {
            viewModel.handleSignInFailure("Sign-in was cancelled")
        }
    }
    
    // Handle auth state changes
    LaunchedEffect(authState) {
        if (authState is AuthState.Authenticated) {
            onLoginSuccess()
        }
    }
    
    when (authState) {
        is AuthState.Loading -> {
            LoadingScreen(message = stringResource(R.string.signing_in))
        }
        
        is AuthState.Error -> {
            val errorMessage = (authState as AuthState.Error).message
            ErrorScreen(
                message = errorMessage,
                onRetry = {
                    viewModel.resetError()
                }
            )
        }
        
        else -> {
            LoginContent(
                onSignInClick = {
                    val signInIntent = viewModel.getSignInClient().signInIntent
                    signInLauncher.launch(signInIntent)
                },
                onDemoModeClick = {
                    viewModel.enterDemoMode()
                },
                modifier = modifier
            )
        }
    }
}

@Composable
private fun LoginContent(
    onSignInClick: () -> Unit,
    onDemoModeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .padding(32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // App icon/logo
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = stringResource(R.string.cd_app_logo),
                modifier = Modifier.size(80.dp),
                tint = Color(0xFF4285F4)
            )
            
            // Title
            Text(
                text = stringResource(R.string.login_title),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            
            // Subtitle
            Text(
                text = stringResource(R.string.login_subtitle),
                fontSize = 18.sp,
                color = Color(0xFFB3B3B3),
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 600.dp)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Sign-in button (large for TV)
            Button(
                onClick = onSignInClick,
                modifier = Modifier
                    .height(56.dp)
                    .widthIn(min = 300.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4285F4)
                )
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = stringResource(R.string.sign_in_button),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Demo Mode button
            Button(
                onClick = onDemoModeClick,
                modifier = Modifier
                    .height(48.dp)
                    .widthIn(min = 250.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF333333)
                )
            ) {
                Text(
                    text = stringResource(R.string.demo_mode_button),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
        }
    }
}
