# TV tile — kya badla (JioStar content integration)

Home screen me **Resume** ke bagal me naya pink **TV** tile. Isme JioStar+ app ka
poora live-TV content ab RG TV ke andar hi chalta hai (native, WebView nahi).

## Naye files
- `tv-app/app/src/main/java/com/rgbotz/tv/LiveTvActivity.kt`
  - `Channels`: wahi 3 sources jo JioStar+ app use karta hai
    (lemajekaat.streamxlive.workers.dev, endless.livenoww.workers.dev,
    api.npoint.io/5122554ee81206923fa7). Array / `{channels:[]}` / `{data:[]}` teeno
    format parse hote hain, name/logo/url/channel_name/channel_logo/mpd_url/m3u8_url/
    url_backup/cookie/all_keys — sab wahi fallbacks.
    Dedupe naam se (HLS ko DASH pe tarjeeh), category chips (All/Sports/…/Regional).
    `filesDir/live_channels.json` me cache — agli baar instant open, worker down ho
    to bhi purani list dikhti hai.
  - `LiveLogo`: channel logo loader (LruCache + background threads).
  - `LiveTvActivity`: 5-column grid + category chips + search + retry, sab remote se.
- `tv-app/app/src/main/java/com/rgbotz/tv/LivePlayActivity.kt`
  - ExoPlayer: HLS (.m3u8) + DASH (.mpd) dono.
  - Channel ka `cookie` / pipe-style `url|Cookie=…` headers me jata hai.
  - `all_keys` / `kid:key` → **ClearKey DRM** inline (data: license URI);
    `license_url` → Widevine.
  - Error par **backup URL auto-try**, phir error panel (Dobara / Channel list).
  - Remote: Up/Down = channel zap, OK = play/pause, Menu = channel list, Back = wapas.
- `res/layout/activity_live_tv.xml`, `activity_live_play.xml`, `item_channel.xml`
- `res/drawable/tile_tv.xml` (JioStar pink gradient), `ic_tv.xml`

## Badle files
- `res/layout/activity_main.xml` — Resume ke baad `tileTV` (5 tiles, sab weight=1)
- `java/.../MainActivity.kt` — tile click → LiveTvActivity, `nTV` par cached count
- `java/.../Prefs.kt` — `tvCount`, `tvCategory` (last category yaad rehti hai)
- `AndroidManifest.xml` — LiveTvActivity + LivePlayActivity registered
- `app/build.gradle` — media3 `exoplayer-hls` + `exoplayer-dash` 1.8.0 added
- `README.md` — TV tile line

Build wahi purana GitHub Actions workflow (`Build TV APK`) se hogi — koi aur
change nahi chahiye.

## Server switch (v2.3)

TV tile me sabse upar **Server:** row aa gayi — teen servers, remote se switch karo:
- **JioStar** (default): pehle wale 3 sources (2 workers + npoint 5122554…)
- **+PlusTV**: +PlusTV app ka npoint JSON (~940 channels, `channel_url`/`channel_name`/`channel_logo`/`channel_genre` + ClearKey `key`/`keyId`)
- **InPlex+**: InPlex+ app ka npoint JSON (~937 channels, same format)

- Switch karne par dusre server ka cache turant dikhta hai, fresh list background me fetch hoti hai.
- Har server ka apna offline cache (`live_channels_0/1/2.json`); purani single-file cache JioStar ke liye fallback hai.
- Selected server + category yaad rehti hai (Prefs: `tvServer`).
- Parse me naye fields bhi: `channel_logo` (logo), `channel_genre` (category chips).

## IPTV tile (v2.13)

TV tile ke **LEFT me naya cyan IPTV tile** — PlayZ TV 2.6 app ka IPTV style ab RC TV me.

### Playlists (chips row, TV screen me sabse upar)
- **PlayZ TV**: PlayZ TV 2.6 APK ke andar baked built-in playlist URL (`khhjjshv.com/pro.m3u8`) — note: ye domain abhi DNS me hi nahi milta (dead), jab tak owner wapas nahi layega. Baki playlists se kaam chalta hai.
- **India**: iptv-org India M3U (~820 channels, group-title categories)
- **World**: iptv-org World M3U (~11.5k channels) — XXX/adult categories auto-skip hoti hain
- **+ URL**: apna M3U/JSON playlist URL jodo (PlayZ jaisa) — Prefs (`iptvPlaylists`) me yaad rehta hai; custom chip par long-press = remove
- Har playlist ka offline cache (`iptv_channels_N.json`) — instant open, playlist down ho to bhi list dikhti hai

### Channel list
- 5-column grid + logos (tvg-logo) + category chips (group-title / naam se guess) + search + ★ Favourites (OK long-press) — TV tile jaisa hi UI
- M3U parse: `#EXTINF` attrs, `#EXTGRP`, `#EXTVLCOPT:http-user-agent/referrer`, pipe headers (`url|User-Agent=x&Referer=y`)
- Ek hi naam ke saare links ek channel me merge — `url -> backup -> extras[...]`
- JSON playlists (npoint style) bhi chalte hain (`Channels.parse/map` ab public hain)

### Auto-switch (naya — "channel na chale to working pe switch")
`Channel` me `extras: List<String>` naya hai. LivePlayActivity me:
1. **Alternates**: error par isi channel ka agla link (url → backup → extras), tried URLs yaad rehte hain (session me)
2. **Cross-playlist**: isi naam ka channel baaki playlists ke caches me dhoond ke untried link chalao
3. **Auto-jump**: phir bhi na chale to channel "dead" mark karke queue me agli working channel par khud switch (toast ke saath) — Up/Down zap bhi dead channels skip karta hai; sab dead ho gaye to error panel (Menu = list refresh)
- TV (JioStar) tile ka purana chain (backup → fresh → cross-server) waise hi hai — usme extras ka fayda bhi milta hai

### Files
- Naya: `IptvActivity.kt` (Iptv parser/cache + screen), `activity_iptv.xml`, `dialog_iptv_url.xml`, `tile_iptv.xml`, `ic_iptv.xml`
- Badle: `activity_main.xml` (tileIPTV), `MainActivity.kt`, `Prefs.kt` (iptvCount/Category/Playlist/Playlists/Favs), `LiveTvActivity.kt` (Channel.extras + parse/map public), `LivePlayActivity.kt` (auto-switch), `AndroidManifest.xml` (IptvActivity)

## v2.29 ka unpushed code wapas + IPTV tile me sab (v2.14)

RC-TV-v2.29 APK (versionCode 39) me jo changes the wo repo me push nahi hue the —
APK se decompile karke poora wapas port kiya, aur IPTV tile me sab content dala:

### Channels (TV tile) — v2.29 wale naye sources
- **JioStar**: rctv-data `channels.json` (ptanibc/rctv-data) + npoint `e112a75d…` + yashuu worker
- **+PlusTV**: geolive worker · **InPlex+**: yashuu worker
- (purane lemajekaat/endless/npoint-5122 sources hat gaye — wo ab jawab nahi dete)
- Fetch me streamxyash `Origin`/`Referer` headers (yashuu/sflex sources ke liye zaroori)
- **M3U support**: `#EXTM3U` → `parseM3U` — `#EXTINF` (tvg-id/tvg-logo/group-title),
  `#KODIPROP:` (`license_key` → DRM, `http-referrer/origin` → headers), `#EXTVLCOPT:http-referrer`,
  category keywords (sport/cricket/kabaddi/football/tennis, news/khabar, movie/cinema/film,
  music/sangeet/9xm/b4u, kid/cartoon/disney/nick/pogo)
- `map()` me seedha `license` field bhi (buildLicense se pehle)

### IPTV tile — "wo sab + is app ke sab" (multi-URL playlists)
- `Iptv.Src` ab multi-URL hai — ek playlist chip kai sources merge karta hai
- **Sflex IPTV** (default): v2.29 wale 4 sflex playlists (Sflex-Jio/ZioTvPlus, Artl-Digital, Vzy, StarShare)
- **RC TV Live**: is app ke sab live channels — rctv-data + npoint + yashuu + geolive
- **PlayZ TV** / **India** / **World** purane jaise + "+ URL" (apni lists)
- `removePlaylist` ab builtin-count dynamically ginnta hai (5 builtin ke baad custom)

### Player — v2.29 wala fuzzy channel match
- `sameChannel` ab quality tags (`uhd/fhd/hd/sd/4k`) hata ke bhi match karta hai —
  "Star Sports HD" == "Star Sports" (cross-server/cross-playlist auto-switch sahi channel pakadta hai)

### Version
- Update delivery Telegram popup se hi hoti hai (post-update workflow release se APK lekar channel par post karta hai) — wahi flow rakha hai.
- Final version: **v2.30 (versionCode 230)** — v2.29 (code 39) se aage, TV par update popup aayega.
- Workflow defaults ab 230/2.30.
