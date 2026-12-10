#!/usr/bin/env bash
# Compila y ejecuta CrediYa sin Maven (solo requiere JDK 17+).
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir -p out
javac -encoding UTF-8 -d out -cp lib/mysql-connector-j-9.1.0.jar $(find src/main/java -name "*.java")
java -cp "out:lib/mysql-connector-j-9.1.0.jar" com.crediya.Main "$@"
