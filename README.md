# Time Saving — Android MVP source

A starter Android app built with Kotlin and Jetpack Compose.

## Open the project
1. Install Android Studio (recent stable version).
2. Open this `TimeSaving` folder.
3. Let Gradle sync complete.
4. Connect an Android phone with USB debugging enabled.
5. Run the `app` configuration.

## First-run setup
1. Open Time Saving.
2. Grant Usage Access in Android Settings.
3. Enable **Time Saving App Blocker** under Accessibility > Installed apps/services.
4. Set limits and save them.

Android requires the user to grant these permissions manually. An app cannot silently monitor or block other apps immediately after installation.

## Important MVP limitations
- The initial app list is a small demo list; installed-app discovery is the next implementation step.
- Usage totals are derived from Android usage events and may vary by device/vendor.
- Accessibility-based blocking is a user-enabled assistive feature. It needs extensive testing across Android versions and OEMs before public release.
- The current warning/strict switch changes the block-screen wording/behavior flag; the next iteration should implement a true dismissible warning with a cooldown and strict-mode escape protections.
- No app can guarantee tamper-proof blocking on a device controlled by its owner. Users can disable permissions or uninstall the app.
- This project is source code, not a compiled APK.

## Build APK
In Android Studio: **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
The debug APK is normally generated at `app/build/outputs/apk/debug/app-debug.apk`.
