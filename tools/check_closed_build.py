"""Check local closed-test artifacts after assembleDebug, assemblePlaytest and bundleRelease."""
from pathlib import Path
import re
import struct
import zipfile

ROOT = Path(__file__).resolve().parents[1]
BUILD = ROOT / "app/build"
PACKAGE = "com.akkiei.lastsecond"
SAMPLE = b"ca-app-pub-3940256099942544/5224354917"


def check(condition, message):
    if not condition:
        raise SystemExit(message)


def check_build():
    config = (BUILD / "generated/source/buildConfig/release/com/akkiei/lastsecond/BuildConfig.java").read_text()
    code = int(re.search(r"VERSION_CODE = (\d+)", config)[1])
    check(code > 10, "Expected a version newer than closed test 10")
    check('CLASSIC_BOARD_ID = ""' in config, "Review ranking disclosures before enabling leaderboards")
    check(f'APPLICATION_ID = "{PACKAGE}"' in config, "Unexpected package")
    for variant, path in [
        ("debug", "apk/debug/app-debug.apk"),
        ("playtest", "apk/playtest/app-playtest.apk"),
        ("release", "bundle/release/app-release.aab"),
    ]:
        with zipfile.ZipFile(BUILD / "outputs" / path) as archive:
            check(archive.testzip() is None, f"{variant} has corrupted entries")
            bundle = variant == "release"
            manifest = archive.read("base/manifest/AndroidManifest.xml" if bundle else "AndroidManifest.xml")
            expected = PACKAGE + (".debug" if variant == "debug" else "")
            def present(value):
                return any(value.encode(enc) in manifest for enc in ("utf8", "utf-16le"))
            check(present(expected), f"Missing {expected} in {variant}")
            check(present("com.google.android.gms.permission.AD_ID"), f"Missing AD_ID in {variant}")
            units = set()
            for entry in archive.namelist():
                if entry.endswith(".dex"):
                    units.update(re.findall(rb"ca-app-pub-\d{16}/\d+", archive.read(entry)))
            check(units == {SAMPLE}, f"Expected only the Google sample rewarded unit in {variant}")
            print(f"{variant} passed archive, manifest and test ad checks")
    assets = ROOT / "docs/store/upload"
    for name, size in [("icon.png", (512, 512)), ("feature.png", (1024, 500))]:
        data = (assets / name).read_bytes()
        check(data.startswith(b"\x89PNG") and struct.unpack(">II", data[16:24]) == size, f"Check {name}")
    shots = list((assets / "phone-screenshots").glob("*.jpg"))
    check(2 <= len(shots) <= 8, "Review phone screenshot set")
    print(f"Store graphics dimensions passed, {len(shots)} phone screenshots")


if __name__ == "__main__":
    check_build()
