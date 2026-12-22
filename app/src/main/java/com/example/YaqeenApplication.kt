package com.example

import android.app.Application
import com.example.data.local.PreferencesManager
import com.example.data.local.YaqeenDatabase
import com.example.data.remote.IslamicNewsRepository
import com.example.service.PrayerAlarmScheduler
import com.example.service.YaqeenAudioController

class YaqeenApplication : Application() {

    lateinit var database: YaqeenDatabase
        private set
    lateinit var preferences: PreferencesManager
        private set
    lateinit var audioController: YaqeenAudioController
        private set
    lateinit var newsRepository: IslamicNewsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        PrayerAlarmScheduler.ensureNotificationChannels(this)
        database = YaqeenDatabase.getInstance(this)
        preferences = PreferencesManager(this)
        audioController = YaqeenAudioController(this)
        newsRepository = IslamicNewsRepository()
    }
}
