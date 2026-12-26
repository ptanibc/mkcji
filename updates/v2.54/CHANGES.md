# RC TV v2.54 — hotfix (2026-12-26)

## APK
- RC-TV-v2.54.apk — signed (versionCode 64, versionName 2.54)

## BUG (v2.53): Live TV me "Channel list nahi aayi" — poora tab empty

### Root cause (2 problems)
1. **Field-style mismatch (main bug)**: Jio API v3.0/v3.1 ke channel entries me id field
   MIXED styles me aata hai — `channel_id` (snake) AUR `channelId` (camel) — evidence:
   Drive APK (Flutter libapp.so) me dono parse hote hain. RC TV v2.53 sirf snake padhta
   tha → channel_id khali → map() har entry null kar deta tha → LIST EMPTY.
2. **Zero global backups**: v2.53 me saare non-Jio sources (npoints) hata diye the —
   Jio API fetch fail (geo/deprecation/shape-change) hote hi list ke paas kuch nahi bacha.

### v2.54 fixes
1. **map() dual-field hardening**: channel_id + channelId dono; name/channelName;
   logo me channel_logo_url/channelLogo/channel_image/channel_img bhi; category me
   categoryName bhi.
2. **Worker-rewrite sab entries pe**: ab backup-npoint entries (channel_id wali, 890/942)
   bhi worker fresh-token URLs pe jaati hain; static tokenless URL backup me rehta hai.
3. **GLOBAL BACKUP wapas**: plustv-npoint.json (rctv-data global CDN, HTTP 200 verified,
   942 ch) Live TV ka 3rd source — Jio API fail ho to bhi list kabhi khali nahi hogi.
4. **Resolver license fallback**: worker key na de to list-time clearkey (npoint) zinda.
5. CACHE_V bump (4) — purane empty caches skip.

### Ab ka flow
- List: Jio API v3.0 → v3.1 → plustv-npoint.json (global) — teeno parallel, merge
- Playback: worker (?id=) fresh token → InPlex/GEO worker → static tokenless backup
  → error. India me sab paths chalte hain.

### IPTV UNTOUCHED (v2.52: sflex VZY + JioTV+ mirrors)
