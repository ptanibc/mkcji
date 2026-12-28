# RC TV v2.68 — Live TV = 3no APKs ka EXACT model (worker-first) + AUTO SERVER SWITCH (2026-12-28)

## APK
- RC-TV-v2.68.apk (versionCode 78, versionName 2.68)

## USER: "Live tv me ye 3 app ke auto server switch or sare server sab chalo — ye 3 apk
proper working hai but rctv me koii bhi channel ni chal raha hai"

### Diagnosis (live-tested 2026-12-28)
- Teen stream workers healthy hain — plustvapi / eliteapiyash / inplexapi / geolive sabne
  fresh `mpd_url + cookie(__hdnea__) + all_keys` diye (id=1132 Star Plus HD se verify).
- sflex.live bhi zinda (302 fresh token + keylicense OK).
- PROBLEM v2.67 me thi: playback me sflex MIRROR ko workers se PEHLE laga diya gaya tha —
  mirror entry fail hoti to chain DEAD-END ho jata tha (backup khali → freshRetry wahi
  mirror entry dobara → error) — ASLI worker kabhi try hi nahi hota tha. Working APKs
  worker-first hi use karte hain — isi liye wo chale aur RC-TV nahi.
- +PlusTV APK ka ASLI worker bhi mila (dex se): plustvapi.streamxyess.workers.dev — RC-TV
  me purana eliteapiyash laga tha (ab mirror).

### Live TV — WORKER-FIRST (3no APKs ka exact model) — LivePlayActivity
- `play()` worker URL pe seedha `resolveWorker` — sflex-first HATA (v2.67 revert).
- Chain: tab ka APNA worker → teeno mirrors (plustvapi → inplexapi → geolive → eliteapiyash,
  `Channels.WORKERS_ALL`) → sflex MIRROR (sirf ek baar, workers fail hon tab) → lastResort →
  tokenless backup → freshRetry → crossServerRetry → error panel.
- v2.67 ka DEAD-END fix: sflex mirror channel fail ho to `mirrorToWorker` — wapas ASLI worker
  chain (original channel ka backup bhi mirror me carry hota hai).
- freshRetry/crossServerRetry success par `triedW + mirrorTried` RESET — naya link = poora
  chain naya (auto server switch resilience).
- Error-limit `triedW.size < 3` → `< WORKERS_ALL.size` (4 workers).

### Channels — asli workers + npoint list source — LiveTvActivity
- `WORKER_PLUS` = plustvapi.streamxyess (PlusTV APK ka apna), `WORKER_PLUS_OLD` = eliteapiyash
  (extra mirror, chain me last), `WORKERS_ALL` list — resolve order.
- Teen TV tabs ki sources me `NPOINT_APPS` (api.npoint.io/3564a6de — PlusTV/InPlex APKs ke
  andar ka ASLI npoint, 942 ch, LIVE) — Jio API 450/geo-block ho to bhi list 100% aayegi
  (working apps yahi list use karte hain). Order: Jio v3.0 → v3.1 → npoint → plustv-npoint.json.
- CACHE_V 9 → 10 (naye workers + npoint mapping ke liye purani caches invalidate).

### AUTO SERVER SWITCH — list-level (naya) — LiveTvActivity.reload()
- Is tab ki list khali aayi to baaki TV servers AUTOMATIC try hote hain (IO thread pe) —
  jahan se list aayi wahi tab ban jata hai (chip ghumta hai, prefs save, Toast bata deta hai
  "Server auto-switch → <name> (N channels)"). Manually switch karna nahi padta.

### Versions
- versionCode 78 / versionName 2.68 (gradle + workflow defaults sync — 979e773 wala scheme).
