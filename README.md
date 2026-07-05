# anti-social

FocusFence (Android demo)

This repository contains an Android Kotlin demo app that monitors foreground apps using UsageStatsManager and notifies when a target app (Instagram by default) comes to foreground. It is an Android-first MVP scaffold for an "anti-social" focus app.

WHAT'S INCLUDED
- Minimal Android app (Kotlin)
- MainActivity to request permissions and start/stop monitoring
- MonitorService: foreground service that detects app foreground changes via UsageStatsManager and posts notifications when the target app opens

RUNNING
1. Open this project in Android Studio (Arctic Fox or later recommended).
2. Sync Gradle and build.
3. Install on a real Android device (Usage access is not available on the emulator reliably for all devices).
4. Grant permissions from the app UI:
   - Usage Access: tap the button and enable "Allow usage access" for this app in settings.
   - (Optional) Overlay permission: the app will ask if you want to grant overlay permission for future overlay features.
5. Start monitoring from the app. When the target app package (default: com.instagram.android) comes to the foreground, you'll get a notification.

NOTES
- This is a scaffold/demo. Hard blocking of apps would require AccessibilityService or Device Owner APIs and additional UX and privacy considerations.
- For development use Android Studio and a physical device. Some emulators do not provide reliable UsageStats.

Package id: com.focusfence.app

