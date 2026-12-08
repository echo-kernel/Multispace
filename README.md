# MultiSpace

A free, ad-free Android app project targeting Android 9+.

## Current build status

The old managed/work-profile demonstration has been removed from the app entry point. The current development build contains:
- A dark MultiSpace interface.
- Installed-app discovery and search (Android package visibility permission).
- Apps and My Space sections.
- No advertising SDK, account sign-in, or subscription code.

## Important: virtualization is not complete

This commit is **not yet a Parallel Space replacement**. The installed-app browser is real, but the virtualization runtime is not integrated. Tapping ADD will explicitly tell you that no clone was created. My Space does not claim to run a second app instance.

A genuine clone requires a compatible container engine that handles virtual package management, activity/service/provider routing, class loading, native libraries, and per-instance storage. Apps that depend on Play Integrity, DRM, Google Play Services, or anti-cheat may remain incompatible.

## Build

GitHub Actions builds the Android debug APK for Android 9+ (minSdk 28). A successful APK build validates compilation only; it does not prove app virtualization works.

## Project goal

Build an ad-free Parallel Space-style app that runs a selected installed app inside MultiSpace with isolated data and a separate login, without installing a second package on the Android launcher.
