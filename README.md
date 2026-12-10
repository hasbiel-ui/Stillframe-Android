# Stillframe

**Pause the scroll. Keep the good stuff.**

Stillframe is an Android digital-wellbeing prototype that detects selected short-video screens and returns the user to the home screen. It uses an Android Accessibility Service only after the user explicitly enables it in Android Settings.

## Project

- Native Android app written in Kotlin.
- Minimum Android version: Android 6.0 (API 23).
- Compile / target SDK: API 36.
- Android Gradle Plugin: 9.5.3.
- Gradle: 9.6.0.
- Java / Kotlin target: 17.
- GitHub Actions builds and verifies a non-debuggable, sideloadable release APK on each push to `main`.

## Protection behavior

- TikTok: blocks the TikTok app while protection is enabled.
- Instagram: attempts to identify the Reels viewer using accessibility view identifiers.
- YouTube: attempts to identify the Shorts player using accessibility view identifiers.
- Turning protection off has a 10-second delay. Tapping the switch again or the cancel button cancels the countdown.

Instagram and YouTube update their interfaces over time. Their screen detection is heuristic and must be tested on actual installed app versions. Detection may miss or misidentify screens; this prototype is not a guarantee of complete blocking.

## Build an APK

Open the **Actions** tab and download the `Stillframe-install-apk` artifact from the latest successful **Android install APK** workflow. The artifact contains `app-release.apk`.

## Install and enable

1. Install the APK on your Android phone.
2. Open Stillframe.
3. Open Android Accessibility settings from the in-app button.
4. Find Stillframe and enable its accessibility service.
5. Return to Stillframe and turn on protection.

Android requires this explicit system-level permission. Stillframe uses accessibility events and visible view identifiers locally. It does not send screen content to a server and has no analytics or network permission.

## Package and signing note

This test build uses the distinct package ID `com.stillframe.mobile` so it can be installed independently of earlier experimental builds. It is signed with the temporary GitHub Actions debug key because no persistent private release key has been configured. Future builds made on a fresh GitHub runner may require uninstalling this test build before installing another build. Do not use this temporary signing setup for a public production release.

## Privacy and scope

The service acts only when the user enables it in Android Settings and turns on the in-app protection switch. Preferences are stored locally. No account, backend, ads, or network permission is included.
