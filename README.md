# MultiSpace — Android app spaces (Android 9+)

Native Kotlin Android app for setting up and managing a separate Android managed/work profile.

## Build an APK
1. Open the **Actions** tab.
2. Select **Build MultiSpace APK**.
3. Tap **Run workflow** (or wait for the automatic push build).
4. Open the completed run and download the **MultiSpace-debug-apk** artifact.
5. Extract the artifact ZIP to get `app-debug.apk`.

## Important platform limitation
MultiSpace uses Android's official managed-profile APIs. It does **not** duplicate APKs inside one Android user, virtualize arbitrary apps, bypass app security, or guarantee that every manufacturer permits work-profile provisioning. To use a second copy, install the desired app again from Play Store inside the work profile. Personal and work-profile app data remain separate.

Minimum Android: 9 (API 28). Application ID: `com.multispace.app`.
