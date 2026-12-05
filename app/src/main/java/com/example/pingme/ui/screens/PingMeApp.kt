
package com.example.pingme.ui.screens

import androidx.compose.runtime.*
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

private enum class PingMeScreen {
    SPLASH,
    LOGIN,
    REGISTER,
    HOME
}

@Composable
fun PingMeApp() {

    val auth = remember {
        FirebaseAuth.getInstance()
    }

    var currentScreen by remember {
        mutableStateOf(PingMeScreen.SPLASH)
    }

    // Show Splash Screen for 2 seconds
    LaunchedEffect(Unit) {
        delay(2000)

        currentScreen = if (auth.currentUser != null) {
            PingMeScreen.HOME
        } else {
            PingMeScreen.LOGIN
        }
    }

    when (currentScreen) {

        PingMeScreen.SPLASH -> {
            SplashScreen()
        }

        PingMeScreen.LOGIN -> {
            LoginScreen(
                onLoginSuccess = {
                    currentScreen = PingMeScreen.HOME
                },
                onRegisterClick = {
                    currentScreen = PingMeScreen.REGISTER
                }
            )
        }

        PingMeScreen.REGISTER -> {
            RegisterScreen(
                onRegisterSuccess = {
                    currentScreen = PingMeScreen.HOME
                },
                onLoginClick = {
                    currentScreen = PingMeScreen.LOGIN
                }
            )
        }

        PingMeScreen.HOME -> {
            HomeScreen(
                onLogout = {
                    auth.signOut()
                    currentScreen = PingMeScreen.LOGIN
                }
            )
        }
    }
}
