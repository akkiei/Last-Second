#!/bin/bash
# Wait for the selected hardware over USB or wireless debugging. Read-only checks.
set -euo pipefail
hardware=${1:?Pass the hardware serial from adb devices}
[[ "$hardware" =~ ^[[:alnum:]]+$ && "$hardware" != emulator* ]] || exit 2
while :; do
    serial=$(adb devices | awk -v id="$hardware" '$2=="device" && ($1==id || index($1,"adb-" id "-")==1) {print $1; exit}')
    if [[ -n "$serial" ]] && [[ $(adb -s "$serial" shell getprop ro.serialno | tr -d '\r') == "$hardware" ]]; then
        break
    fi
    sleep 15
done
device() { adb -s "$serial" "$@"; }
echo "Connected at $(date)"
device shell getprop ro.product.model
device shell wm size
device shell wm density
for package in com.akkiei.lastsecond com.akkiei.lastsecond.debug; do
    device shell pm list packages -i "$package" | awk -v pkg="package:$package" '$1==pkg'
    device shell dumpsys package "$package" | awk '/versionCode=|versionName=/ {print}'
done
if command -v osascript >/dev/null; then
    osascript -e 'display notification "Phone connected. Device checks are ready." with title "Last Second"'
fi
