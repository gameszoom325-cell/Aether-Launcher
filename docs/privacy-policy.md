# Privacy Policy — Aether Launcher

**Effective date:** December 26, 2026  
**Application ID:** `app.aether.launcher`  
**Contact / Source:** https://github.com/gameszoom325-cell/Aether-Launcher

Aether Launcher is designed to be offline-first and privacy-respecting. We do not collect, sell, rent, or transmit personal data to our servers or third-party advertising/analytics services.

## 1. Data We Access On-Device

- **Installed apps (`QUERY_ALL_PACKAGES`):** As a home screen launcher, Aether must list installed launchable apps and detect compatible ADW/Nova/Apex/Lawnchair icon packs. This list and your optional app organization data (favorites, folders, custom labels, hidden apps, and local launch counts for search ranking) are stored strictly in app-private storage on your device and are never transmitted off-device.
- **Notification counts (optional `BIND_NOTIFICATION_LISTENER_SERVICE`):** Only if you explicitly enable Notification Access in Android Settings, Aether counts active notifications per app package solely in memory to display minimal unread dots. Notification message text, titles, senders, and contents are never read, stored to disk, or transmitted.
- **Photos, custom fonts, and backups:** Selected strictly on-demand via Android's native Photo Picker (`PickVisualMedia`) and Storage Access Framework (`OpenDocument` / `CreateDocument`). Aether requests zero broad storage or media permissions.

## 2. Network Access

- **`INTERNET` permission:** Used strictly over HTTPS (cleartext HTTP is disabled via `network_security_config.xml`) when you explicitly tap **Download** on an optional typeface in the Fonts & Typography studio. Fonts are downloaded from Google Fonts' official GitHub repository (`github.com/google/fonts`).
- Aether makes **zero background network requests** and contains **zero advertising, analytics, telemetry, or crash-reporting SDKs**.

## 3. Backups & Data Retention

- Android cloud backup and device-to-device transfer are explicitly disabled (`allowBackup="false"`, `data_extraction_rules.xml`, `backup_rules.xml`).
- Local JSON backup files exported by the user remain strictly where the user saves them.
- Uninstalling Aether or clearing app data permanently deletes all local settings, cached icons, imported fonts, and wallpaper copies.

## 4. Children's Privacy

Aether Launcher does not knowingly collect personal information from anyone, including children under 13.

## 5. Changes to This Policy

Any updates to this policy will be published in this repository and reflected in the app's **About → Privacy policy & permissions** dialog.
