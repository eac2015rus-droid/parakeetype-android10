# Android 10 port (API 29)

Unofficial fork of [Parakeetype](https://github.com/theScrabi/Parakeetype) v0.6.0 that lowers
the minimum Android version from 12 (API 31) to 10 (API 29). Functionality is unchanged: it is
still the same on-device Parakeet speech-to-text keyboard.

This port exists because the upstream build cannot be installed on Android 10–11 at all — the
package manager rejects it with `INSTALL_FAILED_OLDER_SDK`.

## Changes

| File | Change |
|---|---|
| `app/build.gradle.kts` | `minSdk 31 → 29`, `versionName` suffix `-android10`, ABI filter `arm64-v8a` |
| `audio/AudioCaptureManager.kt` | `AudioRecord.Builder.setContext()` (API 31) guarded; on API 29 the recorder is built without an attribution context |
| `recognition/ParakeetypeRecognitionService.kt` | `ContextParams` / `setNextAttributionSource` (API 31) guarded; older platforms record on the service context |
| `ime/ParakeetypeInputMethodService.kt` | `WindowManager.currentWindowMetrics` (API 30, 3 call sites) guarded; falls back to `displayMetrics` and `rootWindowInsets` |
| `crash/CrashReporter.kt` | `getHistoricalProcessExitReasons()` (API 30) guarded — it throws `NoSuchMethodError`, an `Error`, which the surrounding `catch (Exception)` would not have caught |
| `ui/theme/Theme.kt` | Material You dynamic colour (API 31) guarded; static fallback palette on older platforms |
| `res/values/colors.xml`, `res/values-night/colors.xml` | `@android:color/system_neutral1_*` (API 31) replaced with equivalent hex values |

`./gradlew lint` reports **no `NewApi` findings** with `minSdk = 29`, which is the check that
catches exactly this class of bug.

## What does not work on API 29

- **Per-app language picker** (API 33+). The model is multilingual and detects the language on
  its own, so this is cosmetic.
- **Segmented recognition sessions**, **word timings** and **language-detection callbacks** in
  the `SpeechRecognizer` API (API 33/34). The keyboard itself is unaffected.
- Dynamic colour — a static palette is used instead.

## Building

Requires JDK 17+ and Android SDK platform 37 / build-tools 36.

```bash
./gradlew assembleRelease
```

## Signing

The release APK here is signed with a **self-signed key generated for this port**, not with the
upstream release key. Android therefore treats it as a different app from the official
Parakeetype: the official version cannot be updated over it, and vice versa. Uninstall one
before installing the other.

## Model

The ~630 MB model archive is **not** in this repository (GitHub limits files to 100 MB). It is
byte-identical to the upstream release asset, so download it from
[the upstream v0.6.0 release](https://github.com/theScrabi/Parakeetype/releases/tag/v0.6.0)
(`parakeetype_models.zip`) and import it in the app. Every file's SHA-256 is verified against
`ModelRegistry` on import.

## Licence

GPL-3.0, same as upstream. See [LICENSE](LICENSE). This is a modified version — the original is
by the Parakeetype authors, linked above.
