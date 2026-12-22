#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
output=$(mktemp -d)
trap 'rm -rf "$output"' EXIT
javac -encoding UTF-8 -d "$output" app/src/main/java/com/mineempire/game/gameplay/Mine.java app/src/main/java/com/mineempire/game/gameplay/Goals.java app/src/main/java/com/mineempire/game/gameplay/Shop.java app/src/main/java/com/mineempire/game/gameplay/Daily.java app/src/main/java/com/mineempire/game/payments/BazaarCatalog.java app/src/main/java/com/mineempire/game/ads/AdPolicy.java tests/AdPolicyTest.java tests/MineTest.java app/src/main/java/com/mineempire/game/gameplay/MiningFloor.java tests/MiningFloorTest.java
java -cp "$output" MineTest

java -cp "$output" AdPolicyTest

java -cp "$output" MiningFloorTest
