package com.lawfirm.manager.alarm

import android.content.Context
import android.content.Intent
import androidx.work.Worker
import androidx.work.WorkerParameters

class SessionReminderWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : Worker(appContext, workerParams) {

    override fun doWork(): Result {
        val sessionId = inputData.getLong("SESSION_ID", 0L)
        val clientName = inputData.getString("CLIENT_NAME") ?: return Result.success()
        val courtName = inputData.getString("COURT_NAME") ?: ""
        val requiredNext = inputData.getString("REQUIRED_NEXT") ?: ""

        val broadcastIntent = Intent(appContext, SessionAlarmReceiver::class.java).apply {
            putExtra("SESSION_ID", sessionId)
            putExtra("CLIENT_NAME", clientName)
            putExtra("COURT_NAME", courtName)
            putExtra("REQUIRED_NEXT", requiredNext)
        }
        appContext.sendBroadcast(broadcastIntent)
        return Result.success()
    }
}
