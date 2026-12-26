#!/usr/bin/env python3
"""Static APK inventory and curated route-presence checks; no APK modification."""
from __future__ import annotations
import argparse
import json
import re
import zipfile
from pathlib import Path

URL_RE = re.compile(rb"https?://[^\x00\s\"'<>]{6,220}")
PRINTABLE_RE = re.compile(rb"[\x20-\x7e]{4,}")
KNOWN_ROUTES = (
    "/api/account-info/live-cache", "/api/account-switch/state", "/api/alert-preferences",
    "/api/bot/start", "/api/bot/stop", "/api/bot/emergency-stop", "/api/bot-config",
    "/api/bot-configs", "/api/bot-limits", "/api/bot/create", "/api/mobile/bot",
    "/api/currency-pairs/available", "/api/mt5-accounts", "/api/mt5/switch-mode",
    "/api/mobile/oanda/account", "/api/mobile/oanda/account-summary",
    "/api/mobile/oanda/bot-state", "/api/mobile/oanda/switch-environment",
    "/api/mobile/oanda/enroll", "/api/positions", "/api/trades_closed",
    "/api/position-manager/close-position", "/api/position-manager/status",
    "/api/position-manager/live-cache", "/api/mobile/economic-events",
    "/api/news/events", "/api/news/blackout/all", "/api/news/realtime-blackout-status",
    "/api/subscription/current", "/api/subscription/entitlements",
    "/api/subscription/trial-status", "/api/subscription/payment-method",
    "/api/subscription/stripe-invoices", "/api/notification-settings",
    "/api/mobile/notifications/seen", "/api/mobile/register-device",
    "/api/mobile/unregister-device", "/api/mobile/check-consent",
    "/api/mobile/accept-consent", "/api/mobile/verify-email-code",
    "/api/mobile/resend-verify-code", "/api/mobile/forgot-password",
    "/api/mobile/reset-password", "/api/profile/request-deletion",
    "/api/profile/cancel-deletion", "/api/mobile/biometric-login",
    "/api/mobile/biometric-token", "/api/trading-permission/status",
    "/api/trading-permission/request", "/api/referral", "/api/stats",
    "/api/mobile/iap/google/validate", "/api/mobile/iap/apple/validate",
    "/api/mobile/bug-report", "/api/mobile/countries"
)

def analyse(apk: Path) -> dict:
    with zipfile.ZipFile(apk) as archive:
        infos = archive.infolist()
        names = set(archive.namelist())
        bundle = archive.read("assets/index.android.bundle") if "assets/index.android.bundle" in names else b""
        routes = sorted(route for route in KNOWN_ROUTES if route.encode("ascii") in bundle)
        urls = sorted({x.decode("utf-8", "replace") for x in URL_RE.findall(bundle)})
        strings = [x.decode("utf-8", "replace") for x in PRINTABLE_RE.findall(bundle)]
        keywords = ("OANDA", "MT5", "AITradingBot", "Create & Edit Bot", "PAYASYO", "MARKET", "HISTORY")
        evidence = sorted({s for s in strings if any(k.lower() in s.lower() for k in keywords)})
        dex = [i for i in infos if re.fullmatch(r"classes(?:\d+)?\.dex", i.filename)]
        return {
            "input": apk.name,
            "apk_size_bytes": apk.stat().st_size,
            "entries": [{"path": i.filename, "size_bytes": i.file_size} for i in infos],
            "dex_files": [{"path": i.filename, "size_bytes": i.file_size} for i in dex],
            "react_native_bundle_present": bool(bundle),
            "bundle_size_bytes": len(bundle),
            "api_route_candidates_found": routes,
            "urls": urls,
            "client_string_evidence": evidence,
            "limitations": [
                "Route list is a curated presence check, not exhaustive discovery.",
                "Route presence does not establish HTTP methods, payload schemas, or backend availability.",
                "Printable-string extraction is not source-code decompilation.",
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
          f"{len(result['dex_files'])} DEX files, {len(result['api_route_candidates_found'])} known route candidates found.")
    print(f"Wrote {args.output}")

if __name__ == "__main__":
    main()
