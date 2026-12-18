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
 @Shadow protected abstract <T extends Element & Drawable & Selectable> T addDrawableChild(T element);
 @Inject(method="init",at=@At("TAIL"))
 private void chunkflow$addButton(CallbackInfo ci){
  Screen parent=(Screen)(Object)this;
  addDrawableChild(ButtonWidget.builder(Text.literal("ChunkFlow"),b->MinecraftClient.getInstance().setScreen(new ChunkFlowScreen(parent))).dimensions(width/2-100,height-52,200,20).build());
 }
}
