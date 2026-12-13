#!/usr/bin/env bash
# Builds the local Fire-test GeckoView AAR from a pinned, independently verified Mozilla package.
set -euo pipefail
cd "$(dirname "$0")"
here=$PWD
sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
if [[ -z "$sdk" || ! -f "$sdk/platforms/android-37.2/android.jar" ]]; then
  echo 'Set ANDROID_HOME to an SDK with platforms;android-37.2 installed.' >&2
  exit 1
fi
version=162.0.20261204170453
name=geckoview-$version
mo="https://maven.mozilla.org/maven2/org/mozilla/geckoview/geckoview/$version"
mkdir -p generated
cd generated
rm -rf -- classes
mkdir -p classes upstream
fetch() { curl --fail --silent --show-error --location "$1" --output "$2.tmp"; mv -f "$2.tmp" "$2"; }
test -f "upstream/$name.aar" || fetch "$mo/$name.aar" "upstream/$name.aar"
python3 - "upstream/$name.aar" <<'PY_CHECKSUM'
import hashlib, sys
digest = hashlib.sha256()
with open(sys.argv[1], 'rb') as aar:
    for block in iter(lambda: aar.read(1024 * 1024), b''):
        digest.update(block)
if digest.hexdigest() != '5ce783e36c790be586759716aa1813050b786710875a880bc2d3e0af4a18ee91':
    sys.exit('Mozilla AAR checksum mismatch')
PY_CHECKSUM
fetch "$mo/$name.pom" "upstream/$name.pom"
unzip -p "upstream/$name.aar" classes.jar > original-classes.jar
fetch 'https://dl.google.com/dl/android/maven2/androidx/annotation/annotation-jvm/1.11.0/annotation-jvm-1.11.0.jar' annotations.jar
fetch 'https://repo.maven.apache.org/maven2/org/jetbrains/kotlin/kotlin-stdlib/2.4.21/kotlin-stdlib-2.4.21.jar' kotlin.jar
"${JAVA_HOME:+$JAVA_HOME/bin/}javac" --release 17 -cp "original-classes.jar:$sdk/platforms/android-37.2/android.jar:annotations.jar:kotlin.jar" -d classes "$here"/mozilla/*.java
python3 "$here/prepare-geckoview.py" upstream
