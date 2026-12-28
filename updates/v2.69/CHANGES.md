# RC TV v2.69 — Live TV UA FIX: +PlusTV APK ka EXACT Chrome UA (decompile-proven) (2026-12-28)

## APK
- RC-TV-v2.69.apk (versionCode 79, versionName 2.69)

## USER: "Ni chal ra koi bhi channel live tv me" (v2.68 ke baad bhi)
Error panel: "Sab servers me try kar liya" · list dikh rahi thi · v2.68 installed tha.

### Root cause — USER-AGENT (decompile se pakda)
+PlusTV.apk ko jadx se decompile kiya (NativePlayerActivity):
- Worker call (`plustvapi.streamxyess.workers.dev/?id=` + geolive fallback):
  **UA = "Mozilla/5.0 (Linux; Android 15; Pixel 9) … Chrome/150.0.0.0 Mobile Safari/537.36"**
- OkHttp interceptor (jio.com playback): **wahi Chrome/150 Pixel 9 UA** + Cookie header
- InPlex+.apk me bhi plaYtv/Mi-TV UA kahin nahi (per-host UAs: Chrome/TiviMate/SunNXT)
- DRM payload format (buildClearKeyPayload) humara bilkul same tha — DRM issue NAHI tha

RC-TV bhej raha tha: worker call pe "Mi TV" UA (Channels.UA — v2.63 se PROVEN ki
streamxyash servers ye UA block karte hain) aur jio.com playback pe purana
"plaYtv/7.0.8 ExoPlayerLib" UA. Akamai/Jio ne naya UA-check lagaya to: worker resolve
OK, par MPD fetch 451/403 → backup (tokenless) bhi 451 → fresh → cross-server → sab
fail → "Sab servers me try kar liya". 3no working apps Chrome UA ki wajah se chal rahe the.

### Fix — SIRF Live TV (IPTV untouched)
- `Channels.CHROME_UA` naya constant (+PlusTV APK ka exact UA).
- `LivePlayActivity.resolveWorker`: worker ?id= fetch ab **OkHttp + CHROME_UA** — +PlusTV APK
  ka EXACT stack (wo bhi OkHttp use karti hai; HttpURLConnection ka TLS fingerprint Cloudflare
  bot-rules pe block ho sakta tha). Shared `Channels.WORKER_HTTP` client (12s timeouts).
- Resolve hone ke baad jio.com stream ke headers ab CHROME_UA (plaYtv nahi).
- Jio LIST API (getMobileChannelList) ka plaYtv UA waisa hi (list already chal rahi hai).
- IPTV ka pura UA-failover chain (VLC→app→okhttp) + sflex mirror chain untouched.

### Verification (live tests)
- Worker plustvapi: Mi TV / plaYtv / Chrome UA — sandbox pe teeno 200 (block IP-specific hai,
  device/network pe hit karta hai) — isliye working apps ka PROVEN UA hi copy kiya, guess nahi.
- DRM payload + all_keys parsing = APK decompile se byte-level match confirmed.

### Versions
- versionCode 79 / versionName 2.69 (gradle + workflow defaults sync).
