# Privacy Guard

Privacy Guard is an offline-first Android privacy project built to protect live chat conversations from shoulder-surfing.

> **Versioned Documentation Archive:** [`docs/versions/`](docs/versions/)  
> - **Version 1.0.0 (Current):** [`docs/versions/README-v1.0.0.md`](docs/versions/README-v1.0.0.md)

---

## What V1.0.0 Does at Present

**APK:** [`android-app/releases/PrivacyGuard-v1.0.0.apk`](android-app/releases/PrivacyGuard-v1.0.0.apk) (`app.privacyguard`, Android 8.0+ / API 26+)

At present, **Version 1.0.0** is an early prototype for **WhatsApp** and **Instagram**:
- When a selected app appears to be on a chat screen and you **shake your phone vigorously**, V1 covers the entire display with a dark **privacy curtain**.
- **Tap the curtain**, **shake again**, or **leave the chat/app** to reveal the screen.
- **Not yet in V1:** Word-level letter scrambling, fingerprint/biometric unlock, and support for Snapchat or web-based chat apps are planned for future versions.

---

## How It Works (Overview)

```mermaid
flowchart TD
    A["Open WhatsApp or Instagram"] --> B{"App selected & disclosure accepted?"}
    B -- No --> C["Idle (no sensor, no curtain)"]
    B -- Yes --> D["Check UI structure only\n(>= 1 editable box & >= 3 visible TextViews)"]
    D --> E{"Likely chat screen?"}
    E -- No --> C
    E -- Yes --> F["Listen to on-device accelerometer"]
    F --> G{"Vigorous shake?"}
    G -- Yes --> H["Toggle full-screen privacy curtain\n(Tap, shake again, or leave app to reveal)"]
```

---

## Privacy & Security Guarantees

- **No `INTERNET` permission:** `AndroidManifest.xml` does not request network access. The V1 APK cannot upload data, has no analytics or ads, and does not connect to the separate FastAPI/Firebase backend in this repository.
- **Never reads message text or screenshots:** `ChatCurtainService.kt` only checks structural UI properties (`isEditable` and visible `TextView` count) and never reads `node.text`, contact names, or screenshots.
- **Local-only storage:** Preferences stay in local `SharedPreferences` (`allowBackup="false"`), and accelerometer readings are processed only in memory.
- **Opt-in Accessibility Service:** Requires your explicit in-app disclosure consent and manual activation in Android Accessibility Settings.

---

## Quick Install (Android 8.0+)

1. Download [`PrivacyGuard-v1.0.0.apk`](android-app/releases/PrivacyGuard-v1.0.0.apk) on your Android device and open it.
2. Allow installation from unknown apps if prompted, then tap **Install**.
3. Open **Privacy Guard**, select **WhatsApp** and/or **Instagram**, tap **Save selected apps**, accept the **Accessibility disclosure**, and enable **Privacy Guard chat curtain** in Accessibility Settings.
4. *(Android 13+ sideload note)*: If the Accessibility toggle is greyed out, go to **Settings → Apps → Privacy Guard → ⋮ → Allow restricted settings**, then enable the service.

For full flowcharts, ADB / Android Studio build instructions, troubleshooting, and the long-term roadmap, see [`docs/versions/README-v1.0.0.md`](docs/versions/README-v1.0.0.md).
