# SlashBlade: Refabricated — Fabric 26.3 port

Unofficial Fabric port of SlashBlade: Resharped, updated from the original 26.1 branch to Minecraft 26.3.

- Original author: Sh1roCu (https://github.com/Sh1roCu/SlashBlade-Refabricated), MIT License
- 26.3 port: etouy (fork of the 26.1 branch)
- Minecraft 26.3, Fabric Loader 0.20.1, Fabric API 0.170.0+26.3, Java 25

## Requirements

- Minecraft 26.3
- Fabric API
- Forge Config API Port 26.3.x (required)
- Optional: PlayerAnimationLibrary 1.3.1+mc.26.x (mod id `player_animation_library`), JEI

Cardinal Components API is bundled inside the mod JAR. Patchouli integration is not included in this port.

## Compatibility

- Twilight Forest: Re26 (26.3.x-Fabric) — compatible, entity drop entries use the `twilightforest` entity IDs.
- Iris 1.12.x (optional, compile-only compatibility).

## Status

Experimental port. Builds and starts on 26.3 (dedicated server + development client), rendering-heavy features were migrated to the 26.3 RenderPearl/RenderSetup APIs on a best-effort basis and need in-game verification.

## Build

```
gradle build
```
