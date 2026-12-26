# RC TV v2.56 — 3 server tabs + list-empty hotfix (2026-12-26)

## APK
- RC-TV-v2.56.apk — signed (versionCode 66, versionName 2.56)

## NOTE: v2.55 APK galat commit se bana tha
- v2.55 ka code-commit push nahi hua tha; build #29 purane code (v2.54) se
  v2.55-naam se release ho gaya — isliye 3 tabs nahi dikhe the. v2.56 = REAL
  3-tabs build (v2.55 naam ka release workflow khud hata dega).

## USER: "Me 3 app diya tha live tv ke liye — 3 no ke server name dikhao, channels chalao (un apps me chal rahe hain)"

### 1. Live TV me ab 3 SERVER TABS (un apps ke naam pe)
- **PlusTV** — playback worker: eliteapiyash (PlusTV.apk ka apna)
- **InPlex** — playback worker: inplexapi (InPlex.apk ka apna)
- **JioTV+** — playback worker: geolive (Drive/JioTV+ Flutter APK ka apna)
- Har tab = wahi channel-list (Jio getMobileChannelList v3.0/v3.1 + plustv-npoint.json
  global backup) par PLAYBACK ENGINE har tab ka apna — resolver pehle TAB KA APNA worker
  try karta hai, fail to baaki do (teeno ek hi backend ke mirrors)
- IPTV tile pehle ki tarah alag (sflex VZY + JioTV+ mirrors, v2.52)

### 2. List-empty fix (v2.53/v2.54 ka) isi build me hai
- channel_id + channelId dono styles (v3.0 snake / v3.1 camel — Flutter .so evidence)
- plustv-npoint.json global backup (942 ch, 890 channel_id) har tab ka 3rd source —
  Jio API fail ho to bhi list kabhi khali nahi
- Worker-rewrite: har channel_id wali entry fresh-token worker URL pe (static URL backup)
- Resolver license fallback + CACHE_V=5

### Tech
- LServer(name, sources, worker) — per-server worker param
- map(o, worker) — worker URL server ke hisaab se
- resolveWorker: own-worker-first (channel.url ka base pehle)
