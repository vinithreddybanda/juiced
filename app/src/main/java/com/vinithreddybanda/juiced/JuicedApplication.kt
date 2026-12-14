package com.vinithreddybanda.juiced

import com.vinithreddybanda.juiced.di.juicedViewModelModule

import android.app.Application
import android.os.Build
import com.maxrave.common.AppIdentity
import com.maxrave.data.di.loader.loadAllModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class JuicedApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@JuicedApplication)
            modules(juicedViewModelModule)
            loadAllModules(
                AppIdentity(
                    applicationId = BuildConfig.APPLICATION_ID,
                    versionName = BuildConfig.VERSION_NAME,
                    platform = "Android ${Build.VERSION.RELEASE}",
                    isDevBuild = BuildConfig.DEBUG
                )
            )
        }
    }
}
