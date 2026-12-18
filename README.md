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
- Leaf face culling: suppresses faces between directly adjacent identical leaf blocks and reports the number of culled faces in F3.
- Chunk compilation pacing: queues chunk render tasks, prioritizes nearby/prioritized sections, and dynamically adjusts per-tick dispatch limits using smoothed FPS, camera movement, and the vanilla compile backlog. It is limited to singleplayer and does not change render distance.
- Chunk upload pacing: spreads queued mesh uploads across frames using a frame-time budget.

## Experimental limitations
- The compile scheduler and upload pacing need in-game profiling. F3 reports ChunkFlow's deferred queue, vanilla scheduled tasks, task flow, frame estimate, camera speed, and upload backlog so the behavior can be checked directly.
- The FPS-derived frame-time estimate is a pacing signal, not a replacement for a frame profiler. Performance results depend on the scene and other renderer mods.
- Entity occlusion uses raycasts, so on scenes with many entities its own CPU cost may outweigh the saved rendering work. Disable it if profiling shows a regression.
- ChunkFlow does not change server-side simulation, does not automatically alter render distance, and does not require C2ME.

## Build
Use JDK 21 and run `gradle clean build`. Output is in `build/libs/`.

## Status
Early development. A successful build verifies compilation, not in-game correctness or FPS gains.
