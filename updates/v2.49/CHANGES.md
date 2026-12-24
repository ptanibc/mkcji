# RC TV v2.49 — updates (2026-12-24)

## APK
- RC-TV-v2.49.apk — signed (versionCode 59, versionName 2.49)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.49 me kya badla (user: HD-STREAM-NEW (10).apk upload — "Integrate in iptv rc tv")

### HD-STREAM-NEW (10) APK reverse-engineered
- Same backend family as (4): junaid190 hf.space + same 3 Drive file IDs. Naya dex string:
  allinonereborn2.online/jtv-fetch/jstarcookie/cookie2.json (JioStar cookie fetcher — RC TV
  ke liye zaroori nahi, humara live API + proxy sources token khud handle karte hain).
- Drive "Live TV" list ab 19 entries (was 18). Naye 5 sources probe kiye:
  1. premiumplugx.live/jiotv/playlist.php — "HD STREAM" tab: **1304 Jio ch, INLINE CLEARKEYS
     + UA + logos**, har fetch pe fresh tokens. Sample URLs → 451 = India-geo CDN (GEO-OK,
     +PlusTV/eliteyash jaisa same CDN family). → **RC TV IPTV me ADD**
  2. jiko-tv.pages.dev ("JIO TV 2") — HTML web app (ad-gated), playlist nahi → skip
  3. allinonereborn2.online/z5/ ("ZEE 5 1") — HTML web app, playlist nahi → skip
  4. premiumplugx.com/notimp/hot/hot.php ("TV KING") — 146 ch par hotstar jcevents
     TRANSIENT event streams (match khatam = dead) → skip (drv3 sports jaisa hi)
  5. premiumplugx.me/vzy/playlist.php ("VZY") — 52 ch (cloudfront dash) — user ne v2.48 me
     VZY REMOVE karwaya tha, bina poochhe wapas nahi daala. Chaaho to add kar denge.

### IPTV changes
- **ADD: premiumplugx.live/jiotv/playlist.php** (1304 ch, inline clearkeys — app parser
  KODIPROP clearkey + UA lines already support karta hai)
- **REMOVE: playlist-by-xfireflix.pages.dev/India/mxplayer** — v2.49 HK-probe: 125/128
  DEAD (cloudfront distributions delete ho gaye; DNS-fail = globally dead)
- Baaki sab same: live API (fresh tokens) + allino2 + eliteyash + Sony×2 + sflex
  jiotvplus/airtel + iptvorg (791).

### Expected result
- Jio channels: ab 4 fresh-token sources (live API + allino2 proxy + eliteyash + ppx-jiotv)
- ppx-jiotv ke inline clearkeys se Jio playback aur bhi solid
- Dead MX Player bulk app se bhi gaya
