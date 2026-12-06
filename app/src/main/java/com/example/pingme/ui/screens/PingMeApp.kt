
package com.example.pingme.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import com.example.pingme.ui.theme.PingMeTheme
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

// Application screens
private enum class PingMeScreen {
    SPLASH,
    LOGIN,
    REGISTER,
    HOME
}

@Composable
fun PingMeApp() {

    // Check if Android Studio Preview is active
    val isPreview = LocalInspectionMode.current

    // Avoid Firebase initialization during Preview
    if (isPreview) {
        SplashScreen(animate = false)
        return
    }

    // Firebase Authentication
    val auth = remember {
        FirebaseAuth.getInstance()
    }

    // Current application screen
    var currentScreen by remember {
        mutableStateOf(PingMeScreen.SPLASH)
    }

    // Splash Screen - 2 seconds
    LaunchedEffect(Unit) {

        delay(2000)

        // Check whether user is already logged in
        currentScreen = if (auth.currentUser != null) {
            PingMeScreen.HOME
        } else {
            PingMeScreen.LOGIN
        }
    }

    // Handle Android Back button on Register screen
    BackHandler(
        enabled = currentScreen == PingMeScreen.REGISTER
    ) {
        currentScreen = PingMeScreen.LOGIN
    }

    // Application Navigation
    when (currentScreen) {

        // Splash Screen
        PingMeScreen.SPLASH -> {

            SplashScreen()
        }

        // Login Screen
        PingMeScreen.LOGIN -> {

            LoginScreen(
                onLoginSuccess = {

                    // Open Home after successful Firebase login
                    currentScreen = PingMeScreen.HOME
                },

                onRegisterClick = {

                    // Navigate to Register
                    currentScreen = PingMeScreen.REGISTER
                }
            )
        }

        // Register Screen
        PingMeScreen.REGISTER -> {

            RegisterScreen(
                onRegisterSuccess = {

                    // Firebase automatically signs in new users
                    currentScreen = PingMeScreen.HOME
                },

                onLoginClick = {

                    // Navigate back to Login
                    currentScreen = PingMeScreen.LOGIN
                }
            )
        }

        // Home Screen
        PingMeScreen.HOME -> {

            HomeScreen(
                onLogout = {

                    // Sign out from Firebase
                    auth.signOut()

                    // Return to Login Screen
                    currentScreen = PingMeScreen.LOGIN
                }
            )
        }
    }
}

// Jetpack Compose Preview
@Preview(
    name = "PingMe Application Preview",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun PingMeAppPreview() {

    PingMeTheme {
        PingMeApp()
    }
}
