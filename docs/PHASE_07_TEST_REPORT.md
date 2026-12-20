# Mathra Keyboard — Phase 07 Final Quality & Test Report

**Date:** December 20, 2026  
**Version:** `1.0` (`versionCode = 1`)  
**Automated Verification:** `compile_applet` + `./gradlew :app:testDebugUnitTest` (Robolectric SDK 36)

> Features requiring physical Android hardware, system IME host apps, live microphone input, or external API credentials are honestly marked **REQUIRES MANUAL TESTING** rather than PASS.

| Feature / Area | Status | Notes |
|---|---|---|
| Project compilation & R8 rules | **PASS** | `compile_applet` passes; `proguard-rules.pro` configured |
| Manifest & `KeyboardService` registration | **PASS** | `BIND_INPUT_METHOD`, `exported=true`, IME metadata XML verified in Robolectric |
| `FileProvider` rich-content config | **PASS** | Non-exported, `grantUriPermissions=true`, `file_paths.xml` exposes cache `stickers/` and `gifs/` |
| English QWERTY, Shift, Caps Lock, Backspace, Space, Enter | **PASS** | Verified in `KeyboardEngineRobolectricTest` |
| Sinhala Unicode 2-page layout & conjunct rules | **PASS** | Verified in `KeyboardEngineRobolectricTest` |
| Singlish phonetic live transliteration | **PASS** | Verified in `KeyboardEngineRobolectricTest` |
| Suggestions, autocorrection & 1-tap backspace undo | **PASS** | Verified in `KeyboardEngineRobolectricTest` & `SmartFeaturesRobolectricTest` |
| Custom text shortcuts (EN & SI) + personal dictionary | **PASS** | Verified in `SmartFeaturesRobolectricTest` |
| Password / private field safety guards | **PASS** | Disables suggestions, learning, shortcuts, stylish, GIF, sticker, voice & clipboard |
| 34-theme catalog, favorites, recents & offline download | **PASS** | Verified in `ThemeStoreRobolectricTest` (path-traversal hardened in Phase 07) |
| Custom theme Photo Picker & compression | **PASS** (logic) / **REQUIRES MANUAL TESTING** (Picker UI) | Uses `inSampleSize` + JPEG compression + bounded `RGB_565` `LruCache` |
| 60 Stylish Text Unicode presets & Sinhala safety | **PASS** | Verified in `StylishTextRobolectricTest` |
| Live animations, Teddy, RGB borders, sound & haptics models | **PASS** | Verified in `EffectsEngineRobolectricTest`; audio/haptic feel requires device check |
| Emoji catalog, search, skin tones, combos & recents | **PASS** | Verified in `SmartFeaturesRobolectricTest` |
| 6 original sticker packs & PNG cache generation | **PASS** | Verified in `SmartFeaturesRobolectricTest` |
| Direct `commitContent` sticker insertion in WhatsApp/Messages | **REQUIRES MANUAL TESTING** | Depends on target app MIME acceptance; Share fallback implemented |
| Optional Tenor GIF client honesty (disabled/unconfigured) | **PASS** | Verified returns `Disabled` / `ApiKeyMissing` cleanly; HTTPS URL check added |
| Live Tenor GIF fetching | **REQUIRES MANUAL TESTING** | Requires `TENOR_API_KEY` set in Secrets + internet |
| Manual Clipboard Manager (CRUD, pin, fav, clear, no monitoring) | **PASS** | Verified in `SmartFeaturesRobolectricTest`; zero background listener |
| Voice typing (`en-US`, `si-LK`) & runtime `RECORD_AUDIO` flow | **REQUIRES MANUAL TESTING** | No microphone/speech service in headless container |
| Customizable toolbar (show/hide/reorder/private hiding) | **PASS** | Verified in `SmartFeaturesRobolectricTest` |
| Cloud backup exclusion of clipboard & dictionary | **PASS** | Added in `backup_rules.xml` & `data_extraction_rules.xml` |
| Permissions hygiene | **PASS** | Only `RECORD_AUDIO` & `INTERNET` (opt-in); NO `VIBRATE`, `READ_MEDIA_IMAGES`, `READ_EXTERNAL_STORAGE` |
| Welcome, About, Privacy Policy & Splash overlay | **PASS** (build) / **REQUIRES MANUAL TESTING** (visual review) | In-app screens wired with `testTag`s & local data clear button |
| Enabling & selecting default IME in Android Settings | **REQUIRES MANUAL TESTING** | Requires emulator/device OS Settings |
| Real typing in WhatsApp, Messages, Chrome, etc. | **REQUIRES MANUAL TESTING** | Requires emulator/device |
| 2GB–4GB RAM profiling & battery measurement | **REQUIRES MANUAL TESTING** | Bounded `RGB_565` cache, `onTrimMemory`, visibility-gated animations implemented |
| Debug APK (`app-debug.apk`) | **PASS** | Built via `./gradlew :app:assembleDebug` at `app/build/outputs/apk/debug/app-debug.apk` (24 MB); unit/Robolectric suite 35/35 passed (0 failed, 0 skipped) |
| Release APK & Signed AAB (`app-release.aab`) | **NOT IMPLEMENTED** (in cloud container) | Requires developer’s private upload keystore (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) |
| Play Store icon (512×512 PNG) & feature graphic (1024×500 PNG) | **PASS** | Saved in `docs/store_assets/` (`play_store_icon_512x512.png`, `play_store_feature_graphic_1024x500.png`); verified 8-bit sRGB, no alpha |
| Play Store screenshots (4–8 live captures) | **REQUIRES MANUAL TESTING** | Capture directly from running emulator/device before Play submission |
| Google Play Store submission & approval | **REQUIRES MANUAL TESTING** | External manual process in Play Console |

## Summary of Phase 07 Fixes & Optimizations Applied
1. Added `KeyboardBitmapCache` (`RGB_565`, 8 MB bounded `LruCache`, downsampled `inSampleSize`) and wired it into `KeyboardView` and `ThemeStoreScreen`.
2. Added `onTrimMemory` cache eviction in `KeyboardService` for low-RAM stability.
3. Hardened `ThemeStoreRepository.getDownloadedPackFile` with ID sanitization and canonical path boundary check.
4. Enforced `https://` scheme validation on parsed Tenor GIF URLs in `GifProviderClient`.
5. Excluded `mathra_smart_features_store.preferences_pb` from Android Auto Backup (`backup_rules.xml`) and cloud/device extraction (`data_extraction_rules.xml`).
6. Populated `proguard-rules.pro` for release builds.
7. Added branded `MathraSplashOverlay`, `WelcomeScreen`, `AboutScreen`, and accurate `PrivacyPolicyScreen` with one-tap local data clearing.
