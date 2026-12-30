"""Check that each release jar declares exactly the Minecraft versions that ran its tests."""

import json
import os
import tomllib
from pathlib import Path
from zipfile import ZipFile


def verify(jar, loader, version, games):
    with ZipFile(jar) as archive:
        if loader == "fabric":
            metadata = json.loads(archive.read("fabric.mod.json"))
            actual_version = metadata["version"]
            minecraft = metadata["depends"]["minecraft"]
            actual_games = [minecraft] if isinstance(minecraft, str) else minecraft
        else:
            name = {"forge": "mods.toml", "neoforge": "neoforge.mods.toml"}[loader]
            metadata = tomllib.loads(archive.read("META-INF/" + name).decode())
            mod = next(m for m in metadata["mods"] if m["modId"] == "stillborough")
            actual_version = mod["version"]
            deps = metadata["dependencies"]["stillborough"]
            minecraft = next(d for d in deps if d["modId"] == "minecraft")
            actual_games = [minecraft["versionRange"]]
            games = [f"[{game}]" for game in games]
        if actual_version != version or sorted(actual_games) != sorted(games):
            raise SystemExit(f"{jar} declares {actual_version} for {actual_games}, expected {version} for {games}")
        print(f"Verified {jar.name} for {', '.join(actual_games)}")


def main():
    dist = Path("dist")
    jars = {}
    for cell in json.loads(Path(".github/cells.json").read_text()):
        mc = cell["minecraft"]
        loader = cell["loader"]
        version = os.environ["VERSION"] + "+" + cell.get("jar", mc)
        jars.setdefault((loader, version), []).append(mc)
    count = len(list(dist.glob("*.jar")))
    if count != len(jars):
        raise SystemExit(f"Expected {len(jars)} jars, found {count}")
    for (loader, version), games in jars.items():
        verify(dist / f"stillborough-{loader}-{version}.jar", loader, version, games)


if __name__ == "__main__":
    main()
