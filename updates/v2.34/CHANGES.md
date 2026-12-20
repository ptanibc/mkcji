# RC TV v2.34 — updates (2026-12-20)

## APK
- RC-TV-v2.34.apk — signed (versionCode 44, versionName 2.34)
- Telegram channel msg 103 + DM msg 105 se distribute.

## v2.34 me kya badla (update popup fix)
1. **Popup baar-baar band**: "Later"/close par dismissed version ab SharedPreferences me persist ("updDis") — har app launch par wahi popup dobara nahi. Sirf NAYA version aane par popup.
2. Updater.check(): pref "updDis" == updateCode ho to skip (static dismissed ke sath).
3. checkManual (Settings ka manual check): pref reset karke hamesha dikhata hai.
4. Prefs me naya getSp() getter (sp private tha).
5. TV/IPTV isolation v2.33 jaisa hi (retry guard + clamp) — koi sync nahi. IPTV fail par freshRetry sab 9 sources re-fetch karke same channel dhundhta hai.
6. BuildConfig 0x2c (44), version strings v2.34. Dex checks pass (updDis x4, fuzz 3, bugsig 0).

## smali-changes/
- Prefs.smali (getSp + getTvServer clamp), Updater.smali (persist dismissed), BuildConfig.smali, apktool.yml
