package dev.chunkflow;

import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Registers ChunkFlow settings through Sodium's public Config API.
 * Sodium calls this entrypoint only when its config API is available.
 */
public final class ChunkFlowSodiumConfig implements ConfigEntryPoint {
    private static final Identifier ENTITY_OCCLUSION = Identifier.of("chunkflow", "entity_occlusion_culling");
    private static final Identifier ENTITY_DISTANCE = Identifier.of("chunkflow", "entity_distance_culling");
    private static final Identifier ENTITY_RANGE = Identifier.of("chunkflow", "entity_max_distance");
    private static final Identifier BLOCK_ENTITY_DISTANCE = Identifier.of("chunkflow", "block_entity_distance_culling");
    private static final Identifier BLOCK_ENTITY_RANGE = Identifier.of("chunkflow", "block_entity_max_distance");
    private static final Identifier PARTICLE_DISTANCE = Identifier.of("chunkflow", "particle_distance_culling");
    private static final Identifier PARTICLE_RANGE = Identifier.of("chunkflow", "particle_max_distance");

    private static final Runnable SAVE = ChunkFlowConfig::save;

    @Override
    public void registerConfigLate(ConfigBuilder builder) {
        builder.registerOwnModOptions()
                .addPage(builder.createOptionPage()
                        .setName(Text.literal("Performance"))
                        .addOptionGroup(builder.createOptionGroup()
                                .setName(Text.literal("Entity rendering"))
                                .addOption(builder.createBooleanOption(ENTITY_OCCLUSION)
                                        .setName(Text.literal("Entity occlusion culling"))
                                        .setTooltip(Text.literal("Skip entities hidden from view. May cost CPU; test its impact on your system."))
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.entityOcclusionCulling = value,
                                                () -> ChunkFlowConfig.entityOcclusionCulling)
                                        .setDefaultValue(true))
                                .addOption(builder.createBooleanOption(ENTITY_DISTANCE)
                                        .setName(Text.literal("Entity distance culling"))
                                        .setTooltip(Text.literal("Skip rendering entities beyond the configured distance."))
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.entityDistanceCulling = value,
                                                () -> ChunkFlowConfig.entityDistanceCulling)
                                        .setDefaultValue(true))
                                .addOption(builder.createIntegerOption(ENTITY_RANGE)
                                        .setName(Text.literal("Entity render distance cap"))
                                        .setTooltip(Text.literal("Maximum distance for entity rendering, in blocks."))
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.entityMaxDistance = value,
                                                () -> ChunkFlowConfig.entityMaxDistance)
                                        .setRange(64, 192, 16)
                                        .setValueFormatter(value -> Text.literal(value + " blocks"))
                                        .setDefaultValue(128)))
                        .addOptionGroup(builder.createOptionGroup()
                                .setName(Text.literal("Block entities"))
                                .addOption(builder.createBooleanOption(BLOCK_ENTITY_DISTANCE)
                                        .setName(Text.literal("Block entity distance culling"))
                                        .setTooltip(Text.literal("Skip rendering block entities beyond the configured distance."))
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.blockEntityDistanceCulling = value,
                                                () -> ChunkFlowConfig.blockEntityDistanceCulling)
                                        .setDefaultValue(true))
                                .addOption(builder.createIntegerOption(BLOCK_ENTITY_RANGE)
                                        .setName(Text.literal("Block entity render distance cap"))
                                        .setTooltip(Text.literal("Maximum distance for block entity rendering, in blocks."))
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.blockEntityMaxDistance = value,
                                                () -> ChunkFlowConfig.blockEntityMaxDistance)
                                        .setRange(16, 128, 16)
                                        .setValueFormatter(value -> Text.literal(value + " blocks"))
                                        .setDefaultValue(48)))
                        .addOptionGroup(builder.createOptionGroup()
                                .setName(Text.literal("Chunk pipeline"))
                                .addOption(builder.createBooleanOption(Identifier.of("chunkflow", "adaptive_chunk_uploads"))
                                        .setName(Text.literal("Adaptive chunk uploads"))
                                        .setTooltip(Text.literal("Spreads chunk mesh uploads across frames when FPS is low."))
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.adaptiveChunkUploads = value,
                                                () -> ChunkFlowConfig.adaptiveChunkUploads)
                                        .setDefaultValue(true)))
                        .addOptionGroup(builder.createOptionGroup()
                                .setName(Text.literal("Particles"))
                                .addOption(builder.createBooleanOption(PARTICLE_DISTANCE)
                                        .setName(Text.literal("Particle distance culling"))
                                        .setTooltip(Text.literal("Skip particles beyond the configured distance."))
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.particleDistanceCulling = value,
                                                () -> ChunkFlowConfig.particleDistanceCulling)
                                        .setDefaultValue(true))
                                .addOption(builder.createIntegerOption(PARTICLE_RANGE)
                                        .setName(Text.literal("Particle render distance cap"))
                                        .setTooltip(Text.literal("Maximum distance for particles, in blocks."))
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.particleMaxDistance = value,
                                                () -> ChunkFlowConfig.particleMaxDistance)
                                        .setRange(16, 128, 16)
                                        .setValueFormatter(value -> Text.literal(value + " blocks"))
                                        .setDefaultValue(64))));
    }
}
