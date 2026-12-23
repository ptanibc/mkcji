# RC TV v2.46 — updates (2026-12-23)

## APK
- RC-TV-v2.46.apk — signed (versionCode 56, versionName 2.46)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.46 me kya badla (user request: "IPTV se non working channels hata do")

### Liveness test (HK sandbox, 4551 unique URLs, app-UA mirror, per-entry headers)
- **728 alive** (200/206 + valid m3u8/mpd content), **1938 keep** (403/451 geo/token — HK se
  prove nahi ho sakta), **1885 dead** — jinme sirf **20 evidence-backed** (404/HTML/plain
  responses), baaki 1865 connection-level fails.

### IMPORTANT: sflex IP-ban artifact
- Test start me sflex.fun ne ~750 requests ke baad sandbox ka IP block kar diya — uske baad
  HAR sflex URL net-level fail hua (airtel 155 / vzy 129 / starshare 1322 / jiotvplus 248
  "dead"). Ye **fake deaths** hain — India me inke chalne ka koi saboot nahi ki wo toote
  hain. Isliye **chaaro sflex lists + hdstream-jio.json UNTOUCHED** hain (koi blind removal
  nahi — jo verify ho sake wahi hatao).
- Individual re-test bhi confirm: sflex ab bhi sandbox se unreachable (ban abhi bhi active).

### Is build me (IPTV server)
- **iptv-org ke 13 remote lists hata diye** (countries/in + 12 languages — har session 13
  fetch, untested, duplicate-bhari). Jagah pe **EK hosted tested snapshot**:
  `iptvorg-india.m3u` (rctv-data, 213KB) — **791 India channels**:
  - 37 evidence-dead removed (404/HTML/net-response wale)
  - 705 naam-dupes merged (language lists = in.m3u ke hi repeats the)
  - test result: 728-alive subset + 403/451-keeps
- 13 fetch ki jagah 1 — IPTV load tez, aur ab jo channels hain unme minimum verified-dead.
- Gen/test/clean scripts: sandbox scripts/ (iptv_inventory.py / iptv_test.py / iptv_clean.py).

### Baaki IPTV sources (unchanged, jaan-boojh ke)
- jiotvplus-india.m3u (1000) / airtel (163) / vzy (129) / starshare (1322) / hdstream-jio.json
  (1141) — HK se verify impossible (sflex ban + Jio 451 geo). Ye lists upstream (sflex) se
  GitHub Actions har 6h refresh hote hain. Inme dead hote to app ka fresh-retry/cross-server
  fallback pakad leta hai.

### Aage ke liye note
- Agar India-side test karna ho (real playability), to ek chhota Android-side check best hai —
  app khud play-failures pe retry/cross-server karta hai; sflex lists ka cleanup India-IP se
  hi honest hoga.
