
package com.example.pingme.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pingme.ui.theme.PingMeTheme
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    animate: Boolean = true
) {

    // Blue, purple and cyan gradient
    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF0033A0),
            Color(0xFF3949AB),
            Color(0xFF7B2FF7),
            Color(0xFF00B4D8)
        )
    )

    // Animation values
    val scale = remember(animate) {
        Animatable(if (animate) 0.3f else 1f)
    }

    val alpha = remember(animate) {
        Animatable(if (animate) 0f else 1f)
    }

    LaunchedEffect(animate) {
        if (animate) {
            launch {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 1100
                    )
                )
            }

            launch {
                alpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 900
                    )
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value)
        ) {

            Text(
                text = "PingMe",
                fontSize = 52.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = "Never Miss a Moment",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.85f),
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Android Studio Preview
@Preview(
    name = "PingMe Splash Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun SplashScreenPreview() {
    PingMeTheme {
        SplashScreen(animate = false)
    }
}
