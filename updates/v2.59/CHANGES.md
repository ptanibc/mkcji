# RC TV v2.59 — IPTV = TiviMate-style player (2026-12-26)

## APK
- RC-TV-v2.59.apk (versionCode 69, versionName 2.59)

## USER: "Remove all channels from iptv only and integrate this app features in iptv only"
(+ TiviMate v6.0.0 Premium APK reference)

### IPTV tile — pura reset
- PURANE SAB channels REMOVE (v2.52 ke sflex VZY + JioTV+ mirrors bhi) — IPTV me ab
  RC TV ka apna koi channel NAHI. 3 TV tabs (PlusTV/InPlex/JioTV+) untouched.
- Mirrors rctv-data repo pe hosted hain (sflex-vzy.m3u / sflex-jiotvplus.m3u) agar
  kabhi wapas chahiye.

### TiviMate-style features ab IPTV me
1. **Add playlist (TiviMate ka "Add playlist" model)**:
   - In-app: IPTV screen → "+ ADD" chip (ya empty state ka "+ ADD PLAYLIST" button) —
     remote-friendly dialog: M3U URL ya Xtream `host user pass [naam]`
   - Bot DM (TV pe typing ke liye best): `/iptv add <m3u-url>` |
     `/iptv xtream <host> <user> <pass>` | `/iptv epg <xmltv-url>` |
     `/iptv del <naam|number>` | `/iptv list` | `/iptv clear`
     — naya Iptv.kt: getUpdates polling (offset prefs me, backlog-skip, sirf admin chat),
     bot confirmation reply karta hai
2. **Multi-playlist switcher**: playlist chips row ("All" + har playlist) — TiviMate jaise
   playlists ke beech switch; Channel me naya `tag` field (cache me bhi save)
3. **M3U/Xtream parse**: Channels.parseM3U pipeline reuse — group-title chips, tvg-logo,
   #KODIPROP headers/widevine-license/clearkey, pipe headers — sab pehle jaisa
4. **EPG (XMLTV)**: `/iptv epg <xmltv-url>` ya Xtream auto xmltv.php — card pe
   "ab chal raha" (time + title + next ▸), tvg-id/naam match, 6h refresh, memory-only
5. Search + ★ Favourites (long-press) + IPTV playback path (section 3) sab pehle jaisa

### Technical
- Channel model +tag (default "" — sab purane call-sites safe), CACHE_V 7
- Iptv.kt: playlists (prefs JSON) + TG getUpdates + XMLTV XmlPullParser + fetch pool
- LiveTvActivity: IPTV branch reload/buildServerRow/empty-state/addDialog
