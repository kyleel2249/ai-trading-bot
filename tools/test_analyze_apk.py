import tempfile
import unittest
import zipfile
from pathlib import Path
from analyze_apk import analyse

class ApkAnalysisTest(unittest.TestCase):
    def test_extracts_routes_from_concatenated_bundle_strings(self):
        with tempfile.TemporaryDirectory() as tmp:
            apk = Path(tmp) / "sample.apk"
            with zipfile.ZipFile(apk, "w") as z:
                z.writestr("assets/index.android.bundle",
                           b"prefix /api/bot/start/api/alert-preferencesClearAllinkText "
                           b"https://autotraderbot.ai/privacy suffix")
                z.writestr("classes.dex", b"fake dex")
                z.writestr("classes2.dex", b"fake dex 2")
            result = analyse(apk)
            self.assertIn("/api/bot/start", result["api_route_fragments"])
            self.assertIn("/api/alert-preferences", result["api_route_fragments"])
            self.assertIn("https://autotraderbot.ai/privacy", result["urls"])
            self.assertEqual(2, len(result["dex_files"]))

if __name__ == "__main__":
    unittest.main()
