# RC TV v2.37 — updates (2026-12-21)

## APK
- RC-TV-v2.37.apk — signed (versionCode 47, versionName 2.37)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.37 me kya badla (IPTV ab 100% India-only)

### 1. Dusri countries ke channels hata diye
User request: "india ke alawa dusri country ke channels hata do". Foreign channels 2 jagah se aa
rahe the, dono fix:
- **iptv-org theme lists (sports/kids/animation/movies) puri tarah remove** — ye global lists hain:
  1988 channels me sirf 71 Indian the (baaki 1917 US/UK/PK/etc.). Unke Indian channels pehle se
  countries/in.m3u + language lists me aa chuke hain — kuch nahi khoya.
- **India-only country filter (`indiaOnly()`)** ab har iptv-org list pe chalta hai: country code
  `tvg-id` ke andar chhupa hota hai (jaise `tvg-id="7News.pk@SD"` → pk, `4TVNews.in@SD` → in).
  Filter sirf `in` wale rakhta hai — urd.m3u ke 77 Pakistan channels, nep.m3u ke 13 Nepal channels,
  ben.m3u ke 41 Bangladesh channels sab drop. sflex playlists untouched (wo Indian services hain).

### 2. Final IPTV = 16 sources, ~811 unique pure-India channels
- sflex 4 (JioTv+, Airtel, Vzy, StarShare) + countries/in + 11 language lists (Stream vibe ke
  India Mega Pack + Hindi pack, v2.36 wale hi) — sab pe India filter.
- Verify (scripts/simulate_india_only.py): kept counts per-source exact match, no-id channels 0
  (kuch Indian channel miss nahi), #EXTVLCOPT extra lines preserve hoti hain.

## Note
- IPTV me ab koi foreign channel nahi dikhega — sports/kids/animation/movies ke Indian channels
  bhi (in.m3u se jo IN-tagged hain).
