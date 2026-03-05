package com.alarmapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                // Reschedule all enabled alarms after reboot
                val repo = AlarmRepository(context)
                repo.getAlarms().filter { it.isEnabled }.forEach { alarm ->
                    if (alarm.isTimer) {
                        // Timers don't persist across reboot
                        repo.deleteAlarm(alarm.id)
                    } else {
                        AlarmScheduler.schedule(context, alarm)
                    }
                }
            }
            else -> {
                val alarmId = intent.getIntExtra("alarm_id", -1)
                if (alarmId == -1) return

                val repo = AlarmRepository(context)
                val alarm = repo.getAlarm(alarmId) ?: return

                // Start AlarmService to play sound
                val serviceIntent = Intent(context, AlarmService::class.java).apply {
                    putExtra("alarm_id", alarmId)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }

                // Reschedule repeating alarms
                AlarmScheduler.reschedule(context, alarm)
            }
        }
    }
}
