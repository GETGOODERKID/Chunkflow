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
 private static final int CONFIG_VERSION=4;

 // Client-side rendering optimizations; none alter world simulation.
 public static boolean entityOcclusionCulling=false,entityDistanceCulling=true,blockEntityDistanceCulling=true,particleDistanceCulling=true,leafFaceCulling=true,adaptiveChunkUploads=true,adaptiveChunkCompilation=true;
 public static int entityMaxDistance=128,blockEntityMaxDistance=48,particleMaxDistance=64;

 private ChunkFlowConfig(){}

 public static void load(){
  Properties p=new Properties();
  if(Files.exists(PATH)){
   try(Reader r=Files.newBufferedReader(PATH)){
    p.load(r);
    int storedVersion=clamp(p.getProperty("configVersion"),0,0,CONFIG_VERSION);
    entityOcclusionCulling=Boolean.parseBoolean(p.getProperty("entityOcclusionCulling","false"));
    entityDistanceCulling=Boolean.parseBoolean(p.getProperty("entityDistanceCulling","true"));
    entityMaxDistance=clamp(p.getProperty("entityMaxDistance"),128,64,192);
    blockEntityDistanceCulling=Boolean.parseBoolean(p.getProperty("blockEntityDistanceCulling","true"));
    blockEntityMaxDistance=clamp(p.getProperty("blockEntityMaxDistance"),48,16,128);
    particleDistanceCulling=Boolean.parseBoolean(p.getProperty("particleDistanceCulling","true"));
    particleMaxDistance=clamp(p.getProperty("particleMaxDistance"),64,16,128);
    leafFaceCulling=Boolean.parseBoolean(p.getProperty("leafFaceCulling","true"));
    adaptiveChunkUploads=Boolean.parseBoolean(p.getProperty("adaptiveChunkUploads","true"));
    adaptiveChunkCompilation=Boolean.parseBoolean(p.getProperty("adaptiveChunkCompilation","true"));

    // Restore the requested visual-culling defaults once for older alpha configs.
    if(storedVersion<CONFIG_VERSION){
     entityOcclusionCulling=false;
     entityDistanceCulling=true;
     blockEntityDistanceCulling=true;
     particleDistanceCulling=true;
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
  p.setProperty("particleMaxDistance",Integer.toString(particleMaxDistance));
  p.setProperty("leafFaceCulling",Boolean.toString(leafFaceCulling));
  p.setProperty("adaptiveChunkUploads",Boolean.toString(adaptiveChunkUploads));
  p.setProperty("adaptiveChunkCompilation",Boolean.toString(adaptiveChunkCompilation));
  try{Files.createDirectories(PATH.getParent());try(Writer w=Files.newBufferedWriter(PATH)){p.store(w,"ChunkFlow client configuration");}}
  catch(IOException e){ChunkFlowClient.LOGGER.warn("Could not save ChunkFlow config",e);}
 }
}
