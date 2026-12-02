package com.elementars.eclient.gui.hud;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.module.render.NewGui;
import com.elementars.eclient.gui.click.Panel;
import com.elementars.eclient.gui.click.elements.ModuleButton;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.config.ValueManager;
import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Mouse;

public class HUD extends GuiScreen {
   public static ArrayList<Frame> frames;
   public static ArrayList<Frame> rframes;
   public Panel hudPanel;
   private ModuleButton mb = null;
   public ValueManager setmgr = Xulu.VALUE_MANAGER;

   public static ArrayList<Frame> getFrames() {
      return frames;
   }

   public static Frame getframeByName(String in) {
      for (Frame f : getFrames()) {
         if (f.title.equalsIgnoreCase(in)) {
            return f;
         }
      }

      return null;
   }

   public static void registerElements() {
      for (Module m : Xulu.MODULE_MANAGER.getModules()) {
         if (m instanceof Element) {
            ((Element)m).registerFrame();
         }
      }
   }

   public void refreshPanel() {
      this.hudPanel = new Panel("Elements", 10.0, 10.0, 100.0, 13.0, true, Xulu.newGUI) {
         @Override
         public void setup() {
            for (Module m : Xulu.MODULE_MANAGER.getModules()) {
               if (m.getCategory().equals(Category.HUD) || m instanceof Element) {
                  this.Elements.add(new ModuleButton(m, this));
               }
            }
         }
      };
   }

   public HUD() {
      frames = new ArrayList<>();
      double pwidth = 80.0;
      double pheight = 15.0;
      double px = 10.0;
      double py = 10.0;
      double pyplus = pheight + 10.0;
      frames.add(new Frame("PvPInfo", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("Totems", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("Obsidian", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("Crystals", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("Gapples", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("InvPreview", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("TextRadar", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("FeatureList", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("Player", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("Welcome", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("OldName", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("TheGoons", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("Potions", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("StickyNotes", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("Exp", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("HoleHud", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("Info", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("Armor", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("CraftingPreview", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("GodInfo", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("Watermark", 2.0, 2.0, pwidth, pheight, false, this));
      frames.add(new Frame("Logo", px, py, pwidth, pheight, false, this));
      frames.add(new Frame("Target", px, py, pwidth, pheight, false, this));
      rframes = new ArrayList<>();

      for (Frame f : frames) {
         rframes.add(f);
      }

      Collections.reverse(rframes);
      this.hudPanel = new Panel("Elements", px, py, 100.0, 13.0, true, Xulu.newGUI) {
         @Override
         public void setup() {
            for (Module m : Xulu.MODULE_MANAGER.getModules()) {
               if (m.getCategory().equals(Category.HUD) || m instanceof Element) {
                  System.out.println("[HUD] We adding a modulebutton");
                  this.Elements.add(new ModuleButton(m, this));
               }
            }
         }
      };
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.hudPanel.drawScreen(mouseX, mouseY, partialTicks);
      if (this.hudPanel.extended && this.hudPanel.visible && this.hudPanel.Elements != null) {
         for (ModuleButton b : this.hudPanel.Elements) {
            if (b.extended && b.menuelements != null && !b.menuelements.isEmpty()) {
               double off = b.height + 1.0;
               Color temp = ColorUtil.getClickGUIColor().darker();
               if (NewGui.rainbowgui.getValue()) {
                  temp = new Color(Xulu.rgb).darker();
               }

               int outlineColor = new Color(temp.getRed(), temp.getGreen(), temp.getBlue(), 170).getRGB();

               for (com.elementars.eclient.gui.click.elements.Element e : b.menuelements) {
                  e.offset = off;
                  e.update();
                  e.drawScreen(mouseX, mouseY, partialTicks);
                  off += e.height;
               }
            }
         }
      }

      this.mb = null;
      if (this.hudPanel != null && this.hudPanel.visible && this.hudPanel.extended && this.hudPanel.Elements != null && this.hudPanel.Elements.size() > 0) {
         for (ModuleButton e : this.hudPanel.Elements) {
            if (e.listening) {
               this.mb = e;
               break;
            }
         }
      }

      for (Frame f : frames) {
         f.drawScreen(mouseX, mouseY, partialTicks);
      }

      new ScaledResolution(this.mc);
      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      if (this.hudPanel.extended && this.hudPanel.visible && this.hudPanel.Elements != null) {
         for (ModuleButton b : this.hudPanel.Elements) {
            if (b.extended) {
               for (com.elementars.eclient.gui.click.elements.Element e : b.menuelements) {
                  if (e.mouseClicked(mouseX, mouseY, mouseButton)) {
                     return;
                  }
               }
            }
         }
      }

      if (!this.hudPanel.mouseClicked(mouseX, mouseY, mouseButton)) {
         for (Frame f : frames) {
            if (f.mouseClicked(mouseX, mouseY, mouseButton)) {
               return;
            }
         }

         try {
            super.mouseClicked(mouseX, mouseY, mouseButton);
         } catch (IOException var8) {
            var8.printStackTrace();
         }
      }
   }

   public void mouseReleased(int mouseX, int mouseY, int state) {
      if (this.hudPanel.extended && this.hudPanel.visible && this.hudPanel.Elements != null) {
         for (ModuleButton b : this.hudPanel.Elements) {
            if (b.extended) {
               for (com.elementars.eclient.gui.click.elements.Element e : b.menuelements) {
                  e.mouseReleased(mouseX, mouseY, state);
               }
            }
         }
      }

      this.hudPanel.mouseReleased(mouseX, mouseY, state);

      for (Frame p : rframes) {
         p.mouseReleased(mouseX, mouseY, state);
      }

      super.mouseReleased(mouseX, mouseY, state);
   }

   protected void keyTyped(char typedChar, int keyCode) {
      try {
         super.keyTyped(typedChar, keyCode);
      } catch (IOException var4) {
         var4.printStackTrace();
      }
   }

   public void handleMouseInput() throws IOException {
      int scrollAmount = 5;
      if (Mouse.getEventDWheel() > 0) {
         for (Frame p : rframes) {
            p.y += scrollAmount;
         }

         this.hudPanel.y += scrollAmount;
      }

      if (Mouse.getEventDWheel() < 0) {
         for (Frame p : rframes) {
            p.y -= scrollAmount;
         }

         this.hudPanel.y -= scrollAmount;
      }

      super.handleMouseInput();
   }
}
