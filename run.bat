@echo off
REM Compila y ejecuta CrediYa sin Maven en Windows (JDK 17+).
cd /d %~dp0
if exist out rmdir /s /q out
mkdir out
dir /s /b src\main\java\*.java > sources.txt
javac -encoding UTF-8 -d out -cp lib\mysql-connector-j-9.1.0.jar @sources.txt
del sources.txt
java -cp "out;lib\mysql-connector-j-9.1.0.jar" com.crediya.Main %*
