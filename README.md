# Alarm & Timer App
An Android alarm and timer application developed in Kotlin.

## Features
### Alarm Features
- ⏰ Schedule Alarms: Set alarms for specific times.

- 🔁 Recurring Settings: Options for One-time, Daily, Weekly (select days), or Monthly (select dates).

- 📝 Custom Labels: Name your alarms.

- 📳 Snooze: 5-minute snooze functionality.

### Timer Features
- ⏱️ Timer Setup: Set timers by hours, minutes, and seconds.

- Notification: Plays an alarm sound when the timer finishes.

### Volume Management
- 🔊 Individual Volume Control: Set volume (0-100% slider) independently for each alarm, separate from the system volume.

- ⚠️ Automatic Safety Warnings: Displays a confirmation dialog if the volume is set to 0% or very low.

- System Check: Alerts the user if the system-wide alarm volume is muted.

### Audio Output Options
- 🎧 Force Speaker Output Switch:

  - OFF (Default): Audio plays through headphones if connected.

  -  ON: Audio is forced to play through the device speakers, even if headphones are connected.

 ### UI / UX 
 - 🌙 Theme Support: Switch between Dark Mode, Light Mode, or Follow System.

      - Accessible via the menu (top right "⋮").
  
### Other Features
- Auto-Reschedule: Alarms are automatically rescheduled after a device reboot.

- Lock Screen Support: Alarms can be viewed and dismissed directly from the lock screen.

## Setup
### Prerequisites
- Android Studio Hedgehog or later

- Android SDK 26 or higher (API Level 26+)

- Kotlin 1.9.0

### Font Configuration
1. Download Outfit Bold (700) from Google Fonts - Outfit.

2. Place the file in app/src/main/res/font/ and rename it to outfit_bold_ttf.ttf.

3. Alternatively, change @font/outfit_bold to sans-serif-medium in values/themes.xml.

### Dependencies
``` Gradle
implementation 'androidx.core:core-ktx:1.12.0'
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.11.0'
implementation 'androidx.recyclerview:recyclerview:1.3.2'
implementation 'com.google.code.gson:gson:2.10.1'
```

### Permissions (Automatically Handled)
- RECEIVE_BOOT_COMPLETED: Reschedule alarms after reboot.

- SCHEDULE_EXACT_ALARM / USE_EXACT_ALARM: Schedule precise alarms.

- VIBRATE: Device vibration.

- WAKE_LOCK: Wake the screen up.

- FOREGROUND_SERVICE: Play audio in the background.

- MODIFY_AUDIO_SETTINGS: Control volume levels.

- POST_NOTIFICATIONS: Notifications for Android 13+.

## File Structure
app/src/main/
├── java/com/alarmapp/
│   ├── Alarm.kt                  # Data Model (includes RepeatType)
│   ├── AlarmRepository.kt        # Persistence via SharedPreferences
│   ├── AlarmScheduler.kt         # Scheduling via AlarmManager
│   ├── AlarmReceiver.kt          # BroadcastReceiver (Boot & Trigger)
│   ├── AlarmService.kt           # ForegroundService (Audio playback & Volume control)
│   ├── MainActivity.kt           # Alarm/Timer List View
│   ├── AlarmAdapter.kt           # RecyclerView Adapter
│   ├── AlarmEditActivity.kt      # Create/Edit Alarms & Timers
│   └── AlarmRingActivity.kt      # Alarm Ringing Screen
├── res/
│   ├── layout/
│   │   ├── activity_main.xml
│   │   ├── activity_alarm_edit.xml
│   │   ├── activity_alarm_ring.xml
│   │   └── item_alarm.xml
│   ├── values/
│   │   ├── strings.xml
│   │   ├── colors.xml
│   │   └── themes.xml
│   ├── menu/
│   │   └── main_menu.xml
│   ├── drawable/
│   │   └── ic_alarm.xml
│   └── font/
│       └── outfit_bold.xml (Requires: outfit_bold_ttf.ttf)
└── AndroidManifest.xml

## Usage
1. Add Alarm: Tap the "+" button (bottom right) → Select time → Configure settings → Tap "Save".

2. Add Timer: Select the "Timer" tab → Tap "+" → Input duration → Tap "Save".

3. Repeat Settings: Choose from Daily, Weekly (select days), or Monthly (select dates).

4. Volume Settings: Adjust the slider (0-100%). Warnings appear for low/muted volume.

5. Force Speaker: Toggle "Force speaker output even with headphones" to ON if desired.

6. Change Theme: Tap the "⋮" menu (top right) → Select your preferred theme.
