package com.tether.app

import android.app.Application
import com.tether.app.di.platformModule
import com.tether.app.di.sharedModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class NewsReaderApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        startKoin {
            androidContext(this@NewsReaderApplication)
            androidLogger()
            modules(sharedModule, platformModule)
        }
    }
}
