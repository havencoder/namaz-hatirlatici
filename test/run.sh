#!/bin/sh
# Hatırlatma kurallarını bilgisayarda test eder (Android gerekmez).
set -e
cd "$(dirname "$0")/.."
out=$(mktemp -d)
javac -encoding UTF-8 -d "$out" app/src/main/java/com/namaz/hatirlatici/Rules.java test/RulesTest.java
java -cp "$out" RulesTest
