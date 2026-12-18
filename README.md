# ChunkFlow

Client-side Fabric performance mod for Minecraft 1.21.11.

## Compatibility
- Minecraft Java 1.21.11
- Fabric Loader and Fabric API
- Java 21
- Sodium is optional; no Sodium classes are linked.
- No C2ME integration or dependency.

## Settings
Open Options > Video Settings > ChunkFlow.

## Implemented renderer optimizations
- Entity occlusion culling: caches three block-ray visibility samples per entity and skips entities fully hidden behind collision geometry. Checks are rate-limited and old cache entries are pruned.
- Entity distance culling: skips entity render calls beyond a configurable distance cap.
- Particle distance culling: rejects particle creation beyond a configurable radius, avoiding creation and later ticking/rendering of distant particles.
- Block-entity distance cap: applies a configurable maximum range to block-entity renderers that use Minecraft's default distance-check implementation. It never increases a renderer's vanilla range.

## Planned
- Broader coverage for block-entity renderers with custom distance checks.
- Leaf/foliage face culling with safe translucent-block handling.
- Chunk rebuild scheduling and lighting profiling/optimizations.
- Animation and sound workload options.
- Optional Sodium renderer integration after compatibility testing.

These features are not marked implemented until their hooks exist and are tested. ChunkFlow does not alter world simulation and does not require C2ME.

## Build
Use JDK 21 and run gradle build. Output is in build/libs/.

## Status
Early development. Renderer hooks are experimental and need in-game testing.
