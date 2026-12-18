package dev.chunkflow.mixin;

import dev.chunkflow.ChunkFlowScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.VideoOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VideoOptionsScreen.class)
public abstract class VideoOptionsScreenMixin extends Screen {
    protected VideoOptionsScreenMixin() {
        super(Text.empty());
    }

    @Inject(method = "init()V", at = @At("TAIL"))
    private void chunkflow$addButton(CallbackInfo ci) {
        Screen parent = (Screen) (Object) this;
        int buttonWidth = Math.min(100, Math.max(60, this.width - 10));
        int buttonX = this.width - buttonWidth - 5;
        int buttonY = this.height - 27;

        this.addDrawableChild(ButtonWidget.builder(Text.literal("ChunkFlow"), button ->
                MinecraftClient.getInstance().setScreen(new ChunkFlowScreen(parent)))
                .dimensions(buttonX, buttonY, buttonWidth, 20)
                .build());
    }
}
