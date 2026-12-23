#!/bin/sh
# IDE 付属の Java だけでビルドする。使い方: ./build.sh → dist/keystroke-hud.zip
set -eu
cd "$(dirname "$0")"
APP="${IDEA_APP:-$HOME/Applications/IntelliJ IDEA.app}/Contents"
JAVA="$APP/jbr/Contents/Home/bin"
rm -rf build dist; mkdir -p build/classes build/keystroke-hud/lib dist
CP=$(find "$APP/lib" -name '*.jar' | tr '\n' ':')
"$JAVA/javac" -encoding UTF-8 -proc:none -cp "$CP" -d build/classes src/hud/*.java
cp -R resources/META-INF build/classes/
(cd build/classes && zip -qr ../keystroke-hud/lib/keystroke-hud.jar .)
(cd build && zip -qr ../dist/keystroke-hud.zip keystroke-hud)
unzip -l dist/keystroke-hud.zip
