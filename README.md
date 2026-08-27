# ProtectionSticks

An OP-only Paper plugin. Gives you two items to protect/unprotect areas of your server.

## What it does

- **Protection Stick** — left-click a block to set corner 1, right-click another block to set corner 2. That cuboid becomes a **protected area**.
- **Unprotection Stick** — same click pattern, but any protected area(s) overlapping your selection get removed.
- Inside a protected area, regular (non-OP) players:
  - **Cannot** break blocks or place blocks.
  - **Can** harvest fully-grown crops (wheat, carrots, potatoes, etc.).
  - **Can** kill/attack animals.
  - **Can** open chests, barrels, furnaces, and other containers (never restricted).
  - **Cannot** damage other players (PvP is blocked) inside a protected area.
  - Explosions (TNT, creepers) will not destroy blocks inside a protected area.
- **OPs bypass every restriction**, everywhere.
- Only OPs can obtain or use the sticks — anyone else who somehow gets one has it do nothing.

Regions are saved to `plugins/ProtectionSticks/regions.yml` and persist across restarts.

## Commands (OP only)

| Command | Effect |
|---|---|
| `/protectionstick` | Gives you the Protection Stick |
| `/unprotectionstick` | Gives you the Unprotection Stick |
| `/listprotections` | Lists all protected areas |

## Building

You need Java 17+ and Maven installed.

```bash
cd protectionsticks
mvn clean package
```

The built plugin will be at `target/ProtectionSticks.jar`. Drop that into your server's `plugins/` folder and restart.

**Note on Paper API version:** `pom.xml` targets `1.20.4-R0.1-SNAPSHOT`. If your server runs a different Minecraft version, change the `<version>` under the `paper-api` dependency in `pom.xml` to match (check https://repo.papermc.io for available versions), then rebuild.

## Notes / things I assumed

- A "corner" is whatever block you click — the region is the cuboid box between your two clicked blocks (inclusive).
- I added PvP-blocking and explosion-proofing inside protected areas since the plugin is meant as "spawn protection" — if you don't want either of those, let me know and I'll strip them out.
- Region names are auto-generated (`protection-1`, `protection-2`, ...). I can add custom naming if you want it.
