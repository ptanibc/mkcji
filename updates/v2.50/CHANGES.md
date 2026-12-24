# RC TV v2.50 — updates (2026-12-24)

## APK
- RC-TV-v2.50.apk — signed (versionCode 60, versionName 2.50)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.50 me kya badla (user: "Only keep that app and this playlist restore remove it from iptv only in rctv" + upload: India-Free-Channels-Working (1).m3u)

### IPTV section ab sirf 2 cheezein
- **(a) HD-STREAM app ke sources** (v2.48/49 se, sab probe-verified):
  allino2 proxy (~1235 Jio ch, play-time fresh token) + eliteyash worker (~1255 ch) +
  Sony×2 (45 ch, fresh tokens) + ppx-jiotv (1304 ch, inline clearkeys)
- **(b) User ka uploaded India-FREE playlist** — 737 ch:
  - HK probe: **685 ALIVE + 52 GEO-OK + 0 DEAD** (user ne khud achhi trim ki thi)
  - **0 tokens** — free CDN streams, kabhi expire nahi hote
  - rctv-data pe hosted: india-free-channels.m3u (groups "09-INDIA-FREE | ...")
  - Local copy: India-FREE-VERIFIED.m3u

### IPTV se REMOVE (v2.50)
- JioTV live API (JIO_LIST_V30/V31, GEO_LIVE_URL, JIO_NPOINT_NEW) — sirf IPTV list se;
  Jio playback +PlusTV (JioStar) section me waise hi chalta rahega
- sflex jiotvplus-india + airtel-india (HK-unverifiable, HD-STREAM sources se overlap)
- iptvorg-india-india snapshot (iska HK-verified subset hi ab user playlist me hai)

### Result
- IPTV section: 6 sources, ~4376 channels — sab probe-verified ya user-verified
- Free playlist tokenless hai — wo 737 channels hamesha rahenge (expiry zero)
- Jio ke liye: +PlusTV section (live API, fresh tokens) + IPTV me allino2/eliteyash/ppx
