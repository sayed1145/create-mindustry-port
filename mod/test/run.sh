#!/usr/bin/env bash
# 用官方无头服务端运行冒烟测试。需要 MINDUSTRY_JAR 与 SERVER_JAR
set -euo pipefail
cd "$(dirname "$0")/.."
W=build/test; rm -rf $W; mkdir -p $W/classes $W/run/config/mods
javac -nowarn -encoding UTF-8 --release 8 -cp "$SERVER_JAR:build/classes" -d $W/classes test/SmokeTest.java
printf 'name: "smoketest"\nmain: "ctest.SmokeTest"\nversion: "1"\nminGameVersion: "160"\njava: true\ndependencies: ["create"]\n' > $W/classes/plugin.hjson
(cd $W/classes && jar cf ../run/config/mods/smoketest.jar .)
cp build/create-mindustry.jar $W/run/config/mods/
cd $W/run && timeout 120 java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -jar "$SERVER_JAR" < <(sleep 110)
