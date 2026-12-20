#!/usr/bin/env python3
"""PlayZ-APK ka npoint (JioTV channels) -> hamara schema JSON (rctv-data style).
license = "keyId:key" (32hex pair) — drmPlan() ka ClearKey inline format.
Refresh: python3 scripts/make_jiotv_json.py && git commit.
"""
import json
import urllib.request

NPOINT = "https://api.npoint.io/9db02feba76eb297fc65"
OUT = "/home/z/my-project/download/jiotv.json"


def main():
    req = urllib.request.Request(NPOINT, headers={"User-Agent": "Mozilla/5.0", "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        src = json.load(r)
    out = []
    skipped = 0
    for ch in src:
        url = (ch.get("channel_url") or "").strip()
        name = (ch.get("channel_name") or "").strip()
        if not url or not name:
            skipped += 1
            continue
        item = {
            "id": str(ch.get("channel_id") or name.lower().replace(" ", "-")),
            "url": url,
            "logo": (ch.get("channel_logo") or "").strip(),
            "name": name,
            "category": (ch.get("channel_genre") or "Entertainment").strip() or "Entertainment",
        }
        key = (ch.get("key") or "").strip()
        kid = (ch.get("keyId") or "").strip()
        hex32 = __import__("re").compile(r"^[0-9a-fA-F]{32}$")
        # drmPlan() format: kid:key pairs comma-joined, sab 32-hex
        if kid and hex32.match(kid) and key and key != "null":
            parts = [p.strip() for p in key.split(",") if p.strip()]
            if all(hex32.match(p) for p in parts):
                item["license"] = ",".join(f"{kid}:{p}" for p in parts)
        out.append(item)
    with open(OUT, "w", encoding="utf-8") as f:
        json.dump(out, f, ensure_ascii=False, separators=(",", ":"))
    print(f"generated {len(out)} channels (skipped {skipped} url-less) -> {OUT}")
    print("licensed:", sum(1 for x in out if x.get("license")))


if __name__ == "__main__":
    main()
