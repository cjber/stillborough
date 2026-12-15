# Contributing

Use a Java 21 JDK. From the repository root, run `./gradlew build`. The installable mod is written to `build/libs/stillborough-1.0.0.jar`. Run `./gradlew runGametest` for the headless server tests or `./gradlew runClient` to explore a development world.

Edit the city and farm layouts in `tools/build_structures.py`, then run `uv run tools/build_structures.py` to regenerate the two structure templates before opening a pull request.
