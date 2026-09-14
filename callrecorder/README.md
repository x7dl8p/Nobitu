# Nobitu — Rootless Call Recorder for Android 14+

**Nobitu** is a lightweight, material-designed, rootless two-way call recording utility for Android 14+ powered by **Shizuku**.

---

## 📱 Features

- **Rootless Two-Way Recording**: Uses Shizuku shell privileges to record high-clarity voice calls via low-level PCM audio capture.
- **Automatic Call Detection**: Detects incoming and outgoing calls, starts recording when offhook, and automatically stops and saves when idle.
- **Material 3 Design**: Clean, modern interface with 10 pastel color themes (Default: **Kotatsu Blue `#0059C8`**).
- **Contact Name Resolution**: Automatically names recording files using caller names from your contacts.
- **Configurable Naming Patterns**: Flexible template placeholders (`{date}`, `{direction}`, `{phone_number}`, `{name}`).
- **Ignore List**: Exclude specific phone numbers from automatic recording.
- **System Player & File Integration**: Tap any recording to play using your system's audio player or share via standard Android share sheets.
- **Zero Bloat & Lightweight**: Non-intrusive notification on recording save without annoying toasts or forced in-app audio player clutter.

---

## 🏗️ Architecture & Documentation

For in-depth details on the recording engine, Shizuku binder shell process, call state hooks, guardrails ("what NOT to touch"), and SharedPreferences schemas:

👉 **Read [ARCHITECTURE.md](file:///home/x7dl8p/working-space/callrecorder/ARCHITECTURE.md)**

---

## 🚀 Quick Setup Guide

1. **Install Shizuku**:
   - Download and install [Shizuku](https://shizuku.rikka.app/download/).
   - Start Shizuku service via Wireless Debugging (Android 11+) or ADB command on boot.
2. **Install Nobitu**:
   - Install `app-debug.apk`.
   - Open Nobitu and accept terms on the initial agreement screen.
   - Grant required permissions (Audio, Phone State, Contacts, Call Log, Notifications, and Shizuku authorization).
3. **Start Calling**:
   - Nobitu will automatically record your phone calls and save `.wav` files into `/sdcard/CallRecordings/`.

---

## 🛠️ Building & Installing from Source

```bash
# Clone the repository
git clone https://github.com/callrecorder/Nobitu.git
cd Nobitu

# Build debug APK
./gradlew assembleDebug

# Install on connected device
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Or use the automated deployment script:
```bash
chmod +x build_and_install.sh
./build_and_install.sh
```

---

## 📄 License

Licensed under the MIT License.
