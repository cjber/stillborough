# Contributing

Use a Java 21 JDK. From the repository root, run `./gradlew build`. The installable mod is written to `build/libs/`. Run `./gradlew runGametest` for the headless server tests or `./gradlew runClient` to explore a development world.

Edit the town and farm layouts in `tools/build_structures.py`, then run `uv run tools/build_structures.py` to regenerate the structure templates and worldgen files before opening a pull request. Run `scripts/capture.sh` (needs `xvfb-run`) to remake the screenshots after a visible change.
