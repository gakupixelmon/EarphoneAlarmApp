package com.alarmapp

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class AlarmRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("alarms_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getAlarms(): List<Alarm> {
        val json = prefs.getString(KEY_ALARMS, "[]") ?: "[]"
        val type = object : TypeToken<List<Alarm>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun saveAlarm(alarm: Alarm): Alarm {
        val alarms = getAlarms().toMutableList()
        val id = if (alarm.id == 0) generateId() else alarm.id
        val newAlarm = alarm.copy(id = id)
        val index = alarms.indexOfFirst { it.id == id }
        if (index >= 0) alarms[index] = newAlarm else alarms.add(newAlarm)
        saveAll(alarms)
        return newAlarm
    }

    fun deleteAlarm(id: Int) {
        val alarms = getAlarms().filter { it.id != id }
        saveAll(alarms)
    }

    fun getAlarm(id: Int): Alarm? = getAlarms().find { it.id == id }

    fun updateEnabled(id: Int, enabled: Boolean) {
        val alarm = getAlarm(id) ?: return
        saveAlarm(alarm.copy(isEnabled = enabled))
    }

    private fun saveAll(alarms: List<Alarm>) {
        prefs.edit().putString(KEY_ALARMS, gson.toJson(alarms)).apply()
    }

    private fun generateId(): Int {
        val alarms = getAlarms()
        return if (alarms.isEmpty()) 1 else alarms.maxOf { it.id } + 1
    }

    companion object {
        private const val KEY_ALARMS = "alarms"
    }
}
