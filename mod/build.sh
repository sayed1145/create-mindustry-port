#!/usr/bin/env bash
# 构建「机械动力」：同一个 jar 同时支持桌面端（.class）与安卓端（classes.dex）
#
# 需要：JDK 17、Mindustry v160.5 桌面版 jar、Android build-tools 的 d8（r8.jar）、android.jar
#   MINDUSTRY_JAR=Mindustry.jar R8_JAR=r8.jar ANDROID_JAR=android.jar ./build.sh
set -euo pipefail
cd "$(dirname "$0")"
: "${MINDUSTRY_JAR:?请设置 MINDUSTRY_JAR}" "${R8_JAR:?请设置 R8_JAR}" "${ANDROID_JAR:?请设置 ANDROID_JAR}"

rm -rf build && mkdir -p build/classes build/dex build/stage
# Java 8 字节码，兼容性最好
javac -nowarn -encoding UTF-8 --release 8 -cp "$MINDUSTRY_JAR" -d build/classes src/create/*.java
(cd build/classes && jar cf ../classes.jar .)
java -cp "$R8_JAR" com.android.tools.r8.D8 --release --min-api 14 \
  --lib "$ANDROID_JAR" --classpath "$MINDUSTRY_JAR" --output build/dex build/classes.jar

cp -r build/classes/. build/dex/classes.dex mod.hjson build/stage/
cp -r assets/. build/stage/
cp LICENSE build/stage/
(cd build/stage && jar --create --no-manifest --file ../create-mindustry.jar .)
echo "完成：build/create-mindustry.jar"
