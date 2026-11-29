"""Builds companion.json for a release: one entry per jar in the dist/ folder.

File name: phase-companion-<loader>-<code line>-<mod version>.jar. The code line is the
adapter folder (<loader>/<code line>); one jar serves every game version listed in that
folder's gradle.properties as minecraft_versions (for example 1.21,1.21.1).
Phase reads this manifest and installs the mod for the host by the host's game version,
checking the size and BLAKE3.

A jar may also serve another loader: manifest_also in gradle.properties lists
<loader>:<game version> pairs (forge/1.20.1 has neoforge:1.20.1, because NeoForge for 1.20.1 is
a fork of Forge 47 and loads Forge mods). Each such loader gets its own entry with the same file.
"""
import json
import re
import sys
from pathlib import Path

import blake3

ROOT = Path(__file__).resolve().parent.parent


LOADERS = ("fabric", "forge", "neoforge")


def properties(loader: str, line: str) -> tuple[Path, dict[str, str]]:
    path = ROOT / loader / line / "gradle.properties"
    props = {}
    for raw in path.read_text(encoding="utf-8").splitlines():
        key, sep, value = raw.partition("=")
        if sep and not raw.lstrip().startswith("#"):
            props[key.strip()] = value.strip()
    return path, props


def game_versions(loader: str, line: str) -> list[str]:
    """Game versions of one adapter: minecraft_versions, or just the code line."""
    path, props = properties(loader, line)
    versions = [v.strip() for v in props.get("minecraft_versions", line).split(",") if v.strip()]
    if line not in versions:
        sys.exit(f"{path}: minecraft_versions must include {line}")
    return versions


def also_serves(loader: str, line: str) -> dict[str, list[str]]:
    """Other loaders this jar serves (manifest_also), with their game versions."""
    path, props = properties(loader, line)
    extra: dict[str, list[str]] = {}
    for pair in filter(None, (p.strip() for p in props.get("manifest_also", "").split(","))):
        other, _, mc = pair.partition(":")
        if other not in LOADERS or other == loader or not mc:
            sys.exit(f"{path}: manifest_also needs <loader>:<game version> of another loader, got {pair!r}")
        extra.setdefault(other, []).append(mc)
    return extra


repo, tag, dist = sys.argv[1], sys.argv[2], Path(sys.argv[3])
pattern = re.compile(r"^phase-companion-(fabric|forge|neoforge)-(.+)-(\d+\.\d+\.\d+)\.jar$")
mods = []
for jar in sorted(dist.glob("*.jar")):
    match = pattern.match(jar.name)
    if not match:
        sys.exit(f"unexpected file name: {jar.name}")
    loader, line, version = match.groups()
    data = jar.read_bytes()
    file = {
        "version": version,
        "file": jar.name,
        "url": f"https://github.com/{repo}/releases/download/{tag}/{jar.name}",
        "size": len(data),
        "blake3": blake3.blake3(data).hexdigest(),
    }
    mods.append({"loader": loader, "mc": game_versions(loader, line), **file})
    for other, versions in also_serves(loader, line).items():
        mods.append({"loader": other, "mc": versions, **file})
(dist / "companion.json").write_text(
    json.dumps({"schema": 1, "mods": mods}, indent=2, ensure_ascii=False) + "\n",
    encoding="utf-8",
)
print(f"companion.json: {len(mods)} entries for {len({m['file'] for m in mods})} jar(s)")
