# Nobitu Call Recorder — Architecture, Implementation & Guardrails

> **IMPORTANT**: This document details the inner workings, technical decisions, and strict architecture guardrails of **Nobitu Call Recorder**. Read this document thoroughly before making any modifications to the codebase.

---

## 1. Executive Summary & Design Philosophy

**Nobitu** is a lightweight, reliable, rootless call recorder utility for modern Android versions (Android 14+). 

### Core Design Principles
1. **Lightweight Utility**: Nobitu is designed to sit silently in the background, detect phone calls, record them with two-way clarity via Shizuku, save the WAV files, and notify the user.
2. **Minimalist UI**: Single-screen Material 3 interface (toolbar, recordings list, empty state, settings bottom sheet). 
3. **No Bloat / No In-App Player**: Recordings are opened in the Android system audio player or file manager upon click. DO NOT add internal audio players, accordion expanders, media control bars, or bottom navigation bars with 4+ tabs.
4. **Kotatsu Aesthetic**: Uses curated Material 3 pastel color palettes (default theme: **Kotatsu Blue `#0059C8`**). Dynamic Monet theming is explicitly disabled to preserve brand identity and consistent contrast.
5. **Non-Intrusive UX**: Notifications are used for completed recordings. Toast messages on call start/stop are suppressed to avoid disrupting phone calls.

---

## 2. Technical Architecture & Recording Engine

```
+------------------+         Broadcast          +-------------------+
|  System Telephony| -------------------------> | CallStateReceiver |
+------------------+                            +-------------------+
                                                          |
                                           Calls ShellManager (Shizuku)
                                                          v
                                               +---------------------+
                                               |   run_recorder.sh   |
                                               +---------------------+
                                                          |
                                              Launches app_process (UID 2000)
                                                          v
                                            +---------------------------+
                                            | CallRecorderService.jar   |
                                            | (AudioRecord VOICE_CALL)  |
                                            +---------------------------+
                                                          |
                                             Writes Raw PCM (16kHz Mono)
                                                          v
                                            +---------------------------+
                                            | /data/local/tmp/temp.pcm  |
                                            +---------------------------+
                                                          |
                                             On Call End: Convert & Move
                                                          v
                                            +---------------------------+
                                            | /sdcard/CallRecordings/   |
                                            |  *.wav (with RIFF header) |
                                            +---------------------------+
```

### Why Standard Recording Fails on Android 14
On Android 14+, standard application processes are restricted from accessing `MediaRecorder.AudioSource.VOICE_CALL` (source `4`).
- Calling `MediaRecorder.setAudioSource(VOICE_CALL)` from a normal app process throws a `SecurityException` or returns silent 0-byte files.
- Launching `MediaRecorder` directly inside an `app_process` shell wrapper fails with native JNI crashes (`LoadedApk` / `AttributionSource` null checks).

### The Solution: `AudioRecord` API under Shell Context (UID 2000)
1. **Shell UID Privilege**: The Android Shell UID (`2000`) retains permission to capture `VOICE_CALL` audio streams.
2. **Low-Level `AudioRecord`**: Unlike `MediaRecorder`, the low-level `AudioRecord` API bypasses high-level `AttributionSource` JNI checks when configured with a mock `ContextWrapper` targeting `com.android.shell`.
3. **Stand-alone Dex Jar (`CallRecorderService.jar`)**: A lightweight Java process executed via `app_process` records raw 16kHz 16-bit mono PCM audio directly into `/data/local/tmp/temp_call_record.pcm`.
4. **Shell Converter (`run_recorder.sh`)**: When the call ends, `run_recorder.sh` stops the process and prepends a precise 44-byte RIFF WAV header (computed via pure shell `printf` hex logic) before writing the finished `.wav` file to `/sdcard/CallRecordings/`.

---

## 3. Strict Guardrails: WHAT NOT TO TOUCH & WHY

| Component / File | DO NOT TOUCH Rule | Rationale / Consequence if Modified |
|---|---|---|
| `/data/local/tmp/run_recorder.sh` | **DO NOT delete or rewrite in Java** | Handles PID tracking, SIGINT signal handling, and PCM-to-WAV binary header synthesis under Shell UID. |
| `CallRecorderService.java` / `.jar` | **DO NOT substitute with `MediaRecorder`** | High-level `MediaRecorder` crashes in shell context. `AudioRecord` with `VOICE_CALL` source `4` is mandatory. |
| `ShellManager.java` | **DO NOT remove Shizuku wrapper** | Executes shell commands via `Shizuku.newProcess()`. Standard `Runtime.getRuntime().exec()` will fail due to lack of ADB shell privilege. |
| `CallStateReceiver.java` | **DO NOT remove Receiver from Manifest** | Listens for `ACTION_PHONE_STATE_CHANGED` broadcasts. Must remain registered to start/stop recordings automatically when calls connect/end. |
| `ShizukuProvider` declaration | **DO NOT remove from Manifest** | Required by Shizuku API to acquire binder token for shell command execution. |
| Save Folder path (`/sdcard/CallRecordings`) | **DO NOT force SAF Folder Picker** | Shizuku shell script has direct access to `/sdcard/CallRecordings`. Forcing Storage Access Framework (SAF) folder picking breaks non-interactive background recording. |
| UI Layout & Structure | **DO NOT add Navigation Bar or Media Player** | App is a pure background utility. Clicking a recording must launch system file/audio handlers, not an in-app player widget. |
| Theme Engine | **DO NOT enable Android 12+ Monet/Dynamic Color** | Fixed pastel palettes (Kotatsu default) ensure consistent visual contrast across all devices and custom ROMs. |

---

## 4. Key Components Breakdown

### 4.1. Core Application Classes

- **`MainActivity.java`**: Primary screen displaying recorded files in a `RecyclerView`. Listens for state changes, updates status card, and handles toolbar action (Settings modal).
- **`CallStateReceiver.java`**: `BroadcastReceiver` that tracks call state transitions (`RINGING` -> `OFFHOOK` -> `IDLE`). Checks incoming/outgoing preferences, ignore list, and invokes `ShellManager.startRecording()` / `stopRecording()`.
- **`ShellManager.java`**: Interface between Android code and `Shizuku`. Sends shell commands (`run_recorder.sh start`, `run_recorder.sh stop`, `run_recorder.sh status`, file listing/copying/deletion).
- **`ContactResolver.java`**: Resolves phone numbers to contact names using `ContactsContract`.
- **`RecordingNotificationManager.java`**: Posts system notifications when a recording finishes saving, allowing single-click opening via system audio handler.
- **`AgreementActivity.java`**: Enforces a 5-second countdown on first launch to ensure user accepts terms & privacy policy.
- **`PermissionsActivity.java`**: Manages checklist for `RECORD_AUDIO`, `READ_PHONE_STATE`, `READ_CONTACTS`, `READ_CALL_LOG`, `POST_NOTIFICATIONS`, Shizuku permission, and Battery Optimization exemption. Includes a "Skip" button to bypass onboarding checks when needed.

### 4.2. File Naming Template Engine

Recordings are saved using configurable templates defined in `SharedPreferences` (`"CallRecorderPrefs"` -> `"filename_template"`).
Available tokens:
- `{date}`: Timestamp formatted as `dd-MM-yyyy_HH-mm-ss`
- `{direction}`: `Incoming` or `Outgoing`
- `{phone_number}`: Phone number (or `Unknown`)
- `{name}`: Contact name from phonebook (or phone number if contact not found)

*Default Template*: `{date}_{direction}_{phone_number}.wav`

### 4.3. SharedPreferences Reference (`CallRecorderPrefs`)

| Key | Type | Default | Description |
|---|---|---|---|
| `recording_enabled` | `boolean` | `true` | Global auto-recording toggle |
| `auto_incoming` | `boolean` | `true` | Record incoming calls |
| `auto_outgoing` | `boolean` | `true` | Record outgoing calls |
| `save_folder` | `String` | `/sdcard/CallRecordings` | Output folder on storage |
| `filename_template` | `String` | `{date}_{direction}_{phone_number}` | File naming pattern |
| `ignored_numbers` | `Set<String>` | `emptySet()` | Phone numbers to skip |
| `theme_accent` | `String` | `kotatsu` | Selected theme palette key |
| `agreement_accepted` | `boolean` | `false` | Terms accepted status |
| `permissions_configured` | `boolean` | `false` | Initial setup completed status |

---

## 5. UI & Theme System

### Theme Options (10 Curated Pastels)
1. **Kotatsu** (Default: Blue `#0059C8`)
2. **Totoro** (Green `#2E7D32`)
3. **Asuka** (Red/Orange `#C62828`)
4. **Itsuka** (Purple `#6A1B9A`)
5. **Kanade** (Cyan/Teal `#00838F`)
6. **Mamimi** (Pink `#AD1457`)
7. **Miku** (Turquoise `#00695C`)
8. **Mion** (Lime `#558B2F`)
9. **Rikka** (Indigo `#283593`)
10. **Sakura** (Soft Pink `#D81B60`)

Themes are applied in `onCreate()` before calling `super.onCreate()` via `ApplicationUtils.applyTheme(activity)`.

---

## 6. Build, Deployment & Verification Workflow

### 6.1. Build Command
```bash
cd /home/x7dl8p/working-space/callrecorder
./gradlew assembleDebug
```
APK output location: `app/build/outputs/apk/debug/app-debug.apk`

### 6.2. Installation Command
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### 6.3. Helper Scripts
The project includes `build_and_install.sh` to compile, push assets to `/data/local/tmp/`, and install the APK on connected devices:
```bash
chmod +x build_and_install.sh
./build_and_install.sh
```

### 6.4. Manual Shell Script & Jar Deployment (if updating recorder core)
```bash
adb push CallRecorderService.jar /data/local/tmp/
adb push run_recorder.sh /data/local/tmp/
adb shell "chmod 755 /data/local/tmp/run_recorder.sh"
```

---

## 7. Troubleshooting & Verification Checklist

1. **Shizuku Service Granted**:
   Open Shizuku app -> Ensure "Shizuku is running" and Nobitu is listed under "Authorized applications".
2. **Call State Detection**:
   Monitor logcat during phone call:
   ```bash
   adb logcat -s CallStateReceiver ShellManager
   ```
3. **File Output Check**:
   Verify recordings are created in external storage:
   ```bash
   adb shell "ls -la /sdcard/CallRecordings/"
   ```
4. **WAV Audio Playback**:
   Pull and play on host system:
   ```bash
   adb pull /sdcard/CallRecordings/<recording_name>.wav ./
   ```
