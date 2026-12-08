# MultiSpace

A free, ad-free Android app project targeting Android 9+.

## Main app shell

The main project currently contains:
- Dark MultiSpace interface.
- Installed-app discovery and search.
- Apps and My Space sections.
- No advertising SDK, account sign-in, or subscription code.

The main app shell is not yet wired to a virtualization runtime; its ADD action does not create a clone.

## Experimental virtualization build

The workflow **Build MultiSpace Virtualized APK** fetches a pinned Apache-2.0-licensed VirtualApp fork and builds its actual virtualization host under the MultiSpace application ID and label.

- Source: https://github.com/ISEKHON/VirtualApp
- Pinned revision: `b3c634ad7941765df3da84a207aca94b7861afae`
- Build workflow: `.github/workflows/build-virtualized-apk.yml`
- Run it from GitHub Actions → Build MultiSpace Virtualized APK → Run workflow.
- Artifact: `MultiSpace-virtualized-apks`

This is an experimental engine-based build, not yet a merge of the engine into the main Kotlin app. The upstream project explicitly warns that it is unstable. Compilation and artifact creation do not prove that every cloned app works. The engine needs real-device testing, especially on Android 10 and with apps that use Google Play Services, Play Integrity, DRM, or anti-cheat.

## Project goal

Deliver a genuine Parallel Space-style app that runs selected installed apps inside MultiSpace with isolated data and separate login sessions, without installing a second package on the Android launcher. No ads or subscription features are intended.
