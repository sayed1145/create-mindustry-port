#!/usr/bin/env bash
# 在虚拟显示器中启动真实客户端录帧。用法：test/film.sh 输出目录 [stills]
set -euo pipefail
cd "$(dirname "$0")/.."
OUT=$(realpath -m "$1"); W=$PWD/build/film; rm -rf $W "$OUT"; mkdir -p $W/classes $W/data/Mindustry/mods "$OUT"
javac -nowarn -encoding UTF-8 --release 8 -cp "$MINDUSTRY_JAR:build/classes" -d $W/classes test/DemoFilm.java
printf 'name: "zzfilm"\nmain: "cfilm.DemoFilm"\nversion: "1"\nminGameVersion: "160"\njava: true\ndependencies: ["create"]\n' > $W/classes/mod.hjson
(cd $W/classes && jar cf $W/data/Mindustry/mods/zzfilm.jar .)
cp build/create-mindustry.jar $W/data/Mindustry/mods/
EXTRA=""; [ "${2:-}" = stills ] && EXTRA="-Dfilm.only=1"
cd $W
XDG_DATA_HOME=$W/data ALSOFT_DRIVERS=null xvfb-run -a -s "-screen 0 1280x720x24" \
  bash -c '(sleep 6; xdotool mousemove 112 288) & exec "$0" "$@"' timeout 1500 java -Xmx900m -Dfile.encoding=UTF-8 -Duser.language=zh -Duser.country=CN -Dfilm.out="$OUT" $EXTRA -jar "$MINDUSTRY_JAR"
