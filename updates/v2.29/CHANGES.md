# RC TV v2.29 — updates (2026-12-20)

## APK
- `RC-TV-v2.29.apk` — signed release (versionCode 39, versionName 2.29)
- Signing: `rctv-release.jks` (alias ke sath) — ab repo secrets `TV_KS_B` (base64 keystore) + `TV_KS_PASS` (password) me updated hai, isliye GitHub workflow se future builds bhi isi key se sign honge (signature match).
- Telegram channel msg 94 + DM msg 90 se distribute ho chuka hai.

## v2.29 me kya badla
1. **IPTV channels load fix** — v2.28 me home-IPTV strip se khulne par `selectServer()` sirf cache render karta tha aur `reload()` (network fetch) skip ho jata tha. Ab selectServer ke baad reload bhi chalta hai → 4 playlists (JioTv+ / Airtel / Vzy / StarShare) fetch hoti hain.
2. **Live TV aur IPTV bilkul alag** — Live TV screen me sirf apne 3 server chips (JioStar, +PlusTV, InPlex+); IPTV chip hata di. IPTV screen me server row bilkul nahi dikhti (pure alag screen). Entry: home pe NAYA AAYA box ke niche wali IPTV strip.
3. Version strings sab jagah v2.29 (dialog, Settings subtitle, App row, crash/report tags).

## smali-changes/ (decoded-APK patch files)
Build base: v2.23d decoded tree (`tmp/apkwork/v223d/`), apktool b → zipalign → apksigner.
- `com/rgbotz/tv/LiveTvActivity.smali` — onCreate: `server` extra pe guard + selectServer(3) + reload(); buildServerRow: cur==3 pe early return (IPTV mode = row hidden) aur Live TV loop me naam "IPTV" wala server skip; onIptvClick + Lambda13 (home strip).
- `com/rgbotz/tv/BuildConfig.smali` — VERSION_CODE 0x27 (39), VERSION_NAME "2.29".
- `com/rgbotz/tv/Updater.smali`, `SettingsActivity.smali`, `App.smali`, `Report.smali` — "Abhi: v2.29" version strings.
- `apktool.yml` — versionCode 39 / versionName 2.29.

## Aage ke updates
Har naya version isi repo ke `updates/v<version>/` me push hota rahega (APK + CHANGES.md + smali-changes).
