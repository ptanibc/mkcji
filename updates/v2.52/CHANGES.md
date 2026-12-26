# RC TV v2.52 — updates (2026-12-26)

## APK
- RC-TV-v2.52.apk — signed (versionCode 62, versionName 2.52)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.52 me kya badla (user: "Rctv ke iptv me only purana sab hata do or ye new add karo" + 2 sflex links + HD-STREAM-NEW (1).apk)

### IPTV ab sirf 2 sources (purane sab 9 REMOVE)
1. **VZY playlist (sflex)** — 131 ch: extension-less URLs par manifest_type=mpd + UA hints
   (app parser dono parse karta hai ✓). Streams India-geo (GEO-OK).
2. **JioTV+ playlist (sflex)** — 1001 ch: stable manifest.mpd paths + **884 inline clearkeys**.
   Sample streams → 451 = GEO-OK (India me chalenge).

### Direct sflex URLs ka problem (probe-verified)
- okhttp UA → **403** (app ka fetch okhttp hai — direct URL fail)
- VZY playlist FLAKY — 1 fetch pe real content (74KB), baaki pe 30-byte junk text
- FIX: dono playlists ki **stable mirrors** rctv-data pe host ki:
  - https://raw.githubusercontent.com/ptanibc/rctv-data/main/sflex-vzy.m3u
  - https://raw.githubusercontent.com/ptanibc/rctv-data/main/sflex-jiotvplus.m3u
  (Stream URLs mirror ke andar waise hi sflex.live par hain — playback direct sflex se)

### HD-STREAM-NEW (1) APK check
- Same 3 Drive IDs (same backend), dex me sflex/premiumplugx kuch nahi — koi naya source
  nahi. Ye upload sirf naming hai; RC TV ke sources pe koi asar nahi.

### REMOVED from IPTV (v2.52)
- HD-STREAM 5: allino2 + eliteyash + Sony×2 + ppx-jiotv
- ppx 3: premiumplugx.net + stb.live + stb.premiumplugx.net
- India-FREE playlist (737) — file rctv-data pe hosted hai, wapas chahiye to bol dena
- +PlusTV (JioStar section) UNTOUCHED — Jio playback live API se waise hi chalta hai

### Result
- IPTV: 2 lists, ~1132 channels (131 + 1001), inline clearkeys ke saath — light + fast
- Jio ke liye ab +PlusTV section primary hai
