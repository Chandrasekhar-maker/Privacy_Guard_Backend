# Privacy Guard Android prototype

This is a local-only Android prototype for the shake-triggered privacy curtain. It is separate from the existing FastAPI backend; it makes no network requests and stores no chat content. Android preferences contain the user's app selections and accessibility disclosure acknowledgement.

## What it does

- Lets the user select WhatsApp and/or Instagram.
- Uses an explicitly enabled Android Accessibility Service to receive app window-change events so it can clear the curtain after leaving a selected app. It checks view structure only for the selected apps.
- Checks for an editable control and several visible `TextView` nodes. It does not read node text, descriptions, screenshots, or message contents.
- While that rough chat heuristic matches, a vigorous shake toggles a full-screen privacy curtain. Tapping the curtain reveals the app again.
- Leaving a selected app or a screen that fails the heuristic removes the curtain.

The heuristic is only a prototype. App UI updates and different device/accessibility implementations can cause missed chats or false matches. It cannot guarantee exact chat-only detection. The curtain intentionally covers the entire display rather than trying to locate and replace individual message bubbles.

## Build and install

Requirements: JDK 17 or newer, Android SDK Platform 37 and Build Tools 36.0.0. The included Gradle Wrapper downloads and runs the pinned Gradle version; a global Gradle installation is not needed.

From this directory, build with the Gradle Wrapper:

```powershell
.\gradlew.bat assembleDebug
```

Install to a connected device with Android Debug Bridge:

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Open Privacy Guard, choose the apps, and enable **Privacy Guard chat curtain** in Android Accessibility Settings. No overlay permission is required because the service uses an accessibility overlay. Android may stop the service when the user disables it or restricts background activity.

## Distribution note

Accessibility access is sensitive. The app shows an in-app disclosure and limits its configured event stream to the two selected packages, but Google Play review and declaration requirements still apply. This prototype should be tested on devices and reviewed against current Play policy before any Play distribution. It does not claim to be an accessibility tool.
