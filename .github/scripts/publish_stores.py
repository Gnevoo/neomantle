#!/usr/bin/env python3
"""Uploads the jars of an existing GitHub release to Modrinth or CurseForge.

Usage: publish_stores.py <modrinth|curseforge> <folder with the jars> <changelog.md> [--dry-run] [--only=1.20.6,1.21.1]
The project, the versions of Minecraft of each jar and its dependencies are in .github/stores.json; the token comes from the
environment (MODRINTH_TOKEN or CURSEFORGE_TOKEN).
"""
import functools
import glob
import json
import os
import re
import sys
import urllib.error
import urllib.request
import uuid

AGENT = "Gnevoo release workflow"
CURSEFORGE = "https://minecraft.curseforge.com/api"
MODRINTH = "https://api.modrinth.com/v2"


def request(url, headers, body=None):
    req = urllib.request.Request(url, data=body, headers={"User-Agent": AGENT, **headers})
    try:
        with urllib.request.urlopen(req, timeout=300) as res:
            return json.load(res)
    except urllib.error.HTTPError as e:
        # The answer explains what is wrong with the upload; it never holds the token.
        sys.exit(f"::error::{url} answered HTTP {e.code}: {e.read().decode(errors='replace')[:800]}")


def multipart(name, meta, file_field, jar):
    boundary = uuid.uuid4().hex
    with open(jar, "rb") as f:
        data = f.read()
    head = (
        f'--{boundary}\r\nContent-Disposition: form-data; name="{name}"\r\n'
        f"Content-Type: application/json\r\n\r\n{json.dumps(meta)}\r\n"
        f'--{boundary}\r\nContent-Disposition: form-data; name="{file_field}"; '
        f'filename="{os.path.basename(jar)}"\r\nContent-Type: application/java-archive\r\n\r\n'
    ).encode()
    return head + data + f"\r\n--{boundary}--\r\n".encode(), f"multipart/form-data; boundary={boundary}"


def modrinth(conf, version, jar, notes, dry):
    meta = {
        "name": f"{conf['name']} {version}",
        "version_number": version,
        "changelog": notes,
        "dependencies": [
            {"project_id": d["modrinth"], "dependency_type": d["type"]} for d in conf["dependencies"]
        ],
        "game_versions": conf["minecraft"],
        "version_type": conf["channel"],
        "loaders": ["fabric"],
        "featured": False,
        "project_id": conf["modrinth"],
        "environment": conf["environment"],
        "file_parts": ["file"],
        "primary_file": "file",
    }
    if dry:
        return print(json.dumps({**meta, "changelog": f"{len(notes)} characters"}, indent=2))
    auth = {"Authorization": os.environ["MODRINTH_TOKEN"]}
    for v in request(f"{MODRINTH}/project/{conf['modrinth']}/version", auth):
        if v["version_number"] == version:
            return print(f"::warning::Modrinth already has the version {version}, it is not uploaded again")
    body, kind = multipart("data", meta, "file", jar)
    print("Modrinth version:", request(f"{MODRINTH}/version", {**auth, "Content-Type": kind}, body)["id"])


def curseforge_names(conf):
    return conf["minecraft"] + ["Fabric", "Client", "Server", f"Java {conf['java']}"]


@functools.cache
def curseforge_versions():
    """The id of each version of Minecraft, mod loader, environment and Java"""
    auth = {"X-Api-Token": os.environ["CURSEFORGE_TOKEN"]}
    # The same name exists for other things, such as Bukkit plugins: keep only the types of mods.
    slugs = re.compile(r"^(minecraft-\d.*|modloader|environment|java)$")
    types = {t["id"] for t in request(f"{CURSEFORGE}/game/version-types", auth) if slugs.match(t["slug"])}
    return {v["name"]: v["id"] for v in request(f"{CURSEFORGE}/game/versions", auth) if v["gameVersionTypeID"] in types}


def curseforge(conf, version, jar, notes, dry):
    relation = {"required": "requiredDependency", "optional": "optionalDependency"}
    meta = {
        "changelog": notes,
        "changelogType": "markdown",
        "displayName": f"{conf['name']} {version}",
        "releaseType": conf["channel"],
        "relations": {
            "projects": [{"slug": d["curseforge"], "type": relation[d["type"]]} for d in conf["dependencies"]]
        },
    }
    wanted = curseforge_names(conf)
    if dry:
        return print(json.dumps({**meta, "changelog": f"{len(notes)} characters", "gameVersions": wanted}, indent=2))
    auth = {"X-Api-Token": os.environ["CURSEFORGE_TOKEN"]}
    known = curseforge_versions()
    meta["gameVersions"] = [known[w] for w in wanted]
    body, kind = multipart("metadata", meta, "file", jar)
    url = f"{CURSEFORGE}/projects/{conf['curseforge']}/upload-file"
    print("CurseForge file:", request(url, {**auth, "Content-Type": kind}, body)["id"])


def main():
    store, folder, changelog = sys.argv[1:4]
    only = next((a[7:].split(",") for a in sys.argv[4:] if a.startswith("--only=") and a[7:]), None)
    with open(os.path.join(os.path.dirname(__file__), "..", "stores.json"), encoding="utf-8") as f:
        conf = json.load(f)
    with open(changelog, encoding="utf-8") as f:
        notes = f.read().strip()
    jars = {}
    for jar in glob.glob(os.path.join(folder, "*.jar")):
        # NeoTinkers-1.21.1-3.12.1-v42-fabric.0.1.0.jar: the version of Minecraft, and ours at the end
        minecraft, version = re.search(r"^[A-Za-z]+-([\d.]+)-.*fabric\.(.+)\.jar$", os.path.basename(jar)).groups()
        jars[minecraft] = (jar, version)
    unknown = sorted(set(jars) - set(conf["jars"])) + sorted(set(only or []) - set(jars))
    if unknown or not jars:
        sys.exit(f"::error::Jars that are not in stores.json or in the release: {unknown or 'there are none'}")
    if store == "curseforge" and "--dry-run" not in sys.argv:
        # before the first upload, as those can not be repeated
        known = curseforge_versions()
        missing = {n for m in jars for n in curseforge_names(conf["jars"][m]) if n not in known}
        if missing:
            sys.exit(f"::error::CurseForge does not know these versions: {sorted(missing)}")
    # in the order of stores.json, so that the newest Minecraft is the last upload, which stores show first
    for minecraft, extra in conf["jars"].items():
        if minecraft not in jars or only and minecraft not in only:
            continue
        jar, version = jars[minecraft]
        this = {
            **conf,
            **extra,
            # 0.1.0-beta.1 is a beta, 0.1.0 is a release
            "channel": next((c for c in ("alpha", "beta") if f"-{c}" in version), "release"),
            "dependencies": [d for d in conf["dependencies"] if d["curseforge"] not in extra.get("without", [])],
        }
        print(f"== {os.path.basename(jar)}", flush=True)
        {"modrinth": modrinth, "curseforge": curseforge}[store](this, f"{version}+{minecraft}", jar, notes, "--dry-run" in sys.argv)


if __name__ == "__main__":
    main()
