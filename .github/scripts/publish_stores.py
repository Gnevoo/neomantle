#!/usr/bin/env python3
"""Uploads the jar of an existing GitHub release to Modrinth or CurseForge.

Usage: publish_stores.py <modrinth|curseforge> <jar> <changelog.md> [--dry-run]
The project and its dependencies are in .github/stores.json; the token comes from the
environment (MODRINTH_TOKEN or CURSEFORGE_TOKEN).
"""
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
            sys.exit(f"::error::Modrinth already has the version {version}")
    body, kind = multipart("data", meta, "file", jar)
    print("Modrinth version:", request(f"{MODRINTH}/version", {**auth, "Content-Type": kind}, body)["id"])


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
    wanted = conf["minecraft"] + ["Fabric", "Client", "Server", f"Java {conf['java']}"]
    if dry:
        return print(json.dumps({**meta, "changelog": f"{len(notes)} characters", "gameVersions": wanted}, indent=2))
    auth = {"X-Api-Token": os.environ["CURSEFORGE_TOKEN"]}
    # The same name exists for other things, such as Bukkit plugins: keep only the types of mods.
    slugs = re.compile(r"^(minecraft-\d.*|modloader|environment|java)$")
    types = {t["id"] for t in request(f"{CURSEFORGE}/game/version-types", auth) if slugs.match(t["slug"])}
    known = {v["name"]: v["id"] for v in request(f"{CURSEFORGE}/game/versions", auth) if v["gameVersionTypeID"] in types}
    missing = [w for w in wanted if w not in known]
    if missing:
        sys.exit(f"::error::CurseForge does not know these versions: {missing}")
    meta["gameVersions"] = [known[w] for w in wanted]
    body, kind = multipart("metadata", meta, "file", jar)
    url = f"{CURSEFORGE}/projects/{conf['curseforge']}/upload-file"
    print("CurseForge file:", request(url, {**auth, "Content-Type": kind}, body)["id"])


def main():
    store, jar, changelog = sys.argv[1:4]
    with open(os.path.join(os.path.dirname(__file__), "..", "stores.json"), encoding="utf-8") as f:
        conf = json.load(f)
    with open(changelog, encoding="utf-8") as f:
        notes = f.read().strip()
    version = re.search(r"fabric\.(.+)\.jar$", os.path.basename(jar)).group(1)
    # 0.1.0-beta.1 is a beta, 0.1.0 is a release
    conf["channel"] = next((c for c in ("alpha", "beta") if f"-{c}" in version), "release")
    {"modrinth": modrinth, "curseforge": curseforge}[store](conf, version, jar, notes, "--dry-run" in sys.argv)


if __name__ == "__main__":
    main()
