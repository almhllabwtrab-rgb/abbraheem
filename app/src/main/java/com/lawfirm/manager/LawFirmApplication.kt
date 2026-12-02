package com.lawfirm.manager

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import com.lawfirm.manager.data.AppDatabase
import com.lawfirm.manager.data.SettingsDataStore
import com.lawfirm.manager.repository.LawFirmRepository

class LawFirmApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val settingsDataStore by lazy { SettingsDataStore(this) }
    val repository by lazy {
        LawFirmRepository(
            caseDao = database.caseDao(),
            sessionDao = database.sessionDao(),
            paymentDao = database.paymentDao(),
            documentDao = database.documentDao()
        )
    }

    override fun onCreate() {
        super.onCreate()
        createAlarmNotificationChannel()
    }

    private fun createAlarmNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = ALARM_CHANNEL_ID
            val name = getString(R.string.alarm_channel_name)
            val descriptionText = getString(R.string.alarm_channel_desc)
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 1000, 500, 1000)
                setBypassDnd(true)
                val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                setSound(
                    alarmSound,
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val ALARM_CHANNEL_ID = "judicial_session_alarm_channel"
    }
}
