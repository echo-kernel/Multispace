# MultiSpace

MultiSpace is a free, ad-free Android app project. The canonical build produces **one branded APK containing the virtualization engine** (not a separate empty UI shell).

## What the app is intended to do

- Browse apps already installed on the phone.
- Add selected apps into an isolated MultiSpace container with separate app data.
- Open cloned apps from the MultiSpace home grid.
- Long-press a cloned app and choose **Create shortcut** to request a separate home-screen icon using that app's icon. Android/your launcher may ask you to confirm the pin.
- No root, work profile, ads, subscription, or account sign-in.

## Build

GitHub Actions → **Build MultiSpace** → artifact **MultiSpace-final-apk**.

The build fetches the pinned Apache-2.0 VirtualApp engine, applies the MultiSpace package name and logo, patches the shortcut action to create a real Android pinned shortcut, and builds a universal APK.

- Upstream engine: https://github.com/ISEKHON/VirtualApp
- Pinned revision: `b3c634ad7941765df3da84a207aca94b7861afae`
- License: Apache-2.0 (upstream license applies to the engine)

## Compatibility and honest status

The build targets Android 9+ and includes native virtualization components. The upstream engine is experimental and may not run every app. Compatibility can vary for apps using Google Play Services, Play Integrity, DRM, anti-cheat, or strict device attestation. A successful APK build is not the same as a successful real-phone clone test. Android 10 device testing is still required before calling this production-ready.
