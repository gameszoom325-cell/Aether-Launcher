# Google Play Store Compliance Guide — Aether Launcher

> **Note:** This checklist reflects static code and manifest inspection of `app.aether.launcher` (`v2.0.0`, `targetSdk = 36`, `minSdk = 29`). If Google Play Console returned a specific rejection notice/code, paste the exact Play Console email or policy notice text so any remaining account/listing requirement can be matched precisely.

## 1. Technical Fixes Applied in Code

- **Removed hidden non-SDK reflection (`StatusBarManager`):** `DeviceStatusMonitor` previously invoked `Class.forName("android.app.StatusBarManager")` (`@SuppressLint("PrivateApi")`) for swipe-down notifications/Quick Settings. Replaced with policy-compliant behavior informing the user to swipe down from the top status bar (avoids both non-SDK API violations and risky `AccessibilityService` usage).
- **Prominent Notification Access disclosure:** Both `OnboardingScreen` and `SettingsScreen` now display a clear disclosure dialog explaining that Notification Access is optional and reads active notification counts per package in memory only (no message text stored/sent) before opening Android's `ACTION_NOTIFICATION_LISTENER_SETTINGS`.
- **In-app Privacy Policy:** `Settings → About → Privacy policy & permissions` opens an accurate summary matching `docs/privacy-policy.md`.
- **Explicit Android 12+ backup/extraction rules:** Added `res/xml/data_extraction_rules.xml` and `res/xml/backup_rules.xml` matching `android:allowBackup="false"` (resolves the `DataExtractionRules` lint warning).
- **HTTPS-only networking:** Added `res/xml/network_security_config.xml` and `android:usesCleartextTraffic="false"` to enforce HTTPS strictly for user-initiated font downloads.

## 2. Permissions Audit

| Permission | Policy Status | Play Console Action Required |
|---|---|---|
| `QUERY_ALL_PACKAGES` | **Permitted core launcher use** (`MAIN` + `HOME` + `DEFAULT`) | Must submit the **Permissions Declaration Form** in Play Console (*App Content → Sensitive permissions and APIs*), choose *App launcher / Device search*, explain on-device-only usage, and attach a short screen-recorded video showing Home + App Drawer + Search. |
| `BIND_NOTIFICATION_LISTENER_SERVICE` | **Optional user-granted** | Keep optional. State clearly in Store listing & Data Safety that it is used only for in-memory unread dots (never message text). |
| `INTERNET` | **Standard** (HTTPS only) | Used strictly for user-initiated Google Fonts downloads from `github.com/google/fonts`. Zero ads/analytics SDKs. |
| Broad storage / media / `AccessibilityService` / `FOREGROUND_SERVICE` / `SYSTEM_ALERT_WINDOW` / `REQUEST_INSTALL_PACKAGES` | **Not requested** | None. Wallpapers use Android Photo Picker; custom fonts & backups use SAF Document Picker. |

## 3. Data Safety Form (Play Console)

Based on the current codebase (zero analytics, zero ads, zero off-device upload):
- **Does your app collect or share any of the required user data types?** → **No** (all installed apps, usage history, wallpapers, fonts, and notification counts stay strictly on-device; optional font downloads only perform anonymous HTTPS GETs to GitHub).
- **Note:** Confirm you have not added any external SDKs or telemetry before submitting.

## 4. Mandatory Release Requirements Outside the Repo

1. **Host Privacy Policy URL:** Publish `docs/privacy-policy.md` at a live public HTTPS URL (e.g., GitHub Pages or your website) and paste it into *Play Console → App Content → Privacy Policy*.
2. **Signed Release AAB:** Google Play rejects unsigned bundles and `.debug` APKs. Configure a real upload keystore (`AETHER_KEYSTORE_BASE64`, `AETHER_KEYSTORE_PASSWORD`, `AETHER_KEY_ALIAS`, `AETHER_KEY_PASSWORD` secrets or local `keystore.properties`) and upload the **signed `.aab`**.
3. **Target API:** `targetSdk = 36` (Android 16) satisfies Google Play's API 35/36 requirement.
4. **Store Listing Accuracy:** Ensure screenshots, title, and description accurately represent the launcher and do not imply system-level notification shade control or device locking where Android restricts it.
