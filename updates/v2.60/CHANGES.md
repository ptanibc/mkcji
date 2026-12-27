# RC TV v2.60 — IPTV = TiviMate EPG guide + player (2026-12-27)

## APK
- RC-TV-v2.60.apk (versionCode 70, versionName 2.60)

## USER: "Add interface and player all like that app in iptv only"
(+ 2 TiviMate screenshots: EPG guide screen + "Playlist type" add dialog)

### IPTV screen — TiviMate EPG GUIDE (naya IptvGuide.kt, poora UI)
- **Left sidebar** (screenshot parity): Search, ★ Favourites (count), All channels (count),
  groups (counts), niche "+ ADD PLAYLIST" — D-pad focusable
- **Top row**: focused channel ka LIVE PREVIEW (ExoPlayer muted; non-DRM/headers-wale
  channels; DRM pe logo fallback) + program info panel: title, "07:00 – 08:00 pm",
  progress bar, "X min left", "Next: ..."
- **Time header**: "Sun, 27 Dec, 7:22 pm" clock (30s ticker) + 30-min slots
- **EPG grid**: channel rows LEFT (number + logo + name, 46dp) ↔ program blocks RIGHT
  (duration × 3dp/min width, gap blocks "No information" style, ab-current BLUE line)
  — vertical sync dono RecyclerViews, horizontal sync header↔rows, focused row
  highlight (TiviMate cSel color scheme)
- Row click = play · long-press = ★ favourite · Search row = TV-keyboard dialog

### "Playlist type" dialog (screenshot parity)
- "+ ADD PLAYLIST" → TiviMate-style dialog: "M3U playlist" | "Xtream Codes" (host/user/pass
  teeno fields) | "Use your phone or computer (Type the details there instead of with the
  remote)" = bot DM commands help | Cancel

### Player (LivePlayActivity) — IPTV parity
- IPTV channel play karne par meta me EPG: "▶ 19:00–20:00 <title>" + "Next: 20:00 <title>"
  (sirf section=IPTV pe; TV tabs untouched)

### Technical
- Iptv.kt: public accessors programs()/programAt()/programNext()/hasEpg()/fmtHM
- activity_live_tv.xml: full-screen guideBox overlay (grid/serverRow/chipsRow IPTV me hidden)
- LiveTvActivity: guide hosting + applySectionUI + onPause/onResume preview lifecycle
- EPG window: pichla 30-min slot se 8h; blocks 200-program cap se aate hain (parse time)
- v2.59 ke saare features (bot DM /iptv commands, multi-playlist, search, favs) intact
