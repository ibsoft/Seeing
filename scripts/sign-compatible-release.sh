#!/usr/bin/env bash
set -euo pipefail
# Deliberately retain Seeing's original Android debug certificate for update compatibility.
# This produces a non-debuggable release APK, not a Google Play eligible signature.
cd "$(dirname "$0")/.."
sdk_dir="${ANDROID_HOME:-/home/ioannisb/Android/Sdk}"
build_tools="$sdk_dir/build-tools/37.0.0"
key_file="${SEEING_EXISTING_KEYSTORE:-/home/ioannisb/.android/debug.keystore}"
output_apk="release/Seeing-1.0.4-release.apk"
"$build_tools/zipalign" -f -p 4 app/build/outputs/apk/release/app-release-unsigned.apk app/build/outputs/apk/release/app-release-aligned.apk
"$build_tools/apksigner" sign --ks "$key_file" --ks-key-alias androiddebugkey --ks-pass pass:android --key-pass pass:android --out "$output_apk" app/build/outputs/apk/release/app-release-aligned.apk
"$build_tools/apksigner" verify --verbose --print-certs "$output_apk"
"$build_tools/zipalign" -c -p 4 "$output_apk"
