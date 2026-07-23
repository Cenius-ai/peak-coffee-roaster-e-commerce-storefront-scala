#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

echo "=== Peak Coffee Roasters — Install ==="
echo ""

# 1. Compile the Play application (this also resolves all dependencies)
echo "--- Compiling Play application (this may take a few minutes) ---"
sbt -Dsbt.log.noformat=true -batch compile

echo ""
echo "=== Install complete ==="
echo "Run the app:  sbt -Dsbt.log.noformat=true run"
echo "Then open:    http://localhost:9000"
echo ""
echo "Demo: no login required — guest shopping only."
echo "Test card for mock checkout: 4242 4242 4242 4242"
