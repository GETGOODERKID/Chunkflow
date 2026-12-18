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
                                                "Hides entities only when solid blocks obstruct every sampled sight line. This is render-only: entities keep their normal AI, ticking, and despawn behavior. Experimental; raycasts add CPU work."))
                                        .setImpact(OptionImpact.HIGH)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.entityOcclusionCulling = value,
                                                () -> ChunkFlowConfig.entityOcclusionCulling)
                                        .setDefaultValue(true))
                                .addOption(builder.createBooleanOption(ENTITY_DISTANCE)
                                        .setName(Text.literal("Entity distance culling"))
                                        .setTooltip(Text.literal(
                                                "Skips drawing entities beyond the selected render distance. It does not unload or despawn them; their normal game behavior continues."))
                                        .setImpact(OptionImpact.LOW)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.entityDistanceCulling = value,
                                                () -> ChunkFlowConfig.entityDistanceCulling)
                                        .setDefaultValue(true))
                                .addOption(builder.createIntegerOption(ENTITY_RANGE)
                                        .setName(Text.literal("Entity render distance cap"))
                                        .setTooltip(Text.literal(
                                                "Sets the maximum distance at which entities are drawn. Lower values reduce distant rendering but make entities invisible sooner."))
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
                                                "Skips drawing distant chests, signs, and other block entities. It does not remove, unload, or change them."))
                                        .setImpact(OptionImpact.LOW)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.blockEntityDistanceCulling = value,
                                                () -> ChunkFlowConfig.blockEntityDistanceCulling)
                                        .setDefaultValue(true))
                                .addOption(builder.createIntegerOption(BLOCK_ENTITY_RANGE)
                                        .setName(Text.literal("Block entity render distance cap"))
                                        .setTooltip(Text.literal(
                                                "Sets how far away block entities can be drawn. Lower values reduce distant block-entity rendering."))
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
                                                "Smart Leaves-style culling: removes the shared face between adjacent leaf blocks. Dense leaf canopies render fewer internal faces; block behavior and transparency are unchanged."))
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
                                                "Skips creating distant visual particles on this client. Particles are visual effects only; this does not alter world simulation."))
                                        .setImpact(OptionImpact.LOW)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.particleDistanceCulling = value,
                                                () -> ChunkFlowConfig.particleDistanceCulling)
                                        .setDefaultValue(true))
                                .addOption(builder.createIntegerOption(PARTICLE_RANGE)
                                        .setName(Text.literal("Particle render distance cap"))
                                        .setTooltip(Text.literal(
                                                "Sets the maximum distance at which visual particles are created. Lower values skip more distant effects."))
                                        .setImpact(OptionImpact.LOW)
                                        .setStorageHandler(SAVE::run)
                                        .setBinding(value -> ChunkFlowConfig.particleMaxDistance = value,
                                                () -> ChunkFlowConfig.particleMaxDistance)
                                        .setRange(16, 128, 16)
                                        .setValueFormatter(value -> Text.literal(value + " blocks"))
                                        .setDefaultValue(64))));
    }
}
