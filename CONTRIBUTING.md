# Contributing

Run the Gradle wrapper with JDK 25 or newer. Tests use Java 17 for 1.20.1, Java 21 for 1.21.1 and 1.21.11, and Java 25 for 26.3, 26.4 and 26.4.1.

Run one cell at a time from the repository root.

```sh
nice ./gradlew --no-daemon --configure-on-demand --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :<version>:test :<project>:build :<project>:runGameTest
```

Projects are `:fabric:<version>` for every version, `:forge:1.20.1`, and `:neoforge:<version>` for 1.21.1, 1.21.11, 26.3 and 26.4.1. CI tests 11 combinations and produces 10 installable jars under `<loader>/versions/<version>/build/libs/`. Fabric 26.4 and 26.4.1 share the jar from `fabric/versions/26.4.1/build/libs/`.

Edit the town and farm layouts in `tools/build_structures.py`, then run `uv run tools/build_structures.py` to regenerate the structure templates and worldgen files before opening a pull request. Run `scripts/capture.sh` (needs `xvfb-run`) to remake the screenshots after a visible change. The capture client lives in the test-only `fabric/src/capture` source set.
