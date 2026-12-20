# RC TV v2.32 — updates (2026-12-20)

## APK
- RC-TV-v2.32.apk — signed (versionCode 42, versionName 2.32)
- Telegram channel msg 101 + DM msg 103 se distribute (msg 100/102 = adhura caption, ignore).

## v2.32 me kya badla
1. **Naya "JioTV+" TV server** (PlusTV/InPlex+ ke sath): Google Drive wale JioTV Flutter APK ka poora content. Source: APK ke npoint config (9db02feba76eb297fc65) → hamara schema JSON = `rctv-data` repo ka `jiotv.json` (864 channels, 253KB, commit 3d345be).
2. **ClearKey DRM mapped**: APK ke key/keyId → hamara license format `kidHEX:keyHEX` comma-joined (drmPlan() ka regex-verified format) — 840 channels licensed, SET HD multi-key pairing, null-keys dropped. Streams = Jio ke DASH CDN (.mpd), India-only (451 geo-block sandbox se — user device pe chalega).
3. **Auto-switch**: crossServerRetry sab servers iterate karta hai (cache-first + fetch fallback + sameChannel fuzz) — JioTV+ index 3 pe auto-included ✓.
4. Channels.clinit: `.locals 8`, SERVERS = [JioStar, +PlusTV, InPlex+, JioTV+, IPTV] (dexdump-verified aput order).
5. Version strings v2.32, BuildConfig 0x2a (42).

## Data refresh
- `python3 scripts/make_jiotv_json.py` (npoint → hamara schema) → rctv-data repo me commit = naya content app me auto aa jata hai (koi APK build nahi chahiye).

## smali-changes/
- Channels.smali (clinit + jiotv source), BuildConfig/Updater/SettingsActivity/App/Report (version), apktool.yml
