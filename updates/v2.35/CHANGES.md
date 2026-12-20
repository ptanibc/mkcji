# RC TV v2.35 — updates (2026-12-20)

## APK
- RC-TV-v2.35.apk — signed (versionCode 45, versionName 2.35)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.35 me kya badla (repo source = asli app, sab kuch properly integrate)

### 1. Dead sources theek — JioStar phir se chala
- ZioSTAR APK ke andar se naya worker nikala: `lemajekaat1.streamxlive.workers.dev`
  (purana `lemajekaat` 404 dead tha, `endless.livenoww` bhi unreachable — dono hataye).
- Naya worker JioTV-style JSON deta hai (`all_keys` clearkey) — buildLicense already support karta hai.
- Ab JioStar = lemajekaat1 (Jio DASH, clearkey) + npoint 5122554ee81206923fa7.

### 2. IPTV tile — sflex ke 4 playlists properly integrate (M3U parser naya)
- **Naya M3U parser** (`Channels.parseM3U`): `#EXTM3U`/`#EXTINF` auto-detect (JSON ke saath share).
  - `tvg-id`/`tvg-logo`/`group-title` attrs
  - `#KODIPROP` + `#EXTVLCOPT`: per-channel User-Agent/Referer/Origin headers (quotes utaar ke),
    `inputstream.adaptive.license_key` (widevine URL `|Header=Value` YA seedha `kid:key` clearkey),
    `inputstream.adaptive.manifest_type` (mpd/hls hint — ExoPlayer ko mime override, `.php` links ke liye zaroori)
  - URL line par pipe headers (`url|User-Agent=...`)
- **IPTV server (index 4)** = sflex 4 + iptv-org 5:
  - https://sflex.fun/Sflex-Jio/ZioTvPlus.php (JioTv+, https use kiya — http hijack hota hai)
  - https://sflex.fun/Artl-Digital/playlist.php (Airtel Digital, har 2h update — freshRetry re-fetch)
  - https://sflex.fun/SFlex-Vzy/playlist.php (Vzy — widevine license URL + Content-Type header, mpd/hls mix)
  - https://sflex.fun/SFlex-StarShare/playlist.php (StarShare — per-channel UA/Referer/Origin, ~15k channels)
  - iptv-org: sports (537), kids (453), animation (181), movies (777), countries/in (822)
- Validated: parser port se saare sources real fetch karke test kiye (163/15030/537/453/181/777/822 channels).
  Note: sflex kuch endpoints TLS-fingerprint karte hain — Java (curl-jaisa) client se OK, Jio channels
  waise bhi JioStar section me covered hain.

### 3. Player (LivePlayActivity) — DRM + mime upgrade
- Widevine license URL ke saath **license request headers** (Vzy ka `Content-Type: application/octet-stream`).
- `MediaItem.setMimeType` hint — bina extension ke `.php` manifests (Vzy) ab HLS/DASH hi khulenge.
- **Section isolation**: player ko "server" extra milta hai — TV channel fail → sirf servers 0..3 me
  fallback; IPTV channel fail → sirf IPTV server me freshRetry (Airtel ke 2h token refresh ka fayda).

### 4. Home screen — IPTV tile (TV tile ke left)
- `tileIPTV` (amber gradient, live_tv icon) + `nIPTV` counter — IPTV tile seedha IPTV screen kholta hai
  (`server`=4 intent extra), TV ka server pref untouched.
- IPTV screen me server switcher nahi (v2.33 design), TV screen ke chips me IPTV skip.

### 5. Prefs
- `tvServer` getter/setter ab clamp 0..3 (purani 4-asi pref bhi auto-theek — v2.33 parity).
- Naya `tvIptvCount` (home tile counter), `getSp()` (v2.34 parity).

### 6. Updater — v2.34 ka popup-fix ab source me bhi
- "Later"/close par dismissed version SharedPreferences me persist (`updDis`) — har launch par wahi
  popup nahi. Settings me "Update check karo" row = checkManual (reset + hamesha popup).

## smali-changes/
- Is version se app repo ke Kotlin source se CI me build hota hai — smali patch chain (v2.29–2.34 ke
  saare fixes) poora source me merge ho chuka hai. smali-changes folder is version me nahi.
