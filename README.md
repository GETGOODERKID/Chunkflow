# ChunkFlow

**A lightweight Fabric optimization project for Minecraft 1.21.11.**

ChunkFlow is being developed around one goal: reduce unnecessary rendering and client workload without changing gameplay.

## Project targets

- Minecraft Java Edition **1.21.11**
- Fabric Loader
- Java 21
- Fabric API
- Sodium is **optional** and detected at runtime.
- C2ME is not integrated with or required by ChunkFlow.

## Planned systems

- Chunk workload improvements
- Cave and hidden-geometry culling
- Configurable leaf culling
- Lighting-work optimizations
- Animation controls
- Sound workload improvements
- Renderer compatibility checks

These are development goals, not claims that every feature is already implemented. The initial commit establishes the mod project, configuration foundation, and optional Sodium detection.

## Build

Install JDK 21 and Gradle 9.2.1 or newer, then run:

```sh
gradle build
```

The remapped mod JAR will be created in `build/libs/`.

## Dependencies

Fabric Loader and Fabric API are required. Sodium and Mod Menu are optional suggestions only. ChunkFlow does not depend on C2ME.

## Status

Early development. Not yet a performance release; rendering and workload features will be added and tested incrementally.

## License

MIT. See [LICENSE](LICENSE).
