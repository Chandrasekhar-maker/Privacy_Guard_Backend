# Privacy Guard — Version 1.0.0

> **Status:** Early Android Prototype (`v1.0.0`, `versionCode = 1`)  
> **Package ID:** `app.privacyguard`  
> **Minimum Android Version:** Android 8.0 (API 26) | **Target SDK:** API 35  
> **APK Artifact:** [`android-app/releases/PrivacyGuard-v1.0.0.apk`](../../android-app/releases/PrivacyGuard-v1.0.0.apk)

Privacy Guard is an offline-first Android utility designed to protect active chat screens from shoulder-surfing in public spaces. **Version 1.0.0** implements the foundational **shake-triggered full-screen privacy curtain** for **WhatsApp** and **Instagram**.

---

## Table of Contents

1. [Current Scope (What V1.0.0 Does)](#1-current-scope-what-v100-does)
2. [How It Works (Flowcharts)](#2-how-it-works-flowcharts)
3. [Privacy, Security & Data Guarantees](#3-privacy-security--data-guarantees)
4. [Installation Guide](#4-installation-guide)
5. [Troubleshooting](#5-troubleshooting)
6. [Roadmap (End Goal for Future Versions)](#6-roadmap-end-goal-for-future-versions)

---

## 1. Current Scope (What V1.0.0 Does)

| Feature | Status in V1.0.0 | Notes |
| :--- | :---: | :--- |
| Shake-to-hide full-screen privacy curtain | **Included** | Covers the screen with a dark overlay (`Privacy curtain active`) |
| Tap curtain or shake again to reveal | **Included** | Also hides automatically when leaving the chat or app |
| WhatsApp (`com.whatsapp`) support | **Included** | Opt-in via in-app checkbox |
| Instagram (`com.instagram.android`) support | **Included** | Opt-in via in-app checkbox |
| Word-level letter permutation (scrambling) | Planned | Not yet implemented; V1 uses a full-screen curtain |
| Fingerprint / biometric unlock | Planned | Not yet implemented |
| Snapchat & other chat apps / websites | Planned | Not yet supported in V1 |

---

## 2. How It Works (Flowcharts)

### A. User Setup & Permission Flow

```mermaid
flowchart TD
    A["Install PrivacyGuard-v1.0.0.apk"] --> B["Open Privacy Guard"]
    B --> C["Select WhatsApp and/or Instagram"]
    C --> D["Tap 'Save selected apps'"]
    D --> E["Read & accept Accessibility disclosure"]
    E --> F["Tap 'Open Accessibility Settings'"]
    F --> G["Enable 'Privacy Guard chat curtain'"]
    G --> H["Service ready (runs locally on-device)"]
```

### B. Runtime Chat Detection & Shake-to-Curtain Flow

```mermaid
flowchart TD
    A["Android delivers Accessibility window event"] --> B{"Foreground app selected\n& disclosure accepted?"}
    B -- No --> C["Unregister accelerometer\n& hide curtain"]
    B -- Yes --> D["Run structural heuristic\nlooksLikeChat() (max 500 nodes)"]
    D --> E{"At least 1 editable field\nAND >= 3 visible TextViews?"}
    E -- No --> C
    E -- Yes --> F["Register on-device accelerometer"]
    F --> G{"Vigorous shake detected?\n(magnitude >= 25.0, cooldown 900ms)"}
    G -- No --> F
    G -- Yes --> H{"Curtain currently visible?"}
    H -- No --> I["Show full-screen\nTYPE_ACCESSIBILITY_OVERLAY curtain"]
    H -- Yes --> J["Hide curtain"]
    I --> K["User taps curtain, shakes again,\nor leaves chat/app"] --> J
```

### C. Step-by-Step Explanation

1. **App Selection & Consent (`MainActivity.kt`):**  
   The user explicitly chooses whether Privacy Guard should monitor WhatsApp, Instagram, or both, and must check the Accessibility disclosure before the **Open Accessibility Settings** button becomes active.
2. **Scoped Window Monitoring (`ChatCurtainService.kt`):**  
   Once **Privacy Guard chat curtain** is enabled in Android Accessibility Settings, Android notifies the service when windows change. If the foreground package is not one of the user's selected apps, the service immediately stops listening to the accelerometer and removes any curtain.
3. **Structural-Only Chat Heuristic:**  
   Inside a selected app, `looksLikeChat()` traverses up to 500 UI nodes and counts only structural properties: editable input fields (`isEditable`) and visible `TextView` elements (`isVisibleToUser`). Because this is a layout heuristic, it can occasionally miss a chat or trigger on a non-chat screen with a text box.
4. **On-Device Shake Detection & Curtain:**  
   When the heuristic matches, the service listens to `Sensor.TYPE_ACCELEROMETER`. A vigorous shake (acceleration magnitude `>= 25.0f`, re-armed below `17.0f`, with a `900 ms` cooldown) toggles a full-screen `TYPE_ACCESSIBILITY_OVERLAY` panel. Tapping the curtain, shaking again, or navigating away immediately removes it.

---

## 3. Privacy, Security & Data Guarantees

Users are right to be cautious of any app that requests Accessibility access. Privacy Guard V1 is built so that **your messages and personal data never leave your device**:

```mermaid
flowchart LR
    subgraph Device["Your Android Device (100% Local)"]
        UI["Selected App UI\n(Structure only: isEditable, TextView count)"] --> SVC["ChatCurtainService"]
        ACC["Accelerometer\n(In-memory motion math)"] --> SVC
        PREFS["SharedPreferences\n(App toggles + consent, allowBackup=false)"] --> SVC
        SVC --> OVERLAY["Full-Screen Privacy Curtain"]
    end
    SVC -. "NO INTERNET permission\nNO analytics / NO backend calls" .-> NET["Internet / External Servers\n(Blocked at OS Manifest level)"]
```

- **No `INTERNET` Permission:** `AndroidManifest.xml` does **not** declare `android.permission.INTERNET`. The OS prevents this APK from opening network sockets, sending analytics, or contacting any server.
- **No Text, Contact, or Screenshot Reading:** `ChatCurtainService.kt` never accesses `node.text`, `contentDescription`, notification contents, or screen capture APIs.
- **No App Modification:** Privacy Guard never hooks into, patches, or alters WhatsApp or Instagram files, messages, or databases.
- **Local-Only Preferences:** Only your WhatsApp/Instagram toggle states and disclosure acceptance are saved in `privacy_guard_local_settings`, with `android:allowBackup="false"`.
- **Independent of the Repo Backend:** This repository also contains a separate Python FastAPI + Firebase backend prototype; **the V1 Android APK does not call or depend on it**.
- **Fully Opt-In & Reversible:** You can disable **Privacy Guard chat curtain** at any time in **Android Settings → Accessibility**.

---

## 4. Installation Guide

> **Compatibility:** Android phones and tablets running **Android 8.0 (API 26) or higher**. iOS and desktop web browsers are not supported in V1.

### Option A: Direct APK Install on Android (Recommended)

1. **Download the APK:** Download [`PrivacyGuard-v1.0.0.apk`](../../android-app/releases/PrivacyGuard-v1.0.0.apk) on your Android device (or via the [GitHub raw release link](https://github.com/Chandrasekhar-maker/Privacy_Guard_Backend/raw/refs/heads/main/android-app/releases/PrivacyGuard-v1.0.0.apk)).
2. **Allow Unknown Apps:** Open the `.apk` file. If Android displays *"For your security, your phone currently isn't allowed to install unknown apps from this source"*, tap **Settings**, enable **Allow from this source**, return, and tap **Install**.
3. **Configure Privacy Guard:**
   - Launch **Privacy Guard**.
   - Check **Enable for WhatsApp** and/or **Enable for Instagram**, then tap **Save selected apps**.
   - Read and check the **Accessibility disclosure** box.
   - Tap **Open Accessibility Settings** and turn on **Privacy Guard chat curtain**.
4. **Android 13+ Sideload Note:** If Android greys out the Accessibility toggle with a *"Restricted setting"* message, open **Settings → Apps → Privacy Guard → ⋮ (top-right menu) → Allow restricted settings**, then return to Accessibility Settings and enable it.

### Option B: Install from a PC via ADB

With USB Debugging enabled on your Android device:
```powershell
adb install -r android-app/releases/PrivacyGuard-v1.0.0.apk
```

### Option C: Build from Source (Android Studio / Gradle)

Requirements: **JDK 17+**, **Android SDK Platform 37**, and **Build Tools 36.0.0**.
1. Open `android-app/` in Android Studio and let Gradle sync, **or** run from inside `android-app/`:
   ```powershell
   .\gradlew.bat assembleDebug
   ```
2. The generated debug APK is located at `android-app/app/build/outputs/apk/debug/app-debug.apk`.

---

## 5. Troubleshooting

| Issue | Cause | Solution |
| :--- | :--- | :--- |
| **Accessibility toggle is greyed out (Android 13+)** | Android blocks Accessibility for sideloaded APKs by default | Go to **Settings → Apps → Privacy Guard → ⋮ → Allow restricted settings**, then re-open Accessibility Settings. |
| **Shaking does nothing** | Service not enabled, app not selected, or screen not matched | Verify **Privacy Guard chat curtain** is ON in Accessibility Settings and the app checkbox + disclosure are saved. |
| **Curtain appears on a non-chat screen** | Screen has an input box and 3+ `TextView`s | Tap the curtain or shake again to dismiss; V1 uses an early structural heuristic. |

---

## 6. Roadmap (End Goal for Future Versions)

Version 1.0.0 is the baseline prototype. Future versions aim to evolve toward:
- **Multi-Platform Chat Support:** Support for Snapchat, Instagram, WhatsApp, and other messaging apps/websites without modifying any of their core features—targeting only live chats, DMs, and direct messages.
- **Word-Level Letter Permutation:** Replacing the full-screen curtain with real-time scrambling of individual words in live message bubbles upon a vigorous shake.
- **Biometric / Fingerprint Unlock:** Keeping scrambled messages unreadable until the user unlocks them with their fingerprint (or device authentication), returning the chat text to normal.
