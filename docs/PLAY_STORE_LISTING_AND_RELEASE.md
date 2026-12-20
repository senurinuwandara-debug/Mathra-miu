# Mathra Keyboard — Google Play Store Listing & Release Guide

> **Note on Application ID:** The existing project is built with `applicationId = "com.aistudio.mathrakeyboard.xkqrmz"` (kept unchanged to preserve compatibility with prior builds and signing configurations) and `namespace = "com.example"`. If you intend to publish under `com.mathra.keyboard` as a brand-new Google Play app, update `applicationId` in `app/build.gradle.kts` **before** your very first Google Play upload (Play locks package names permanently after first upload).

## 1. Store Listing Copy
- **App Title (15 / 30 chars):** `Mathra Keyboard`
- **Short Description (78 / 80 chars):** `Smart English, Sinhala & Singlish keyboard with themes, stickers & fancy text.`
- **Category:** Tools / Personalization
- **Tags:** Keyboard, Sinhala, Themes, Stickers, Emoji

### Full Description
Type effortlessly in **English, Sinhala Unicode (සිංහල), and Singlish phonetic** with **Mathra Keyboard** — a real, fast, privacy-first Android system keyboard.

**Smart Typing**
- Full English QWERTY, 2-page Sinhala Unicode (vowels, consonants, pillam, yansaya, rakaransaya), and live Singlish phonetic transliteration (`kohomada` → `කොහොමද`).
- Instant spacebar swipe & long-press language switching.
- On-device word suggestions, next-word prediction, basic autocorrection with 1-tap backspace undo, personal dictionary, and custom EN/Sinhala text shortcuts (e.g., `omw`, `ayb`).

**34 Live Themes & Customization**
- Collections: Teddy, 3D Cartoon, iOS-Inspired, RGB Gaming, and Aesthetic.
- Custom Theme Editor with zero-permission Photo Picker backgrounds (automatically compressed & cached with `RGB_565` for 2–4GB RAM devices).
- Live animated backgrounds (hearts, stars, bubbles, clouds, galaxy, snowfall), RGB flowing borders, reactive Teddy mascots, synthesized key sounds, and adjustable keyboard height (85%–125%).

**Express Yourself**
- 60 Unicode stylish text presets with Sinhala-safe decorative wrappers & message templates.
- Searchable Emoji panel with recents, favorites, frequent history, combinations, and skin tones.
- 6 original sticker packs (Teddy, Cute, Love, Cartoon, Sinhala, Gaming) using Android `commitContent` with automatic Share fallback.
- Optional opt-in Tenor GIF search & English/Sinhala Voice Typing.
- Privacy-first manual Clipboard Manager (no background clipboard monitoring).

**Privacy Built In**
- Zero keystroke or password collection.
- Password & incognito fields automatically disable suggestions, learning, shortcuts, and smart panels.
- Saved clipboard & personal dictionary are excluded from cloud backup.

## 2. Release & Target API Verification
- `compileSdk`: **37**
- `targetSdk`: **37** (meets current Google Play target API requirements)
- `minSdk`: **24** (Android 7.0+)
- `versionCode`: **1**
- `versionName`: **1.0**
- Adaptive Launcher Icon: Configured in `app/src/main/res/mipmap-anydpi-v26/` with custom Teddy artwork.
- Visual Assets (generated):
  - Play Store Icon (512×512 RGB PNG): `docs/store_assets/play_store_icon_512x512.png`
  - Play Store Feature Graphic (1024×500 RGB PNG): `docs/store_assets/play_store_feature_graphic_1024x500.png`
  - Device Screenshots: Capture 4–8 live screenshots directly from an Android emulator/device before Play submission.

## 3. Data Safety Declarations (Draft)
- **Data collected:** None by Mathra Keyboard servers.
- **Data shared:** None by Mathra Keyboard directly. Optional user-triggered Voice Typing delegates audio to Android’s device speech recognition provider (`SpeechRecognizer`); optional user-triggered GIF search sends explicit search text to Tenor API v2 only if enabled and configured with a key.
- **Local-only data:** Preferences, custom themes, manual clipboard snippets, shortcuts, and personal dictionary stay on-device (clipboard/dictionary excluded from cloud backup).
- **Security practices:** HTTPS enforced for optional Tenor GIF URLs; users can delete local clipboard and dictionary data inside the app at any time.

## 4. Content Rating & App Access Prep
- **Content Rating:** Everyone / PEGI 3 (note user-triggered GIF search may return third-party Tenor content; enable Tenor content filtering if distributing broadly).
- **App Access:** No login or account required. All core features work immediately without authentication.
- **Privacy Policy URL Requirement:** Host `/docs/PRIVACY_POLICY.md` at a public HTTPS URL (e.g., GitHub Pages or your website) and paste the link into Google Play Console → App Content → Privacy Policy.
- **Play Policy Check:** No `READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE` / `VIBRATE` / background mic / accessibility service usage.

## 5. Build & Direct Installation Instructions
1. **Debug APK (for testing):**
   ```bash
   ./gradlew :app:assembleDebug
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
2. **Release APK & Signed AAB (on your machine with your private upload keystore):**
   Keep your keystore and passwords **out of source control** using environment variables:
   ```bash
   export KEYSTORE_PATH=/path/to/your-upload-key.jks
   export STORE_PASSWORD='your-store-password'
   export KEY_PASSWORD='your-key-password'
   ./gradlew :app:assembleRelease :app:bundleRelease
   ```
   Outputs:
   - Release APK: `app/build/outputs/apk/release/app-release.apk`
   - Signed AAB: `app/build/outputs/bundle/release/app-release.aab`
3. **Optional GIF API Key:** Set `TENOR_API_KEY` in the AI Studio Secrets panel (or `.env`) before building; restrict the key in Google Cloud Console to your package name and SHA-1.

## 6. Step-by-Step Google Play Publishing Instructions
1. Enroll in Google Play Console and create the app (`Mathra Keyboard`, English default language).
2. Complete **App content**: Privacy Policy URL, Ads declaration (No ads), App access (All functionality available without login), Content rating questionnaire, Target audience, and Data safety form (above).
3. Upload **Store Listing** assets: title, short/full description, 512×512 icon, 1024×500 feature graphic, and real screenshots from an Android device/emulator.
4. Upload `app-release.aab` to **Internal testing** first and install on 2+ real Android devices (including a low-RAM 2–4GB device) to validate IME enabling, Sinhala rendering, voice recognition, and sticker insertion across apps (WhatsApp, Messages, Chrome).
5. Promote to Closed/Open Testing (complete Google Play’s mandatory tester requirements if using a personal developer account), then roll out to **Production**.
6. Remember: **Do not assume approval** — Google Play reviews every submission against current developer policies.

## 7. Release Notes (v1.0)
- Initial release of Mathra Keyboard featuring English, Sinhala Unicode, and live Singlish phonetic typing.
- 34 themes + Custom Theme Editor with zero-permission photo backgrounds.
- 60 Unicode stylish text presets (Sinhala-safe), live animations, reactive Teddy mascots, RGB borders, sound & haptics.
- Searchable emoji panel, 6 original sticker packs, manual clipboard manager, EN/SI shortcuts, customizable toolbar, and opt-in voice/GIF tools.
