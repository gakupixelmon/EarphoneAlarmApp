package com.alarmapp

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.tabs.TabLayout

class MainActivity : AppCompatActivity() {

    private lateinit var repo: AlarmRepository
    private lateinit var alarmAdapter: AlarmAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var prefs: SharedPreferences
    private var currentTab = 0 // 0=Alarm, 1=Timer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        applyTheme()

        setContentView(R.layout.activity_main)
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.title = "アラーム & タイマー"

        repo = AlarmRepository(this)

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        alarmAdapter = AlarmAdapter(
            onEdit = { alarm ->
                val intent = Intent(this, AlarmEditActivity::class.java)
                intent.putExtra("alarm_id", alarm.id)
                intent.putExtra("is_timer", alarm.isTimer)
                startActivity(intent)
            },
            onToggle = { alarm, enabled ->
                repo.updateEnabled(alarm.id, enabled)
                val updated = alarm.copy(isEnabled = enabled)
                if (enabled) AlarmScheduler.schedule(this, updated)
                else AlarmScheduler.cancel(this, alarm.id)
            },
            onDelete = { alarm ->
                repo.deleteAlarm(alarm.id)
                AlarmScheduler.cancel(this, alarm.id)
                refreshList()
            }
        )
        recyclerView.adapter = alarmAdapter

        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        tabLayout.addTab(tabLayout.newTab().setText("アラーム"))
        tabLayout.addTab(tabLayout.newTab().setText("タイマー"))
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                currentTab = tab.position
                refreshList()
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        val fab = findViewById<FloatingActionButton>(R.id.fab)
        fab.setOnClickListener {
            val intent = Intent(this, AlarmEditActivity::class.java)
            intent.putExtra("is_timer", currentTab == 1)
            startActivity(intent)
        }

        requestExactAlarmPermissionIfNeeded()
    }

    override fun onResume() {
        super.onResume()
        refreshList()
    }

    private fun refreshList() {
        val isTimer = currentTab == 1
        val items = repo.getAlarms().filter { it.isTimer == isTimer }
        alarmAdapter.submitList(items)
    }

    private fun applyTheme() {
        val mode = prefs.getInt("theme_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_theme_light -> {
                setThemeMode(AppCompatDelegate.MODE_NIGHT_NO)
                true
            }
            R.id.action_theme_dark -> {
                setThemeMode(AppCompatDelegate.MODE_NIGHT_YES)
                true
            }
            R.id.action_theme_system -> {
                setThemeMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setThemeMode(mode: Int) {
        prefs.edit().putInt("theme_mode", mode).apply()
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    private fun requestExactAlarmPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                startActivity(intent)
            }
        }
    }
}
