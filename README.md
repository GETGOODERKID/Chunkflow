# ChunkFlow

Client-side Fabric performance mod for Minecraft 1.21.11.

## Compatibility
- Minecraft Java 1.21.11
- Fabric Loader and Fabric API
- Java 21
- Sodium is optional for loading the core mod. When Sodium 0.8.0+ is installed, ChunkFlow registers its settings through Sodium's official Config API.
- No C2ME integration or dependency.

## Settings
With Sodium installed, open Options > Video Settings and select the ChunkFlow page in Sodium's options interface. ChunkFlow uses Sodium's public `sodium:config_api_user` entrypoint rather than injecting a button into Sodium's screen.

The settings page is organized into Entity rendering, Block entities, and Particles groups. It exposes the implemented culling toggles and distance limits. Settings are saved to `config/chunkflow.properties`.

The page is registered through Sodium's API, so it is designed to coexist with Sodium's own options and frontends such as Reese's Sodium Options. Reese's is an alternative presentation for Sodium's options UI, not a required dependency. Iris and Sodium Extra are examples of other mods using Sodium's config entrypoint for their own video settings; ChunkFlow uses the same supported integration point.

Without Sodium, the core mod can load, but this Sodium-backed settings page is not available.

## Implemented renderer optimizations
- Entity occlusion culling: caches three block-ray visibility samples per entity and skips entities fully hidden behind collision geometry. The refresh interval is configurable (1–20 ticks).
- Entity distance culling: skips entity render calls beyond a configurable distance cap (64–192 blocks).
- Particle distance culling: rejects particle creation beyond a configurable radius (16–128 blocks).
- Block-entity distance cap: applies a configurable maximum range to block-entity renderers that use Minecraft's default distance-check implementation. It never increases a renderer's vanilla range.

## Not yet implemented
- Complete leaf/foliage face culling. This needs renderer-aware handling of translucent leaves and must not blindly hide faces between different leaf states.
- Chunk rebuild scheduling and chunk upload budgeting. These need careful integration with vanilla's chunk builder and optional Sodium internals; no fake worker-limit toggle is exposed.
- Lighting-engine changes, animation controls, and sound culling. These can change world behavior or cause missed audio/visual updates if implemented as superficial global switches.
- Deep Sodium renderer integration. The current Sodium integration is for the configuration UI only; rendering hooks remain standalone.

The current culling hooks are experimental and need in-game profiling. Entity occlusion uses raycasts, so on scenes with many entities its own CPU cost may outweigh the saved rendering work. Disable it if profiling shows a regression. ChunkFlow does not change server-side simulation and does not require C2ME.

## Build
Use JDK 21 and run `gradle clean build`. Output is in `build/libs/`.

## Status
Early development. A successful build verifies compilation, not in-game correctness or FPS gains.
