package com.dudeinwood.finfinapp

import android.app.Application
import com.dudeinwood.finfinapp.core.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class FinFinApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@FinFinApplication)
            modules(appModule)
        }
    }
}
