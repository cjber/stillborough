#!/usr/bin/env bash
# Remakes the gallery in docs/screenshots from a real client running the mod.
# The client runs on its own Xvfb display with the repo-local profile in run/capture,
# creates a world from a fixed seed, and photographs towns, farms, tools, loot,
# Rotten Planks, undead and an advancement where the world generator put them (see fabric/src/capture). Needs xvfb-run.
# CAPTURE_ONLY=name[,name] retakes only those shots and replaces only their images in docs/screenshots.
set -euo pipefail
cd "$(dirname "$0")/.."

run=run/capture
only="${CAPTURE_ONLY:-}"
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

env_args=(-u WAYLAND_DISPLAY -u XDG_SESSION_TYPE SDL_AUDIODRIVER=dummy ALSOFT_DRIVERS=null)
if [ -n "$only" ]; then
    env_args+=("CAPTURE_ONLY=$only")
fi
nice xvfb-run -n "$((400 + RANDOM % 400))" -a -s "-screen 0 1920x1080x24 -nolisten tcp" \
    env "${env_args[@]}" \
    ./gradlew --no-daemon --console=plain :fabric:1.21.1:runCapture

mkdir -p docs/screenshots
if [ -n "$only" ]; then
    IFS=',' read -ra requested <<< "$only"
    shots=()
    for name in "${requested[@]}"; do
        name="${name//[[:space:]]/}"
        [ -n "$name" ] || continue
        shot="$run/screenshots/$name.png"
        if [ ! -f "$shot" ]; then
            echo "capture did not produce $name.png; see $run/logs/latest.log" >&2
            exit 1
        fi
        shots+=("$shot")
    done
    if [ ${#shots[@]} -eq 0 ]; then
        echo "CAPTURE_ONLY names no shots" >&2
        exit 1
    fi
else
    shopt -s nullglob
    shots=("$run"/screenshots/*.png)
    if [ ${#shots[@]} -eq 0 ]; then
        echo "capture produced no screenshots; see $run/logs/latest.log" >&2
        exit 1
    fi
fi
cp -- "${shots[@]}" docs/screenshots/
printf 'Wrote %s\n' "${shots[@]##*/}"
