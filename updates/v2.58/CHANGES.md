# RC TV v2.58 — path-verify regression fix (2026-12-26)

## APK
- RC-TV-v2.58.apk (versionCode 68, versionName 2.58)

## USER: "TV Live TV me channel ni chal re but un apps me to chal rahe"

### Root cause (probe-verified, v2.57 regression)
- Worker ka backend BTS/MOB variants me GHUMTA hai: subah `?id=931` →
  `Star_Bharat_HD_BTS` (jiotvpllive), baad me SAME id → `Star_Bharat_HD_MOB`
  (jiotvmblive). Same channel, path naming badalta hai ("source_used: MOB Api").
- v2.57 ka naya workerPathOk npoint-backup entries (bak = *_BTS path) ko naye
  *_MOB jawab ke against substring-match karta tha → MISMATCH → sahi worker jawab
  bhi REJECT → agla worker (same MOB) → sab reject → tokenless backup (Jio pe
  dead, 403) → error. Isliye channels nahi chal rahe the jabki source apps
  (plus/InPlex/JioTV+ — bina verify ke) chal rahe the.
- Probe: cookie (__hdnea__ st/exp) ✓, all_keys valid 32hex pairs ✓, id-space
  consistent (144=Colors, 931=Star Bharat, 1132=Star Plus HD) ✓ — resolution
  data bilkul theek tha, sirf verify galat reject kar raha tha.

### v2.58 fixes
1. **Path-verify sirf id-MISMATCH entries pe** — channel_id==cid wale jawab pe
   verify nahi (id-space proven consistent). Fallback entries pe pehle jaisa.
2. **lastResort candidate**: verify reject kare to bhi well-formed jawab (fresh
   cookie+keys) reserve hota hai — sab workers khatam hone par tokenless backup
   se PEHLE wahi chalta hai.
3. Auto-switch chain (v2.57) waisa hi: agla worker → backup → fresh → cross-tab.
