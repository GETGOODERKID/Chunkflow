package dev.chunkflow;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
public final class EntityOcclusionCulling {
 private record Entry(boolean visible,long tick){}
 private static final Map<UUID,Entry> CACHE=new HashMap<>();
 private static ClientWorld lastWorld;
 private static long lastPrune;
 private EntityOcclusionCulling(){}
 public static boolean shouldRender(Entity entity){
  if(!ChunkFlowConfig.entityOcclusionCulling)return true;
  MinecraftClient client=MinecraftClient.getInstance();
  ClientWorld world=client.world;
  if(world==null||client.player==null||entity==client.player)return true;
  if(lastWorld!=world){CACHE.clear();lastWorld=world;lastPrune=world.getTime();}
  Vec3d camera=client.gameRenderer.getCamera().getCameraPos();
  Box b=entity.getBoundingBox();
  double x=(b.minX+b.maxX)*0.5,z=(b.minZ+b.maxZ)*0.5,y=(b.minY+b.maxY)*0.5;
  Vec3d center=new Vec3d(x,y,z);
  if(camera.squaredDistanceTo(center)>4096.0)return true;
  long now=world.getTime();
  Entry old=CACHE.get(entity.getUuid());
  if(old!=null&&now-old.tick()<ChunkFlowConfig.occlusionCheckInterval)return old.visible();
  Vec3d upper=new Vec3d(x,b.maxY-0.12,z),lower=new Vec3d(x,b.minY+0.12,z);
  boolean visible=clear(world,camera,center,entity)||clear(world,camera,upper,entity)||clear(world,camera,lower,entity);
  CACHE.put(entity.getUuid(),new Entry(visible,now));
  if(now-lastPrune>=40){
   Iterator<Entry> it=CACHE.values().iterator();
   while(it.hasNext())if(now-it.next().tick()>40)it.remove();
   lastPrune=now;
  }
  return visible;
 }
 private static boolean clear(ClientWorld world,Vec3d from,Vec3d to,Entity entity){
  return world.raycast(new RaycastContext(from,to,RaycastContext.ShapeType.COLLIDER,RaycastContext.FluidHandling.NONE,entity)).getType()==HitResult.Type.MISS;
 }
}
