# Island — Android Dynamic Island-style overlay

A prototype Android app with an accessibility overlay, media-session controls, notification previews, clock, and countdown timer.

## Device target

The overlay is top-centred and configured to draw in the display cutout area. On the Samsung Galaxy S20 FE, this is intended to place the black island over the centred front-camera punch-hole. Exact alignment can vary with display zoom, status-bar settings, and One UI version; verify on-device and adjust `lp.y` in `IslandService.java` if needed.

## Build an APK in GitHub Actions

1. Create a GitHub repository named `Island-Android`.
2. Upload the complete contents of this project to the repository root, preserving `.github/workflows/android-apk.yml`.
3. Open **Actions → Build Android APK → Run workflow** (or push to `main`).
4. Open the completed run and download the `Island-debug-apk` artifact ZIP. The APK is inside it.

The workflow builds a debug APK. It is not a Play Store release or a signed production build.

## Install and enable

Install the APK on the phone, open Island, enable its accessibility service, and grant notification access for notification previews and media-session controls. Android will show the relevant permission screens.

## Current prototype limits

This is not yet a full Samsung-level Dynamic Island replacement. It currently implements basic media controls, notification text previews, a clock, and a countdown timer. Calls, navigation integrations, charging animations, interactive notification actions, and advanced visualizer/artwork effects are not implemented. Test carefully before relying on it.
