# RC TV v2.40 — updates (2026-12-22)

## APK
- RC-TV-v2.40.apk — signed (versionCode 50, versionName 2.40)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.40 me kya badla (IPTV atakna — poora revert, India-only bana rahta hai)

### Problem
v2.38/v2.39 me StarShare playlist **har IPTV open pe 4.9MB download + 15k channels ka runtime
filter** hota tha (regex precompile se pehle 15k+ Pattern compiles, baad me bhi 90k lines ka
pass har baar) — TV pe yehi atakna tha. User ke paas v2.39 ke baad bhi lag raha, isliye
**poora runtime-filter approach revert** kar diya.

### Solution: pre-filtered static playlist
- StarShare ka India-only filter ab **server-side ek baar** hota hai: 39 India groups +
  foreign name-guard laga ke **1322 channels / 420KB** ki static playlist banai gayi
  (`gen_starshare_india.py` se, 0 foreign leakage verify).
- File project ke public data repo **rctv-data** pe host hai:
  `raw.githubusercontent.com/ptanibc/rctv-data/main/starshare-india.m3u` (jiotv.json jaisa hi).
- RC TV ab seedha is 420KB file ko parse karta hai — **na 4.9MB download, na koi filtering**
  (12x kam data, ~90k lines ka pass khatam). IPTV load v2.36 se bhi fast.

### Code me revert (LiveTvActivity.kt)
- `groupIndiaOnly()` + `INDIA_GROUPS` + foreign name-guard regexes + fetch() me uska call —
  **54 lines dead code hatayi** (v2.38/v2.39 ka runtime filter approach).
- iptv-org lists ka `indiaOnly()` (tvg-id filter, chhoti lists ~2.6k lines) waisa hi hai.
- v2.39 ke pure-win fixes bane rahe (regex precompile, attr() cache, category precompile).

### Kuch aur nahi badla
- IPTV sources, UI, TV servers — sab same. India-only StarShare channels bilkul wahi (1322,
  jisme 6 channels upstream churn the — v2.38 me 1328 the).
- PlayZ TV APK analysis ka result alag file me hai (playz-tv-analysis.md / updates/v2.40 me
  summary) — us app me built-in sources nahi mile, wo login-based Xtream player hai.
