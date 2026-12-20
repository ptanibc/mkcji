# RC TV v2.33 — updates (2026-12-20)

## APK
- RC-TV-v2.33.apk — signed (versionCode 43, versionName 2.33)
- Telegram channel msg 102 + DM msg 104 se distribute.

## v2.33 me kya badla (TV aur IPTV poore alag)
1. **TV section = sirf 4 app servers**: JioStar, +PlusTV, InPlex+, JioTV+ (server row me IPTV skip = pehle se).
2. **IPTV tile = sirf IPTV content** (sflex 4 + iptv-org 5), IPTV screen me server switcher hi nahi (buildServerRow cur==4 par return).
3. **Pref corruption fix**: selectServer(IPTV) tvServer pref ko 4 kar deta tha → agla TV tile IPTV kholta. Prefs.getTvServer() ab Math.min(stored, 3) — purane users ki 4-asi pref bhi auto-clamp.
4. **onIptvClick stale index fix**: putExtra("server",3)→4 (v2.32 me JioTV+ index 3 pe aa gaya tha — IPTV tile galti se JioTV+ kholta).
5. **Auto-switch section-guard**: crossServerRetry$1 loop me v1==4 (IPTV) skip — TV channel fail → sirf 4 TV servers me search; IPTV me source-fallback (9 sources) already tha.
6. Version strings v2.33, BuildConfig 0x2b (43). Saare dex checks pass (fuzz 3, bugsig 0, classes parity).

## smali-changes/
- Prefs.smali (getTvServer clamp), MainActivity.smali (onIptvClick 0x4), LiveTvActivity.smali (buildServerRow cur==4), LivePlayActivity$crossServerRetry$1.smali (section guard), BuildConfig/Updater/SettingsActivity/App/Report (version), apktool.yml
