# GwynTel Torque Patches

Morphe patch source for Torque Pro (`org.prowl.torque`), versions 1.12.108 and
1.12.96.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/gwyntel/torque-morphe-patches

<a href="https://morphe.software/add-source?github=gwyntel/torque-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.2.0](https://github.com/gwyntel/torque-morphe-patches/releases/tag/v1.2.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Torque**](PATCHES.md#torque-orgprowltorque) | 2 | `1.12.108` | [`org.prowl.torque`](https://play.google.com/store/apps/details?id=org.prowl.torque) |
<!-- PATCHES_END -->

## Patches

### Remove Play licensing check

Torque Pro checks its Google Play license (LVL) shortly after launch. The app was
delisted from the Play Store in December 2026 and the check now fails for paid
users: Torque shows "Unable to verify application license", opens the dead Play
Store listing and quits.

The patch:

- makes the licensing policy always report a valid license (`"gY"` instead of
  the cached policy result `"gY"` / `"gX"`)
- disables the license failure handler (dialog, Play Store redirect and quit)

### How the license check is put together

The app is ProGuard-obfuscated, and its copy of Google's License Verification
Library (LVL) lives in `defpackage` classes with Unicode names:

- `Lण;` — ServerManagedPolicy-style state. `В()Ljava/lang/String;` returns
  `"gY"` (licensed) or `"gX"` (not licensed) after comparing the cached
  `validityTimestamp` with the clock.
- `LϠ;->Г()V` — the failure handler. Clears the licensing salt in `FrontPage`
  and starts the thread that shows the "Unable to verify application license"
  dialog, opens `market://details?id=org.prowl.torque` and quits the app.
- `Lۓ;` — LicenseValidator result dispatch (`Г(ILࣇ;)V`), `Lݰ;` —
  LicenseChecker (binds `com.android.vending.licensing.ILicensingService`).

In 1.12.96 the same LVL is obfuscated differently: the policy verdict is
`Lय़;->ĉ(I)Ljava/lang/String;` (takes the cached state code, `"gY"` before
`"gX"`), and the failure handler is the instance method
`Lorg/prowl/torque/landing/FrontPage$Ӡ;->Ċ()V`. Note that the 1.12.96 APK
circulating as a mirror is re-signed with the public AOSP test key
(`CN=Android`) — it is not an original Play-signed build.

## Build

```sh
echo "sdk.dir=$HOME/.local/share/android-sdk" > local.properties   # or export ANDROID_HOME
./gradlew buildAndroid
```

The patch bundle is written to `patches/build/libs/patches-*.mpp`.

## Apply

```sh
java -jar morphe-desktop-*-all.jar patch \
  --patches patches/build/libs/patches-1.0.0.mpp --validate \
  -o Torque_1.12.108_patched.apk Torque_1.12.108.apk
```

Morphe signs the patched APK with its own key (`CN=Morphe`), so it cannot be
installed over a Play-installed Torque without uninstalling first (which erases
app data). A root mount install from Morphe Manager keeps the app data.
Compatibility is declared for Torque 1.12.108 (`versionCode 1120108`) only.

## License

GwynTel Torque Patches are licensed under the GPLv3 (see [LICENSE](LICENSE)).
The project is based on the Morphe patches template (see [NOTICE](NOTICE)) and
is not affiliated with the Morphe open source project.
