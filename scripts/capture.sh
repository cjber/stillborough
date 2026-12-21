#!/usr/bin/env bash
# Remakes the gallery in docs/screenshots from a real client running the mod.
# The client runs on its own Xvfb display with the repo-local profile in run/capture,
# creates a world from a fixed seed, and photographs towns, farms, tools, loot,
# Rotten Planks, undead and an advancement where the world generator put them (see fabric/src/capture). Needs xvfb-run.
set -euo pipefail
cd "$(dirname "$0")/.."

run=run/capture
mkdir -p "$run"
rm -rf "$run/saves/capture" "$run/screenshots"
cat > "$run/options.txt" <<'EOF'
version:3955
onboardAccessibility:false
skipMultiplayerWarning:true
joinedFirstServer:true
tutorialStep:none
pauseOnLostFocus:false
renderDistance:16
simulationDistance:8
graphicsMode:1
renderClouds:"false"
fov:0.0
gamma:1.0
guiScale:4
entityShadows:true
soundCategory_master:0.0
narrator:0
EOF

nice xvfb-run -n "$((400 + RANDOM % 400))" -a -s "-screen 0 1920x1080x24" ./gradlew --console=plain :fabric:1.21.1:runCapture

mkdir -p docs/screenshots
shopt -s nullglob
shots=("$run"/screenshots/*.png)
if [ ${#shots[@]} -eq 0 ]; then
    echo "capture produced no screenshots; see $run/logs/latest.log" >&2
    exit 1
fi
cp "${shots[@]}" docs/screenshots/
printf 'Wrote %s\n' "${shots[@]##*/}"
