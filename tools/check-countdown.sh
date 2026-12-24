#!/bin/bash
# Sample a four-second window in round 1 on a portrait Pixel 9 emulator.
set -euo pipefail
serial=${1:?Usage: tools/check-countdown.sh emulator-5554}
[[ $serial =~ ^emulator-[0-9]+$ ]] || { echo "Expected an emulator serial" >&2; exit 1; }
device() { adb -s "$serial" "$@"; }
package=com.akashshukla.lastsecond
[[ $(device shell wm size) == "Physical size: 1080x2424" ]] || { echo "Expected Pixel 9 at native size" >&2; exit 1; }
device install -r app/build/outputs/apk/playtest/app-playtest.apk
for trial in 1 2 3; do
    device shell am start -W -S -n "$package/.MainActivity" >/dev/null
    sleep 1
    device shell dumpsys activity activities | grep -E 'mResumedActivity|topResumedActivity' | grep -F "$package/.MainActivity" >/dev/null
    device shell input tap 540 1790
    sleep 1.2
    device shell dumpsys gfxinfo "$package" reset >/dev/null
    sleep 4
    report=$(device shell dumpsys gfxinfo "$package")
    echo "Trial $trial"
    grep -E '^Total frames|^Janky frames:|^[0-9]+th percentile' <<<"$report"
    frames=$(awk '/^Total frames rendered:/ {print $4}' <<<"$report")
    (( frames > 0 )) || { echo "No countdown frames captured" >&2; exit 1; }
done
