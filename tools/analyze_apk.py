#!/usr/bin/env python3
"""Static APK inventory and printable-string route extraction; no APK modification."""
from __future__ import annotations
import argparse
import json
import re
import zipfile
from pathlib import Path

ROUTE_RE = re.compile(rb"/api/[A-Za-z0-9_./?=&{}$-]{2,180}")
URL_RE = re.compile(rb"https?://[^\x00\s\"'<>]{6,220}")
PRINTABLE_RE = re.compile(rb"[\x20-\x7e]{4,}")

def analyse(apk: Path) -> dict:
    with zipfile.ZipFile(apk) as archive:
        infos = archive.infolist()
        bundle = archive.read("assets/index.android.bundle") if "assets/index.android.bundle" in archive.namelist() else b""
        searchable = bundle + b"\n" + b"\n".join(
            archive.read(name) for name in archive.namelist()
            if name.endswith((".dex", ".xml")) and name != "AndroidManifest.xml"
        )
        routes = sorted({x.decode("utf-8", "replace") for x in ROUTE_RE.findall(bundle)})
        urls = sorted({x.decode("utf-8", "replace") for x in URL_RE.findall(bundle)})
        strings = [x.decode("utf-8", "replace") for x in PRINTABLE_RE.findall(bundle)]
        keywords = ("OANDA", "MT5", "AITradingBot", "Create & Edit Bot", "PAYASYO", "MARKET", "HISTORY")
        evidence = sorted({s for s in strings if any(k.lower() in s.lower() for k in keywords)})
        dex = [i for i in infos if re.fullmatch(r"classes(?:\\d+)?\\.dex", i.filename)]
        return {
            "input": apk.name,
            "apk_size_bytes": apk.stat().st_size,
            "entries": [{"path": i.filename, "size_bytes": i.file_size} for i in infos],
            "dex_files": [{"path": i.filename, "size_bytes": i.file_size} for i in dex],
            "react_native_bundle_present": bool(bundle),
            "bundle_size_bytes": len(bundle),
            "api_route_fragments": routes,
            "urls": urls,
            "client_string_evidence": evidence,
            "limitations": [
                "Printable-string extraction is not source-code decompilation.",
                "Route fragments do not establish HTTP methods, payload schemas, or backend availability.",
                "Server-side strategy logic may not be present in the APK.",
                "Decode AndroidManifest.xml with a dedicated Android tool for complete component and permission analysis."
            ]
        }

def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk", type=Path)
    parser.add_argument("--output", type=Path, default=Path("apk-analysis.json"))
    args = parser.parse_args()
    result = analyse(args.apk)
    args.output.write_text(json.dumps(result, indent=2), encoding="utf-8")
    print(f"Analysed {result['input']}: {len(result['entries'])} archive entries, "
          f"{len(result['dex_files'])} DEX files, {len(result['api_route_fragments'])} route fragments.")
    print(f"Wrote {args.output}")

if __name__ == "__main__":
    main()
