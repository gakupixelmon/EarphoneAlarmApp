package com.alarmapp

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

object AlarmScheduler {

    fun schedule(context: Context, alarm: Alarm) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarm_id", alarm.id)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = nextTriggerTime(alarm)
        if (triggerTime < 0) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent
            )
        }
    }

    fun cancel(context: Context, alarmId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        pendingIntent?.let { alarmManager.cancel(it) }
    }

    fun scheduleTimer(context: Context, alarm: Alarm) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarm_id", alarm.id)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerTime = System.currentTimeMillis() + alarm.timerSeconds * 1000L
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if ((context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        }
    }

    fun nextTriggerTime(alarm: Alarm): Long {
        val now = Calendar.getInstance()
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, alarm.hour)
            set(Calendar.MINUTE, alarm.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        return when (alarm.repeatType) {
            RepeatType.NONE -> {
                if (cal.before(now)) cal.add(Calendar.DAY_OF_YEAR, 1)
                cal.timeInMillis
            }
            RepeatType.DAILY -> {
                if (cal.before(now)) cal.add(Calendar.DAY_OF_YEAR, 1)
                cal.timeInMillis
            }
            RepeatType.WEEKLY -> {
                if (alarm.repeatDays.isEmpty()) return -1L
                // Find next matching day
                for (i in 0..6) {
                    val checkCal = cal.clone() as Calendar
                    checkCal.add(Calendar.DAY_OF_YEAR, i)
                    val dow = checkCal.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sun
                    if (dow in alarm.repeatDays) {
                        if (checkCal.after(now)) return checkCal.timeInMillis
                    }
                }
                // Search next week
                for (i in 7..13) {
                    val checkCal = cal.clone() as Calendar
                    checkCal.add(Calendar.DAY_OF_YEAR, i)
                    val dow = checkCal.get(Calendar.DAY_OF_WEEK) - 1
                    if (dow in alarm.repeatDays) {
                        return checkCal.timeInMillis
                    }
                }
                -1L
            }
            RepeatType.MONTHLY -> {
                cal.set(Calendar.DAY_OF_MONTH, alarm.repeatMonthDay.coerceIn(1, cal.getActualMaximum(Calendar.DAY_OF_MONTH)))
                if (cal.before(now)) {
                    cal.add(Calendar.MONTH, 1)
                    val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                    cal.set(Calendar.DAY_OF_MONTH, alarm.repeatMonthDay.coerceIn(1, maxDay))
                }
                cal.timeInMillis
            }
        }
    }

    fun reschedule(context: Context, alarm: Alarm) {
        if (!alarm.isEnabled) return
        when (alarm.repeatType) {
            RepeatType.NONE -> { /* don't reschedule one-time alarms */ }
            else -> schedule(context, alarm)
        }
    }
}
