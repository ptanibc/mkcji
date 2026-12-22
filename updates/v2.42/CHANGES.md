# RC TV v2.42 — updates (2026-12-22)

## APK
- RC-TV-v2.42.apk — signed (versionCode 52, versionName 2.42)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.42 me kya badla (+PlusTV ab LIVE — reference app ka Live TV flow)

### Context
User ne working JioTV app ka APK share kiya ("is app me channels chal rahe hain, RC TV me nahi")
aur clarify kiya: PlusTV **Live TV** me integrated tha, IPTV me nahi. APK ka analysis (libapp.so
Dart snapshot):

- Flow: `getMobileChannelList` API (v3.0, fallback v3.1) se har session **fresh stream URLs**
  (Jio ke naye Akamai token-auth `__hdnea__` ke saath) + clearkeys npoint config se. Koi
  getchannelurl/token-builder nahi — URLs seedha API response ke fields se (channel_url/
  m3u8_url/play_url/stream_url — multi-field parser), relative paths catchup CDN base ke
  saath jodte hain.
- Root cause pehle se established: JioTV ke naye Akamai token-auth ne bare tokenless .mpd
  URLs maare — isi se RC TV ke +PlusTV npoint (942 ch) aur JioTV+ jiotv.json dead hue the.

### Is build me
- **+PlusTV server ab LIVE integration** (Live TV section me hi — jaise reference app):
  har session pe Jio ka getMobileChannelList (v3.0 → v3.1 fallback) fresh tokened URLs laata
  hai. Parser generic: koi bhi *url* field chalega (logo/img/backup exclude), `{"result":[...]}`
  + nested result-object shapes handle, relative path pe catchup base.
- **Clearkey lookups**: rctv-data/jiotv-keys-byid.json (860 channel_id + 859 naam keys —
  purane jiotv.json + PlusTV npoint union) — sirf .mpd (CENC) pe lagta hai, HLS pe nahi.
  Ek hi baar lazy fetch, phir memory.
- **InPlex+ HATA**: npoint khud 404 (kabhi ka kaam nahi).
- Server indices update (IPTV_SERVER 4→3, TV_SERVER_LAST 3→2) — IPTV tile waise hi kaam karta
  hai. Net: Live TV me JioStar / +PlusTV (live) / JioTV+ (static, fixed) + IPTV section.

### Purana data fix (v2.41 daur me, data-side — ab bhi live)
- jiotv.json: 1001 ch — sflex redirector URLs (har play pe fresh token) + 540 inline clearkey.
- jiotvplus-india.m3u: 540 dead keylicense URL → inline kid:key patch.
- refresh-playlists workflow (har 6h): playlists + jiotv.json dono auto-refresh ✓

### Dedupe/cache verification
- "Best entry wins" score: IPTV m3u entries (5-6) dead npoint entries (4) ko beat karte the —
  ab PlusTV Live entries bhi fresh tokened hain, koi bhi winner working hai.
- Offline cache sirf instant-display ke liye — har open pe fresh fetch cache overwrite karta
  hai, isliye fixes users tak next open me pahunchte hain.
