# RC TV v2.43 — updates (2026-12-22)

## APK
- RC-TV-v2.43.apk — signed (versionCode 53, versionName 2.43)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.43 me kya badla (+PlusTV live hardening — har-scenario coverage)

### Analysis findings (is turn)
- Reference APK ka libapp.so RE-grep: poore snapshot me KOI stream-URL building literals
  nahi (.m3u8/.mpd/bpk-tv/SSM sab absent) — sirf field names (channel_url, playUrl, m3u8_url,
  stream_url...). Matlab app fetched JSON se hi URLs leta hai: getMobileChannelList response
  (fresh tokened URLs) + npoint config (tokenless + clearkeys).
- Purane public projects (botallen 2023) login-based playback API use karte the — reference
  app me wo kuch NAHI hai: no login, no geturl API. Naya no-login flow: TV-usertype channel
  list + multi-field URL parsing.
- Sandbox se data.cdn.jio.com = 450 / jiotvpllive = 451 (har UA pe same) = Jio geo-block —
  India ke bina API response shape 100% verify nahi ho sakta. Isliye design ko har-scenario
  proof banaya.

### Is build me
- **+PlusTV me npoint snapshot fallback** (rctv-data/plustv-npoint.json — 942 ch, 886
  clearkeys): `fetchJioLive()` ab 3 sources ek saath fetch karta hai (v3.0, v3.1, fallback).
- **Backup injection**: har API entry ko npoint ka tokenless URL BACKUP milta hai (channel_id
  pehle, phir naam match). Play fail → backup → fresh retry → cross-server (JioTV+/IPTV
  sflex redirector) — LivePlayActivity ka existing chain.
- **Score deterministic**: API entries backup bonus se score 5, npoint-only standalone (4) —
  API entry hamesha jeetegi; API fail hone pe hi npoint standalone use hoga.
- **Jio UA**: data.cdn calls ab plaYtv UA bhejte hain (Jio CDN ka known-good UA).
- fetch() refactor: fetchJioLive() + fetchStatic() (purane servers ka logic untouched).

### Coverage matrix (India device pe)
| Scenario | Result |
| --- | --- |
| API response me URL fields (tokened) | Fresh URLs → plays (primary) |
| API URL fail | npoint tokenless backup → plays (agar tokenless India me zinda) |
| API blocked/empty | npoint 942 standalone channels |
| npoint bhi dead | JioTV+ static (sflex redirector) + IPTV — cross-server retry |
| DRM mpd | jiotv-keys-byid (API) / inline kid:key (npoint) |

### v2.42 recap (Live TV me +PlusTV live integration)
- getMobileChannelList v3.0→v3.1, generic parser (koi bhi *url* field, result-array/object
  unwrap, catchup-relative paths), jioKeyFor clearkeys (860 id + 859 naam keys).
