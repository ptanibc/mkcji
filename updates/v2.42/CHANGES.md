# RC TV v2.42 — updates (2026-12-22)

## APK
- RC-TV-v2.42.apk — signed (versionCode 52, versionName 2.42)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.42 me kya badla (JioTV+ APK clarification — dead servers cleanup)

### Context
User ne working JioTV app ka APK share kiya ("is app me channels chal rahe hain, RC TV me nahi").
Wo app JioTV ka direct client hai (jiotv.data.cdn.jio.com API se har session pe fresh stream URL).
Root cause pehle hi v2.41/data-side fix ho chuka tha — JioTV ke naye Akamai token-auth
(__hdnea__, 6h expiry) ne bare tokenless .mpd URLs maare the.

### Is build me
- **+PlusTV server HATA**: uska npoint (942 ch) same tokenless .mpd URLs pe tha — Akamai ke
  baad sab dead. Uski clearkey data rctv-data/jiotv-keys.json me merge ho chuki hai (ab fixed
  JioTV+ + IPTV usi content ko working URLs ke saath dete hain).
- **InPlex+ server HATA**: npoint khud 404 (kabhi ka kaam nahi).
- Server indices update (IPTV_SERVER 4→2, TV_SERVER_LAST 3→1) — IPTV tile wahi kaam karta hai.
- Net: har open pe 2 dead fetch khatam, 337 hamesha-broken channels list se gayab, baaki
  servers (JioStar, JioTV+, IPTV) sab fixed data pe.

### Dedupe verification (important)
- Channel merge "best entry wins" score pe hai: IPTV ke m3u entries (sflex redirector URL +
  inline clearkey + KODIPROP headers = score 5-6) dead PlusTV entries (4) ko hamesha beat
  karte hain — fixed URLs kabhi shadow nahi hote.
- Offline cache sirf instant-display ke liye hai; har open pe fresh fetch cache overwrite
  karta hai — isliye JioTV fix (v2.41, data-side) users tak next open me hi pahunchta hai.

### rctv-data (data-side, isi daur me push)
- jiotv.json: 1001 ch (sflex redirector URLs + 540 inline clearkey) ✓
- jiotv-keys.json: 859 keys (839 purane jiotv.json + 20 PlusTV npoint se union)
- jiotvplus-india.m3u: 540 dead keylicense → inline kid:key patch
- refresh-playlists workflow (har 6h): playlists + jiotv.json dono regenerate karta hai ✓
