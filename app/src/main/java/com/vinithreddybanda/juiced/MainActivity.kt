package com.vinithreddybanda.juiced

import android.os.Bundle
import android.content.ComponentName
import android.content.ServiceConnection
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.maxrave.media3.di.startService as startMusicService
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import com.maxrave.common.QUALITY
import com.maxrave.domain.manager.DataStoreManager
import org.koin.core.context.GlobalContext

class MainActivity : ComponentActivity() {
    private var serviceBindingRequested = false
    private var startupJob: Job? = null
    private val musicServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            serviceBindingRequested = true
        }

        override fun onServiceDisconnected(name: ComponentName?) = Unit
    }

    @OptIn(UnstableApi::class)
    override fun onStart() {
        super.onStart()
        startupJob?.cancel()
        startupJob = lifecycleScope.launch {
            GlobalContext.get().get<DataStoreManager>()
                .setQuality(QUALITY.items[2].toString())
            startMusicService(this@MainActivity, musicServiceConnection)
            serviceBindingRequested = true
        }
    }

    override fun onStop() {
        startupJob?.cancel()
        startupJob = null
        if (serviceBindingRequested) {
            runCatching { unbindService(musicServiceConnection) }
            serviceBindingRequested = false
        }
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { JuicedApp() }
    }
}

@Composable
private fun JuicedApp() {
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var paletteName by rememberSaveable { mutableStateOf(AccentPalette.Dynamic.name) }
    var themeModeName by rememberSaveable { mutableStateOf(ThemeMode.Song.name) }
    val palette = AccentPalette.entries.firstOrNull { it.name == paletteName } ?: AccentPalette.Dynamic
    val themeMode = ThemeMode.entries.firstOrNull { it.name == themeModeName } ?: ThemeMode.Song

    LaunchedEffect(Unit) {
        delay(1650)
        showSplash = false
    }

    JuicedTheme(palette = palette, mode = themeMode) {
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
                themeMode = themeMode,
                onThemeModeChanged = { themeModeName = it.name }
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
            Brush.linearGradient(listOf(Color(0xFF000000), Color(0xFF111113), Color(0xFF000000)))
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
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                BasicText(
                    "juiced",
                    style = TextStyle(
                        color = Color(0xFFF3F8F5),
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-3).sp
                    )
                )
                Spacer(Modifier.height(8.dp))
                BasicText(
                    "YOUR SOUND. YOUR SPACE.",
                    style = TextStyle(
                        color = Color(0xFF8E8E93),
                        fontSize = 10.sp,
                        letterSpacing = 3.2.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}
