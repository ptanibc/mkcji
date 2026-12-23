# RC TV v2.45 — updates (2026-12-23)

## APK
- RC-TV-v2.45.apk — signed (versionCode 55, versionName 2.45)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.45 me kya badla (HD-STREAM APK → IPTV — user request "Add to iptv")

### HD-STREAM (10).apk analysis
- 6.7MB native app, SAB channel lists EMBEDDED assets me (koi live channel-refresh API nahi —
  dex me sirf app-updater update.json + iptv-org logos):
  - `tv_channels.json` — 1173 ch (1139 Jio .mpd + 34 misc), SAB ke cookies Nov 2026 me
    EXPIRED, clearkeys inline (nested `drm` object)
  - `jtv39.m3u8` — 1204 ch, 1056 allinonereborn2.online proxy (SANDBOX SE 404 — dead),
    135 direct jiotvmblive tokenless
  - `sony.m3u` — 23 ch SonyLIV CDN, tokens Nov 8 expired (sandbox se 403 verify)
  - `mix_channels.json` — 12 ch Pakistani (mjunoon.tv) — India-only policy se SKIP
  - Lallantop/intoday/hotstar/cloudfront streams — sandbox se 403 (expired auth)
- Verdict: is APK me AB kisi bhi non-Jio stream ka auth zinda nahi. Sirf Jio ke tokenless
  .mpd (mblive/pllive/nw18) usable hain — wahi bhi +PlusTV ke npoint/worker jaisa hi scheme.

### Is build me (IPTV server)
- **hdstream-jio.json** (rctv-data, 473KB): tv_channels.json ka curated version —
  1141 channels (mblive 429 / pllive 686 / nw18 26), 1139 inline clearkeys, expired cookies
  stripped, dead domains (ranapkx/slivcdn/cloudfront/hotstar/intoday) dropped.
  Gen script: rctv-data/scripts/gen_hdstream.py.
- IPTV sources me END pe add kiya — same naam ke existing working entries score-ties jeetein.
- **mblive aur nw18live CDN pehli baar RC TV me** (npoint/plustv = sirf pllive tha) — Jio ka
  mobile CDN + Network18 news CDN naya coverage.
- **buildLicense**: nested `drm: {keyId, key}` schema support (HD-STREAM format) — top-level
  keyId/key ke baad fallback.
- parseM3U KODIPROP support pehle se tha (koi change nahi).

### Note
- HD-STREAM ke 1141 Jio entries +PlusTV ke 942 npoint entries se overlap karte hain —
  dedupe naam pe merge hota hai, aur +PlusTV me live API/worker fresh tokens deta hai.
  IPTV me ye list EXTRA redundancy hai (jio-only naam wale channels jaise nw18 wale jo
  doosri lists me nahi hain).
