package org.simpmusic.cast

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.media3.common.Player
import com.maxrave.logger.Logger

fun initCast(context: Context): Boolean {
    Logger.d("Cast", "Google Cast is disabled in this build")
    return false
}

fun isCastAvailable(): Boolean = false

fun wrapWithCastPlayer(context: Context, localPlayer: Player): Player = localPlayer

fun currentCastDeviceName(): String? = null

@Composable
fun CastIconButton(modifier: Modifier = Modifier, tint: Color = Color.White) = Unit

data class CastRouteInfo(val id: String, val name: String, val isSelected: Boolean)

@Composable
fun rememberCastRoutes(discover: Boolean): List<CastRouteInfo> = emptyList()

fun selectCastRoute(context: Context, id: String) = Unit

fun stopCasting(context: Context) = Unit
