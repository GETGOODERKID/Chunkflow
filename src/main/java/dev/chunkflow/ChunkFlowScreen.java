package dev.chunkflow;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
public final class ChunkFlowScreen extends Screen {
 private final Screen parent;
 public ChunkFlowScreen(Screen parent){super(Text.literal("ChunkFlow"));this.parent=parent;}
 @Override protected void init(){
  int c=width/2,y=62;
  addDrawableChild(ButtonWidget.builder(entityLabel(),b->{ChunkFlowConfig.entityOcclusionCulling=!ChunkFlowConfig.entityOcclusionCulling;ChunkFlowConfig.save();clearAndInit();}).dimensions(c-155,y,310,20).build());
  y+=27;
  addDrawableChild(ButtonWidget.builder(beLabel(),b->{ChunkFlowConfig.blockEntityDistanceCulling=!ChunkFlowConfig.blockEntityDistanceCulling;ChunkFlowConfig.save();clearAndInit();}).dimensions(c-155,y,310,20).build());
  y+=27;
  addDrawableChild(ButtonWidget.builder(distanceLabel(),b->{int[] v={24,32,48,64,96,128};int n=0;for(int i=0;i<v.length;i++)if(v[i]==ChunkFlowConfig.blockEntityMaxDistance){n=(i+1)%v.length;break;}ChunkFlowConfig.blockEntityMaxDistance=v[n];ChunkFlowConfig.save();clearAndInit();}).dimensions(c-155,y,310,20).build());
  y+=38;
  addDrawableChild(ButtonWidget.builder(Text.literal("Done"),b->close()).dimensions(c-100,y,200,20).build());
 }
 private static Text entityLabel(){return Text.literal("Entity occlusion culling: "+(ChunkFlowConfig.entityOcclusionCulling?"ON":"OFF"));}
 private static Text beLabel(){return Text.literal("Block entity distance culling: "+(ChunkFlowConfig.blockEntityDistanceCulling?"ON":"OFF"));}
 private static Text distanceLabel(){return Text.literal("Block entity distance cap: "+ChunkFlowConfig.blockEntityMaxDistance+" blocks");}
 @Override public void render(DrawContext ctx,int mouseX,int mouseY,float delta){
  super.render(ctx,mouseX,mouseY,delta);
  ctx.drawCenteredTextWithShadow(textRenderer,Text.literal("Reduce work in the client renderer"),width/2,38,0xFFFFFF);
 }
 @Override public void close(){ChunkFlowConfig.save();client.setScreen(parent);}
}
