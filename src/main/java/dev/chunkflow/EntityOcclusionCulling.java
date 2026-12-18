package dev.chunkflow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Conservative entity occlusion checks. An entity is hidden only when every
 * sample point on its bounding box is blocked by world collision geometry.
 */
public final class EntityOcclusionCulling {
    private record Entry(boolean visible, long tick, Vec3d camera, Vec3d target) {
    }

    private static final Map<UUID, Entry> CACHE = new HashMap<>();
    private static ClientWorld lastWorld;
    private static long lastPrune;

    private EntityOcclusionCulling() {
    }

    public static boolean shouldRender(Entity entity) {
        if (!ChunkFlowConfig.entityOcclusionCulling) return true;

        MinecraftClient client = MinecraftClient.getInstance();
        ClientWorld world = client.world;
        if (world == null || client.player == null || entity == client.player) return true;

        if (lastWorld != world) {
            CACHE.clear();
            lastWorld = world;
            lastPrune = world.getTime();
        }

        Vec3d camera = client.gameRenderer.getCamera().getCameraPos();
        Box box = entity.getBoundingBox();
        Vec3d target = new Vec3d(
                (box.minX + box.maxX) * 0.5,
                (box.minY + box.maxY) * 0.5,
                (box.minZ + box.maxZ) * 0.5
        );

        // Keep occlusion testing active throughout the configured entity range.
        // The previous hard-coded 64-block cutoff meant entities between 64 and
        // the entity render cap were never checked for walls/ceilings at all.
        double occlusionRange = ChunkFlowConfig.entityDistanceCulling
                ? ChunkFlowConfig.entityMaxDistance
                : 128.0;
        if (camera.squaredDistanceTo(target) > occlusionRange * occlusionRange) return true;

        long now = world.getTime();
        Entry cached = CACHE.get(entity.getUuid());
        if (cached != null
                && now - cached.tick() < 2
                && cached.camera().squaredDistanceTo(camera) < 0.25
                && cached.target().squaredDistanceTo(target) < 0.25) {
            return cached.visible();
        }

        ChunkFlowStats.entityOcclusionTested();

        double insetX = Math.min(0.05, Math.max(0.0, (box.maxX - box.minX) * 0.2));
        double insetY = Math.min(0.05, Math.max(0.0, (box.maxY - box.minY) * 0.2));
        double insetZ = Math.min(0.05, Math.max(0.0, (box.maxZ - box.minZ) * 0.2));

        double minX = box.minX + insetX;
        double maxX = box.maxX - insetX;
        double minY = box.minY + insetY;
        double maxY = box.maxY - insetY;
        double minZ = box.minZ + insetZ;
        double maxZ = box.maxZ - insetZ;

        // Any clear sample means some part of the entity can be seen.
        boolean visible = clear(world, camera, new Vec3d(target.x, minY + (maxY - minY) * 0.5, target.z), entity)
                || clear(world, camera, new Vec3d(target.x, maxY, target.z), entity)
                || clear(world, camera, new Vec3d(target.x, minY, target.z), entity)
                || clear(world, camera, new Vec3d(minX, target.y, target.z), entity)
                || clear(world, camera, new Vec3d(maxX, target.y, target.z), entity)
                || clear(world, camera, new Vec3d(target.x, target.y, minZ), entity)
                || clear(world, camera, new Vec3d(target.x, target.y, maxZ), entity);

        CACHE.put(entity.getUuid(), new Entry(visible, now, camera, target));

        if (now - lastPrune >= 40) {
            Iterator<Entry> iterator = CACHE.values().iterator();
            while (iterator.hasNext()) {
                if (now - iterator.next().tick() > 40) iterator.remove();
            }
            lastPrune = now;
        }

        return visible;
    }

    private static boolean clear(ClientWorld world, Vec3d from, Vec3d to, Entity entity) {
        return world.raycast(new RaycastContext(
                from, to,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                entity
        )).getType() == HitResult.Type.MISS;
    }
}
