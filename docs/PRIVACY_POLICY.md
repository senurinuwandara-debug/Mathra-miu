# Privacy Policy — Mathra Keyboard

**Effective Date:** December 20, 2026  
**Application ID:** `com.aistudio.mathrakeyboard.xkqrmz`  
**Contact:** Configure your public support email before publishing on Google Play.

## 1. Summary
Mathra Keyboard is a privacy-conscious Android system keyboard (`InputMethodService`) for English, Sinhala Unicode, and Singlish phonetic typing. **We do not secretly collect, log, store, or upload your typed messages, keystrokes, or passwords.**

## 2. Information We Do NOT Collect
- Keystrokes, typed messages, or form contents
- Passwords, PINs, OTP codes, or credit card numbers
- Contacts, SMS, call logs, location, camera images, or device identifiers
- Background clipboard contents

## 3. Sensitive Input Fields
When a text field is flagged as a password, visible password, web password, PIN, or no-personalized-learning (`IME_FLAG_NO_PERSONALIZED_LEARNING`), Mathra Keyboard automatically disables:
- Word suggestions, autocorrection, and custom shortcut expansion
- Personal dictionary frequency learning
- Stylish text transformations
- Voice typing, Clipboard, GIF, and Sticker panels

## 4. On-Device Data Storage & Backup Exclusion
The following settings and items are stored **locally on your device only** using SharedPreferences / Jetpack DataStore:
- Keyboard layout, height, theme, font, sound, vibration, and animation preferences
- Custom themes and compressed background photos selected through Android’s zero-permission Photo Picker
- Favorite/recent emojis, stickers, and GIF metadata
- Custom text shortcuts, personal dictionary words, local word-frequency counts, and manually saved clipboard snippets

The DataStore file holding clipboard snippets, personal dictionary entries, and word counts (`datastore/mathra_smart_features_store.preferences_pb`) is explicitly excluded from Android Auto Backup and device-to-device transfer in both `backup_rules.xml` and `data_extraction_rules.xml`.

You can erase saved clipboard entries, personal dictionary words, and learned word counts at any time inside **Settings → Privacy Policy → Clear Saved Clipboard & Dictionary**.

## 5. Manual Clipboard Manager
Mathra Keyboard **never monitors the system clipboard in the background**. Clipboard text is read only when you explicitly tap **Save Clip** inside the Clipboard panel or Smart Hub.

## 6. Optional Permissions & Third-Party Services
- **`RECORD_AUDIO` (Optional — Voice Typing):** Requested only when you tap to enable Voice Typing. Never runs in the background. When activated, audio is processed by your device’s configured Android `SpeechRecognizer` provider (e.g., Google Speech Services), which may transmit audio to its servers under that provider’s privacy policy.
- **`INTERNET` (Optional — Online GIF Search):** Used only when you opt in to Online GIF Search via the Tenor API v2 and a valid `TENOR_API_KEY` is configured at build time. Only your explicit GIF search query is sent; typed messages are never uploaded. When disabled or unconfigured, no GIF network requests are performed.

Permissions **not** requested include `VIBRATE`, `READ_MEDIA_IMAGES`, `READ_EXTERNAL_STORAGE`, `CAMERA`, `ACCESS_FINE_LOCATION`, and `READ_CONTACTS`.

## 7. Children’s Privacy
Mathra Keyboard does not knowingly collect personal information from children or create user accounts.

## 8. Changes to This Policy
Updates will be published with an updated effective date at your hosted Privacy Policy URL.
