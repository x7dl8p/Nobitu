# Nobitu

A dialer for Android that records both sides of the call.

Not one side. Not a muffled speakerphone capture of the person in front of you. Both voices, at full clarity, straight off the audio path, written to a `.wav` you own. No root required. Nobitu leans on Shizuku for shell level privileges and gets what a rooted app gets, without touching your boot image or tripping Play Integrity.

And it does it quietly. Nobitu is your phone app. You place calls from it, you search contacts in it, you check your history in it. The recording happens underneath, with nothing on screen announcing itself to the person sitting next to you.

<img src="public/screenshots/dashboard.png" width="260" alt="Dashboard"> <img src="public/screenshots/dialpad.png" width="260" alt="Dialpad"> <img src="public/screenshots/recordings.png" width="260" alt="Recordings">

## What you get

- **Both sides, every call.** Incoming and outgoing, automatic, no button to remember.
- **A real dialer.** Deduplicated call history, pinned people, a search page that matches names and numbers together, an A to Z rail, and a dialpad that suggests as you type.
- **Nothing you did not have.** Missed, rejected, blocked and unanswered calls are deleted after the fact, so the list only holds conversations that actually happened.
- **Your contacts, nobody else's.** Names come from your address book only. Numbers you never saved stay numbers, not whatever a caller ID service decided to call them.
- **Dual SIM aware.** Calls route through Telecom, so your system default SIM is respected.
- **Logs that survive.** Written to disk, so you can see what happened while the app was closed.
- **Material 3 throughout,** ten themes, light and dark.

Full breakdown with screenshots: [FEATURES.md](FEATURES.md)

## Setup

1. Install [Shizuku](https://shizuku.rikka.app/download/) and start the service over wireless debugging or ADB.
2. Install the APK from [Releases](https://github.com/x7dl8p/Nobitu/releases).
3. Open Nobitu, run through the permissions screen, and authorize Shizuku when it asks.
4. Call someone. The file lands in `/sdcard/CallRecordings/`.

On Xiaomi and other aggressive OEMs, grant autostart and turn off battery optimisation for Nobitu. Without them the system freezes the process and calls go unrecorded.

## Verify a download

Official APKs are signed with one key. Before installing, check the signer matches:

```bash
apksigner verify --print-certs Nobitu-<version>.apk
```

Signer certificate SHA-256 (must match exactly):

```
61:E9:C3:8F:CD:15:77:32:BC:7C:E7:2E:4D:D4:0F:58:1C:A1:22:B0:AA:D9:B1:15:DE:47:19:7A:5B:9C:44:05
```

If it differs, the APK was not built and signed by the maintainer. Do not install it. Each release also lists the APK's own SHA-256.

## Build

```bash
git clone https://github.com/x7dl8p/Nobitu.git
cd Nobitu
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Release builds need a `keystore.properties` at the project root pointing at your own signing key.

## Where this is going

- **Default dialer role.** Becoming the system phone app means Telecom binds directly to Nobitu for every call, which removes the last reason a call can be missed on a hostile OEM.
- **Full screen incoming call screen** that draws over the lock screen and over other apps, with a real answer and decline control rather than the system shade.
- **Themed in call screen** with mute, speaker, hold, keypad and a live recording indicator.
- **Heads up call notification** with answer and decline actions for when the phone is already unlocked and in use.
- **Caller identification** drawn from your own contacts and call history before any network lookup.

## Legal

Call recording law differs by country and by state. Some places require both parties to consent, some require one, some ban it outright. Knowing which applies to you is your responsibility, not this app's.

## License

MIT
