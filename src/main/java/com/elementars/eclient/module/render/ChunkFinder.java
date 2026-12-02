package com.elementars.eclient.module.render;

import com.elementars.eclient.command.Command;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.ChunkEvent;
import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.event.events.UnloadChunkEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.Helper;
import com.elementars.eclient.config.Value;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import net.minecraft.client.Minecraft;
import net.minecraft.world.chunk.Chunk;
import org.apache.commons.lang3.SystemUtils;
import org.lwjgl.opengl.GL11;

public class ChunkFinder extends Module {
   private final Value<Integer> yOffset = this.register(new Value<>("Y Offset", this, 0, 0, 256));
   private final Value<Boolean> relative = this.register(new Value<>("Relative", this, true));
   private final Value<Boolean> saveNewChunks = this.register(new Value<>("Save New Chunks", this, false));
   private final Value<String> saveOption = this.register(
      new Value<>("Save Option", this, "extraFolder", new ArrayList<>(Arrays.asList("extraFolder", "liteLoaderWdl", "nhackWdl")))
   );
   private final Value<Boolean> saveInRegionFolder = this.register(new Value<>("In Region", this, false));
   private final Value<Boolean> alsoSaveNormalCoords = this.register(new Value<>("Save Normal Coords", this, false));
   private ChunkFinder.LastSetting lastSetting = new ChunkFinder.LastSetting();
   private PrintWriter logWriter;
   static ArrayList<Chunk> chunks = new ArrayList<>();
   private static boolean dirty = true;
   private int list = GL11.glGenLists(1);

   public ChunkFinder() {
      super("ChunkFinder", "Finds new chunks", 0, Category.RENDER, true);
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      if (dirty) {
         GL11.glNewList(this.list, 4864);
         GL11.glPushMatrix();
         GL11.glEnable(2848);
         GL11.glDisable(2929);
         GL11.glDisable(3553);
         GL11.glDepthMask(false);
         GL11.glBlendFunc(770, 771);
         GL11.glEnable(3042);
         GL11.glLineWidth(1.0F);

         for (Chunk chunk : chunks) {
            double posX = chunk.x * 16;
            double posY = 0.0;
            double posZ = chunk.z * 16;
            GL11.glColor3f(0.6F, 0.1F, 0.2F);
            GL11.glBegin(2);
            GL11.glVertex3d(posX, posY, posZ);
            GL11.glVertex3d(posX + 16.0, posY, posZ);
            GL11.glVertex3d(posX + 16.0, posY, posZ + 16.0);
            GL11.glVertex3d(posX, posY, posZ + 16.0);
            GL11.glVertex3d(posX, posY, posZ);
            GL11.glEnd();
         }

         GL11.glDisable(3042);
         GL11.glDepthMask(true);
         GL11.glEnable(3553);
         GL11.glEnable(2929);
         GL11.glDisable(2848);
         GL11.glPopMatrix();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEndList();
         dirty = false;
      }

      double x = mc.getRenderManager().renderPosX;
      double y = this.relative.getValue() ? 0.0 : -mc.getRenderManager().renderPosY;
      double z = mc.getRenderManager().renderPosZ;
      GL11.glTranslated(-x, y + this.yOffset.getValue().intValue(), -z);
      GL11.glCallList(this.list);
      GL11.glTranslated(x, -(y + this.yOffset.getValue().intValue()), z);
   }

   @Override
   public void onDisable() {
      this.logWriterClose();
      chunks.clear();
   }

   @EventTarget
   public void onChunk(ChunkEvent event) {
      if (!event.getPacket().isFullChunk()) {
         chunks.add(event.getChunk());
         dirty = true;
         if (this.saveNewChunks.getValue()) {
            this.saveNewChunk(event.getChunk());
         }
      }
   }

   public void saveNewChunk(Chunk chunk) {
      this.saveNewChunk(this.testAndGetLogWriter(), this.getNewChunkInfo(chunk));
   }

   private String getNewChunkInfo(Chunk chunk) {
      String rV = String.format("%d,%d,%d", System.currentTimeMillis(), chunk.x, chunk.z);
      if (this.alsoSaveNormalCoords.getValue()) {
         rV = rV + String.format(",%d,%d", chunk.x * 16 + 8, chunk.z * 16 + 8);
      }

      return rV;
   }

   private PrintWriter testAndGetLogWriter() {
      if (this.lastSetting.testChangeAndUpdate()) {
         this.logWriterClose();
         this.logWriterOpen();
      }

      return this.logWriter;
   }

   private void logWriterOpen() {
      String filepath = this.getPath().toString();

      try {
         this.logWriter = new PrintWriter(new BufferedWriter(new FileWriter(filepath, true)), true);
         String head = "timestamp,ChunkX,ChunkZ";
         if (this.alsoSaveNormalCoords.getValue()) {
            head = head + ",x coordinate,z coordinate";
         }

         this.logWriter.println(head);
      } catch (Exception var3) {
         var3.printStackTrace();
         System.err.print("some exception happened when trying to start the logging -> " + var3.getMessage());
         Command.sendChatMessage("onLogStart: " + var3.getMessage());
      }
   }

   private Path getPath() {
      File file = null;
      int dimension = mc.player.dimension;
      if (mc.isSingleplayer()) {
         try {
            file = mc.getIntegratedServer().getWorld(dimension).getChunkSaveLocation();
         } catch (Exception var7) {
            var7.printStackTrace();
            System.err.print("some exception happened when getting canonicalFile -> " + var7.getMessage());
            Command.sendChatMessage("onGetPath: " + var7.getMessage());
         }

         if (file.toPath().relativize(mc.gameDir.toPath()).getNameCount() != 2) {
            file = file.getParentFile();
         }
      } else {
         file = this.makeMultiplayerDirectory().toFile();
      }

      if (dimension != 0) {
         file = new File(file, "DIM" + dimension);
      }

      if (this.saveInRegionFolder.getValue()) {
         file = new File(file, "region");
      }

      file = new File(file, "newChunkLogs");
      String date = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
      file = new File(file, mc.getSession().getUsername() + "_" + date + ".csv");
      Path rV = file.toPath();

      try {
         if (!Files.exists(rV)) {
            Files.createDirectories(rV.getParent());
            Files.createFile(rV);
         }
      } catch (IOException var6) {
         var6.printStackTrace();
         System.err.print("some exception happened when trying to make the file -> " + var6.getMessage());
         Command.sendChatMessage("onCreateFile: " + var6.getMessage());
      }

      return rV;
   }

   private Path makeMultiplayerDirectory() {
      File rV = Minecraft.getMinecraft().gameDir;
      if (this.saveOption.getValue().equalsIgnoreCase("liteLoaderWdl")) {
         String folderName = mc.getCurrentServerData().serverName;
         rV = new File(rV, "saves");
         rV = new File(rV, folderName);
      } else if (this.saveOption.getValue().equalsIgnoreCase("nhackWdl")) {
         String folderName = this.getNHackInetName();
         rV = new File(rV, "config");
         rV = new File(rV, "wdl-saves");
         rV = new File(rV, folderName);
         if (!rV.exists()) {
            Command.sendChatMessage("nhack wdl directory doesnt exist: " + folderName);
            Command.sendChatMessage("creating the directory now. It is recommended to update the ip");
         }
      } else {
         String folderName = mc.getCurrentServerData().serverName + "-" + mc.getCurrentServerData().serverIP;
         if (SystemUtils.IS_OS_WINDOWS) {
            folderName = folderName.replace(":", "_");
         }

         rV = new File(rV, "KAMI_NewChunks");
         rV = new File(rV, folderName);
      }

      return rV.toPath();
   }

   private String getNHackInetName() {
      String folderName = mc.getCurrentServerData().serverIP;
      if (SystemUtils.IS_OS_WINDOWS) {
         folderName = folderName.replace(":", "_");
      }

      if (this.hasNoPort(folderName)) {
         folderName = folderName + "_25565";
      }

      return folderName;
   }

   private boolean hasNoPort(String ip) {
      if (!ip.contains("_")) {
         return true;
      } else {
         String[] sp = ip.split("_");
         String ending = sp[sp.length - 1];
         return !this.isInteger(ending);
      }
   }

   private boolean isInteger(String s) {
      try {
         Integer.parseInt(s);
         return true;
      } catch (NullPointerException | NumberFormatException var3) {
         return false;
      }
   }

   private void logWriterClose() {
      if (this.logWriter != null) {
         this.logWriter.close();
         this.logWriter = null;
      }
   }

   private void saveNewChunk(PrintWriter log, String data) {
      log.println(data);
   }

   @EventTarget
   private void onUnload(UnloadChunkEvent event) {
      dirty = chunks.remove(event.getChunk());
   }

   @Override
   public void destroy() {
      GL11.glDeleteLists(1, 1);
   }

   private class LastSetting {
      String lastSaveOption;
      boolean lastInRegion;
      boolean lastSaveNormal;
      int dimension;
      String ip;

      private LastSetting() {
      }

      public boolean testChangeAndUpdate() {
         if (this.testChange()) {
            this.update();
            return true;
         } else {
            return false;
         }
      }

      public boolean testChange() {
         if (!ChunkFinder.this.saveOption.getValue().equals(this.lastSaveOption)) {
            return true;
         } else if (ChunkFinder.this.saveInRegionFolder.getValue() != this.lastInRegion) {
            return true;
         } else if (ChunkFinder.this.alsoSaveNormalCoords.getValue() != this.lastSaveNormal) {
            return true;
         } else {
            return this.dimension != Helper.mc.player.dimension ? true : !Helper.mc.getCurrentServerData().serverIP.equals(this.ip);
         }
      }

      private void update() {
         this.lastSaveOption = ChunkFinder.this.saveOption.getValue();
         this.lastInRegion = ChunkFinder.this.saveInRegionFolder.getValue();
         this.lastSaveNormal = ChunkFinder.this.alsoSaveNormalCoords.getValue();
         this.dimension = Helper.mc.player.dimension;
         this.ip = Helper.mc.getCurrentServerData().serverIP;
      }
   }

   private static enum SaveOption {
      extraFolder,
      liteLoaderWdl,
      nhackWdl;
   }
}
