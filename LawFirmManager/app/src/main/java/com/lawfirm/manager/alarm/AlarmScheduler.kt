package com.lawfirm.manager.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.*
import com.lawfirm.manager.data.AppSettings
import com.lawfirm.manager.data.entity.CourtSession
import com.lawfirm.manager.data.entity.LegalCase
import java.util.Calendar
import java.util.concurrent.TimeUnit

object AlarmScheduler {

    fun scheduleSessionAlarm(
        context: Context,
        session: CourtSession,
        legalCase: LegalCase,
        settings: AppSettings
    ) {
        if (!session.alarmEnabled) return

        val triggerCalendar = Calendar.getInstance().apply {
            timeInMillis = session.sessionDateMillis
            add(Calendar.DAY_OF_YEAR, -settings.daysBeforeAlarm)
            set(Calendar.HOUR_OF_DAY, settings.alarmHour)
            set(Calendar.MINUTE, settings.alarmMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val triggerMillis = triggerCalendar.timeInMillis
        if (triggerMillis <= System.currentTimeMillis()) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, SessionAlarmReceiver::class.java).apply {
            putExtra("SESSION_ID", session.id)
            putExtra("CASE_ID", legalCase.id)
            putExtra("CASE_NUMBER", legalCase.caseNumber)
            putExtra("CLIENT_NAME", legalCase.clientName)
            putExtra("COURT_NAME", legalCase.courtName)
            putExtra("CIRCUIT", legalCase.circuit)
            putExtra("REQUIRED_NEXT", session.requiredForNext)
            putExtra("VIBRATE", settings.vibrateOnAlarm)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            session.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
        }

        // WorkManager Backup Guarantee
        val delay = triggerMillis - System.currentTimeMillis()
        val workData = workDataOf(
            "SESSION_ID" to session.id,
            "CLIENT_NAME" to legalCase.clientName,
            "COURT_NAME" to legalCase.courtName,
            "REQUIRED_NEXT" to session.requiredForNext
        )
        val workRequest = OneTimeWorkRequestBuilder<SessionReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workData)
            .addTag("session_alarm_${session.id}")
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "session_work_${session.id}",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    fun cancelSessionAlarm(context: Context, sessionId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, SessionAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            sessionId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        WorkManager.getInstance(context).cancelUniqueWork("session_work_$sessionId")
    }
}
