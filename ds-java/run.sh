#!/bin/sh
# IRON GYM - Data Structures (Mac / Linux)
cd "$(dirname "$0")" || exit 1
CONFIG=../iron_gym/config.php
[ -f "$CONFIG" ] || [ ! -f /Applications/XAMPP/htdocs/iron_gym/config.php ] || CONFIG=/Applications/XAMPP/htdocs/iron_gym/config.php
if command -v javac >/dev/null 2>&1; then
  mkdir -p out
  javac -encoding UTF-8 -d out -cp "lib/*" $(find src -name "*.java") || exit 1
fi
java -Dfile.encoding=UTF-8 -cp "out:lib/*" gym.Main --config "$CONFIG"
