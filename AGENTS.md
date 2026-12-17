# Stillborough

A Fabric mod for Minecraft 1.21.1 that adds deserted towns and abandoned farms, Rotten Planks, a Machete and a Hatchet.

## Commands

- Java 21; Gradle wrapper only, one Gradle build at a time with `nice`.
- Gate: `./gradlew build runGametest` (checkstyle, `-Werror` compile, JUnit, jar, server gametests).
- Structures: edit `tools/build_structures.py` and run `uv run tools/build_structures.py`; it writes every structure template and the worldgen JSON. Never hand-edit the generated files.
- Art: `uv run tools/make_art.py` draws the item and block textures and the icon from pixel grids.
- Captures: `scripts/capture.sh` runs the dev-only `src/capture` client mod on Xvfb with the profile in `run/capture` and writes `docs/screenshots/`.
- Release: a signed `vX.Y.Z` tag on `main` whose version matches `gradle.properties`.

## Conventions

- Store copy lives in `docs/store.md` and `docs/store.json`; the README uses the same voice. `store-drift.yml` compares this copy with the live store pages and reports any difference in the `store-drift` issue.
- Every README promise has a gametest in `src/gametest`.

## Standards

This repository follows `repo-standards`, `game-mod` and `minecraft-mod`.

## Waivers

None.
