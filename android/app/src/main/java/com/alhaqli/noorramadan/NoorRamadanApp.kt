package com.alhaqli.noorramadan

import android.app.Application
import com.alhaqli.noorramadan.notifications.NotificationScheduler

class NoorRamadanApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationScheduler.createNotificationChannels(this)
    }
}
