# ChunkFlow

**A lightweight client-side Fabric optimization mod for Minecraft 1.21.11.**

ChunkFlow aims to reduce unnecessary rendering and client workload while keeping gameplay behavior configurable.

## Compatibility

- Minecraft Java Edition **1.21.11**
- Fabric Loader and Fabric API
- Java 21
- Sodium is optional; it is detected without linking Sodium classes.
- No C2ME integration or dependency.

## Implemented

### Reversible performance preset — press O

The preset saves the current values, then changes:
- Clouds: Off
- Entity shadows: Off
- Biome blend radius: 0
- Particles: Minimal

Press **O** again to restore the values captured when the preset was enabled.

### Reduced particles — press P

Changes the vanilla particle setting to Minimal and restores the previous value when toggled off.

Both keys can be rebound in Options → Controls → Key Binds → ChunkFlow.

## Planned advanced systems

- Chunk rebuild scheduling and workload reduction
- Cave / occluded geometry culling
- Configurable leaf rendering and culling
- Lighting update optimizations
- Animation controls
- Sound engine workload optimizations
- Optional Sodium-specific renderer hooks

These require dedicated renderer and engine integration. They are not represented as implemented until their code is present and tested. ChunkFlow will not silently alter world simulation or depend on C2ME.

## Build

Use JDK 21 and run:

```sh
gradle build
```

Output: `build/libs/`.

## Status

Early development. The reversible vanilla-settings optimizations are implemented; deeper renderer and engine optimizations remain in development.
