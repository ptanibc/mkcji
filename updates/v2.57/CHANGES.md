# RC TV v2.57 — auto-switch + DRM/license fix (2026-12-26)

## APK
- RC-TV-v2.56.apk jaisa hi — RC-TV-v2.57.apk (versionCode 67, versionName 2.57)

## USER: "3 no pe auto sync rakho — same channel ek me chale to auto switch server"
## + Screenshot bug: Colors HD — "Crypto key not available: ERROR_DRM_NO_LICENSE"

### Root cause (probe-verified)
1. Worker (eliteapiyash) ka response ab JSON array ke BAAD footer text bhi jodta hai
   ("last updated… STREAMX SOURCE"). JSONArray(text) poore text pe THROW karta tha →
   resolve fail → bina-license backup → ERROR_DRM_NO_LICENSE. Colors HD isi se mara.
2. Worker single keyId:key deta tha lekin ALL_KEYS field me video+audio dono keys hain —
   ek key se doosri track ka license missing hota tha.
3. List-time clearkey sirf mime=="mpd" entries pe fill hota tha — worker URLs (mime="")
   khali jaate the, isliye resolve-fail par backup bhi bina license tha.

### v2.57 fixes
1. **Footer-tolerant parse**: response me pehle '[' se last ']' tak ka hissa parse —
   footer/changelog ignore.
2. **all_keys PEHLE** (video+audio dono clearkeys), phir kid:key, phir Channels.jioKeyFor
   (jiotv-keys-byid, channel_id/naam se) — license ab 3-level fallback.
3. **map() license prefill** sab entries pe (mime gate hataya) + CACHE_V=6.
4. **AUTO SERVER SWITCH (user ka ask)**: player error pe pehle AGLE worker (triedW
   tracking), phir backup, phir fresh-link, phir doosre server tabs — last me error panel.
5. **Path verification**: worker ka returned /bpk-tv/<NAME>/ channel ke apne path/naam se
   match karta hai — galat channel play ho usse pehle resolve-fail → agla server.
6. **3-TAB AUTO-SYNC**: teeno TV tabs ka raw feed shared — ek fetch (10 min) sabko;
   kisi tab pe Jio API fail ho to doosre tab ka raw reuse — list kabhi khali nahi.
