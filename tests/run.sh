#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -d "$out" app/src/main/java/com/prismled/control/Engine.java tests/EngineTest.java
java -cp "$out" com.prismled.control.EngineTest