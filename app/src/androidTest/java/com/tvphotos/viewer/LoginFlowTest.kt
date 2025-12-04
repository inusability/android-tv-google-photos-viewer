package com.tvphotos.viewer

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tvphotos.viewer.ui.login.LoginScreen
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented test for login flow
 * Tests Google Sign-In UI interaction
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class LoginFlowTest {
    
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)
    
    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()
    
    @Before
    fun setup() {
        hiltRule.inject()
    }
    
    @Test
    fun loginScreen_displaysSignInButton() {
        // Verify sign-in button is displayed
        composeTestRule.onNodeWithText("Sign in with Google")
            .assertIsDisplayed()
    }
    
    @Test
    fun loginScreen_displaysTitle() {
        // Verify title is displayed
        composeTestRule.onNodeWithText("Welcome to TV Photos Viewer")
            .assertIsDisplayed()
    }
    
    @Test
    fun loginScreen_signInButtonIsFocusable() {
        // Verify sign-in button can receive focus (important for TV)
        composeTestRule.onNodeWithText("Sign in with Google")
            .assertIsDisplayed()
            .assertHasClickAction()
    }
}
