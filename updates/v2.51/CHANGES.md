# RC TV v2.51 — updates (2026-12-25)

## APK
- RC-TV-v2.51.apk — signed (versionCode 61, versionName 2.51)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.51 me kya badla (user: "Update iptv in rctv" + 4 premiumplugx links + HD-STREAM-NEW (15).apk)

### Naye IPTV sources (user ke diye 4 links me se 3 naye — jiotv wala v2.49 se already tha)
1. **premiumplugx.net** — 1275 ch **PROXY-STYLE** (`stream?id=` stable ids): token play-time pe
   inject hota hai, playlist URLs kabhi expire nahi hote (allino2 jaisa). HK probe: 451 = GEO-OK ✓
2. **premiumplugx.live/stb/playlist.php** — 1201 ch direct jiotvpllive .mpd (STB variant,
   tokenless; sample 451 = India-geo CDN, GEO-OK ✓)
3. **stb.premiumplugx.net** — 1160 ch proxy-style STB (stream?id=; 451 = GEO-OK ✓; kuch dead
   ids 404 — app har session fresh list fetch karta hai)

### CRITICAL FIX: guessMime() extension-less URLs
- ppx proxy URLs (`stream?id=xxx`) ka koi extension nahi — guessMime "" deta tha → ExoPlayer
  progressive samajhta → DASH fail (code me documented Vzy manifest.php case).
- Fix: `url.contains("stream?id=") -> "mpd"` (dono ppx proxy lists Jio DASH dete hain).

### HD-STREAM-NEW (15) APK check
- Same backend (3 Drive IDs). drv1 ab 17 entries — sirf AIRTEL XTREAM (kiwi4k) + WORLD TV
  (max4k) stalker portals REMOVE hue dev ke dwara. RC TV ke sources pe koi asar nahi
  (RC TV ye portals kabhi use hi nahi karta tha). Naya source nahi mila — user ke ppx links
  hi asli naye sources hain (ye APK me bhi nahi hain).

### IPTV final (9 sources)
- HD-STREAM 5: allino2 (~1235) + eliteyash (~1255) + Sony×2 (45) + ppx-jiotv (1304)
- ppx naye 3: ppx.net (1275) + stb.live (1201) + stb.net (1160)
- INDIA-FREE 1: user playlist (737, tokenless)
- Total ~8100 channel-entries, sab HK-probe verified ya user-verified
