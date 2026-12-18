# ChunkFlow

**A lightweight Fabric optimization mod for Minecraft 1.21.11.**

ChunkFlow is being developed to reduce unnecessary client workload while keeping gameplay behavior intact and features independently configurable.

## Compatibility

- Minecraft Java Edition **1.21.11**
- Fabric Loader
- Java 21
- Fabric API
- Sodium is **optional** and detected at runtime.
- C2ME is not integrated with or required by ChunkFlow.

## Implemented

### Reduced Particles toggle

Press **P** (rebindable in Options → Controls → Key Binds → ChunkFlow) to switch Minecraft's particle setting to **Minimal**. Press it again to restore the particle setting you had before enabling the feature.

This uses Minecraft's existing particle option and does not add a Sodium or C2ME dependency.

## Planned systems

- Chunk workload improvements
- Cave and hidden-geometry culling
- Configurable leaf culling
- Lighting-work optimizations
- Animation controls
- Sound workload improvements
- Renderer compatibility checks

These are development goals, not claims that they are already implemented. Each feature will be added and tested incrementally.

## Build

Install JDK 21 and Gradle, then run:

```sh
gradle build
```

The distributable remapped JAR is created in `build/libs/`.

## Dependencies

Fabric Loader and Fabric API are required. Sodium is an optional detected mod. C2ME is neither required nor integrated.

## Status

Early development. The reduced-particles toggle is the first implemented feature; renderer and chunk systems are still in progress.

## License

MIT. See [LICENSE](LICENSE).
