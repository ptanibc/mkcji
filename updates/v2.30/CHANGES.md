# RC TV v2.30 — updates (2026-12-20)

## APK
- `RC-TV-v2.30.apk` — signed release (versionCode 40, versionName 2.30)
- Signing: `rctv-release.jks` — repo secrets `TV_KS_B` + `TV_KS_PASS` isi key ke updated hain (workflow-signed builds bhi match karenge).
- Telegram channel msg 98 + DM msg 100 se distribute ho chuka hai.

## v2.30 me kya badla
1. **IPTV tile — TV ke LEFT** — home pe tiles row ab: Videos, Music, Photos, **IPTV**, TV. IPTV = bada tile (165dip, tile_iptv amber gradient), click = seedha IPTV screen (`server=3` extra), TV se bilkul alag. Purana 52dip strip hata diya.
2. **Dedup upgrade** — fetch() ka name-dedup ab normalized: separators (`| • · : / \ _ – —`) → space, multiple spaces → ek, trailing `hd/fhd/sd/4k/uhd/hevc` strip. "Star Sports 1 HD" vs "star sports 1 | HD" vs "Star Sports 1" ab ek entry (highest score jeet-ta hai — HD preferred).
3. **Auto-switch** — pehle se tha, IPTV bhi covered: crossServerRetry sab servers (0-3) try karta hai (cache-first + fresh fetch fallback) + sameChannel fuzzy match. Kuch naya nahi joda, sirf verify kiya.
4. Version strings sab jagah v2.30.

## smali-changes/
- `com/rgbotz/tv/Channels.smali` — fetch(): `.locals 6` + dedup key normalization (3 replaceAll + trim + empty-guard).
- `com/rgbotz/tv/BuildConfig.smali` — VERSION_CODE 0x28 (40), VERSION_NAME "2.30".
- `com/rgbotz/tv/Updater.smali`, `SettingsActivity.smali`, `App.smali`, `Report.smali` — "Abhi: v2.30".
- `res/layout/activity_main.xml` — iptvTile strip → tile (TV ke left), tileTV se pehle.
- `res/drawable/tile_iptv.xml` — NAYA amber gradient tile bg.
- `apktool.yml` — versionCode 40 / versionName 2.30.

## Notes
- PlayZ TV_2.6.apk ka content add NAHI kiya — uska server playztv.online dead hai (DNS NXDOMAIN). App sirf Xtream client hai (get.php + user creds), apna content server pe tha jo ab exist nahi karta.
- Aage ke updates `updates/v<version>/` me push hote rahenge.
