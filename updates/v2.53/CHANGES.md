# RC TV v2.53 — updates (2026-12-26)

## APK
- RC-TV-v2.53.apk — signed (versionCode 63, versionName 2.53)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.53 me kya badla (user: "Live tv ka bhi purana delete karke ye 3 karo add" + Drive APK 1HIiM207 + PlusTV.apk + InPlex.apk)

### LIVE TV SECTION RESET — ab teeno APKs ka combined backend
1. **Channel list**: jiotv.data.cdn getMobileChannelList **v3.0 → v3.1** (JioTV+ Flutter
   Drive APK ka exact source — official Jio API, har session fresh channel set)
2. **Playback — 3 stream workers** (`?id=<jio_channel_id>` → JSON `{mpd_url, cookie
   (__hdnea__), keyId, key}` — har call pe FRESH token, sab HK-probe verified):
   - PlusTV.apk → eliteapiyash.streamxlive.workers.dev (primary)
   - InPlex.apk → inplexapi.yashishere.workers.dev
   - Drive APK → geolive.streamxlive.workers.dev
   Teeno ek hi backend ke mirrors — app me sequence try hota hai (fail → next worker)

### NAYA ENGINE: play-time worker resolver (LivePlayActivity)
- List-time: Jio API entries → `worker?id=<channel_id>` URLs (catchup path BACKUP me)
- Play-time: worker JSON fetch → mpd_url + Cookie header + inline clearkey → stream
- Fail-safe chain: PlusTV → InPlex → GEO → tokenless catchup backup → error panel
- Fresh-token retry self-heal: link marne pe freshRetry naya token laata hai

### LIVE TV se PURANA SAB REMOVE
- JioStar tab (lemajekaat1 worker + npoint 5122554ee81206923fa7)
- +PlusTV npoints: 3564a6de (942 static tokenless) + plustv-npoint.json snapshot
- JioTV+ tab (jiotv.json sflex redirectors)
- GEO_LIVE_URL-as-list (worker ab per-channel API hai — base 400 deta tha)
- CACHE_V bump (2→3) — purane caches skip, fresh parse

### APK analysis (teeno)
- PlusTV.apk: npoint 9db02f (404 DEAD) + eliteapiyash/geolive workers
- InPlex.apk: inplexapi.yashishere worker + geolive (npoint already removed v2.42 me)
- Drive APK (Flutter, 53MB): jiotv.data.cdn v3.0/v3.1 + catchup CDN + geolive worker
- Workers identical responses (mirror backend) — isliye ek resolver, 3 workers

### IPTV UNTOUCHED
- IPTV section v2.52 ka hi hai (sflex VZY 131 + JioTV+ 1001 mirrors)

### Result
- TV section: 1 tab "Live TV" (~950+ channels, official Jio API + fresh tokens)
- Sections ab: Live TV (TV) + IPTV (alag tile) — dono user ke diye apps ke backend se
