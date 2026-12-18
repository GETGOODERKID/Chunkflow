package dev.chunkflow.mixin;

import dev.chunkflow.ChunkFlowScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.VideoOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VideoOptionsScreen.class)
public abstract class VideoOptionsScreenMixin {
    @Inject(method = "init()V", at = @At("TAIL"))
    private void chunkflow$addButton(CallbackInfo ci) {
        Screen parent = (Screen) (Object) this;
        ScreenAccessor accessor = (ScreenAccessor) parent;
        int width = accessor.chunkflow$getWidth();
        int height = accessor.chunkflow$getHeight();
        int buttonWidth = Math.min(100, Math.max(60, width - 10));
        int buttonX = width - buttonWidth - 5;
        int buttonY = height - 27;

        accessor.chunkflow$addDrawableChild(ButtonWidget.builder(Text.literal("ChunkFlow"), button ->
                MinecraftClient.getInstance().setScreen(new ChunkFlowScreen(parent)))
                .dimensions(buttonX, buttonY, buttonWidth, 20)
                .build());
    }
}
