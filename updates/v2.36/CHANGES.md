# RC TV v2.36 — updates (2026-12-21)

## APK
- RC-TV-v2.36.apk — signed (versionCode 46, versionName 2.36)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.36 me kya badla (Stream vibe app ke 2 packs IPTV me)

### 1. Stream vibe ke dono 1-Tap packs ab RC TV ke IPTV me
Stream vibe APK (Flutter) ke libapp.so se packs ki composition nikali, RC TV me integrate:
- **India All Languages Mega Pack** (app me "1000+ Channels · ALL INDIA") =
  `countries/in.m3u` + 11 Indian language lists (hin, ben, guj, kan, mal, mar, nep, pan, tam, tel, urd).
  Merge-dedupe se **1013 unique channels** — app ke "1000+" number se exact match (verify script se).
- **Hindi Live TV & Entertainment** (app me "350+ Channels · TOP HINDI") =
  `languages/hin.m3u` — **338 channels** (aaj; app ka "350+" us waqt ka count tha, list roz update hoti hai).
  Ye Mega Pack ke andar bhi included hai — ek hi fetch dono packs cover karta hai.
- IPTV ke source URLs ab: sflex 4 + iptv-org themes 4 (sports/kids/animation/movies) + Mega Pack 12
  (in + 11 languages; countries/in pehle se tha, ab pack ke sath) + hin = **20 sources**.
- Language lists ke group-titles meaningful hain (News/Entertainment/Movies/Music…) — IPTV screen ki
  category chips me naturally fit.

### 2. Fetch ab parallel hai
- Pehle sources serial download hote the (9-20 sources × timeout = pehli load dheemi).
- Ab `Channels.fetch` 6-thread pool par saare sources ek saath download + parse karta hai —
  IPTV ki pehli load ab seconds me, aur freshRetry bhi fast.

## Note
- Stream vibe app ka baaki content (auto/business/cooking jaise theme lists, Xtream login) liya nahi —
  sirf ye 2 packs, jaisa maanga tha.
- IPTV tile home pe hi hai: "IPTV" (amber tile) → in packs ke ~1000 Indian channels + sflex/iptv-org.

## smali-changes/
- Nahi (app repo ke Kotlin source se CI build hota hai).
