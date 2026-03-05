package com.alarmapp

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AlarmRingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Show on lockscreen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        setContentView(R.layout.activity_alarm_ring)

        val alarmId = intent.getIntExtra("alarm_id", -1)
        val repo = AlarmRepository(this)
        val alarm = if (alarmId != -1) repo.getAlarm(alarmId) else null

        // Show current time
        val tvTime = findViewById<TextView>(R.id.tvRingTime)
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        tvTime.text = sdf.format(Date())

        // Show label
        val tvLabel = findViewById<TextView>(R.id.tvRingLabel)
        tvLabel.text = alarm?.label?.ifEmpty {
            if (alarm.isTimer) "タイマー終了" else "アラーム"
        } ?: "アラーム"

        // Dismiss button
        val btnDismiss = findViewById<MaterialButton>(R.id.btnDismiss)
        btnDismiss.setOnClickListener {
            stopAlarmService()
            finish()
        }

        // Snooze button (5 min)
        val btnSnooze = findViewById<MaterialButton>(R.id.btnSnooze)
        if (alarm?.isTimer == true) {
            btnSnooze.isEnabled = false
            btnSnooze.alpha = 0.4f
        }
        btnSnooze.setOnClickListener {
            stopAlarmService()
            // Schedule snooze +5 min
            if (alarm != null && !alarm.isTimer) {
                val snoozeAlarm = alarm.copy(
                    id = 0,
                    label = (alarm.label.ifEmpty { "アラーム" }) + " (スヌーズ)",
                    timerSeconds = 5 * 60,
                    isTimer = true,
                    repeatType = RepeatType.NONE
                )
                val saved = repo.saveAlarm(snoozeAlarm)
                AlarmScheduler.scheduleTimer(this, saved)
            }
            finish()
        }
    }

    private fun stopAlarmService() {
        val stopIntent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_STOP
        }
        startService(stopIntent)
    }
}
