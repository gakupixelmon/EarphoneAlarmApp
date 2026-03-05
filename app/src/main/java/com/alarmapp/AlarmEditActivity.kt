package com.alarmapp

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.slider.Slider
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import java.util.Locale

class AlarmEditActivity : AppCompatActivity() {

    private lateinit var repo: AlarmRepository
    private var existingAlarm: Alarm? = null
    private var isTimer = false

    // Time / Timer fields
    private lateinit var btnTime: MaterialButton
    private lateinit var layoutTimerInput: LinearLayout
    private lateinit var etHours: TextInputEditText
    private lateinit var etMinutes: TextInputEditText
    private lateinit var etSeconds: TextInputEditText

    private var selectedHour = 8
    private var selectedMinute = 0

    // Label
    private lateinit var etLabel: TextInputEditText

    // Repeat
    private lateinit var spinnerRepeat: Spinner
    private lateinit var chipGroupWeekdays: ChipGroup
    private lateinit var layoutWeekdays: LinearLayout
    private lateinit var layoutMonthDay: LinearLayout
    private lateinit var etMonthDay: TextInputEditText

    // Volume
    private lateinit var sliderVolume: Slider
    private lateinit var tvVolumeValue: TextView
    private lateinit var switchUseSpeaker: Switch
    private lateinit var tvVolumeWarning: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alarm_edit)

        repo = AlarmRepository(this)
        isTimer = intent.getBooleanExtra("is_timer", false)

        val alarmId = intent.getIntExtra("alarm_id", -1)
        if (alarmId != -1) existingAlarm = repo.getAlarm(alarmId)

        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = if (isTimer) {
                if (existingAlarm == null) "タイマーを追加" else "タイマーを編集"
            } else {
                if (existingAlarm == null) "アラームを追加" else "アラームを編集"
            }
        }

        bindViews()
        setupRepeatSpinner()
        populateFields()
        setupListeners()
    }

    private fun bindViews() {
        btnTime = findViewById(R.id.btnTime)
        layoutTimerInput = findViewById(R.id.layoutTimerInput)
        etHours = findViewById(R.id.etHours)
        etMinutes = findViewById(R.id.etMinutes)
        etSeconds = findViewById(R.id.etSeconds)
        etLabel = findViewById(R.id.etLabel)
        spinnerRepeat = findViewById(R.id.spinnerRepeat)
        chipGroupWeekdays = findViewById(R.id.chipGroupWeekdays)
        layoutWeekdays = findViewById(R.id.layoutWeekdays)
        layoutMonthDay = findViewById(R.id.layoutMonthDay)
        etMonthDay = findViewById(R.id.etMonthDay)
        sliderVolume = findViewById(R.id.sliderVolume)
        tvVolumeValue = findViewById(R.id.tvVolumeValue)
        switchUseSpeaker = findViewById(R.id.switchUseSpeaker)
        tvVolumeWarning = findViewById(R.id.tvVolumeWarning)

        // Show/hide appropriate time input
        btnTime.isVisible = !isTimer
        layoutTimerInput.isVisible = isTimer

        // Hide repeat for timer
        if (isTimer) {
            findViewById<View>(R.id.layoutRepeat).isVisible = false
        }
    }

    private fun setupRepeatSpinner() {
        val options = arrayOf("1回のみ", "毎日", "毎週", "毎月")
        spinnerRepeat.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, options)
        spinnerRepeat.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                layoutWeekdays.isVisible = pos == 2
                layoutMonthDay.isVisible = pos == 3
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun populateFields() {
        val alarm = existingAlarm
        if (alarm != null) {
            if (alarm.isTimer) {
                val h = alarm.timerSeconds / 3600
                val m = (alarm.timerSeconds % 3600) / 60
                val s = alarm.timerSeconds % 60
                etHours.setText(h.toString())
                etMinutes.setText(m.toString())
                etSeconds.setText(s.toString())
            } else {
                selectedHour = alarm.hour
                selectedMinute = alarm.minute
                updateTimeButton()
            }
            etLabel.setText(alarm.label)
            spinnerRepeat.setSelection(alarm.repeatType.ordinal)

            // Weekday chips
            val dayChips = listOf<Chip>(
                findViewById(R.id.chipSun), findViewById(R.id.chipMon),
                findViewById(R.id.chipTue), findViewById(R.id.chipWed),
                findViewById(R.id.chipThu), findViewById(R.id.chipFri),
                findViewById(R.id.chipSat)
            )
            alarm.repeatDays.forEach { dayChips.getOrNull(it)?.isChecked = true }
            etMonthDay.setText(alarm.repeatMonthDay.toString())

            sliderVolume.value = alarm.volumePercent.toFloat()
            tvVolumeValue.text = "${alarm.volumePercent}%"
            switchUseSpeaker.isChecked = !alarm.useEarphones
        } else {
            updateTimeButton()
            sliderVolume.value = 80f
            tvVolumeValue.text = "80%"
        }
    }

    private fun setupListeners() {
        btnTime.setOnClickListener { showTimePicker() }

        sliderVolume.addOnChangeListener { _, value, _ ->
            tvVolumeValue.text = "${value.toInt()}%"
            checkVolumeWarning(value.toInt())
        }

        sliderVolume.addOnSliderTouchListener(object : Slider.OnSliderTouchListener {
            override fun onStartTrackingTouch(slider: Slider) {}
            override fun onStopTrackingTouch(slider: Slider) {
                checkVolumeWarning(slider.value.toInt())
            }
        })

        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener { saveAlarm() }
    }

    private fun showTimePicker() {
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(selectedHour)
            .setMinute(selectedMinute)
            .setTitleText("アラーム時刻を設定")
            .build()
        picker.addOnPositiveButtonClickListener {
            selectedHour = picker.hour
            selectedMinute = picker.minute
            updateTimeButton()
        }
        picker.show(supportFragmentManager, "time_picker")
    }

    private fun updateTimeButton() {
        btnTime.text = String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute)
    }

    private fun checkVolumeWarning(volumePercent: Int) {
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val maxAlarm = am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
        val currentSystem = am.getStreamVolume(AudioManager.STREAM_ALARM)
        val effectiveMax = (volumePercent / 100.0 * maxAlarm).toInt()

        val warning = when {
            volumePercent == 0 -> "⚠️ 音量が0%です。アラームは鳴りません。"
            effectiveMax == 0 -> "⚠️ システム音量が0です。アラームが聞こえない可能性があります。"
            currentSystem == 0 -> "⚠️ システムのアラーム音量が0です。設定を確認してください。"
            volumePercent < 20 -> "⚠️ 音量が小さいです。聞こえない可能性があります。"
            else -> null
        }

        if (warning != null) {
            tvVolumeWarning.text = warning
            tvVolumeWarning.isVisible = true
            if (volumePercent == 0 || currentSystem == 0) {
                showVolumeWarningDialog(warning)
            }
        } else {
            tvVolumeWarning.isVisible = false
        }
    }

    private fun showVolumeWarningDialog(message: String) {
        AlertDialog.Builder(this)
            .setTitle("音量の警告")
            .setMessage("$message\n\nこのまま保存しますか？")
            .setPositiveButton("保存する") { _, _ -> /* proceed */ }
            .setNegativeButton("設定を変更") { _, _ -> /* let user adjust */ }
            .show()
    }

    private fun saveAlarm() {
        val label = etLabel.text?.toString()?.trim() ?: ""
        val volumePercent = sliderVolume.value.toInt()
        val useEarphones = !switchUseSpeaker.isChecked

        // Volume check
        val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val sysVol = am.getStreamVolume(AudioManager.STREAM_ALARM)
        val effectiveVol = (volumePercent / 100.0 * am.getStreamMaxVolume(AudioManager.STREAM_ALARM)).toInt()
        if (volumePercent == 0 || sysVol == 0 || effectiveVol == 0) {
            AlertDialog.Builder(this)
                .setTitle("⚠️ 音量の確認")
                .setMessage(
                    buildString {
                        if (volumePercent == 0) appendLine("• アラーム音量が0%に設定されています。")
                        if (sysVol == 0) appendLine("• システムのアラーム音量が0です。")
                        appendLine("\nアラームが鳴らない可能性があります。このまま保存しますか？")
                    }
                )
                .setPositiveButton("保存する") { _, _ -> doSave(label, volumePercent, useEarphones) }
                .setNegativeButton("キャンセル", null)
                .show()
            return
        }

        doSave(label, volumePercent, useEarphones)
    }

    private fun doSave(label: String, volumePercent: Int, useEarphones: Boolean) {
        val repeatType = RepeatType.values()[spinnerRepeat.selectedItemPosition]

        val selectedDays = mutableSetOf<Int>()
        val dayChips = listOf<Chip>(
            findViewById(R.id.chipSun), findViewById(R.id.chipMon),
            findViewById(R.id.chipTue), findViewById(R.id.chipWed),
            findViewById(R.id.chipThu), findViewById(R.id.chipFri),
            findViewById(R.id.chipSat)
        )
        dayChips.forEachIndexed { i, chip -> if (chip.isChecked) selectedDays.add(i) }

        val monthDay = etMonthDay.text?.toString()?.toIntOrNull()?.coerceIn(1, 31) ?: 1

        val alarm = if (isTimer) {
            val h = etHours.text?.toString()?.toLongOrNull() ?: 0L
            val m = etMinutes.text?.toString()?.toLongOrNull() ?: 0L
            val s = etSeconds.text?.toString()?.toLongOrNull() ?: 0L
            val totalSeconds = h * 3600 + m * 60 + s
            if (totalSeconds <= 0) {
                Toast.makeText(this, "タイマーの時間を設定してください", Toast.LENGTH_SHORT).show()
                return
            }
            Alarm(
                id = existingAlarm?.id ?: 0,
                label = label,
                isTimer = true,
                timerSeconds = totalSeconds,
                volumePercent = volumePercent,
                useEarphones = useEarphones
            )
        } else {
            Alarm(
                id = existingAlarm?.id ?: 0,
                hour = selectedHour,
                minute = selectedMinute,
                label = label,
                repeatType = repeatType,
                repeatDays = selectedDays,
                repeatMonthDay = monthDay,
                volumePercent = volumePercent,
                useEarphones = useEarphones
            )
        }

        val saved = repo.saveAlarm(alarm)
        if (isTimer) {
            AlarmScheduler.scheduleTimer(this, saved)
        } else {
            AlarmScheduler.schedule(this, saved)
        }
        Toast.makeText(this, "保存しました", Toast.LENGTH_SHORT).show()
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
