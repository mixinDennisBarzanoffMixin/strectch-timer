# Stretch Snooze

Android app (Jetpack Compose) that reminds you to stretch on a repeating interval — like an alarm clock with snooze.

## Behavior

- Pick an interval (20m – 2h) and tap **Start reminders**.
- When the alarm fires: sound + vibration + full-screen UI (and a notification with the same actions).
- **Snooze 5 min** / **Snooze 15 min** — alarm again after that delay.
- **Done — reset to next interval** — you stretched now; the next alarm is scheduled one full interval from *now* (not from the original time).

## Build & install (Mac)

```bash
cd "/Users/Apple/Documents/Github/snooze timer"
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Connect Samsung over Wi‑Fi (ADB)

1. On the phone: **Settings → Developer options** → enable **USB debugging** and **Wireless debugging**.
2. USB once (easiest first time):
   ```bash
   adb devices
   adb tcpip 5555
   ```
   Unplug USB, then find the phone IP (**Settings → About → Status** or Wi‑Fi details), e.g. `192.168.1.42`:
   ```bash
   adb connect 192.168.1.42:5555
   adb devices
   ```
3. **Android 11+** wireless pairing (no USB):
   - **Developer options → Wireless debugging → Pair device with pairing code**
   - On Mac:
     ```bash
     adb pair PHONE_IP:PAIRING_PORT
     adb connect PHONE_IP:DEBUG_PORT
     ```

Then install:

```bash
./gradlew installDebug
```

## Samsung tips

- Allow **Alarms & reminders** (exact alarms) when prompted.
- Allow **Notifications** for Stretch Snooze.
- **Battery → Unrestricted** for this app so reminders are not delayed.
- Disable **Put app to sleep** for Stretch Snooze in device care if alarms are missed.

## Project

- Kotlin + Jetpack Compose + Material 3
- `AlarmManager` exact alarms + boot reschedule
- Min SDK 26, target SDK 35
