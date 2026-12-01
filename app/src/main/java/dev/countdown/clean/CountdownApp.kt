package dev.countdown.clean

import android.app.Application
import dev.countdown.clean.receiver.AlarmScheduler

class CountdownApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AlarmScheduler.ensureNotificationChannel(this)
        AlarmScheduler.scheduleMidnightWidgetRefresh(this)
    }
}
