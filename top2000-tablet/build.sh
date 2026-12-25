#!/bin/bash
# Builds the APK with Ubuntu's own packages: aapt apksigner zipalign dalvik-exchange libandroid-23-java
# Signs with $KEYSTORE (password in $KEYPASS). Keep that key: an update needs the same one.
set -euo pipefail
cd "$(dirname "$0")"
# Resources are packed against Android 8.1: $FRAMEWORK is org.robolectric:android-all-instrumented:8.1.0-robolectric-4611349-i7 from Maven Central.
JAR=${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}
B=$(mktemp -d); trap 'rm -rf "$B"' EXIT
mkdir -p "$B/gen" "$B/cls"
aapt package -0 arsc -f -m -J "$B/gen" -M AndroidManifest.xml -S res -I "$FRAMEWORK" -F "$B/a.apk"
javac -nowarn -source 8 -target 8 -bootclasspath "$JAR" -encoding UTF-8 -d "$B/cls" $(find src "$B/gen" -name '*.java')
dalvik-exchange --dex --min-sdk-version=24 --output="$B/classes.dex" "$B/cls"
(cd "$B" && aapt add a.apk classes.dex >/dev/null)
zipalign -f 4 "$B/a.apk" "$B/b.apk"
apksigner sign --ks "$KEYSTORE" --ks-pass env:KEYPASS --min-sdk-version 24 --out Top2000Nu.apk "$B/b.apk"
rm -f Top2000Nu.apk.idsig
apksigner verify --min-sdk-version 24 Top2000Nu.apk && echo "OK $(stat -c %s Top2000Nu.apk) bytes"
