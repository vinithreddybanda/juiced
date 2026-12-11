package org.simpmusic.lastfm

import com.maxrave.logger.Logger

data class LastfmSession(val username: String, val sessionKey: String)
data class LastfmScrobble(val track: LastfmTrack, val startedAtEpochSeconds: Long)
data class LastfmTrack(
    val artist: String,
    val track: String,
    val album: String? = null,
    val albumArtist: String? = null,
    val durationSeconds: Int? = null
)

sealed interface LastfmOutcome {
    data object Ok : LastfmOutcome
    data class Ignored(val code: Int, val message: String) : LastfmOutcome
    data class Error(val code: Int, val message: String) : LastfmOutcome {
        val needsReauth: Boolean get() = code == ERROR_INVALID_SESSION
        val retryable: Boolean get() = code == 11 || code == 16 || code == 29
    }
    companion object { const val ERROR_INVALID_SESSION = 9 }
}

private const val UNAVAILABLE = "Last.fm is disabled in this build"
fun configLastfm(key: String, secret: String) { Logger.d("Lastfm", UNAVAILABLE) }
fun isLastfmAvailable(): Boolean = false
fun authorizeUrl(): String? = null
suspend fun completeLogin(token: String): LastfmSession? = null
suspend fun updateNowPlaying(sessionKey: String, track: LastfmTrack): LastfmOutcome = LastfmOutcome.Error(0, UNAVAILABLE)
suspend fun scrobble(sessionKey: String, track: LastfmTrack, startedAtEpochSeconds: Long): LastfmOutcome = LastfmOutcome.Error(0, UNAVAILABLE)
suspend fun scrobbleBatch(sessionKey: String, scrobbles: List<LastfmScrobble>): LastfmOutcome = LastfmOutcome.Error(0, UNAVAILABLE)
const val MAX_SCROBBLE_BATCH = 50
suspend fun setLoved(sessionKey: String, artist: String, track: String, loved: Boolean): LastfmOutcome = LastfmOutcome.Error(0, UNAVAILABLE)
