package com.vinithreddybanda.juiced

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { JuicedApp() }
    }
}

@Composable
private fun JuicedApp() {
    var showSplash by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableStateOf(0) }
    var palette by remember { mutableStateOf(AccentPalette.Mint) }
    var darkMode by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1650)
        showSplash = false
    }

    JuicedTheme(palette = palette, darkTheme = darkMode) {
        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(420, easing = FastOutSlowInEasing))
        ) {
            SplashScreen()
        }
        if (!showSplash) {
            MainScreen(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                palette = palette,
                onPaletteSelected = { palette = it },
                darkMode = darkMode,
                onDarkModeChanged = { darkMode = it }
            )
        }
    }
}

@Composable
private fun SplashScreen() {
    var reveal by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(100)
        reveal = true
    }
    Box(
        Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(Color(0xFF07110F), Color(0xFF101B19), Color(0xFF080B0D)))
        ),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.animation.AnimatedVisibility(
            visible = reveal,
            enter = androidx.compose.animation.slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = tween(780, easing = FastOutSlowInEasing)
            ) + fadeIn(tween(720))
        ) {
            androidx.compose.foundation.layout.Column(horizontalAlignment = Alignment.CenterHorizontally) {
                androidx.compose.material3.Text(
                    "juiced",
                    color = Color(0xFFF3F8F5),
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-3).sp
                )
                Spacer(Modifier.height(8.dp))
                androidx.compose.material3.Text(
                    "YOUR SOUND. YOUR SPACE.",
                    color = Color(0xFF9EB7AA),
                    fontSize = 10.sp,
                    letterSpacing = 3.2.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
