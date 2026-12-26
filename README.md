# Privacy Guard — Version 1

Privacy Guard V1 is an Android prototype of a shake-triggered privacy curtain for selected WhatsApp and Instagram screens. When its approximate chat-screen check matches and the phone is shaken vigorously, V1 covers the whole display with a dark curtain. Tap it or shake again to reveal the app.

**V1 does not scramble message words.** The curtain covers the entire screen, and chat detection can be inaccurate. Word-level scrambling inside message bubbles is planned for a future version.

## Download

Download [Privacy Guard V1 APK](https://github.com/Chandrasekhar-maker/Privacy_Guard_Backend/raw/refs/heads/main/android-app/releases/PrivacyGuard-v1.0.0.apk) to an Android device, open it, and follow Android's prompt to allow installation from that source if needed. This is a debug-signed prototype APK, not a Play Store release.

## How V1 works

1. In Privacy Guard, choose whether the feature is enabled for WhatsApp, Instagram, or both, and read and accept the Accessibility disclosure.
2. Android's Accessibility settings must be used to turn on **Privacy Guard chat curtain**. The feature is inactive unless the user enables this service.
3. While enabled, Android delivers accessibility window events to the service. For the selected app only, the app checks the visible view structure for an editable control and several visible text-view controls. It uses that rough pattern to estimate whether a chat might be open.
4. If the estimate matches, the app listens to the accelerometer. A vigorous shake displays the full-screen curtain. Tapping the curtain or shaking again removes it.
5. Leaving the selected app or a screen that no longer matches the heuristic removes the curtain.

This is an early heuristic, not a reliable detector of private conversations. It can mistake another screen for a chat or fail to recognize a chat. Instagram and WhatsApp can change their interfaces at any time. V1 does not modify either app, its messages, or its database.

## Data, network, and security

### What the Android app does locally

- V1 has no account, sign-in, analytics, advertising, or server connection.
- The Android manifest does not request the `INTERNET` permission. V1 makes no network requests.
- The app does not read message text, contact names, message descriptions, or screenshots. Its chat heuristic checks accessibility-node structure and properties such as editability, class name, and visibility.
- It does not save chat content or send screen information anywhere. The only app data it saves is the user's selected-app and disclosure settings in local Android preferences.
- The accelerometer is used on-device to detect a shake while the heuristic says a selected-app chat may be open. Sensor readings are not saved or transmitted.
- No Firebase credentials or database are used by the Android APK.

### Permission and realistic limits

Accessibility access is powerful and Android labels it sensitive for good reason: an accessibility service can receive screen and interaction information. This V1's code is designed to inspect only structural properties and does not inspect message strings, but no app can promise “zero security risk.” Android and users should review any app's permission requests. The service is opt-in, scoped in its configuration to the selected WhatsApp and Instagram packages, and can be disabled at any time in Android Accessibility settings.

The project also contains a separate FastAPI backend that can connect to Firebase Firestore when that backend is configured and run. **The V1 Android APK does not call that backend or use Firebase.** Running the backend is not needed to install or use this Android prototype.

## Technologies

- Android app: Kotlin, Android SDK, Android Accessibility Service, Android accelerometer sensor, and a local accessibility overlay.
- Build: Gradle Wrapper, Android Gradle Plugin, Kotlin Gradle Plugin.
- Backend in this repository: separate Python FastAPI service with optional Firebase Firestore integration; not used by the V1 Android app.
- Database for the Android app: none.

## Android Studio

1. Open the `android-app` folder in Android Studio.
2. Set the Android SDK location if asked. Install the SDK platform and build tools required by the project (Android API 37 and Build Tools 36.0.0).
3. Let Android Studio sync using the included Gradle Wrapper.
4. To build the debug APK, select **Build → Build Bundle(s) / APK(s) → Build APK(s)**. The output is `android-app/app/build/outputs/apk/debug/app-debug.apk`.
5. To install directly from Android Studio, connect an Android device with USB debugging enabled, choose it in the device selector, and click **Run**. On first use, enable the service in Android Accessibility settings.

## V1 scope

V1 demonstrates the local shake-to-curtain flow. The next planned direction is to replace the full-screen curtain with word scrambling limited to the open message bubbles. That behavior is not included in this version.
