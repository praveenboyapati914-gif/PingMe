
package com.example.pingme.ui.screens

import androidx.compose.runtime.*
import kotlinx.coroutines.delay

@Composable
fun PingMeApp() {

    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(2000)
        showSplash = false
    }

    if (showSplash) {
        SplashScreen()
    } else {
        HomeScreen()
    }
}
