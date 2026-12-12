#!/usr/bin/env bash
# Kompilasi + jalankan tanpa IDE (butuh JDK 17+). Cara utama: buka di VS Code lalu Run App.java
set -e
cd "$(dirname "$0")"
rm -rf bin && mkdir -p bin
javac -encoding UTF-8 -cp "lib/*" -d bin $(find src -name "*.java")
java -cp "bin:lib/*" App
