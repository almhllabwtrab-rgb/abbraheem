package com.lawfirm.manager.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lawfirm.manager.LawFirmApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val app = context.applicationContext as LawFirmApplication
            CoroutineScope(Dispatchers.IO).launch {
                val settings = app.settingsDataStore.settingsFlow.first()
                val sessions = app.repository.getFutureAlarmedSessionsSync(System.currentTimeMillis())
                for (session in sessions) {
                    val legalCase = app.repository.getCaseByIdSync(session.caseId)
                    if (legalCase != null) {
                        AlarmScheduler.scheduleSessionAlarm(context, session, legalCase, settings)
                    }
                }
            }
        }
    }
}
