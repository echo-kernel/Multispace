# MultiSpace virtualization engine plan

## Required user experience
- Discover installed launchable apps.
- Select an app and add it to a private in-app space.
- Launch the app from the host UI without installing a second renamed APK into Android's launcher.
- Keep original app data untouched and isolate each virtual instance's private files.
- No ads, analytics SDKs, subscription gates, or ad permissions.

## Runtime subsystems required
1. APK ingestion: copy base and split APKs into private host storage and inspect package metadata.
2. Virtual package registry: assign an internal virtual user/instance ID and maintain package/component metadata.
3. Activity routing: proxy launch intents and map target activities to host-declared stub activities.
4. PackageManager compatibility: virtualize package/application/component queries made by guest code.
5. Service routing: handle ActivityManager, ContentResolver/provider, notification, clipboard, account, and storage interactions.
6. Class loading: load guest code/resources in a per-instance process or a rigorously isolated guest runtime.
7. Data isolation: redirect files, databases, preferences, cache, and app-specific external storage per instance.
8. Native compatibility: support both ARM ABIs and test JNI/native libraries; Java-only class loading is insufficient.
9. Lifecycle: process death/restart, background services, broadcasts, permissions, and notifications.

## Platform constraints
Android 9+ is the minimum target. Android framework internals and hidden APIs vary by release and OEM. A partial Binder proxy or fake PackageManager metadata is not enough to run arbitrary applications. Google Play services, app signing checks, DRM, anti-cheat, and integrity-protected apps may remain incompatible.

## Acceptance gates
- Never label an app as cloned until it launches inside the container.
- Verify that logging into the original does not log into the clone.
- Verify that deleting one virtual instance does not affect the original.
- Test Android 9 and Android 10 devices before claiming support.
- Keep unsupported apps visibly marked rather than silently failing.

## Rejected approach
APK repackaging/re-signing (including OpenClone-style flows) creates a separately installed package and changes its signing identity. It is not equivalent to Parallel Space's in-app virtualization and is not the selected architecture.
