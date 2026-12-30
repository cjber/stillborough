# Stillborough

A multiloader mod for Minecraft Java Edition 1.20.1, 1.21.1, 1.21.11, 26.3, 26.4 and 26.4.1. It adds deserted towns and abandoned farms, Rotten Planks, a Machete and a Hatchet.

## Commands

- JDK 25 or newer runs Gradle (Stonecutter needs it). Tests run on JDK 17 for 1.20.1, 21 for 1.21 and 25 for 26.3, 26.4 and 26.4.1. Gradle wrapper only, one Gradle build at a time with `nice`.
- Fast compile, one cell: `nice ./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :fabric:1.21.1:classes :fabric:1.21.1:gametestClasses`.
- Run one cell at a time with `nice ./gradlew --no-daemon --configure-on-demand --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :<version>:test :<project>:build :<project>:runGameTest`. Projects are `:fabric:<version>` for every version, `:forge:1.20.1`, and `:neoforge:<version>` for 1.21.1, 1.21.11, 26.3 and 26.4.1.
- CI and release use `.github/cells.json`. Its `jar` field names the build tested on a second game version. Fabric 26.4 and 26.4.1 both run the jar from `:fabric:26.4.1`.
- Structures: edit `tools/build_structures.py` and run `uv run tools/build_structures.py`; it writes every structure template and the worldgen JSON. Never hand-edit the generated files.
- Art: `uv run tools/make_art.py` draws the item and block textures and the icon from pixel grids.
- Captures: `scripts/capture.sh` runs the dev-only `fabric/src/capture` client mod through `:fabric:1.21.1:runCapture` on Xvfb with the profile in `run/capture` and writes `docs/screenshots/`.
- Release: a signed `vX.Y.Z` tag on `main` whose version matches `mod_version` in `gradle.properties`. The release workflow builds and tests all 11 cells, verifies the 10 jars with `scripts/verify_jars.py` and publishes each jar with its Minecraft versions, loader and Java version.

## Conventions

- Store copy lives in `docs/store.md` and `docs/store.json`; the README uses the same voice. `store-drift.yml` compares this copy with the live store pages and reports any difference in the `store-drift` issue.
- Every README promise has a gametest in `src/gametest`, with thin loader wrappers in `fabric/src/gametest`, `forge/src/gametest` and `neoforge/src/gametest`.
- Shared code lives in `src/main` under Stonecutter version branches under `versions/<version>/gradle.properties`; version differences use `//?` markers and the data conversion scripts in `gradle/`.

## Standards

This repository follows `repo-standards`, `game-mod` and `minecraft-mod`.

## Waivers

None.
