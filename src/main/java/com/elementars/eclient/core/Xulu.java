package com.elementars.eclient.core;

import com.elementars.eclient.cape.Capes;
import com.elementars.eclient.command.Command;
import com.elementars.eclient.command.CommandManager;
import com.elementars.eclient.event.EventManager;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.AnnouncerRegistry;
import com.elementars.eclient.event.events.EventKey;
import com.elementars.eclient.event.events.KeyRegistry;
import com.elementars.eclient.gui.font.CFontManager;
import com.elementars.eclient.gui.font.FontInit;
import com.elementars.eclient.gui.font.XFontRenderer;
import com.elementars.eclient.gui.font.custom.CustomFont;
import com.elementars.eclient.gui.font.rainbow.RainbowCycle;
import com.elementars.eclient.gui.hud.HUD;
import com.elementars.eclient.macro.MacroManager;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.module.ModuleManager;
import com.elementars.eclient.module.core.Global;
import com.elementars.eclient.util.ColorTextUtils;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.ConnectionUtil;
import com.elementars.eclient.util.GLSLSandboxShader;
import com.elementars.eclient.util.Helper;
import com.elementars.eclient.util.LagCompensator;
import com.elementars.eclient.util.LagUtil;
import com.elementars.eclient.util.TaskScheduler;
import com.mojang.realmsclient.gui.ChatFormatting;
import com.elementars.eclient.gui.click.NewGUI;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.config.ValueManager;
import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.text.DecimalFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Post;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.Display;

@Mod(
   modid = "eclient",
   name = "Xulu",
   version = "v1.5.2"
)
public class Xulu implements Helper {
   public static final String id = "eclient";
   public static final String name = "Xulu";
   public static final String version = "v1.5.2";
   public static final String creator = "Elementars";
   public Minecraft mc = Minecraft.getMinecraft();
   public static DecimalFormat df = new DecimalFormat("##,###,###,###,##0.00");
   public static RainbowCycle rainbowCycle = new RainbowCycle();
   public static GLSLSandboxShader backgroundShader;
   public static long initTime;
   @Instance
   public static Xulu INSTANCE;
   private DiscordRP discordRP = new DiscordRP();
   public static final TaskScheduler TASK_SCHEDULER = new TaskScheduler();
   public static final ValueManager VALUE_MANAGER = new ValueManager();
   public static final EventManager EVENT_MANAGER = new EventManager();
   public static final ModuleManager MODULE_MANAGER = new ModuleManager();
   public static final MacroManager MACRO_MANAGER = new MacroManager();
   public static final CommandManager COMMAND_MANAGER = new CommandManager();
   public static NewGUI newGUI;
   public static HUD hud;
   public static boolean CustomFont;
   public static int rgb;
   public static CFontManager cFontRenderer;
   private boolean shownLag = false;
   private int beginY;
   private int endY;
   private int yCount;

   public static String[] getFonts() {
      return GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
   }

   public static String getCorrectFont(String stringIn) {
      for (String s : getFonts()) {
         if (s.equalsIgnoreCase(stringIn)) {
            return s;
         }
      }

      return null;
   }

   public static void setCFontRenderer(String stringIn, int size) {
      try {
         if (getCorrectFont(stringIn) == null) {
            Command.sendChatMessage("Invalid font!");
            return;
         }

         if (stringIn.equalsIgnoreCase("Comfortaa Regular")) {
            CFontManager.customFont = new CustomFont(new Font("Comfortaa Regular", 0, size), true, false);
            return;
         }

         CFontManager.customFont = new CustomFont(new Font(getCorrectFont(stringIn), 0, size), true, false);
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   public static void setcFontRendererDefault() {
      try {
         CFontManager.customFont = new CustomFont(new Font("Verdana", 0, 18), true, false);
      } catch (Exception var1) {
         var1.printStackTrace();
      }
   }

   public static void setXdolfFontRenderer(String stringIn, int size) {
      try {
         if (getCorrectFont(stringIn) == null && !stringIn.equalsIgnoreCase("Xulu")) {
            Command.sendChatMessage("Invalid font!");
            return;
         }

         CFontManager.xFontRenderer = new XFontRenderer(new Font(getCorrectFont(stringIn), 0, size), true, 8);
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   public static void setXdolfFontRendererDefault() {
      try {
         CFontManager.xFontRenderer = new XFontRenderer(new Font("Verdana", 0, 36), true, 8);
      } catch (Exception var1) {
         var1.printStackTrace();
      }
   }

   @EventHandler
   public void init(FMLInitializationEvent event) {
      System.out.println("[Xulu] Starting client, v1.5.2, created by Elementars");
      Display.setTitle("Xulu v1.5.2");
      this.discordRP.start();
      ColorTextUtils.initColors();
      Capes.getUsersCape();
      FontInit fontInit = new FontInit();
      fontInit.initFonts();
      MODULE_MANAGER.init();
      COMMAND_MANAGER.init();
      cFontRenderer = new CFontManager();
      fileManager.loadDummy();
      newGUI = new NewGUI();
      hud = new HUD();
      HUD.registerElements();
      hud.refreshPanel();
      LagCompensator.INSTANCE = new LagCompensator();
      LagUtil.INSTANCE = new LagUtil();
      ConnectionUtil.INSTANCE = new ConnectionUtil();
      fileManager.loadHacks();
      fileManager.loadDrawn();
      fileManager.loadSettingsList();
      fileManager.loadBinds();
      fileManager.loadMacros();
      fileManager.loadPrefix();
      fileManager.loadNewGui();
      fileManager.loadFriends();
      fileManager.loadEnemies();
      fileManager.loadHUD();
      fileManager.loadFont();
      fileManager.loadStickyNote();
      fileManager.loadWelcomeMessage();
      fileManager.loadXray();
      fileManager.loadSearch();
      fileManager.loadWaypoints();
      fileManager.loadNicks();
      EVENT_BUS.register(new KeyRegistry());
      EVENT_BUS.register(this);
      AnnouncerRegistry.initAnnouncer();
      EVENT_MANAGER.register(this);
      rgb = Color.HSBtoRGB(0.01F, Global.rainbowSaturation.getValue().intValue() / 255.0F, Global.rainbowLightness.getValue().intValue() / 255.0F);
   }

   @SubscribeEvent
   public void onRenderGui(Post event) {
      CustomFont = MODULE_MANAGER.getModule(com.elementars.eclient.module.core.CustomFont.class).isToggled();
      if (this.beginY != (CustomFont ? -cFontRenderer.getHeight() : -fontRenderer.FONT_HEIGHT)) {
         this.beginY = CustomFont ? (int)(-cFontRenderer.getHeight()) : -fontRenderer.FONT_HEIGHT;
      }

      if (this.endY != 3.0F) {
         this.endY = 3;
      }

      ScaledResolution s = new ScaledResolution(this.mc);
      Xulu.Rainbow.updateRainbow();
      rgb = Xulu.Rainbow.rgb;
      if (event.getType() == ElementType.HOTBAR) {
         if (!VALUE_MANAGER.<Boolean>getValueByName("Rainbow Watermark").getValue()) {
            rgb = ColorUtil.getClickGUIColor().getRGB();
         }

         String playername = this.mc.player.getName();
         int height = s.getScaledHeight() - 3;
         if (Global.coordinates.getValue()) {
            String coords = df.format(this.mc.player.posX)
               + ChatFormatting.GRAY
               + ", "
               + ChatFormatting.RESET
               + df.format(this.mc.player.posY)
               + ChatFormatting.GRAY
               + ", "
               + ChatFormatting.RESET
               + df.format(this.mc.player.posZ)
               + ChatFormatting.GRAY
               + " ["
               + ChatFormatting.RESET
               + (
                  this.mc.player.dimension == -1
                     ? df.format(this.mc.player.posX * 8.0)
                        + ChatFormatting.GRAY
                        + ", "
                        + ChatFormatting.RESET
                        + df.format(this.mc.player.posY)
                        + ChatFormatting.GRAY
                        + ", "
                        + ChatFormatting.RESET
                        + df.format(this.mc.player.posZ * 8.0)
                     : df.format(this.mc.player.posX / 8.0)
                        + ChatFormatting.GRAY
                        + ", "
                        + ChatFormatting.RESET
                        + df.format(this.mc.player.posY)
                        + ChatFormatting.GRAY
                        + ", "
                        + ChatFormatting.RESET
                        + df.format(this.mc.player.posZ / 8.0)
               )
               + ChatFormatting.GRAY
               + "]";
            if (CustomFont) {
               cFontRenderer.drawStringWithShadow(
                  coords,
                  3.0,
                  height - cFontRenderer.getHeight() - 1.0F - (this.mc.ingameGUI.getChatGUI().getChatOpen() ? 11 : 0),
                  ColorUtils.changeAlpha(Color.white.getRGB(), Global.hudAlpha.getValue())
               );
            } else {
               fontRenderer.drawStringWithShadow(
                  coords,
                  3.0F,
                  height - fontRenderer.FONT_HEIGHT - (this.mc.ingameGUI.getChatGUI().getChatOpen() ? 11 : 0),
                  ColorUtils.changeAlpha(Color.white.getRGB(), Global.hudAlpha.getValue())
               );
            }
         }

         if (Global.direction.getValue()) {
            if (CustomFont) {
               cFontRenderer.drawStringWithShadow(
                  this.getFacing(this.mc.player.getHorizontalFacing().getName().toUpperCase()),
                  3.0,
                  height - cFontRenderer.getHeight() - (Global.coordinates.getValue() ? 11 : 1) - (this.mc.ingameGUI.getChatGUI().getChatOpen() ? 11 : 0),
                  ColorUtils.changeAlpha(Color.white.getRGB(), Global.hudAlpha.getValue())
               );
            } else {
               fontRenderer.drawStringWithShadow(
                  this.getFacing(this.mc.player.getHorizontalFacing().getName().toUpperCase()),
                  3.0F,
                  height - fontRenderer.FONT_HEIGHT - (Global.coordinates.getValue() ? 10 : 0) - (this.mc.ingameGUI.getChatGUI().getChatOpen() ? 11 : 0),
                  ColorUtils.changeAlpha(Color.white.getRGB(), Global.hudAlpha.getValue())
               );
            }
         }

         if (Global.showLag.getValue() && !this.mc.isIntegratedServerRunning()) {
            if (LagUtil.INSTANCE.getLastTimeDiff() != 0L && LagUtil.INSTANCE.getLastTimeDiff() > 5000L) {
               String text = String.format("Server has been lagging for %01.1fs", (float)(LagUtil.INSTANCE.getLastTimeDiff() - 1000L) / 1000.0F);
               if (!this.shownLag) {
                  this.yCount = this.beginY;
               }

               if (CustomFont) {
                  cFontRenderer.drawStringWithShadow(
                     text,
                     s.getScaledWidth() / 2 - cFontRenderer.getStringWidth(text) / 2,
                     this.yCount,
                     Global.lagColor.getValue().equalsIgnoreCase("Default") ? Color.LIGHT_GRAY.getRGB() : ColorUtil.getClickGUIColor().getRGB()
                  );
               } else {
                  fontRenderer.drawStringWithShadow(
                     text,
                     s.getScaledWidth() / 2 - fontRenderer.getStringWidth(text) / 2,
                     this.yCount,
                     Global.lagColor.getValue().equalsIgnoreCase("Default") ? Color.LIGHT_GRAY.getRGB() : ColorUtil.getClickGUIColor().getRGB()
                  );
               }

               this.shownLag = true;
               if (this.yCount != this.endY) {
                  this.yCount++;
               }
            } else if (this.shownLag) {
               String textx = "Server has been lagging for 0.0s";
               if (CustomFont) {
                  cFontRenderer.drawStringWithShadow(
                     textx,
                     s.getScaledWidth() / 2 - cFontRenderer.getStringWidth(textx) / 2,
                     this.yCount,
                     Global.lagColor.getValue().equalsIgnoreCase("Default") ? Color.LIGHT_GRAY.getRGB() : ColorUtil.getClickGUIColor().getRGB()
                  );
               } else {
                  fontRenderer.drawStringWithShadow(
                     textx,
                     s.getScaledWidth() / 2 - fontRenderer.getStringWidth(textx) / 2,
                     this.yCount,
                     Global.lagColor.getValue().equalsIgnoreCase("Default") ? Color.LIGHT_GRAY.getRGB() : ColorUtil.getClickGUIColor().getRGB()
                  );
               }

               if (this.yCount != this.beginY) {
                  this.yCount--;
               } else {
                  this.shownLag = false;
               }
            }
         }
      }
   }

   public static void save() {
      fileManager.saveHacks();
      fileManager.saveBinds();
      fileManager.saveDrawn();
      fileManager.saveSettingsList();
      fileManager.saveMacros();
      fileManager.savePrefix();
      fileManager.saveNewGui();
      fileManager.saveFriends();
      fileManager.saveEnemies();
      fileManager.saveHUD();
      fileManager.saveFont();
      fileManager.saveStickyNote();
      fileManager.saveWelcomeMessage();
      fileManager.saveDummy();
      fileManager.saveXray();
      fileManager.saveSearch();
      fileManager.saveWaypoints();
      fileManager.saveNicks();
      System.out.println("Xulu Saved!");
   }

   public static void load() {
      fileManager.loadHacks();
      fileManager.loadBinds();
      fileManager.loadDrawn();
      fileManager.loadSettingsList();
      fileManager.loadMacros();
      fileManager.loadPrefix();
      fileManager.loadNewGui();
      fileManager.loadFriends();
      fileManager.loadEnemies();
      fileManager.loadHUD();
      fileManager.loadFont();
      fileManager.loadStickyNote();
      fileManager.loadWelcomeMessage();
      fileManager.loadDummy();
      fileManager.loadXray();
      fileManager.loadSearch();
      fileManager.loadWaypoints();
      fileManager.loadNicks();
      System.out.println("Xulu Loaded!");
   }

   public void stopClient() {
      save();
      MODULE_MANAGER.getModules().forEach(Module::destroy);
      EVENT_MANAGER.unregister(this);
   }

   private String getFacing(String in) {
      String facing = getTitle(in);
      String add;
      if (in.equalsIgnoreCase("North")) {
         add = " §7[§r-Z§7]";
      } else if (in.equalsIgnoreCase("East")) {
         add = " §7[§r+X§7]";
      } else if (in.equalsIgnoreCase("South")) {
         add = " §7[§r+Z§7]";
      } else if (in.equalsIgnoreCase("West")) {
         add = " §7[§r-X§7]";
      } else {
         add = " ERROR";
      }

      return facing + add;
   }

   public static String getTitle(String in) {
      return Character.toUpperCase(in.toLowerCase().charAt(0)) + in.toLowerCase().substring(1);
   }

   @EventTarget
   public void onKey(EventKey eventKey) {
      MACRO_MANAGER.runMacros(eventKey.getKey());
      MODULE_MANAGER.getModules().stream().filter(module -> module.getKey() == eventKey.getKey()).forEach(Module::toggle);
   }

   public static class Rainbow {
      private static int rgb;
      public static int a;
      public static int r;
      public static int g;
      public static int b;
      static float hue = 0.01F;

      public static void updateRainbow() {
         rgb = Color.HSBtoRGB(hue, Global.rainbowSaturation.getValue().intValue() / 255.0F, Global.rainbowLightness.getValue().intValue() / 255.0F);
         a = rgb >>> 24 & 0xFF;
         r = rgb >>> 16 & 0xFF;
         g = rgb >>> 8 & 0xFF;
         b = rgb & 0xFF;
         hue = hue + Global.rainbowspeed2.getValue().intValue() / 100000.0F;
         if (hue > 1.0F) {
            hue--;
         }
      }
   }
}
