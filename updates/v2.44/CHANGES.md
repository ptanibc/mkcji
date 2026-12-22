# RC TV v2.44 — updates (2026-12-22)

## APK
- RC-TV-v2.44.apk — signed (versionCode 54, versionName 2.44)
- CI (build-apk workflow) se build + Telegram channel me auto-post.

## v2.44 me kya badla (PlusTV + InPlex APKs ke naye sources — user request "Inko bhi live tv me server me dalo")

### Extracted from APKs (Dec 22 versions)
- **+PlusTV.apk** aur **InPlex .apk** (dono same codebase, alag branding) unpack kiye:
  - WebView app (assets/index.html) + native ExoPlayer dex
  - **naya npoint**: `3564a6de494bfc2d5d00` — 942 ch (purane 9db02f ka cleaned copy: 28 dead
    URLs nulled, keys same). Purana 9db02f wala source isliye fail ho raha tha — author ne
    npoint BADAL diya tha (9db02f dead → 3564a6de).
  - **geolive worker** (dex me dono apps me): `https://geolive.streamxlive.workers.dev/` —
    25 curated channels **fresh `__hdnea__` Akamai tokens ke saath** (`cookie` field,
    st/exp 6h window — "Dynamic DRM & cookie rotation system"). Sandbox se HTTP 200 ZINDA,
    tokens fresh (st=2026-12-22). Schema = RC TV native parser ka (name/id/url/keyId/key/
    category/logo + cookie→headers — map() pehle se handled).
- Purana "InPlex+ hata diya" wala issue bhi isliye tha — ye naya npoint mirror wahi gap
  bharta hai.

### Is build me (+PlusTV server, Live TV)
- **5 sources ab**: Jio API v3.0 → v3.1 → **geolive worker (naya)** → **npoint 3564a6de
  (naya)** → static snapshot (plustv-npoint.json).
- **fetchJioLive merge upgraded**: API entries ko ab worker ka Cookie header (fresh Akamai
  token) + backup URL + license (agar API me na ho) sab inject hota hai — dono sources ka
  best ek entry me.
- Worker entries pehle process hote hain (cookie-backed index priority) — npoint mirror/snapshot
  sirf gaps bharte hain.
- Worker-only channels (4 naye, npoint me nahi) standalone entries.
- Player me headers pehle se applied hain (setDefaultRequestProperties) — cookie .mpd request
  pe jayegi; clearkey (kid:key) DRM inline.

### Coverage ab
| Layer | Source | Kya milta hai |
| --- | --- | --- |
| Primary | Jio API (fresh tokened URLs) | Har session fresh |
| Inject | geolive worker cookie | Fresh Akamai token har entry pe |
| Backup | worker/npoint tokenless .mpd | API url fail pe |
| Standalone | worker 25 + npoint 942 | API blocked ho to |
| Last resort | fresh retry → cross-server (JioTV+/IPTV) | Sab dead ho to |
