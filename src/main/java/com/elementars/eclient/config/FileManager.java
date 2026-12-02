package com.elementars.eclient.config;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.command.Command;
import com.elementars.eclient.dummy.DummyMod;
import com.elementars.eclient.enemy.Enemies;
import com.elementars.eclient.enemy.Enemy;
import com.elementars.eclient.gui.font.CFontManager;
import com.elementars.eclient.friend.Friend;
import com.elementars.eclient.friend.Friends;
import com.elementars.eclient.friend.Nicknames;
import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.gui.hud.Frame;
import com.elementars.eclient.gui.hud.HUD;
import com.elementars.eclient.gui.hud.elements.StickyNotes;
import com.elementars.eclient.gui.hud.elements.Welcome;
import com.elementars.eclient.macro.Macro;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.module.render.Search;
import com.elementars.eclient.module.render.Waypoints;
import com.elementars.eclient.module.render.Xray;
import com.elementars.eclient.util.FontHelper;
import com.elementars.eclient.util.NumberUtils;
import com.elementars.eclient.util.Wrapper;
import com.elementars.eclient.gui.click.NewGUI;
import com.elementars.eclient.gui.click.Panel;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;

public class FileManager {
   public File Eclient = new File(Wrapper.getMinecraft().gameDir + File.separator + "Xulu");
   public File EclientSettings;
   public File EclientStorageESP;
   public File EclientCache;

   public FileManager() {
      if (!this.Eclient.exists()) {
         this.Eclient.mkdirs();
      }

      this.EclientSettings = new File(Wrapper.getMinecraft().gameDir + File.separator + "Xulu" + File.separator + "Xulu Settings");
      if (!this.EclientSettings.exists()) {
         this.EclientSettings.mkdirs();
      }

      this.EclientStorageESP = new File(Wrapper.getMinecraft().gameDir + File.separator + "Xulu" + File.separator + "StorageESP Logs");
      if (!this.EclientStorageESP.exists()) {
         this.EclientStorageESP.mkdirs();
      }
   }

   public boolean appendTextFile(String data, String file) {
      try {
         Path path = Paths.get(file);
         Files.write(path, Collections.singletonList(data), StandardCharsets.UTF_8, Files.exists(path) ? StandardOpenOption.APPEND : StandardOpenOption.CREATE);
         return true;
      } catch (IOException var4) {
         System.out.println("WARNING: Unable to write file: " + file);
         return false;
      }
   }

   public void saveStorageESP(String name, String coords, String chests) {
      try {
         File file = new File(this.EclientStorageESP.getAbsolutePath(), name + ".txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));
         out.write(coords + " with " + chests + " chests");
         out.close();
      } catch (Exception var6) {
         var6.printStackTrace();
      }
   }

   public void saveBinds() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Binds.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));

         for (Module module : Xulu.MODULE_MANAGER.getModules()) {
            try {
               out.write(module.getName() + ":" + module.getKey());
               out.write("\r\n");
            } catch (Exception var6) {
            }
         }

         out.close();
      } catch (Exception var7) {
      }
   }

   public void loadBinds() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Binds.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            try {
               String curLine = line.trim();
               String name = curLine.split(":")[0];
               String bind = curLine.split(":")[1];
               int b = Integer.parseInt(bind);
               Module m = Xulu.MODULE_MANAGER.getModuleByName(name);
               if (m != null) {
                  m.setKey(b);
               }
            } catch (Exception var11) {
            }
         }

         br.close();
      } catch (Exception var12) {
         var12.printStackTrace();
         this.saveBinds();
      }
   }

   public void saveDummy() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Dummy.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));

         for (Module module : Xulu.MODULE_MANAGER.getModules()) {
            if (module.getCategory() == Category.DUMMY) {
               try {
                  out.write(module.getName() + ":" + (module.getHudInfo() == null ? "null" : module.getHudInfo()));
                  out.write("\r\n");
               } catch (Exception var6) {
               }
            }
         }

         out.close();
      } catch (Exception var7) {
      }
   }

   public void loadDummy() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Dummy.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            try {
               String curLine = line.trim();
               String name = curLine.split(":")[0];
               String info = curLine.split(":")[1];
               if (info.equalsIgnoreCase("null")) {
                  Xulu.MODULE_MANAGER.getModules().add(new DummyMod(name));
               } else {
                  Xulu.MODULE_MANAGER.getModules().add(new DummyMod(name, info));
               }
            } catch (Exception var9) {
            }
         }

         br.close();
      } catch (Exception var10) {
         var10.printStackTrace();
         this.saveDummy();
      }
   }

   public void saveFont() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Font.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));
         out.write(
            "Normal:"
               + (
                  CFontManager.customFont.getFont().getFontName().equalsIgnoreCase("Comfortaa Regular")
                     ? "Comfortaa"
                     : CFontManager.customFont.getFont().getFontName()
               )
               + ":"
               + CFontManager.customFont.getFont().getSize()
               + ":"
               + CFontManager.customFont.getFont().getStyle()
               + ":"
               + CFontManager.customFont.isAntiAlias()
               + ":"
               + CFontManager.customFont.isFractionalMetrics()
               + "\r\n"
         );
         out.write(
            "Xdolf:"
               + (
                  CFontManager.xFontRenderer.getFont().getFont().getFontName().equalsIgnoreCase("Comfortaa Regular")
                     ? "Comfortaa"
                     : CFontManager.xFontRenderer.getFont().getFont().getFontName()
               )
               + ":"
               + CFontManager.xFontRenderer.getFont().getFont().getSize()
               + ":"
               + CFontManager.xFontRenderer.getFont().getFont().getStyle()
               + ":"
               + CFontManager.xFontRenderer.isAntiAliasing()
               + ":NULL\r\n"
         );
         out.close();
      } catch (Exception var3) {
      }
   }

   public void loadFont() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Font.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            try {
               String curLine = line.trim();
               String font = curLine.split(":")[0];
               String name = curLine.split(":")[1];
               String size = curLine.split(":")[2];
               String style = curLine.split(":")[3];
               String alias = curLine.split(":")[4];
               String metrics = curLine.split(":")[5];
               int si = Integer.parseInt(size);
               int st = Integer.parseInt(style);
               boolean al = Boolean.parseBoolean(alias);
               boolean me = !metrics.equalsIgnoreCase("null") && Boolean.parseBoolean(metrics);
               if (font.equalsIgnoreCase("Normal")) {
                  FontHelper.setCFontRenderer(name, st, si, al, me);
               } else if (font.equalsIgnoreCase("Xdolf")) {
                  FontHelper.setXdolfFontRenderer(name, st, si, al);
               } else {
                  System.out.println("Invalid Font Type!");
               }
            } catch (Exception var17) {
            }
         }

         br.close();
      } catch (Exception var18) {
         var18.printStackTrace();
         this.saveFont();
      }
   }

   public void saveStickyNote() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Note.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));
         out.write(StickyNotes.saveText + "\r\n");
         out.close();
      } catch (Exception var3) {
      }
   }

   public void loadStickyNote() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Note.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            try {
               String curLine = line.trim();
               String note = curLine.split(":")[0];
               StickyNotes.processText(note);
            } catch (Exception var8) {
            }
         }

         br.close();
      } catch (Exception var9) {
         var9.printStackTrace();
         this.saveStickyNote();
      }
   }

   public void saveWelcomeMessage() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Welcome.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));
         out.write(Welcome.text + "\r\n");
         out.close();
      } catch (Exception var3) {
      }
   }

   public void loadWelcomeMessage() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Welcome.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            try {
               String curLine = line.trim();
               Welcome.handleWelcome(curLine);
            } catch (Exception var7) {
            }
         }

         br.close();
      } catch (Exception var8) {
         var8.printStackTrace();
         this.saveWelcomeMessage();
      }
   }

   public void saveXray() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Xray.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));

         for (Block block : Xray.getBLOCKS()) {
            try {
               out.write(((ResourceLocation)Block.REGISTRY.getNameForObject(block)).getPath());
               out.write("\r\n");
            } catch (Exception var6) {
            }
         }

         out.close();
      } catch (Exception var7) {
      }
   }

   public void loadXray() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Xray.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));
         Xray.getBLOCKS().clear();

         String line;
         while ((line = br.readLine()) != null) {
            try {
               Xray.getBLOCKS().add(Objects.requireNonNull(Block.getBlockFromName(line)));
            } catch (NullPointerException var7) {
            }
         }

         br.close();
      } catch (Exception var8) {
         var8.printStackTrace();
      }
   }

   public void saveSearch() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Search.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));

         for (Block block : Search.getBLOCKS()) {
            try {
               out.write(((ResourceLocation)Block.REGISTRY.getNameForObject(block)).getPath());
               out.write("\r\n");
            } catch (Exception var6) {
            }
         }

         out.close();
      } catch (Exception var7) {
      }
   }

   public void loadSearch() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Search.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));
         Search.getBLOCKS().clear();

         String line;
         while ((line = br.readLine()) != null) {
            try {
               Search.getBLOCKS().add(Objects.requireNonNull(Block.getBlockFromName(line)));
            } catch (NullPointerException var7) {
            }
         }

         br.close();
      } catch (Exception var8) {
         var8.printStackTrace();
      }
   }

   public void saveHacks() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Modules.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));

         for (Module module : Xulu.MODULE_MANAGER.getModules()) {
            try {
               if (module.isToggled()
                  && !module.getName().matches("null")
                  && !module.getName().equals("Log Out Spot")
                  && !module.getName().equals("Freecam")
                  && !module.getName().equals("Blink")
                  && !module.getName().equals("Join/Leave msgs")
                  && !module.getName().equals("Elytra +")
                  && !module.getName().equals("Sound")) {
                  out.write(module.getName());
                  out.write("\r\n");
               }
            } catch (Exception var6) {
            }
         }

         out.close();
      } catch (Exception var7) {
      }
   }

   public void saveFriends() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Friends.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));

         for (Friend f : Friends.getFriends()) {
            try {
               out.write(f.getUsername());
               out.write("\r\n");
            } catch (Exception var6) {
            }
         }

         out.close();
      } catch (Exception var7) {
      }
   }

   public void loadFriends() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Friends.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            try {
               Friends.addFriend(line);
            } catch (Exception var7) {
            }
         }

         br.close();
      } catch (Exception var8) {
         var8.printStackTrace();
         this.saveFriends();
      }
   }

   public void saveNicks() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Nicknames.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));
         Nicknames.getAliases().forEach((name, nick) -> {
            try {
               out.write(name + ":" + nick);
               out.write("\r\n");
            } catch (Exception var4) {
            }
         });
         out.close();
      } catch (Exception var3) {
      }
   }

   public void loadNicks() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Nicknames.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            try {
               String curLine = line.trim();
               String name = curLine.split(":")[0];
               String nick = curLine.split(":")[1];
               Nicknames.addNickname(name, nick);
            } catch (Exception var9) {
            }
         }

         br.close();
      } catch (Exception var10) {
         var10.printStackTrace();
         this.saveFriends();
      }
   }

   public void saveEnemies() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Enemies.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));

         for (Enemy e : Enemies.getEnemies()) {
            try {
               out.write(e.getUsername());
               out.write("\r\n");
            } catch (Exception var6) {
            }
         }

         out.close();
      } catch (Exception var7) {
      }
   }

   public void loadEnemies() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Enemies.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            try {
               Enemies.addEnemy(line);
            } catch (Exception var7) {
            }
         }

         br.close();
      } catch (Exception var8) {
         var8.printStackTrace();
         this.saveEnemies();
      }
   }

   public void saveNewGui() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "NewGui.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));

         for (Panel p : NewGUI.panels) {
            try {
               out.write(p.title + ":" + p.x + ":" + p.y + ":" + p.extended);
               out.write("\r\n");
            } catch (Exception var6) {
            }
         }

         out.close();
      } catch (Exception var7) {
      }
   }

   public void loadNewGui() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "NewGui.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            try {
               String curLine = line.trim();
               String name = curLine.split(":")[0];
               String x = curLine.split(":")[1];
               String y = curLine.split(":")[2];
               String e = curLine.split(":")[3];
               double x1 = Double.parseDouble(x);
               double y1 = Double.parseDouble(y);
               boolean ext = Boolean.parseBoolean(e);
               Panel p = NewGUI.getPanelByName(name);
               if (p != null) {
                  p.x = x1;
                  p.y = y1;
                  p.extended = ext;
               }
            } catch (Exception var17) {
            }
         }

         br.close();
      } catch (Exception var18) {
         var18.printStackTrace();
         this.saveNewGui();
      }
   }

   public void saveHUD() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "HUD.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));

         for (Frame f : HUD.frames) {
            out.write(f.title + ":" + f.x + ":" + f.y);
            out.write("\r\n");
         }

         out.write(Xulu.hud.hudPanel.title + ":" + Xulu.hud.hudPanel.x + ":" + Xulu.hud.hudPanel.y);
         out.write("\r\n");
         out.close();
      } catch (Exception var5) {
      }
   }

   public void loadHUD() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "HUD.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            try {
               String curLine = line.trim();
               String name = curLine.split(":")[0];
               String x = curLine.split(":")[1];
               String y = curLine.split(":")[2];
               double x1 = Double.parseDouble(x);
               double y1 = Double.parseDouble(y);
               if (name.equalsIgnoreCase(Xulu.hud.hudPanel.title)) {
                  Xulu.hud.hudPanel.x = x1;
                  Xulu.hud.hudPanel.y = y1;
               }

               Frame p = HUD.getframeByName(name);
               if (p != null) {
                  p.x = x1;
                  p.y = y1;
               }

               Element e = (Element)Xulu.MODULE_MANAGER.getModuleByName(name);
               if (e != null) {
                  e.setX(x1);
                  e.setY(y1);
               }
            } catch (Exception var16) {
            }
         }

         br.close();
      } catch (Exception var17) {
         var17.printStackTrace();
         this.saveHUD();
      }
   }

   public void savePrefix() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Prefix.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));
         out.write(Command.getPrefix());
         out.write("\r\n");
         out.close();
      } catch (Exception var3) {
      }
   }

   public void loadPrefix() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Prefix.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            Command.setPrefix(line);
         }

         br.close();
      } catch (Exception var6) {
         var6.printStackTrace();
         this.savePrefix();
      }
   }

   public void saveWaypoints() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Waypoints.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));

         for (Waypoints.Waypoint waypoint : Waypoints.WAYPOINTS) {
            out.write(waypoint.getName() + ":" + waypoint.getPos().x + ":" + waypoint.getPos().y + ":" + waypoint.getPos().z + ":" + waypoint.getDimension());
            out.write("\r\n");
         }

         out.close();
      } catch (Exception var5) {
      }
   }

   public void loadWaypoints() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Waypoints.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            try {
               String curLine = line.trim();
               String name = curLine.split(":")[0];
               String x = curLine.split(":")[1];
               String y = curLine.split(":")[2];
               String z = curLine.split(":")[3];
               String dimension = curLine.split(":")[4];
               int posX = Integer.parseInt(x);
               int posY = Integer.parseInt(y);
               int posZ = Integer.parseInt(z);
               int dim = Integer.parseInt(dimension);
               Waypoints.WAYPOINTS.add(new Waypoints.Waypoint(UUID.randomUUID(), name, new BlockPos(posX, posY, posZ), null, dim));
            } catch (Exception var16) {
            }
         }

         br.close();
      } catch (Exception var17) {
         var17.printStackTrace();
         this.saveDrawn();
      }
   }

   public void saveDrawn() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Drawn.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));

         for (Module module : Xulu.MODULE_MANAGER.getModules()) {
            out.write(module.getName() + ":" + module.isDrawn());
            out.write("\r\n");
         }

         out.close();
      } catch (Exception var5) {
      }
   }

   public void loadDrawn() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Drawn.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            try {
               String curLine = line.trim();
               String name = curLine.split(":")[0];
               String isOn = curLine.split(":")[1];
               boolean drawn = Boolean.parseBoolean(isOn);
               Module m = Xulu.MODULE_MANAGER.getModuleByName(name);
               m.setDrawn(drawn);
            } catch (Exception var11) {
            }
         }

         br.close();
      } catch (Exception var12) {
         var12.printStackTrace();
         this.saveDrawn();
      }
   }

   public void writeCrash(String alah) {
      try {
         SimpleDateFormat format = new SimpleDateFormat("MM_dd_yyyy-HH_mm_ss");
         Date date = new Date();
         File file = new File(this.Eclient.getAbsolutePath(), "crashlog-".concat(format.format(date)).concat(".xen"));
         BufferedWriter outWrite = new BufferedWriter(new FileWriter(file));
         outWrite.write(alah);
         outWrite.close();
      } catch (Exception var6) {
      }
   }

   public void loadHacks() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Modules.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            for (Module m : Xulu.MODULE_MANAGER.getModules()) {
               try {
                  if (m.getName().equals(line)) {
                     m.initToggle(true);
                  }

                  if (m instanceof Element) {
                     ((Element)m).getFrame().pinned = true;
                  }
               } catch (Exception var9) {
               }
            }
         }

         br.close();
      } catch (Exception var10) {
         var10.printStackTrace();
         this.saveHacks();
      }
   }

   public void saveMacros() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Macros.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));

         for (Macro m : Xulu.MACRO_MANAGER.getMacros()) {
            out.write(m.getMacro() + ":" + m.getKey() + "\r\n");
         }

         out.close();
      } catch (Exception var5) {
      }
   }

   public void loadMacros() {
      try {
         File file = new File(this.Eclient.getAbsolutePath(), "Macros.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            try {
               String curLine = line.trim();
               String name = curLine.split(":")[0];
               String isOn = curLine.split(":")[1];
               int key = Integer.valueOf(isOn);
               if (!Xulu.MACRO_MANAGER.getMacros().contains(new Macro(name, key))) {
                  Xulu.MACRO_MANAGER.addMacro(name, key);
               }
            } catch (Exception var10) {
            }
         }

         br.close();
      } catch (Exception var11) {
         var11.printStackTrace();
         this.saveMacros();
      }
   }

   public String determineNumber(Object o) {
      if (o instanceof Integer) {
         return "INTEGER";
      } else if (o instanceof Float) {
         return "FLOAT";
      } else {
         return o instanceof Double ? "DOUBLE" : "INVALID";
      }
   }

   public void saveSettingsList() {
      try {
         File file = new File(this.EclientSettings.getAbsolutePath(), "Slider.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));

         for (Value<?> i : Xulu.VALUE_MANAGER.getValues()) {
            if (i.isNumber()) {
               out.write(i.getName() + ":" + i.getValue().toString() + ":" + i.getParentMod().getName() + "\r\n");
            }
         }

         out.close();
      } catch (Exception var8) {
      }

      try {
         File file = new File(this.EclientSettings.getAbsolutePath(), "Check.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));

         for (Value ix : Xulu.VALUE_MANAGER.getValues()) {
            if (ix.isToggle()) {
               out.write(ix.getName() + ":" + ix.getValue().toString() + ":" + ix.getParentMod().getName() + "\r\n");
            }
         }

         out.close();
      } catch (Exception var7) {
      }

      try {
         File file = new File(this.EclientSettings.getAbsolutePath(), "Combo.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));

         for (Value ixx : Xulu.VALUE_MANAGER.getValues()) {
            if (ixx.isMode()) {
               if (((String)ixx.getValue()).contains(":")) {
                  out.write(ixx.getName() + ";" + ixx.getValue().toString() + ";" + ixx.getParentMod().getName() + "\r\n");
               }

               out.write(ixx.getName() + ":" + ixx.getValue().toString() + ":" + ixx.getParentMod().getName() + "\r\n");
            }

            if (ixx.isEnum()) {
               out.write(ixx.getName() + ":" + ixx.getValue().toString() + ":" + ixx.getParentMod().getName() + "\r\n");
            }
         }

         out.close();
      } catch (Exception var6) {
      }

      try {
         File file = new File(this.EclientSettings.getAbsolutePath(), "TextBox.txt");
         BufferedWriter out = new BufferedWriter(new FileWriter(file));

         for (Value ixx : Xulu.VALUE_MANAGER.getValues()) {
            if (ixx.isText()) {
               if (((TextBox)ixx.getValue()).getText().contains(":")) {
                  out.write(ixx.getName() + ";" + ((TextBox)ixx.getValue()).getText() + ";" + ixx.getParentMod().getName() + "\r\n");
               }

               out.write(ixx.getName() + ":" + ((TextBox)ixx.getValue()).getText() + ":" + ixx.getParentMod().getName() + "\r\n");
            }
         }

         out.close();
      } catch (Exception var5) {
      }
   }

   public void loadSettingsList() {
      try {
         File file = new File(this.EclientSettings.getAbsolutePath(), "Slider.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            try {
               String curLine = line.trim();
               String name = curLine.split(":")[0];
               String isOn = curLine.split(":")[1];
               String m = curLine.split(":")[2];
               Value mod = Xulu.VALUE_MANAGER.getValueByMod(Xulu.MODULE_MANAGER.getModuleByName(m), name);
               Number type = 0;
               if (mod.getValue() instanceof Double) {
                  type = NumberUtils.createDouble(isOn);
               } else if (mod.getValue() instanceof Integer) {
                  type = NumberUtils.createInteger(isOn);
               } else if (mod.getValue() instanceof Float) {
                  type = NumberUtils.createFloat(isOn);
               } else if (mod.getValue() instanceof Long) {
                  type = NumberUtils.createLong(isOn);
               } else if (mod.getValue() instanceof Short) {
                  type = NumberUtils.createShort(isOn);
               }

               mod.setValue(type);
            } catch (Exception var15) {
            }
         }

         br.close();
      } catch (Exception var19) {
         var19.printStackTrace();
      }

      try {
         File file = new File(this.EclientSettings.getAbsolutePath(), "Check.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            try {
               String curLine = line.trim();
               String name = curLine.split(":")[0];
               String isOn = curLine.split(":")[1];
               String m = curLine.split(":")[2];
               Value mod = Xulu.VALUE_MANAGER.getValueByMod(Xulu.MODULE_MANAGER.getModuleByName(m), name);
               mod.setValue(Boolean.parseBoolean(isOn));
            } catch (Exception var14) {
            }
         }

         br.close();
      } catch (Exception var18) {
         var18.printStackTrace();
      }

      try {
         File file = new File(this.EclientSettings.getAbsolutePath(), "Combo.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            try {
               String curLine = line.trim();
               String name;
               String isOn;
               String m;
               if (curLine.contains(";")) {
                  name = curLine.split(";")[0];
                  isOn = curLine.split(";")[1];
                  m = curLine.split(";")[2];
               } else {
                  name = curLine.split(":")[0];
                  isOn = curLine.split(":")[1];
                  m = curLine.split(":")[2];
               }

               Value mod = Xulu.VALUE_MANAGER.getValueByMod(Xulu.MODULE_MANAGER.getModuleByName(m), name);
               if (mod.isEnum()) {
                  mod.setEnumValue(isOn);
               } else {
                  mod.setValue(isOn);
               }
            } catch (Exception var13) {
            }
         }

         br.close();
      } catch (Exception var17) {
         var17.printStackTrace();
      }

      try {
         File file = new File(this.EclientSettings.getAbsolutePath(), "TextBox.txt");
         FileInputStream fstream = new FileInputStream(file.getAbsolutePath());
         DataInputStream in = new DataInputStream(fstream);
         BufferedReader br = new BufferedReader(new InputStreamReader(in));

         String line;
         while ((line = br.readLine()) != null) {
            try {
               String curLinex = line.trim();
               String namex;
               String isOnx;
               String mx;
               if (curLinex.contains(";")) {
                  namex = curLinex.split(";")[0];
                  isOnx = curLinex.split(";")[1];
                  mx = curLinex.split(";")[2];
               } else {
                  namex = curLinex.split(":")[0];
                  isOnx = curLinex.split(":")[1];
                  mx = curLinex.split(":")[2];
               }

               Value mod = Xulu.VALUE_MANAGER.getValueByMod(Xulu.MODULE_MANAGER.getModuleByName(mx), namex);
               mod.setValue(new TextBox(isOnx));
            } catch (Exception var12) {
            }
         }

         br.close();
      } catch (Exception var16) {
         var16.printStackTrace();
      }
   }
}
