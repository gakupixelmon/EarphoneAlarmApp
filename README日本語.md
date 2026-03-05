# アラーム & タイマー アプリ

Kotlinで開発されたAndroid用アラーム・タイマーアプリです。

## 機能一覧

### アラーム機能
- ⏰ 指定時刻にアラームを設定
- 🔁 繰り返し設定（1回のみ / 毎日 / 毎週（曜日選択）/ 毎月（日付選択））
- 📝 ラベル（名前）の設定
- 📳 スヌーズ機能（5分）

### タイマー機能
- ⏱️ 時間・分・秒でタイマー設定
- タイマー終了時にアラーム音が鳴る

### 音量管理
- 🔊 **アラーム個別の音量設定**（システム音量とは独立した0〜100%スライダー）
- ⚠️ **自動警告機能**：音量が0%または小さい場合に確認ダイアログを表示
- システムのアラーム音量が0の場合も警告を表示

### 音声出力先
- 🎧 **イヤホン接続時でもスピーカーから出力するスイッチ**
  - OFF（デフォルト）：イヤホン接続時はイヤホンから出力
  - ON：常にスピーカーから出力

### UI
- 🌙 **ダークモード / ライトモード / システムに合わせる** の3択
  - メニュー（右上の「…」）から切替可能

### その他
- 端末再起動後も自動でアラームを再スケジュール
- ロック画面上でのアラーム表示・停止対応

---

## セットアップ

### 必要環境
- Android Studio Hedgehog 以降
- Android SDK 26以上 (API Level 26+)
- Kotlin 1.9.0

### フォントの設定
1. [Google Fonts - Outfit](https://fonts.google.com/specimen/Outfit) から **Outfit Bold (700)** をダウンロード
2. `app/src/main/res/font/` に `outfit_bold_ttf.ttf` として配置
3. または `values/themes.xml` の `@font/outfit_bold` を `sans-serif-medium` に変更

### 依存関係
```
implementation 'androidx.core:core-ktx:1.12.0'
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.11.0'
implementation 'androidx.recyclerview:recyclerview:1.3.2'
implementation 'com.google.code.gson:gson:2.10.1'
```

### パーミッション（自動付与）
- `RECEIVE_BOOT_COMPLETED` - 再起動後の再スケジュール
- `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM` - 正確な時刻のアラーム
- `VIBRATE` - バイブレーション
- `WAKE_LOCK` - 画面を点灯させる
- `FOREGROUND_SERVICE` - バックグラウンドでの音声再生
- `MODIFY_AUDIO_SETTINGS` - 音量制御
- `POST_NOTIFICATIONS` - Android 13以降の通知

---

## ファイル構成

```
app/src/main/
├── java/com/alarmapp/
│   ├── Alarm.kt                  # データモデル（RepeatType含む）
│   ├── AlarmRepository.kt        # SharedPreferences での永続化
│   ├── AlarmScheduler.kt         # AlarmManager でのスケジューリング
│   ├── AlarmReceiver.kt          # BroadcastReceiver（起動 & 再起動）
│   ├── AlarmService.kt           # ForegroundService（音声再生 & 音量制御）
│   ├── MainActivity.kt           # アラーム/タイマー一覧
│   ├── AlarmAdapter.kt           # RecyclerView アダプター
│   ├── AlarmEditActivity.kt      # アラーム/タイマー作成・編集
│   └── AlarmRingActivity.kt      # アラーム鳴動画面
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
│       └── outfit_bold.xml (要: outfit_bold_ttf.ttf を配置)
└── AndroidManifest.xml
```

---

## 使い方

1. **アラームを追加**：右下の「＋」ボタン → 時刻を選択 → 各設定を行い「保存」
2. **タイマーを追加**：タブで「タイマー」を選択 → 「＋」ボタン → 時間を入力 → 「保存」
3. **繰り返し設定**：毎日・毎週（曜日選択）・毎月（日付指定）から選択
4. **音量設定**：スライダーで0〜100%を設定（0%や小音量は自動警告）
5. **スピーカー強制出力**：「イヤホン接続時もスピーカーから出力」をON
6. **テーマ変更**：右上「⋮」メニュー → テーマを選択
