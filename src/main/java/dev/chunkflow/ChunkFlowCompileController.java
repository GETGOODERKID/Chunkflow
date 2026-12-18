package dev.chunkflow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

/**
 * Frame-time and movement feedback for chunk render task admission.
 * It only paces renderer work; it never changes render distance or simulation.
 */
public final class ChunkFlowCompileController {
    private static final double NEAR_RADIUS_SQ = 48.0 * 48.0;
    private static final int MAX_SCHEDULE_ATTEMPTS = 64;

    private static volatile double cameraX;
    private static volatile double cameraY;
    private static volatile double cameraZ;

    private static Vec3d previousCamera;
    private static long previousSampleNanos;
    private static double cameraSpeedBlocksPerSecond;
    private static double averageFrameMs = 16.7;
    private static int spikeTicks;
    private static int budgetPerTick = 24;
    private static int dynamicQueueCap = 256;
    private static long schedulingBudgetNanos = 600_000L;
    private static long tickStartNanos;
    private static int dispatchedThisTick;
    private static boolean active;

    private ChunkFlowCompileController() {}

    public static void beginTick(MinecraftClient client) {
        long now = System.nanoTime();
        int fps = client.getCurrentFps();
        if (fps > 0) {
            double frameMs = 1000.0 / Math.max(1, fps);
            averageFrameMs = averageFrameMs * 0.85 + frameMs * 0.15;
            if (frameMs >= 18.0) spikeTicks = 4;
            else if (spikeTicks > 0) spikeTicks--;
        }

        if (client.world != null) {
            Vec3d camera = client.gameRenderer.getCamera().getCameraPos();
            cameraX = camera.x;
            cameraY = camera.y;
            cameraZ = camera.z;

            if (previousCamera != null && previousSampleNanos > 0L) {
                double dx = camera.x - previousCamera.x;
                double dy = camera.y - previousCamera.y;
                double dz = camera.z - previousCamera.z;
                double seconds = Math.max(0.001, (now - previousSampleNanos) / 1_000_000_000.0);
                cameraSpeedBlocksPerSecond = Math.sqrt(dx * dx + dy * dy + dz * dz) / seconds;
            } else {
                cameraSpeedBlocksPerSecond = 0.0;
            }
            previousCamera = camera;
            previousSampleNanos = now;
        } else {
            previousCamera = null;
            previousSampleNanos = 0L;
            cameraSpeedBlocksPerSecond = 0.0;
        }

        active = client.isInSingleplayer() && client.world != null;
        int baseBudget;
        if (averageFrameMs <= 8.5) baseBudget = 48;
        else if (averageFrameMs <= 11.5) baseBudget = 40;
        else if (averageFrameMs <= 16.7) baseBudget = 32;
        else if (averageFrameMs <= 22.0) baseBudget = 20;
        else baseBudget = 12;

        double movementFactor = cameraSpeedBlocksPerSecond >= 60.0 ? 0.65
                : cameraSpeedBlocksPerSecond >= 30.0 ? 0.80 : 1.0;
        double spikeFactor = spikeTicks > 0 ? 0.55 : 1.0;
        budgetPerTick = Math.max(6, (int) (baseBudget * movementFactor * spikeFactor));

        dynamicQueueCap = averageFrameMs >= 22.0 ? 128
                : averageFrameMs >= 16.7 ? 192 : 256;
        if (cameraSpeedBlocksPerSecond >= 60.0) {
            dynamicQueueCap = Math.max(96, dynamicQueueCap - 32);
        }

        schedulingBudgetNanos = spikeTicks > 0 ? 300_000L
                : averageFrameMs <= 11.5 ? 900_000L : 600_000L;
        tickStartNanos = now;
        dispatchedThisTick = 0;
    }

    public static boolean canDispatch(ChunkBuilderTaskView taskView) {
        return active && dispatchedThisTick < budgetPerTick
                && taskView.scheduledTasks() < dynamicQueueCap
                && System.nanoTime() - tickStartNanos < schedulingBudgetNanos;
    }

    public static boolean canDispatch(int vanillaScheduledTasks) {
        return active && dispatchedThisTick < budgetPerTick
                && vanillaScheduledTasks < dynamicQueueCap
                && System.nanoTime() - tickStartNanos < schedulingBudgetNanos;
    }

    public static void onDispatched() {
        dispatchedThisTick++;
    }

    public static double distanceSquared(double x, double y, double z) {
        double dx = x + 8.0 - cameraX;
        double dy = y + 8.0 - cameraY;
        double dz = z + 8.0 - cameraZ;
        return dx * dx + dy * dy + dz * dz;
    }

    public static int getBudgetPerTick() { return budgetPerTick; }
    public static int getDynamicQueueCap() { return dynamicQueueCap; }
    public static int getDispatchedThisTick() { return dispatchedThisTick; }
    public static double getAverageFrameMs() { return averageFrameMs; }
    public static double getCameraSpeedBlocksPerSecond() { return cameraSpeedBlocksPerSecond; }
    public static long getSchedulingBudgetNanos() { return schedulingBudgetNanos; }
    public static boolean isActive() { return active; }
    public static boolean isSpikeActive() { return spikeTicks > 0; }

    /** Small interface keeps the scheduler controller independent of task types. */
    public interface ChunkBuilderTaskView {
        int scheduledTasks();
    }
}
