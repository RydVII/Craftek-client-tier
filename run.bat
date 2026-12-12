@echo off
REM Kompilasi + jalankan tanpa IDE (butuh JDK 17+). Cara utama: buka di VS Code lalu Run App.java
cd /d %~dp0
if exist bin rmdir /s /q bin
mkdir bin
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -cp "lib/*" -d bin @sources.txt
del sources.txt
java -cp "bin;lib/*" App
