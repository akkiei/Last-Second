#!/bin/bash
# Signs the Gradle release bundle with the Play upload key. Prompts for the keystore password.
set -euo pipefail
cd "$(dirname "$0")/.."
KEYSTORE="${KEYSTORE:-$HOME/.android/last-second/upload.p12}"
UPLOAD_SHA1="${UPLOAD_SHA1:-C7:38:64:FF:E7:9F:94:73:1B:AF:57:18:1D:51:E1:26:1E:7C:43:B5}"
OUT_DIR="${OUT_DIR:-build/internal}"
SOURCE=app/build/outputs/bundle/release/app-release.aab

version=$(sed -nE 's/.*versionName = "([^"]+)".*/\1/p' app/build.gradle.kts)
code=$(sed -nE 's/.*versionCode = ([0-9]+).*/\1/p' app/build.gradle.kts)
target="$OUT_DIR/Last-Second-$version-$code.aab"
if [ -e "$target" ]; then echo "$target already exists. Move it or raise the version code." >&2; exit 1; fi

if grep -qE '^adsEnabled=true' gradle.properties && grep -qE '^adMob.*3940256099942544' gradle.properties; then
    echo "Note: this build uses Google's sample ad IDs. It is for testing only, not production."
fi
./gradlew -q :app:bundleRelease
read -rsp "Upload keystore password: " STORE_PASS; echo
export STORE_PASS
alias=$(keytool -list -v -keystore "$KEYSTORE" -storepass:env STORE_PASS | sed -n 's/^Alias name: //p' | head -1) || alias=""
if [ -z "$alias" ]; then echo "Could not read the keystore. Check the password." >&2; exit 1; fi

mkdir -p "$OUT_DIR"
partial="$target.partial"
trap 'rm -f "$partial"' EXIT
jarsigner -keystore "$KEYSTORE" -storepass:env STORE_PASS -sigalg SHA256withRSA -digestalg SHA-256 \
    -signedjar "$partial" "$SOURCE" "$alias" >/dev/null
jarsigner -verify "$partial" >/dev/null
actual=$(keytool -printcert -jarfile "$partial" | sed -n 's/^[[:space:]]*SHA1: //p' | head -1)
if [ "$actual" != "$UPLOAD_SHA1" ]; then echo "Unexpected signing certificate: $actual" >&2; exit 1; fi
mv "$partial" "$target"
echo "Signed: $target"
shasum -a 256 "$target"
