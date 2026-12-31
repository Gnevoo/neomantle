# Neo Mantle for Fabric

Native **Fabric** port of [Neo Mantle](https://github.com/vancevoj/neomantle), the NeoForge version of **Mantle** by SlimeKnights, for **Minecraft 1.16.5, 1.17.1 and 1.18 to 26.4.1**. It is a library **required by [Neo Tinkers' for Fabric](https://github.com/Gnevoo/neotinkers/tree/fabric/1.21.1)**; on its own it adds no blocks or items.

**This is an unofficial fork.** All original work is by SlimeKnights, and the port to 1.21.1 it is based on is by vancevoj. Neither of them made, endorses or supports this version: please report its problems [here](../../issues), not to them.

**[Download](../../releases).** It needs Fabric Loader 0.18.4 or newer and [Fabric API](https://modrinth.com/mod/fabric-api) 0.116.2 or newer on Minecraft 1.21 and 1.21.1, 0.169.4 or newer on 26.4 and 26.4.1, 0.170.0 or newer on 26.3, 0.161.2 or newer on 26.2, 0.145.1 or newer on 26.1, 26.1.1 and 26.1.2, 0.140.0 or newer on 1.21.11, 0.134.1 or newer on 1.21.9 and 1.21.10, 0.128.2 or newer on 1.21.6, 1.21.7 and 1.21.8, 0.119.5 or newer on 1.21.5, 0.111.0 or newer on 1.21.4, 0.100.0 or newer on 1.20.5 and 1.20.6, 0.91.1 or newer on 1.20.3 and 1.20.4, 0.90.7 or newer on 1.20.2, 0.83.0 or newer on 1.19.4, 1.20 and 1.20.1, or the last one made for your version on 1.16.5, 1.17.1, 1.18, 1.18.1, 1.18.2, 1.19, 1.19.1, 1.19.2, 1.19.3, 1.21.2 and 1.21.3. On Minecraft 1.21 use the Fabric API file for 1.21.1, and on 1.20.5 the one for 1.20.6: each works on both. Minecraft 1.16.5 also needs Java 16 or newer: the launcher gives it Java 8, so choose another one in the settings of the installation.

## Building

Run `./gradlew :1.21.1:build`. The mod is left in `versions/1.21.1/build/libs`. For the other versions of Minecraft see [docs/MULTIVERSION.md](docs/MULTIVERSION.md) (in Spanish).

## Credits and thanks

- **[SlimeKnights](https://github.com/SlimeKnights)**, the authors of [Mantle](https://github.com/SlimeKnights/Mantle): mDiyo, boni, KnightMiner, progwml6 and everyone who has contributed to it over the years. The mod, its art and its ideas are theirs. Thank you for one of the best mods Minecraft has had.
- **[vancevoj](https://github.com/vancevoj)**, author of [Neo Mantle](https://github.com/vancevoj/neomantle), who brought it to Minecraft 1.21.1 on NeoForge. This port starts from that work and would not exist without it. Thank you.

## License

Neo Mantle is a port of [Mantle](https://github.com/SlimeKnights/Mantle) by SlimeKnights and is released under the same MIT License as the original. See [LICENSE](LICENSE) for the full text.

Copyright (c) 2022 SlimeKnights\
Copyright (c) 2026 vancevoj / Neo Mantle
