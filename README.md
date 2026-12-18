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

The settings page exposes the implemented culling toggles, distance limits, and adaptive chunk upload pacing. Settings are saved to `config/chunkflow.properties`.

Without Sodium, the core mod can load, but this Sodium-backed settings page is not available.

## Implemented renderer optimizations
- Entity occlusion culling: experimental and OFF by default. It uses visibility ray checks and can add CPU work; leave it off if you are unsure.
- Entity distance culling: skips entity render calls beyond a configurable distance cap (64–192 blocks).
- Particle distance culling: rejects particle creation beyond a configurable radius (16–128 blocks).
- Block-entity distance cap: applies a configurable maximum range to block-entity renderers that use Minecraft's default distance-check implementation. It never increases a renderer's vanilla range.
- Leaf face culling: suppresses faces between directly adjacent identical leaf blocks and reports the number of culled faces in F3.
- Chunk upload pacing: spreads already-compiled mesh uploads across frames using an FPS-derived frame-time estimate. Uploads remain on the render thread.

## Removed in alpha 0.1.5
The experimental Bura-style chunk compilation scheduler has been removed because it was not working reliably. ChunkFlow no longer intercepts, queues, reprioritizes, or reschedules chunk compilation tasks. The related settings, mixins, queue, and F3 counters have also been removed. Vanilla/Sodium chunk compilation now runs without ChunkFlow's scheduler interception.

## Experimental limitations
- Chunk upload pacing can delay chunk visuals slightly. Disable it if profiling shows a regression.
- The FPS-derived frame-time estimate is a pacing signal, not a replacement for a frame profiler. Performance results depend on the scene and other renderer mods.
- Entity occlusion uses raycasts, so on scenes with many entities its own CPU cost may outweigh the saved rendering work. Keep it disabled unless testing shows a benefit.
- ChunkFlow does not change server-side simulation or automatically alter render distance.

## Build
Use JDK 21 and run `gradle clean build`. Output is in `build/libs/`.

## Status
Early development. A successful build verifies compilation, not in-game correctness or FPS gains.
