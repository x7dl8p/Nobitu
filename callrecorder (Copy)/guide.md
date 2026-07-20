# Shizuku Integration Guide

## Use case: Call Recording on Android 14 (no root, ADB mode)

---

## Prerequisites

- Shizuku installed and running via ADB wireless debugging
- Android SDK installed (you have it from React Native)
- VSCode + terminal

---

## 1. Add dependencies

`app/build.gradle`:

```groovy
def shizuku_version = '13.1.5'
implementation "dev.rikka.shizuku:api:$shizuku_version"
implementation "dev.rikka.shizuku:provider:$shizuku_version"
```

---

## 2. Manifest setup

```xml
<!-- inside <application> -->
<provider
    android:name="rikka.shizuku.ShizukuProvider"
    android:authorities="${applicationId}.shizuku"
    android:multiprocess="false"
    android:enabled="true"
    android:exported="true"
    android:permission="android.permission.INTERACT_ACROSS_USERS_FULL" />

<!-- inside <manifest> -->
<uses-permission android:name="dev.rikka.shizuku.REQUEST_PERMISSION" />
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.READ_PHONE_STATE" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
```

---

## 3. AIDL interface

`src/main/aidl/com/yourapp/IRecorderService.aidl`:

```aidl
package com.yourapp;

interface IRecorderService {
    void destroy() = 16777114;
    void startRecording(String filePath) = 1;
    void stopRecording() = 2;
    boolean isRecording() = 3;
}
```

---

## 4. User Service (elevated process)

```kotlin
class RecorderUserService : IRecorderService.Stub() {

    private var recorder: MediaRecorder? = null
    private var recording = false

    override fun destroy() {
        stopRecording()
        System.exit(0)
    }

    override fun startRecording(filePath: String) {
        recorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.VOICE_CALL) // blocked normally, allowed here
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(filePath)
            prepare()
            start()
        }
        recording = true
    }

    override fun stopRecording() {
        recorder?.apply { stop(); release() }
        recorder = null
        recording = false
    }

    override fun isRecording() = recording
}
```

---

## 5. Bind from Activity/Service

```kotlin
private var recorderBinder: IRecorderService? = null

private val connection = object : ServiceConnection {
    override fun onServiceConnected(name: ComponentName, binder: IBinder) {
        recorderBinder = IRecorderService.Stub.asInterface(binder)
    }
    override fun onServiceDisconnected(name: ComponentName) {
        recorderBinder = null
    }
}

private val serviceArgs = Shizuku.UserServiceArgs(
    ComponentName(BuildConfig.APPLICATION_ID, RecorderUserService::class.java.name)
).processNameSuffix("recorder").debuggable(BuildConfig.DEBUG).version(BuildConfig.VERSION_CODE)

fun bindRecorder() {
    if (!Shizuku.pingBinder()) return
    if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
        Shizuku.requestPermission(100)
        return
    }
    Shizuku.bindUserService(serviceArgs, connection)
}

fun startCall(outputPath: String) = recorderBinder?.startRecording(outputPath)
fun stopCall() = recorderBinder?.stopRecording()
```

---

## 6. Detect call state

```kotlin
val phoneStateListener = object : PhoneStateListener() {
    override fun onCallStateChanged(state: Int, number: String?) {
        when (state) {
            TelephonyManager.CALL_STATE_OFFHOOK -> startCall("/sdcard/Recordings/call_${System.currentTimeMillis()}.mp4")
            TelephonyManager.CALL_STATE_IDLE -> stopCall()
        }
    }
}
val tm = getSystemService(TELEPHONY_SERVICE) as TelephonyManager
tm.listen(phoneStateListener, PhoneStateListener.LISTEN_CALL_STATE)
```

---

## 7. Build and install

```bash
./gradlew installDebug
```

or just push the APK:

```bash
./gradlew assembleDebug && adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Notes

- `VOICE_CALL` audio source requires shell UID — this is exactly what Shizuku's User Service provides
- Shizuku resets on reboot when using ADB mode — user must restart it or use wireless ADB auto-start
- Save recordings to app-private dir (`getExternalFilesDir()`) to avoid storage permission issues on Android 14
- `PhoneStateListener` is deprecated in API 31+ — use `TelephonyCallback` if targeting Android 12+,
