# MultiSpace

MultiSpace is a free, ad-free Android app-cloning utility for Android 8.0+ (including Android 9 and Android 10).

## What this build does

MultiSpace is branded from the open-source **OpenClone** project. It creates a separately installable APK from an app already installed on the phone by changing its package identity and signing the result. Android then treats the clone as a second installed app, with its own fresh private data and its own launcher icon.

- Browse and search installed apps.
- Create one or multiple separately installable copies.
- Rename the clone and choose a different package suffix.
- Optional custom clone icon.
- Clone history, reinstall/share/delete, and signing-key backup/restore.
- No root, no ads, no account, no remote cloning server.
- Clones appear in the Android app drawer as independent apps; they do not need MultiSpace's virtual launch screen.

## Important limitations

This is **not** a Parallel Space-style virtual container. It creates a modified APK and installs it as a separate Android package.

- The clone starts with **fresh app data**. It does not copy the original app's login session, files, or private data.
- Google Sign-In does not work in clones because the package name and signing certificate differ from the original app registration.
- Apps using Play Integrity, certificate checks, anti-tampering, DRM, or strict signature permissions may refuse to work. Banking apps and some games are likely to be incompatible.
- Clones do not receive Play Store updates automatically; create a new clone from the updated original app.
- Android may ask you to allow MultiSpace to install unknown apps.
- Keep a backup of the signing key in MultiSpace Settings. Losing it can prevent updating existing clones without reinstalling them.

A successful GitHub build only confirms that the APK compiled. Real-device compatibility still needs to be tested on the target phone and with each app.

## Build

Open the repository's **Actions** tab and run **Build MultiSpace (OpenClone engine)**, or push a change to the build inputs on `main`.

Download the `MultiSpace-APK` artifact from the successful run and extract the APK from the ZIP.

The workflow:
1. Fetches a pinned OpenClone source revision.
2. Changes the Android application ID to `com.multispace.app`.
3. Applies the MultiSpace launcher icon and visible app branding.
4. Runs upstream unit tests.
5. Builds and uploads one debug APK.

## Upstream and licence

- Upstream project: https://github.com/Nbill27/openclone
- Pinned upstream revision: `79d3568e76c94d5e09905976468a48885e88fd04`
- Upstream licence: MIT; copyright notice and licence terms are reproduced in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

MultiSpace branding assets are maintained in this repository. OpenClone's original source code and third-party dependencies remain subject to their respective licences.
