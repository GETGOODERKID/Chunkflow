package dev.chunkflow;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
public final class ChunkFlowScreen extends Screen {
 private static final int PANEL_WIDTH=380,PANEL_HEIGHT=310;
 private final Screen parent;
 private int panelLeft,panelTop,panelWidth;
 public ChunkFlowScreen(Screen parent){super(Text.literal("ChunkFlow"));this.parent=parent;}
 @Override protected void init(){
  panelWidth=Math.min(PANEL_WIDTH,width-24);panelLeft=(width-panelWidth)/2;panelTop=(height-PANEL_HEIGHT)/2;
  int left=panelLeft+18,bw=panelWidth-36,y=panelTop+58;
  addDrawableChild(ButtonWidget.builder(entityOcclusionLabel(),b->{ChunkFlowConfig.entityOcclusionCulling=!ChunkFlowConfig.entityOcclusionCulling;refresh();}).dimensions(left,y,bw,20).build());
  y+=25;
  addDrawableChild(ButtonWidget.builder(entityDistanceLabel(),b->{ChunkFlowConfig.entityDistanceCulling=!ChunkFlowConfig.entityDistanceCulling;refresh();}).dimensions(left,y,bw,20).build());
  y+=25;
  addDrawableChild(ButtonWidget.builder(entityRangeLabel(),b->{ChunkFlowConfig.entityMaxDistance=next(ChunkFlowConfig.entityMaxDistance,new int[]{64,80,96,128,160,192});refresh();}).dimensions(left,y,bw,20).build());
  y+=25;
  addDrawableChild(ButtonWidget.builder(blockEntityLabel(),b->{ChunkFlowConfig.blockEntityDistanceCulling=!ChunkFlowConfig.blockEntityDistanceCulling;refresh();}).dimensions(left,y,bw,20).build());
  y+=25;
  addDrawableChild(ButtonWidget.builder(blockEntityRangeLabel(),b->{ChunkFlowConfig.blockEntityMaxDistance=next(ChunkFlowConfig.blockEntityMaxDistance,new int[]{24,32,48,64,96,128});refresh();}).dimensions(left,y,bw,20).build());
  y+=25;
  addDrawableChild(ButtonWidget.builder(particleLabel(),b->{ChunkFlowConfig.particleDistanceCulling=!ChunkFlowConfig.particleDistanceCulling;refresh();}).dimensions(left,y,bw,20).build());
  y+=25;
  addDrawableChild(ButtonWidget.builder(particleRangeLabel(),b->{ChunkFlowConfig.particleMaxDistance=next(ChunkFlowConfig.particleMaxDistance,new int[]{16,32,48,64,96,128});refresh();}).dimensions(left,y,bw,20).build());
  addDrawableChild(ButtonWidget.builder(Text.literal("Done"),b->close()).dimensions(panelLeft+(panelWidth-100)/2,panelTop+275,100,20).build());
 }
 private void refresh(){ChunkFlowConfig.save();clearAndInit();}
 private static int next(int current,int[] values){for(int i=0;i<values.length;i++)if(values[i]==current)return values[(i+1)%values.length];return values[0];}
 private static Text entityOcclusionLabel(){return Text.literal("Entity occlusion culling: "+(ChunkFlowConfig.entityOcclusionCulling?"ON":"OFF"));}
 private static Text entityDistanceLabel(){return Text.literal("Entity distance culling: "+(ChunkFlowConfig.entityDistanceCulling?"ON":"OFF"));}
 private static Text entityRangeLabel(){return Text.literal("Entity render distance cap: "+ChunkFlowConfig.entityMaxDistance+" blocks");}
 private static Text blockEntityLabel(){return Text.literal("Block entity distance culling: "+(ChunkFlowConfig.blockEntityDistanceCulling?"ON":"OFF"));}
 private static Text blockEntityRangeLabel(){return Text.literal("Block entity distance cap: "+ChunkFlowConfig.blockEntityMaxDistance+" blocks");}
 private static Text particleLabel(){return Text.literal("Particle distance culling: "+(ChunkFlowConfig.particleDistanceCulling?"ON":"OFF"));}
 private static Text particleRangeLabel(){return Text.literal("Particle distance cap: "+ChunkFlowConfig.particleMaxDistance+" blocks");}
 @Override public void render(DrawContext context,int mouseX,int mouseY,float delta){
  renderBackground(context,mouseX,mouseY,delta);
  context.fill(panelLeft,panelTop,panelLeft+panelWidth,panelTop+PANEL_HEIGHT,0xE8202228);
  context.fill(panelLeft,panelTop,panelLeft+panelWidth,panelTop+2,0xFF69A7FF);
  context.drawCenteredTextWithShadow(textRenderer,title,width/2,panelTop+12,0xFFFFFF);
  String status=ChunkFlowClient.isSodiumLoaded()?"Sodium detected • standalone optimizations active":"Standalone mode • Sodium is optional";
  context.drawCenteredTextWithShadow(textRenderer,Text.literal(status),width/2,panelTop+34,0xFFB8C0CC);
  super.render(context,mouseX,mouseY,delta);
 }
 @Override public void close(){ChunkFlowConfig.save();client.setScreen(parent);}
}
