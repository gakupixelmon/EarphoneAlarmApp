package com.alarmapp

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat

class AlarmService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var originalVolume: Int = -1
    private var audioManager: AudioManager? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopAlarm()
            return START_NOT_STICKY
        }

        val alarmId = intent?.getIntExtra("alarm_id", -1) ?: -1
        val repo = AlarmRepository(this)
        val alarm = if (alarmId != -1) repo.getAlarm(alarmId) else null

        startForeground(NOTIFICATION_ID, buildNotification(alarm))
        playAlarm(alarm)
        startRingActivity(alarmId)

        return START_NOT_STICKY
    }

    private fun playAlarm(alarm: Alarm?) {
        val am = audioManager ?: return

        // Save original stream volume
        originalVolume = am.getStreamVolume(AudioManager.STREAM_ALARM)

        // Set stream volume based on alarm-specific volume
        val maxVolume = am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
        val targetVolume = if (alarm != null) {
            ((alarm.volumePercent / 100.0) * maxVolume).toInt().coerceIn(0, maxVolume)
        } else maxVolume
        am.setStreamVolume(AudioManager.STREAM_ALARM, targetVolume, 0)

        // Routing: force speaker if useEarphones=false and earphones connected
        if (alarm != null && !alarm.useEarphones) {
            forceSpeaker(am)
        }

        val soundUri: Uri = if (alarm?.soundUri?.isNotEmpty() == true) {
            Uri.parse(alarm.soundUri)
        } else {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        }

        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(this@AlarmService, soundUri)
                isLooping = true
                prepare()
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Vibration
        startVibration()
    }

    private fun forceSpeaker(am: AudioManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Use AudioDeviceInfo routing on newer APIs
            am.isSpeakerphoneOn = true
        } else {
            @Suppress("DEPRECATION")
            am.isSpeakerphoneOn = true
        }
    }

    private fun startVibration() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        val pattern = longArrayOf(0, 500, 200, 500)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(pattern, 0)
        }
    }

    private fun stopAlarm() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null

        vibrator?.cancel()

        // Restore original volume and speaker state
        if (originalVolume >= 0) {
            audioManager?.setStreamVolume(AudioManager.STREAM_ALARM, originalVolume, 0)
        }
        audioManager?.isSpeakerphoneOn = false

        stopForeground(true)
        stopSelf()
    }

    private fun startRingActivity(alarmId: Int) {
        val ringIntent = Intent(this, AlarmRingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_HISTORY
            putExtra("alarm_id", alarmId)
        }
        startActivity(ringIntent)
    }

    private fun buildNotification(alarm: Alarm?): Notification {
        val stopIntent = Intent(this, AlarmService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 0, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(alarm?.label?.ifEmpty { "アラーム" } ?: "アラーム")
            .setContentText("アラームが鳴っています")
            .addAction(android.R.drawable.ic_delete, "停止", stopPendingIntent)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "アラーム通知",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "アラームが鳴ったときの通知"
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        stopAlarm()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "alarm_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_STOP = "com.alarmapp.STOP_ALARM"
    }
}
