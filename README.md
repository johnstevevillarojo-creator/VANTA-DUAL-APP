# VANTA DUAL

A black-interface Android app launcher helper for preparing a two-app vertical split-screen session.

## Build
Requires JDK 17, Android SDK 35, and Gradle 8.9 or compatible.

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

## Important Android behavior
Android owns multi-window mode. This app lists launchable apps and opens the selected first app. To complete a split-screen session, use Android Recents, choose the first app's **Split screen** option (if the device offers it), then select the second app. `FLAG_ACTIVITY_LAUNCH_ADJACENT` is only a request; Android may ignore it outside an active split-screen session or on unsupported devices.

This first version is intended for sideloaded testing, not Google Play publication.


## Build automation
GitHub Actions builds a debug APK on every push to the main branch. The APK is published as the `VANTA-DUAL-APK` workflow artifact.

Build workflow updated for the hosted Android SDK runner.
