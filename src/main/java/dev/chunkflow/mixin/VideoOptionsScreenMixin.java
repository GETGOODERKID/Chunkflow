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
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VideoOptionsScreen.class)
public abstract class VideoOptionsScreenMixin {
    @Shadow public int width;
    @Shadow public int height;

    @Shadow
    protected abstract <T extends Element & Drawable & Selectable> T addDrawableChild(T element);

    @Inject(method = "init", at = @At("TAIL"))
    private void chunkflow$addButton(CallbackInfo ci) {
        Screen parent = (Screen) (Object) this;
        int buttonWidth = Math.min(100, width - 10);
        int buttonX = width - buttonWidth - 5;
        int buttonY = height - 27;

        addDrawableChild(ButtonWidget.builder(Text.literal("ChunkFlow"), button ->
                MinecraftClient.getInstance().setScreen(new ChunkFlowScreen(parent)))
                .dimensions(buttonX, buttonY, buttonWidth, 20)
                .build());
    }
}
