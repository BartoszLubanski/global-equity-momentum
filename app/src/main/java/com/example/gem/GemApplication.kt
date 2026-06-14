package com.example.gem

import android.app.Application
import com.example.gem.di.AppContainer
import com.example.gem.worker.scheduleMonthlyReminder

class GemApplication : Application() {
    val container by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        scheduleMonthlyReminder(this)
    }
}
