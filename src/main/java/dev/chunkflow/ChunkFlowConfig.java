package dev.chunkflow;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ChunkFlowConfig {
 private static final Path PATH=FabricLoader.getInstance().getConfigDir().resolve("chunkflow.properties");
 private static final int CONFIG_VERSION=2;

 // Visual culling is opt-in: these options can make world objects disappear from view.
 public static boolean entityOcclusionCulling=false,entityDistanceCulling=false,blockEntityDistanceCulling=false,particleDistanceCulling=false,leafFaceCulling=true,adaptiveChunkUploads=true;
 public static int entityMaxDistance=128,blockEntityMaxDistance=48,particleMaxDistance=64,occlusionCheckInterval=5;

 private ChunkFlowConfig(){}

 public static void load(){
  Properties p=new Properties();
  if(Files.exists(PATH)){
   try(Reader r=Files.newBufferedReader(PATH)){
    p.load(r);
    int storedVersion=clamp(p.getProperty("configVersion"),0,0,CONFIG_VERSION);
    entityOcclusionCulling=Boolean.parseBoolean(p.getProperty("entityOcclusionCulling","false"));
    entityDistanceCulling=Boolean.parseBoolean(p.getProperty("entityDistanceCulling","false"));
    entityMaxDistance=clamp(p.getProperty("entityMaxDistance"),128,64,192);
    blockEntityDistanceCulling=Boolean.parseBoolean(p.getProperty("blockEntityDistanceCulling","false"));
    blockEntityMaxDistance=clamp(p.getProperty("blockEntityMaxDistance"),48,16,128);
    particleDistanceCulling=Boolean.parseBoolean(p.getProperty("particleDistanceCulling","false"));
    adaptiveChunkUploads=Boolean.parseBoolean(p.getProperty("adaptiveChunkUploads","true"));
    particleMaxDistance=clamp(p.getProperty("particleMaxDistance"),64,16,128);
    occlusionCheckInterval=clamp(p.getProperty("occlusionCheckInterval"),5,1,20);
    leafFaceCulling=Boolean.parseBoolean(p.getProperty("leafFaceCulling","true"));

    // Earlier alpha builds enabled visual distance culling by default. Turn it off
    // once during migration so existing users do not inherit those surprising defaults.
    if(storedVersion<CONFIG_VERSION){
     entityOcclusionCulling=false;
     entityDistanceCulling=false;
     blockEntityDistanceCulling=false;
     particleDistanceCulling=false;
     leafFaceCulling=true;
     save();
    }
   }catch(IOException e){ChunkFlowClient.LOGGER.warn("Could not read ChunkFlow config",e);}
  }else save();
 }

 private static int clamp(String v,int d,int min,int max){try{return Math.max(min,Math.min(max,Integer.parseInt(v)));}catch(RuntimeException e){return d;}}

 public static void save(){
  Properties p=new Properties();
  p.setProperty("configVersion",Integer.toString(CONFIG_VERSION));
  p.setProperty("entityOcclusionCulling",Boolean.toString(entityOcclusionCulling));
  p.setProperty("entityDistanceCulling",Boolean.toString(entityDistanceCulling));
  p.setProperty("entityMaxDistance",Integer.toString(entityMaxDistance));
  p.setProperty("blockEntityDistanceCulling",Boolean.toString(blockEntityDistanceCulling));
  p.setProperty("blockEntityMaxDistance",Integer.toString(blockEntityMaxDistance));
  p.setProperty("particleDistanceCulling",Boolean.toString(particleDistanceCulling));
  p.setProperty("adaptiveChunkUploads",Boolean.toString(adaptiveChunkUploads));
  p.setProperty("particleMaxDistance",Integer.toString(particleMaxDistance));
  p.setProperty("occlusionCheckInterval",Integer.toString(occlusionCheckInterval));
  p.setProperty("leafFaceCulling",Boolean.toString(leafFaceCulling));
  try{Files.createDirectories(PATH.getParent());try(Writer w=Files.newBufferedWriter(PATH)){p.store(w,"ChunkFlow client configuration");}}
  catch(IOException e){ChunkFlowClient.LOGGER.warn("Could not save ChunkFlow config",e);}
 }
}
