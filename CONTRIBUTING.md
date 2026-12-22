# Contributing

Run the Gradle wrapper with JDK 25 or newer, with JDK 17 and 21 also installed: tests run on 17 for 1.20.1, 21 for 1.21 and 25 for 26.4.1. The eight cells are Fabric and Forge on 1.20.1, and Fabric and NeoForge on 1.21.1, 1.21.11 and 26.4.1.

Run one cell at a time from the repository root: `./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :<version>:test :<project>:build :<project>:runGameTest`. Projects are `:fabric:<version>` for every version, `:forge:1.20.1`, and `:neoforge:<version>` for 1.21.1, 1.21.11 and 26.4.1. The installable mod is written to `<loader>/versions/<version>/build/libs/`. CI runs all eight cells.

Edit the town and farm layouts in `tools/build_structures.py`, then run `uv run tools/build_structures.py` to regenerate the structure templates and worldgen files before opening a pull request. Run `scripts/capture.sh` (needs `xvfb-run`) to remake the screenshots after a visible change. The capture client lives in the test-only `fabric/src/capture` source set.
