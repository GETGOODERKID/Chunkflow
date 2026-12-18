package dev.chunkflow;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class ChunkFlowScreen extends Screen {
    private static final int PANEL_WIDTH = 360;
    private static final int PANEL_HEIGHT = 236;

    private final Screen parent;
    private int panelLeft;
    private int panelTop;
    private int panelWidth;

    public ChunkFlowScreen(Screen parent) {
        super(Text.literal("ChunkFlow"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        panelWidth = Math.min(PANEL_WIDTH, width - 24);
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - PANEL_HEIGHT) / 2;

        int buttonLeft = panelLeft + 18;
        int buttonWidth = panelWidth - 36;
        int y = panelTop + 62;

        addDrawableChild(ButtonWidget.builder(entityOcclusionLabel(), button -> {
            ChunkFlowConfig.entityOcclusionCulling = !ChunkFlowConfig.entityOcclusionCulling;
            ChunkFlowConfig.save();
            clearAndInit();
        }).dimensions(buttonLeft, y, buttonWidth, 20).build());

        y += 27;
        addDrawableChild(ButtonWidget.builder(entityDistanceLabel(), button -> {
            ChunkFlowConfig.entityDistanceCulling = !ChunkFlowConfig.entityDistanceCulling;
            ChunkFlowConfig.save();
            clearAndInit();
        }).dimensions(buttonLeft, y, buttonWidth, 20).build());

        y += 27;
        addDrawableChild(ButtonWidget.builder(entityRangeLabel(), button -> {
            int[] values = {64, 80, 96, 128, 160, 192};
            int next = 0;
            for (int i = 0; i < values.length; i++) {
                if (values[i] == ChunkFlowConfig.entityMaxDistance) {
                    next = (i + 1) % values.length;
                    break;
                }
            }
            ChunkFlowConfig.entityMaxDistance = values[next];
            ChunkFlowConfig.save();
            clearAndInit();
        }).dimensions(buttonLeft, y, buttonWidth, 20).build());

        y += 27;
        addDrawableChild(ButtonWidget.builder(blockEntityLabel(), button -> {
            ChunkFlowConfig.blockEntityDistanceCulling = !ChunkFlowConfig.blockEntityDistanceCulling;
            ChunkFlowConfig.save();
            clearAndInit();
        }).dimensions(buttonLeft, y, buttonWidth, 20).build());

        y += 27;
        addDrawableChild(ButtonWidget.builder(blockEntityRangeLabel(), button -> {
            int[] values = {24, 32, 48, 64, 96, 128};
            int next = 0;
            for (int i = 0; i < values.length; i++) {
                if (values[i] == ChunkFlowConfig.blockEntityMaxDistance) {
                    next = (i + 1) % values.length;
                    break;
                }
            }
            ChunkFlowConfig.blockEntityMaxDistance = values[next];
            ChunkFlowConfig.save();
            clearAndInit();
        }).dimensions(buttonLeft, y, buttonWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(panelLeft + (panelWidth - 100) / 2, panelTop + 207, 100, 20)
                .build());
    }

    private static Text entityOcclusionLabel() {
        return Text.literal("Entity occlusion culling: " +
                (ChunkFlowConfig.entityOcclusionCulling ? "ON" : "OFF"));
    }

    private static Text entityDistanceLabel() {
        return Text.literal("Entity distance culling: " +
                (ChunkFlowConfig.entityDistanceCulling ? "ON" : "OFF"));
    }

    private static Text entityRangeLabel() {
        return Text.literal("Entity render distance cap: " +
                ChunkFlowConfig.entityMaxDistance + " blocks");
    }

    private static Text blockEntityLabel() {
        return Text.literal("Block entity distance culling: " +
                (ChunkFlowConfig.blockEntityDistanceCulling ? "ON" : "OFF"));
    }

    private static Text blockEntityRangeLabel() {
        return Text.literal("Block entity distance cap: " +
                ChunkFlowConfig.blockEntityMaxDistance + " blocks");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + PANEL_HEIGHT, 0xE8202228);
        context.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 2, 0xFF69A7FF);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, panelTop + 13, 0xFFFFFF);
        String status = ChunkFlowClient.isSodiumLoaded()
                ? "Sodium detected • standalone culling active"
                : "Standalone mode • Sodium is optional";
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(status),
                width / 2, panelTop + 34, 0xFFB8C0CC);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        ChunkFlowConfig.save();
        client.setScreen(parent);
    }
}
