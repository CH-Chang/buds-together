#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
TOOLS=${BUILD_TOOLS:-$ANDROID_HOME/build-tools/36.0.0}
JAR=${PLATFORM_JAR:-$ANDROID_HOME/platforms/android-36/android.jar}
export KEYSTORE_PASSWORD=${KEYSTORE_PASSWORD:-android}
rm -rf build
mkdir -p build/classes build/gen
[ -f key.jks ] || keytool -genkeypair -keystore key.jks -storepass:env KEYSTORE_PASSWORD -alias k -keyalg RSA -keysize 2048 -validity 10000 -dname CN=budstogether
"$TOOLS/aapt2" compile --dir res -o build/res.zip
"$TOOLS/aapt2" link -I "$JAR" --manifest AndroidManifest.xml --java build/gen -o build/unsigned.apk build/res.zip
find src build/gen -name '*.java' -print0 | xargs -0 javac --release 17 -nowarn -encoding UTF-8 -cp "$JAR" -d build/classes
find build/classes -name '*.class' -print0 | xargs -0 java -cp "$TOOLS/lib/d8.jar" com.android.tools.r8.D8 --release --min-api 33 --lib "$JAR" --output build
(cd build && zip -q unsigned.apk classes.dex)
"$TOOLS/zipalign" -f 4 build/unsigned.apk build/aligned.apk
"$TOOLS/apksigner" sign --ks key.jks --ks-pass env:KEYSTORE_PASSWORD --out build/BudsTogether.apk build/aligned.apk
"$TOOLS/apksigner" verify --print-certs build/BudsTogether.apk
