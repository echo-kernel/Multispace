# MultiSpace

An ad-free Android app-cloning project targeting Android 9+.

## Product goal
MultiSpace is intended to behave like Parallel Space: users choose an installed app, add it to an in-app space, and launch an isolated second instance from MultiSpace. The original app remains untouched. No advertising SDKs, ad network permissions, subscriptions, or paid feature gates are planned.

## Important engineering distinction
A launcher shortcut, Android work profile, or repackaged APK is not the requested in-app virtualization experience. The required runtime must host the target app inside MultiSpace and isolate its app data while routing Android framework services correctly.

## Current status
The repository previously contained a managed/work-profile demo. That implementation is not the product and is being replaced. The OpenClone APK-repackaging experiment has been removed from the build workflow because it does not provide Parallel Space-style in-app instances.

The virtualization runtime is not yet complete. Do not treat a successful APK build as proof that app cloning works. The runtime must pass real-device tests for app installation into the container, launch, data separation, activity/service/provider handling, and clean removal before the feature is marked complete.

## Build
GitHub Actions builds the current local Android project. Open **Actions → Build MultiSpace → Run workflow**, then download the `MultiSpace-debug-apk` artifact after a successful run.

Minimum target: Android 9 (API 28). Current application ID: `com.multispace.app`.
