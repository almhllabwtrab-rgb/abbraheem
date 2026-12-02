package com.lawfirm.manager.alarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.lawfirm.manager.LawFirmApplication
import com.lawfirm.manager.R

class SessionAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val sessionId = intent.getLongExtra("SESSION_ID", 0L)
        val clientName = intent.getStringExtra("CLIENT_NAME") ?: "موكل"
        val courtName = intent.getStringExtra("COURT_NAME") ?: "المحكمة"
        val circuit = intent.getStringExtra("CIRCUIT") ?: ""
        val caseNumber = intent.getStringExtra("CASE_NUMBER") ?: ""
        val requiredNext = intent.getStringExtra("REQUIRED_NEXT") ?: "مراجعة ملف القضية"
        val vibrate = intent.getBooleanExtra("VIBRATE", true)

        val fullScreenIntent = Intent(context, AlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("SESSION_ID", sessionId)
            putExtra("CLIENT_NAME", clientName)
            putExtra("COURT_NAME", courtName)
            putExtra("CIRCUIT", circuit)
            putExtra("CASE_NUMBER", caseNumber)
            putExtra("REQUIRED_NEXT", requiredNext)
            putExtra("VIBRATE", vibrate)
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            sessionId.toInt(),
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, LawFirmApplication.ALARM_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("تذكير بجلسة قضائية غداً - $clientName")
            .setContentText("$courtName | المطلوب: $requiredNext")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setAutoCancel(true)
            .setOngoing(true)
            .build()

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(sessionId.toInt() + 1000, notification)

        try {
            context.startActivity(fullScreenIntent)
        } catch (_: Exception) {
        }
    }
}
