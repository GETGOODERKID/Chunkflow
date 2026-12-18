# ChunkFlow

Client-side Fabric performance mod for Minecraft 1.21.11.

## Compatibility
- Minecraft Java 1.21.11
- Fabric Loader and Fabric API
- Java 21
- Sodium is optional; ChunkFlow does not link against Sodium classes.
- No C2ME integration or dependency.

## Settings
Open Options > Video Settings > ChunkFlow. The compact panel contains individual controls; it does not replace Minecraft's or Sodium's Video Settings screen.

## Implemented renderer optimizations
- Entity occlusion culling: caches three block-ray visibility samples per entity and skips entities fully hidden behind collision geometry. The refresh interval is configurable (1–20 ticks).
- Entity distance culling: skips entity render calls beyond a configurable distance cap (64–192 blocks).
- Particle distance culling: rejects particle creation beyond a configurable radius (16–128 blocks).
- Block-entity distance cap: applies a configurable maximum range to block-entity renderers that use Minecraft's default distance-check implementation. It never increases a renderer's vanilla range.

## Not yet implemented
- Complete leaf/foliage face culling. This needs renderer-aware handling of translucent leaves and must not blindly hide faces between different leaf states.
- Chunk rebuild scheduling and chunk upload budgeting. These need careful integration with vanilla's chunk builder and optional Sodium internals; no fake worker-limit toggle is exposed.
- Lighting-engine changes, animation controls, and sound culling. These can change world behavior or cause missed audio/visual updates if implemented as superficial global switches.
- Full Sodium renderer integration. Sodium is currently detected only; all existing hooks are standalone.

The current culling hooks are experimental and need in-game profiling. Entity occlusion uses raycasts, so on scenes with many entities its own CPU cost may outweigh the saved rendering work. Disable it if profiling shows a regression. ChunkFlow does not change server-side simulation and does not require C2ME.

## Build
Use JDK 21 and run gradle build. Output is in build/libs/.

## Status
Early development. A successful CI build verifies compilation, not in-game correctness or FPS gains.
