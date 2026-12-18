package dev.chunkflow;

import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.option.OptionImpact;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Registers ChunkFlow settings through Sodium's public Config API.
 * Impact labels are supplied by Sodium itself through OptionImpact.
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
    private static final Identifier ADAPTIVE_UPLOADS = id("adaptive_chunk_uploads");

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
                                                "Visual-only: hides an entity only when the sampled sight lines are blocked by solid blocks. It never changes entity AI, despawn timers, or world data. Experimental; may miss some occlusion and adds CPU raycasts."))
                                        .setImpact(OptionImpact.HIGH)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.entityOcclusionCulling = value,
                                                () -> ChunkFlowConfig.entityOcclusionCulling)
                                        .setDefaultValue(false))
                                .addOption(builder.createBooleanOption(ENTITY_DISTANCE)
                                        .setName(Text.literal("Entity distance culling"))
                                        .setTooltip(Text.literal(
                                                "Visual-only render limit. It does not despawn, unload, or change entities; mobs and players beyond the limit are simply not drawn. Disabled by default to preserve the normal view distance."))
                                        .setImpact(OptionImpact.LOW)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.entityDistanceCulling = value,
                                                () -> ChunkFlowConfig.entityDistanceCulling)
                                        .setDefaultValue(false))
                                .addOption(builder.createIntegerOption(ENTITY_RANGE)
                                        .setName(Text.literal("Entity render distance cap"))
                                        .setTooltip(Text.literal(
                                                "Sets the maximum distance at which entities are rendered. Lower values can reduce rendering work but make entities disappear closer to the player."))
                                        .setImpact(OptionImpact.LOW)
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
                                        .setTooltip(Text.literal(
                                                "Visual-only render limit for chests, signs, machines, and other block entities. It does not remove or change them; they are only hidden from view beyond the limit. Disabled by default."))
                                        .setImpact(OptionImpact.LOW)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.blockEntityDistanceCulling = value,
                                                () -> ChunkFlowConfig.blockEntityDistanceCulling)
                                        .setDefaultValue(false))
                                .addOption(builder.createIntegerOption(BLOCK_ENTITY_RANGE)
                                        .setName(Text.literal("Block entity render distance cap"))
                                        .setTooltip(Text.literal(
                                                "Sets how far away block entities can render. Lower values reduce distant block-entity rendering, with the trade-off that signs, chests, and machines disappear sooner."))
                                        .setImpact(OptionImpact.LOW)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.blockEntityMaxDistance = value,
                                                () -> ChunkFlowConfig.blockEntityMaxDistance)
                                        .setRange(16, 128, 16)
                                        .setValueFormatter(value -> Text.literal(value + " blocks"))
                                        .setDefaultValue(48)))
                        .addOptionGroup(builder.createOptionGroup()
                                .setName(Text.literal("Chunk pipeline"))
                                .addOption(builder.createBooleanOption(ADAPTIVE_UPLOADS)
                                        .setName(Text.literal("Adaptive chunk uploads"))
                                        .setTooltip(Text.literal(
                                                "Limits how many completed chunk meshes are uploaded in a frame. This is intended to smooth upload-related frame spikes; strict pacing can make newly loaded chunks appear more slowly."))
                                        .setImpact(OptionImpact.MEDIUM)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.adaptiveChunkUploads = value,
                                                () -> ChunkFlowConfig.adaptiveChunkUploads)
                                        .setDefaultValue(false)))
                        .addOptionGroup(builder.createOptionGroup()
                                .setName(Text.literal("Leaves"))
                                .addOption(builder.createBooleanOption(LEAF_FACE_CULLING)
                                        .setName(Text.literal("Leaf face culling"))
                                        .setTooltip(Text.literal(
                                                "Removes hidden internal faces where two leaf blocks touch. This can reduce leaf geometry and overdraw in dense trees. Only affects rendering; block behavior and transparency stay unchanged."))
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
                                                "Prevents distant particle effects from being created on this client. This does not change gameplay, but distant visual effects will be missing. Disabled by default."))
                                        .setImpact(OptionImpact.LOW)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.particleDistanceCulling = value,
                                                () -> ChunkFlowConfig.particleDistanceCulling)
                                        .setDefaultValue(false))
                                .addOption(builder.createIntegerOption(PARTICLE_RANGE)
                                        .setName(Text.literal("Particle render distance cap"))
                                        .setTooltip(Text.literal(
                                                "Sets the maximum distance at which particles can be created. Lower values remove more distant effects."))
                                        .setImpact(OptionImpact.LOW)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.particleMaxDistance = value,
                                                () -> ChunkFlowConfig.particleMaxDistance)
                                        .setRange(16, 128, 16)
                                        .setValueFormatter(value -> Text.literal(value + " blocks"))
                                        .setDefaultValue(64))));
    }
}
