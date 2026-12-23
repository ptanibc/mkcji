# RC TV v2.48 — updates (2026-12-23)

## APK
- RC-TV-v2.48.apk — signed (versionCode 58, versionName 2.48)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.48 me kya badla (user: "Vzy hta do starshare hta do, is app [HD-STREAM] me mostly working channels hai wo daal do")

### HD-STREAM-NEW APK reverse-engineered (user-uploaded)
- App ka Live TV data: junaid190 hf.space + 3 Google Drive JSONs. Live TV tab me 18 PLAYLIST
  sources the — sab HK-se probe kiye, India-relevant + working wale chune:
  1. **allinonereborn2.online/jiotv-m3u/jtv3889.m3u8** — 1189 Jio ch. Play-time pe 302 → Jio
     CDN fresh __hdnea__ token ke saath (HK probe: jtv1.mpd?id=143 → 302 tokened URL ✓).
     (Purana allinonereborn proxy v2.45 me dead tha — ye naya domain.)
  2. **eliteyashm3u.mehengipadegi.workers.dev** — 718 Jio ch, 702 direct __hdnea__-tokened.
  3. **playlist-by-xfireflix.pages.dev/India/mxplayer** — 141 MX Player India ch.
  4. **sportlive18/Sonyliv-Playlist-Autoupdate/sony.m3u** — 23 Sony ch (auto-update).
  5. **premiumplugx.com/sony2/playlist.php?m3u** — 22 Sony ch; har fetch pe NAYE hdnea
     tokens (3h window) generate hote hain (aaj 15:10 IST generated dekha).
- Skip kiye: stalker portals (RC TV unsupported), anime/pk/ir/af (foreign — India-only
  policy), dead ones (kliv "Portal not configured", wasmer 502, shortgy 1-ch junk),
  sports match streams (transient — match khatam = dead).

### IPTV server changes
- **REMOVE: vzy-india.m3u (129) + starshare-india.m3u (1322)** — user request; rctv-data se
  bhi delete + 6h refresh workflow me se hata diye (af93828).
- **ADD: HD-STREAM ke 5 working sources** (upar wale) — ye REMOTE hain: har session fresh
  fetch, tokens proxy-side inject hote hain, stale hone ka risk kam.
- Ab IPTV = live API (fresh tokens) + HD-STREAM 5 + sflex jiotvplus/airtel + iptvorg 791.
  Score dedupe: live-API cookie entries sabse upar; HD-STREAM/sflex baaki naam cover karte.

### Expected result
- Jio channels: ~3 overlapping fresh-token sources (live API + allino2 proxy + eliteyash)
- Sony/MX Player ke naye channels pehli baar IPTV me
- Dead bulk (vzy/starshare/hdstream) gone
