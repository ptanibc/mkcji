# RC TV v2.38 — updates (2026-12-21)

## APK
- RC-TV-v2.38.apk — signed (versionCode 48, versionName 2.38)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.38 me kya badla (StarShare ke Australia/Canada/USA/UK channels bhi hata diye)

### Problem
v2.37 ke baad bhi Australia/Canada/etc. channels dikh rahe the. Pata laga: wo **StarShare
playlist** (sflex) se aa rahe the — 15031 channels / 162 group-titles, jisme sirf 39 India ke hain
(CANADA | TV, ASIA | AUSTRALIA, USA | 24/7, EUROPE | *, PAKISTAN | *, DSTV | AFRICA, foreign
sports (ESPN+/TSN+/beIN/Sky UK) sab usme the). Artl-Digital (Airtel) aur Vzy playlists poori tarah
Indian hain — wahan filter ki zarurat nahi padi.

### Fix — `groupIndiaOnly()` (StarShare pe)
- **India group allow-list**: sirf 39 India groups rakhe — INDIA | * (ACTIVE/SD/NEWS/ENTERTAINMENT/
  KIDS/MUSIC/DOCUMENTARY/HINDI MOVIES/ENGLISH MOVIES), HINDI | *, PUNJABI | *, BENGALI | *,
  TAMIL | *, TELUGU | *, MALAYALAM | *, KANNADA | *, MARATHI | TV, GUJARATI | TV, ODIA | TV,
  BHOJPURI | TV, ASSAMESE | TV, SPORTS | INDIA, BIGG BOSS 24X7. Baaki 123 groups (13175 channels) drop.
- **Name word-boundary guard**: kept groups ke andar ke strays bhi drop — "BD: BIGG BOSS BANGLA",
  "USA: NICK JR", "PB | PTC PUNJABI | UK", "ZEE TAMIL HD (USA)", "GURUSIKH SABHA CANADA LIVE",
  diaspora feeds (usa/uk/canada/australia naam wale). Regex word-boundary hai isliye
  DUKHNIVARAN / MUKESH / SUKHWINDER / UTSAV PLUS jaise Indian naam safe (verify script se tested).
- v2.36 wala India Mega Pack + Hindi pack (iptv-org, tvg-id filter) waise ka waise — 1310 unique
  StarShare India channels + ~811 iptv-org India channels + sflex Jio/Airtel/Vzy.

### Final IPTV
- 16 sources: sflex 4 + countries/in + 11 language lists — StarShare ab India-only (~1310 ch).

## Note
- SPORTS | CRICKET group bhi drop hua tha (usme Fox/Sky/SuperSport/Astro jaise foreign cricket
  feeds the; Indian cricket channels SPORTS | INDIA group me hain — Star Sports/Sony Ten 4K).
