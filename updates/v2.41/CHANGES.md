# RC TV v2.41 — updates (2026-12-22)

## APK
- RC-TV-v2.41.apk — signed (versionCode 51, versionName 2.41)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.41 me kya badla (IPTV "Update playlist" — chaaro sflex sources ab static+fresh)

### User request
4 playlists update: JioTv+ (ZioTvPlus.php), Airtel Digital, Vzy, StarShare (sflex.fun).

### Kya kiya
- **Chaaro sflex sources ab pre-filtered static playlists** (rctv-data pe host) — live sflex
  fetch khatam IPTV server se:
  - jiotvplus-india.m3u — 1000 channels (source 1001, ABC Australia drop), 379KB
  - airtel-india.m3u — 163 channels (source 163, 0 foreign tha), 55KB
  - vzy-india.m3u — 129 channels (source 131, Sanskar UK/USA drop), 70KB
  - starshare-india.m3u — 1322 channels (source 15024, 39 India groups), 420KB
  - Total ~925KB vs live sflex ~5.4MB — IPTV load aur fast.
- **GitHub Actions auto-refresh har 6h** (rctv-data repo me refresh-playlists workflow):
  sflex se fresh data → India-only filter → change hone par hi commit. Content ab hamesha
  fresh rahega (Airtel ka upstream 2h pe update hota hai — ab max 6h stale, pehle app me
  har open pe poora download hota tha).
- **BONUS FIX — JioTv+ toota hua tha**: sflex ne naya UA-gate daala hai — ZioTvPlus.php
  generic UA ko google.com pe 302 karta hai, sirf StreamFlex UA pe playlist deta hai. RC TV
  ka fetch generic UA bhejta tha, isliye JioTv+ server empty/redirect ho chuka tha. Static
  file se ye bypass ho gaya (generator StreamFlex UA use karta hai).

### India-only filters (same as pehle, sab verify — 0 foreign leakage)
- StarShare: 39 India-group allow-list + foreign name-guard (v2.38 logic)
- JioTv+/Airtel/Vzy: foreign name-guard (JioTV/Airtel content by nature Indian hai;
  exception "India News UP UK" = Uttar Pradesh/Uttarakhand, Indian channel — rakha gaya)

### Kuch aur nahi badla
- iptv-org ke 12 lists live + runtime tvg-id filter (indiaOnly) waise hi hain (chhoti lists,
  v2.37 se no complaint). +PlusTV / InPlex+ / JioTV+ (jiotv.json) servers untouched.
- UI, players, DRM, TV servers — sab same.
