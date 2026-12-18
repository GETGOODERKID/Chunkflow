package dev.chunkflow;

import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.option.OptionImpact;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Registers ChunkFlow settings through Sodium's public Config API.
 */
public final class ChunkFlowSodiumConfig implements ConfigEntryPoint {
    private static final Identifier ENTITY_OCCLUSION = id("entity_occlusion_culling");
    private static final Identifier LEAF_FACE_CULLING = id("leaf_face_culling");
    private static final Identifier ENTITY_DISTANCE = id("entity_distance_culling");
    private static final Identifier ENTITY_RANGE = id("entity_max_distance");
    private static final Identifier BLOCK_ENTITY_DISTANCE = id("block_entity_distance_culling");
    private static final Identifier BLOCK_ENTITY_RANGE = id("block_entity_max_distance");
    private static final Identifier PARTICLE_DISTANCE = id("particle_distance_culling");
    private static final Identifier PARTICLE_RANGE = id("particle_max_distance");
    private static final Identifier ADAPTIVE_CHUNK_UPLOADS = id("adaptive_chunk_uploads");
    private static final Identifier ADAPTIVE_CHUNK_COMPILATION = id("adaptive_chunk_compilation");

    private static final Runnable SAVE = ChunkFlowConfig::save;

    private static Identifier id(String path) {
        return Identifier.of("chunkflow", path);
    }

    @Override
    public void registerConfigLate(ConfigBuilder builder) {
        builder.registerOwnModOptions()
                .addPage(builder.createOptionPage()
                        .setName(Text.literal("Performance"))
                        .addOptionGroup(builder.createOptionGroup()
                                .setName(Text.literal("Entity rendering"))
                                .addOption(builder.createBooleanOption(ENTITY_OCCLUSION)
                                        .setName(Text.literal("Entity occlusion culling"))
                                        .setTooltip(Text.literal(
                                                "Hides entities only when solid blocks obstruct every sampled sight line. Render-only: AI, ticking, and despawn behavior remain unchanged. Performance impact varies by scene and hardware; these checks can add CPU work, so keep this off if you're unsure."))
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.entityOcclusionCulling = value,
                                                () -> ChunkFlowConfig.entityOcclusionCulling)
                                        .setDefaultValue(false))
                                .addOption(builder.createBooleanOption(ENTITY_DISTANCE)
                                        .setName(Text.literal("Entity distance culling"))
                                        .setTooltip(Text.literal(
                                                "Skips drawing entities beyond the selected range. It does not unload or despawn them."))
                                        .setImpact(OptionImpact.LOW)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.entityDistanceCulling = value,
                                                () -> ChunkFlowConfig.entityDistanceCulling)
                                        .setDefaultValue(true))
                                .addOption(builder.createIntegerOption(ENTITY_RANGE)
                                        .setName(Text.literal("Entity render distance cap"))
                                        .setTooltip(Text.literal(
                                                "Maximum distance at which entities are drawn. This does not change Minecraft's chunk render distance."))
                                        .setImpact(OptionImpact.LOW)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.entityMaxDistance = value,
                                                () -> ChunkFlowConfig.entityMaxDistance)
                                        .setRange(64, 192, 16)
                                        .setValueFormatter(value -> Text.literal(value + " blocks"))
                                        .setDefaultValue(128)))
                        .addOptionGroup(builder.createOptionGroup()
                                .setName(Text.literal("Chunk rendering"))
                                .addOption(builder.createBooleanOption(ADAPTIVE_CHUNK_COMPILATION)
                                        .setName(Text.literal("Adaptive chunk compilation"))
                                        .setTooltip(Text.literal(
                                                "Queues chunk mesh rebuild tasks and schedules nearby or important sections first, spreading task submissions across client ticks when the frame rate is under load. Singleplayer only. It does not change chunk loading, render distance, blocks, or world simulation."))
                                        .setImpact(OptionImpact.MEDIUM)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.adaptiveChunkCompilation = value,
                                                () -> ChunkFlowConfig.adaptiveChunkCompilation)
                                        .setDefaultValue(true))
                                .addOption(builder.createBooleanOption(ADAPTIVE_CHUNK_UPLOADS)
                                        .setName(Text.literal("Adaptive chunk upload pacing"))
                                        .setTooltip(Text.literal(
                                                "Spreads compiled chunk mesh uploads across frames using an FPS-based budget to reduce upload spikes. It can delay chunk visuals slightly, but never changes render distance, chunk loading, blocks, or world simulation."))
                                        .setImpact(OptionImpact.MEDIUM)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.adaptiveChunkUploads = value,
                                                () -> ChunkFlowConfig.adaptiveChunkUploads)
                                        .setDefaultValue(true)))
                        .addOptionGroup(builder.createOptionGroup()
                                .setName(Text.literal("Block entities"))
                                .addOption(builder.createBooleanOption(BLOCK_ENTITY_DISTANCE)
                                        .setName(Text.literal("Block entity distance culling"))
                                        .setTooltip(Text.literal(
                                                "Skips drawing distant chests, signs, and other block entities. It does not remove or change them."))
                                        .setImpact(OptionImpact.LOW)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.blockEntityDistanceCulling = value,
                                                () -> ChunkFlowConfig.blockEntityDistanceCulling)
                                        .setDefaultValue(true))
                                .addOption(builder.createIntegerOption(BLOCK_ENTITY_RANGE)
                                        .setName(Text.literal("Block entity render distance cap"))
                                        .setTooltip(Text.literal(
                                                "Maximum distance for drawing block entities. This does not change chunk render distance."))
                                        .setImpact(OptionImpact.LOW)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.blockEntityMaxDistance = value,
                                                () -> ChunkFlowConfig.blockEntityMaxDistance)
                                        .setRange(16, 128, 16)
                                        .setValueFormatter(value -> Text.literal(value + " blocks"))
                                        .setDefaultValue(48)))
                        .addOptionGroup(builder.createOptionGroup()
                                .setName(Text.literal("Leaves"))
                                .addOption(builder.createBooleanOption(LEAF_FACE_CULLING)
                                        .setName(Text.literal("Leaf face culling"))
                                        .setTooltip(Text.literal(
                                                "Smart Leaves-style culling: skips shared internal faces between adjacent leaves. Block behavior and transparency are unchanged."))
                                        .setImpact(OptionImpact.LOW)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.leafFaceCulling = value,
                                                () -> ChunkFlowConfig.leafFaceCulling)
                                        .setDefaultValue(true)))
                        .addOptionGroup(builder.createOptionGroup()
                                .setName(Text.literal("Particles"))
                                .addOption(builder.createBooleanOption(PARTICLE_DISTANCE)
                                        .setName(Text.literal("Particle distance culling"))
                                        .setTooltip(Text.literal(
                                                "Skips creating distant visual particles on this client. Particles are visual effects only; world simulation is unchanged."))
                                        .setImpact(OptionImpact.LOW)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.particleDistanceCulling = value,
                                                () -> ChunkFlowConfig.particleDistanceCulling)
                                        .setDefaultValue(true))
                                .addOption(builder.createIntegerOption(PARTICLE_RANGE)
                                        .setName(Text.literal("Particle render distance cap"))
                                        .setTooltip(Text.literal(
                                                "Maximum distance at which visual particles are created."))
                                        .setImpact(OptionImpact.LOW)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.particleMaxDistance = value,
                                                () -> ChunkFlowConfig.particleMaxDistance)
                                        .setRange(16, 128, 16)
                                        .setValueFormatter(value -> Text.literal(value + " blocks"))
                                        .setDefaultValue(64))));
    }
}
