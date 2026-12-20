# RC TV v2.31 — updates (2026-12-20)

## APK
- RC-TV-v2.31.apk — signed (versionCode 41, versionName 2.31)
- Telegram channel msg 99 + DM msg 101 se distribute.

## v2.31 me kya badla
1. **IPTV me 5 naye verified sources** (PlayZ categories ke live equivalents):
   - https://iptv-org.github.io/iptv/categories/sports.m3u — 538 channels
   - .../categories/kids.m3u — 454
   - .../categories/animation.m3u — 181
   - .../categories/movies.m3u — 777
   - .../countries/in.m3u — 822
   Channels.smali clinit: IPTV LServer sources array 4 → 9 (const/16 sizes).
2. PlayZ TV_2.6.apk ka apna content DEAD nikla: playztv.online + khhjjshv.com dono NXDOMAIN (Google+Cloudflare DoH se verify), yo_events mirror ke JSONs bhi upstream-fail. PlayZ categories ke liye iptv-org ke live public lists add kiye — same theme (sports/kids/anime/movies/india), sab tested (channel counts + HTTP 200).
3. Version strings v2.31, BuildConfig 0x29 (41).

## Aage
Har version updates/v<version>/ me push hota rahega.
