package com.vinithreddybanda.juiced.platform.playback

import android.content.ComponentName
import android.content.ServiceConnection
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.util.UnstableApi
import com.maxrave.common.QUALITY
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.media3.di.startService as startMusicService
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class PlaybackServiceController(
    private val activity: ComponentActivity,
    private val dataStoreManager: DataStoreManager
) {
    private var serviceBindingRequested = false
    private var startupJob: Job? = null

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            serviceBindingRequested = true
        }

        override fun onServiceDisconnected(name: ComponentName?) = Unit
    }

    @OptIn(UnstableApi::class)
    fun onStart() {
        startupJob?.cancel()
        startupJob = activity.lifecycleScope.launch {
            dataStoreManager.setQuality(QUALITY.items[2].toString())
            startMusicService(activity, serviceConnection)
            serviceBindingRequested = true
        }
    }

    fun onStop() {
        startupJob?.cancel()
        startupJob = null
        if (serviceBindingRequested) {
            runCatching { activity.unbindService(serviceConnection) }
            serviceBindingRequested = false
        }
    }
}
