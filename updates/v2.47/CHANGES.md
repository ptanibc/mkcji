# RC TV v2.47 — updates (2026-12-23)

## APK
- RC-TV-v2.47.apk — signed (versionCode 57, versionName 2.47)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.47 me kya badla (user report: "IPTV me bahut saare channels working nahi hai abhi bhi")

### Root cause mila
- v2.42 se CONFIRMED tha: **Jio ne naya Akamai token-auth (__hdnea__) laa diya — tokenless
  static .mpd streams usi se DEAD ho gaye**. Lekin v2.45 me HD-STREAM APK se nikale 1141
  tokenless Jio channels (hdstream-jio.json) IPTV me add kar diye the (HK se 451-geo tha —
  token-dead hona pakad nahi aaya).
- Matlab IPTV me **1141 channels guaranteed-dead** the — "bahut saare channels working nahi"
  ka main bulk YAHI tha. (jiotv.json/plustv-npoint ke tokenless BACKUP URLs bhi isi liye
  v2.42 se sirf fallback positions pe hain.)

### Is build me (IPTV server)
1. **hdstream-jio.json IPTV se REMOVE** (+ rctv-data se bhi delete — commit 69ed6d9).
2. **JioTV LIVE API IPTV me PEHLE add**: JIO_LIST_V30/V31 (getMobileChannelList — har
   session FRESH __hdnea__ tokened URLs) + GEO_LIVE_URL (worker, cookie-backed) +
   JIO_NPOINT_NEW. Ye wahi sources hain jo +PlusTV me hain aur user ke liye working hain.
   Score-based dedupe me cookie-backed live entries same-naam sflex entries ko hara dete
   hain — IPTV ka Jio bulk ab guaranteed-fresh.
3. **sflex 4 lists + iptvorg-india.m3u KEEP** (non-Jio + tested channels; Actions har 6h
   refresh — aaj 06:56 UTC fresh hua).

### IPTV ab kaise chal raha (expected)
- Jio channels (~800-1000 naam): live API fresh tokens = working (+PlusTV proven)
- iptv-org 791: HK-tested alive subset
- sflex Airtel/Vzy/StarShare (~1614 non-Jio): India-side health UNKNOWN (HK se sflex IP-ban)
  — agar inme bhi dead dikhe to user ko list dena hogi, agle build me specifically hatenge.
