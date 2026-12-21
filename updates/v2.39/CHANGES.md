# RC TV v2.39 — updates (2026-12-21)

## APK
- RC-TV-v2.39.apk — signed (versionCode 49, versionName 2.39)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.39 me kya badla (v2.38 ka lag revert — filtering wahi, speed wapas)

### Problem: v2.38 ke baad IPTV atakne laga tha
v2.38 ke StarShare filter me 2 performance bugs the:
1. **Regex loop ke andar compile** — `Regex("group-title=...")` har #EXTINF line pe naya ban raha
   tha. StarShare ki 15031 lines pe = **15031 Pattern compiles** har IPTV load pe. TV hardware pe
   ye seconds ka atakna deta hai. (indiaOnly me tvg-id regex ka same issue, ~2600 compiles.)
2. **StringBuilder churn** — har line pe naya StringBuilder, chahe channel keep ho ya na ho
   (15k objects banta-batashta).

### Fix (v2.38 ki filtering RESULT same rakhi — sirf implementation revert/fix)
- Dono regexes (`group-title`, `tvg-id`) ab **loop ke bahar ek baar precompile** hote hain.
- Har-EXTINF StringBuilder allocation hata — ab sirf kept entries me string concat hoti hai.
- Naam ka foreign-guard pehle se hi short-circuit hai (sirf 1377 India-group entries pe chalta hai,
  poori 15k list pe nahi).
- **Bonus (parse bhi fast):** `attr()` ke regexes ab key-se cache hote hain (ConcurrentHashMap) —
  pehle har channel pe 3-4 naya Pattern compile hota tha (IPTV load me ~12k compiles). Ab v2.35 se
  bhi fast. `guessCategory` ke 5 category regexes bhi precompile.
- Python mirror se verify: StarShare filter output **bilkul wahi** — 1328 kept / 1310 unique,
  0 foreign-word naam, DUKHNIVARAN/MUKESH/SUKHWINDER jaise Indian naam safe.

### Kya nahi badla
- India-only filtering waise hi chalti rahegi (aapki request) — Australia/Canada/USA/UK channels
  wapas nahi aaye.
- IPTV sources, UI, TV servers — sab v2.38 jaisa hi.
