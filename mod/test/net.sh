#!/usr/bin/env bash
# 联机一致性测试：无头服务端 + 虚拟显示器中的桌面客户端
set -euo pipefail
cd "$(dirname "$0")/.."
W=$PWD/build/net; rm -rf $W; mkdir -p $W/s $W/c $W/server/config/mods $W/data/Mindustry/mods
javac -nowarn -encoding UTF-8 --release 8 -cp "$SERVER_JAR:build/classes" -d $W/s test/NetServerTest.java
javac -nowarn -encoding UTF-8 --release 8 -cp "$MINDUSTRY_JAR:build/classes" -d $W/c test/NetClientTest.java
printf 'name: "netserver"\nmain: "cnet.NetServerTest"\nversion: "1"\nminGameVersion: "160"\njava: true\nhidden: true\ndependencies: ["create"]\n' > $W/s/plugin.hjson
printf 'name: "netclient"\nmain: "cnetc.NetClientTest"\nversion: "1"\nminGameVersion: "160"\njava: true\nhidden: true\ndependencies: ["create"]\n' > $W/c/mod.hjson
(cd $W/s && jar cf ../server/config/mods/netserver.jar .)
(cd $W/c && jar cf ../data/Mindustry/mods/netclient.jar .)
cp build/create-mindustry.jar $W/server/config/mods/
cp build/create-mindustry.jar $W/data/Mindustry/mods/
(cd $W/server && timeout 150 java -Dfile.encoding=UTF-8 -jar "$SERVER_JAR" < <(sleep 140) > ../server.log 2>&1) &
sleep 8
(cd $W && XDG_DATA_HOME=$W/data ALSOFT_DRIVERS=null timeout 110 xvfb-run -a -s "-screen 0 1280x720x24" \
  java -Xmx700m -Dfile.encoding=UTF-8 -jar "$MINDUSTRY_JAR" > client.log 2>&1) || true
sleep 3
grep -h "\[NET\]" $W/server.log $W/client.log
