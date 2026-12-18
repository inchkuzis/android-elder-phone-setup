#!/usr/bin/env bash
# Builds guard.apk without Gradle: javac -> d8 -> aapt2 -> zipalign -> apksigner.
# Needs: Android SDK (build-tools 34.0.0, platforms/android-30) and JDK 17.
#   export ANDROID_HOME=/path/to/Android/Sdk   (default: Windows Android Studio location)
#   export GUARD_KS_PASS=<a password for your signing key>
set -euo pipefail
cd "$(dirname "$0")"
grep -q 'PIN = "0000"' src/am/family/guard/MainActivity.java && { echo "Set your own PIN in src/am/family/guard/MainActivity.java first"; exit 1; }
: "${GUARD_KS_PASS:?export GUARD_KS_PASS=<password for your signing key>}"
SDK="${ANDROID_HOME:-$HOME/AppData/Local/Android/Sdk}"; BT="$SDK/build-tools/34.0.0"
EXE=""; BAT=""; case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) EXE=.exe; BAT=.bat ;; esac
JH="${JAVA_HOME:-$(ls -d "/c/Program Files/Microsoft/jdk-17"* 2>/dev/null | head -1)}"; [ -n "$JH" ] && export PATH="$JH/bin:$PATH"
JAR="$SDK/platforms/android-30/android.jar"
mkdir -p out/classes out/res
javac --release 8 -classpath "$JAR" -d out/classes $(find src -name '*.java') 2>&1 | grep -v "bootstrap classpath" || true
[ -f out/classes/am/family/guard/GuardService.class ] || { echo "javac failed"; exit 1; }
"$BT/d8$BAT" --min-api 28 --lib "$JAR" --output out $(find out/classes -name '*.class')
"$BT/aapt2$EXE" compile --dir res -o out/res.zip
"$BT/aapt2$EXE" link -o out/unsigned.apk -I "$JAR" --manifest AndroidManifest.xml out/res.zip
(cd out && jar uf unsigned.apk classes.dex)
"$BT/zipalign$EXE" -f 4 out/unsigned.apk out/aligned.apk
KS=guard.keystore  # keep this file private and safe: updates to Guard must be signed with the same key
[ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -storepass "$GUARD_KS_PASS" -keypass "$GUARD_KS_PASS" -alias guard \
  -keyalg RSA -keysize 2048 -validity 20000 -dname "CN=Guard" >/dev/null
"$BT/apksigner$BAT" sign --ks "$KS" --ks-pass "pass:$GUARD_KS_PASS" --out guard.apk out/aligned.apk
"$BT/apksigner$BAT" verify guard.apk && echo "built guard.apk"
