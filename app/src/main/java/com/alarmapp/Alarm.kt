package com.alarmapp

import java.io.Serializable

enum class RepeatType {
    NONE, DAILY, WEEKLY, MONTHLY
}

data class Alarm(
    val id: Int = 0,
    val hour: Int = 8,
    val minute: Int = 0,
    val label: String = "",
    val isEnabled: Boolean = true,
    val repeatType: RepeatType = RepeatType.NONE,
    val repeatDays: Set<Int> = emptySet(), // 0=Sun, 1=Mon, ..., 6=Sat for WEEKLY
    val repeatMonthDay: Int = 1, // Day of month for MONTHLY
    val soundUri: String = "",
    val volumePercent: Int = 80, // 0-100, alarm-specific volume
    val useEarphones: Boolean = true, // true = use earphones if connected, false = always use speaker
    val isTimer: Boolean = false,
    val timerSeconds: Long = 0L
) : Serializable
