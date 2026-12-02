package com.elementars.eclient.gui.click;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.module.render.NewGui;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.Wrapper;
import com.elementars.eclient.util.XuluTessellator;
import com.elementars.eclient.gui.click.elements.Element;
import com.elementars.eclient.gui.click.elements.ModuleButton;
import com.elementars.eclient.gui.click.elements.menu.ElementSlider;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.gui.click.util.FontUtil;
import com.elementars.eclient.config.ValueManager;
import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class NewGUI extends GuiScreen {
   public static ArrayList<Panel> panels;
   public static ArrayList<Panel> rpanels;
   private ModuleButton mb = null;
   public ValueManager setmgr = Xulu.VALUE_MANAGER;

   public static ArrayList<Panel> getPanels() {
      return panels;
   }

   public static Panel getPanelByName(String in) {
      for (Panel p : getPanels()) {
         if (p.title.equalsIgnoreCase(in)) {
            return p;
         }
      }

      return null;
   }

   public NewGUI() {
      panels = new ArrayList<>();
      double pwidth = 100.0;
      double pheight = 13.0;
      double px = 10.0;
      double py = 10.0;
      double pyplus = pheight + 10.0;

      for (final Category c : Category.values()) {
         if (c != Category.HIDDEN && c != Category.HUD) {
            boolean isEmpty = true;

            for (Module m : Xulu.MODULE_MANAGER.getModules()) {
               if (m.getCategory().equals(c)) {
                  isEmpty = false;
               }
            }

            if (!isEmpty) {
               String title = Character.toUpperCase(c.name().toLowerCase().charAt(0)) + c.name().toLowerCase().substring(1);
               panels.add(new Panel(title, px, py, pwidth, pheight, false, this) {
                  @Override
                  public void setup() {
                     for (Module mx : Xulu.MODULE_MANAGER.getModules()) {
                        if (mx.getCategory().equals(c)) {
                           this.Elements.add(new ModuleButton(mx, this));
                        }
                     }
                  }
               });
               py += pyplus;
            }
         }
      }

      rpanels = new ArrayList<>();

      for (Panel p : panels) {
         if (!p.Elements.isEmpty()) {
            rpanels.add(p);
         }
      }

      Collections.reverse(rpanels);
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      for (Panel p : rpanels) {
         p.drawScreen(mouseX, mouseY, partialTicks);
         if (p.extended && p.visible && p.Elements != null) {
            for (ModuleButton b : p.Elements) {
               if (b.extended && b.menuelements != null && !b.menuelements.isEmpty()) {
                  double off = b.height + 1.0;
                  Color temp = ColorUtil.getClickGUIColor().darker();
                  if (NewGui.rainbowgui.getValue()) {
                     temp = new Color(Xulu.rgb).darker();
                  }

                  int outlineColor = new Color(temp.getRed(), temp.getGreen(), temp.getBlue(), 170).getRGB();

                  for (Element e : b.menuelements) {
                     if (e.set.isVisible()) {
                        e.offset = off;
                        e.update();
                        e.drawScreen(mouseX, mouseY, partialTicks);
                        off += e.height;
                     }
                  }
               }
            }
         }
      }

      ScaledResolution s = new ScaledResolution(this.mc);
      this.mb = null;

      label105:
      for (Panel px : rpanels) {
         if (px != null && px.visible && px.extended && px.Elements != null && px.Elements.size() > 0) {
            for (ModuleButton ex : px.Elements) {
               if (ex.listening) {
                  this.mb = ex;
                  break label105;
               }
            }
         }
      }

      if (this.mb != null) {
         drawRect(0, 0, this.width, this.height, -2012213232);
         GL11.glPushMatrix();
         GL11.glTranslatef(s.getScaledWidth() / 2, s.getScaledHeight() / 2, 0.0F);
         GL11.glScalef(4.0F, 4.0F, 0.0F);
         FontUtil.drawTotalCenteredStringWithShadow("Listening...", 0.0, -10.0, -1);
         GL11.glScalef(0.5F, 0.5F, 0.0F);
         FontUtil.drawTotalCenteredStringWithShadow(
            "Press 'ESCAPE' to unbind " + this.mb.mod.getName() + (this.mb.mod.getKey() > -1 ? " (" + Keyboard.getKeyName(this.mb.mod.getKey()) + ")" : ""),
            0.0,
            0.0,
            -1
         );
         GL11.glScalef(0.25F, 0.25F, 0.0F);
         FontUtil.drawTotalCenteredStringWithShadow("by HeroCode", 0.0, 20.0, -1);
         GL11.glPopMatrix();
      }

      for (Panel pxx : panels) {
         if (pxx.extended) {
            for (ModuleButton moduleButton : pxx.Elements) {
               if (!(moduleButton.mod instanceof com.elementars.eclient.gui.hud.Element) && moduleButton.isHovered(mouseX, mouseY)) {
                  if (NewGui.customfont.getValue()) {
                     Gui.drawRect(
                        mouseX + 6,
                        mouseY + 6,
                        mouseX + Xulu.cFontRenderer.getStringWidth(moduleButton.mod.getDesc()) + 11,
                        (int)(mouseY + Xulu.cFontRenderer.getHeight() + 10.0F),
                        ColorUtils.changeAlpha(ColorUtils.Colors.BLACK, NewGui.bgAlpha.getValue())
                     );
                     if (NewGui.outline.getValue()) {
                        XuluTessellator.drawRectOutline(
                           mouseX + 6,
                           mouseY + 6,
                           mouseX + Xulu.cFontRenderer.getStringWidth(moduleButton.mod.getDesc()) + 11,
                           (int)(mouseY + Xulu.cFontRenderer.getHeight() + 10.0F),
                           1.0,
                           ColorUtils.changeAlpha(ColorUtil.getClickGUIColor().getRGB(), 225)
                        );
                     }

                     Xulu.cFontRenderer.drawStringWithShadow(moduleButton.mod.getDesc(), mouseX + 8, mouseY + 7, ColorUtils.Colors.WHITE);
                  } else {
                     Gui.drawRect(
                        mouseX + 6,
                        mouseY + 6,
                        mouseX + Wrapper.getMinecraft().fontRenderer.getStringWidth(moduleButton.mod.getDesc()) + 11,
                        mouseY + Wrapper.getMinecraft().fontRenderer.FONT_HEIGHT + 10,
                        ColorUtils.changeAlpha(ColorUtils.Colors.BLACK, NewGui.bgAlpha.getValue())
                     );
                     if (NewGui.outline.getValue()) {
                        XuluTessellator.drawRectOutline(
                           mouseX + 6,
                           mouseY + 6,
                           mouseX + Wrapper.getMinecraft().fontRenderer.getStringWidth(moduleButton.mod.getDesc()) + 11,
                           mouseY + Wrapper.getMinecraft().fontRenderer.FONT_HEIGHT + 10,
                           1.0,
                           ColorUtils.changeAlpha(ColorUtil.getClickGUIColor().getRGB(), 225)
                        );
                     }

                     Wrapper.getMinecraft().fontRenderer.drawStringWithShadow(moduleButton.mod.getDesc(), mouseX + 9, mouseY + 9, ColorUtils.Colors.WHITE);
                  }
               }
            }
         }
      }

      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      if (this.mb == null) {
         for (Panel panel : rpanels) {
            if (panel.extended && panel.visible && panel.Elements != null) {
               for (ModuleButton b : panel.Elements) {
                  if (b.extended) {
                     for (Element e : b.menuelements) {
                        if (e.set.isVisible() && e.mouseClicked(mouseX, mouseY, mouseButton)) {
                           return;
                        }
                     }
                  }
               }
            }
         }

         for (Panel p : rpanels) {
            if (p.mouseClicked(mouseX, mouseY, mouseButton)) {
               return;
            }
         }

         try {
            super.mouseClicked(mouseX, mouseY, mouseButton);
         } catch (IOException var10) {
            var10.printStackTrace();
         }
      }
   }

   public void mouseReleased(int mouseX, int mouseY, int state) {
      if (this.mb == null) {
         for (Panel panel : rpanels) {
            if (panel.extended && panel.visible && panel.Elements != null) {
               for (ModuleButton b : panel.Elements) {
                  if (b.extended) {
                     for (Element e : b.menuelements) {
                        if (e.set.isVisible()) {
                           e.mouseReleased(mouseX, mouseY, state);
                        }
                     }
                  }
               }
            }
         }

         for (Panel p : rpanels) {
            p.mouseReleased(mouseX, mouseY, state);
         }

         super.mouseReleased(mouseX, mouseY, state);
      }
   }

   protected void keyTyped(char typedChar, int keyCode) {
      for (Panel p : rpanels) {
         if (p != null && p.visible && p.extended && p.Elements != null && p.Elements.size() > 0) {
            for (ModuleButton e : p.Elements) {
               try {
                  if (e.keyTyped(typedChar, keyCode)) {
                     return;
                  }
               } catch (IOException var9) {
                  var9.printStackTrace();
               }
            }
         }
      }

      try {
         super.keyTyped(typedChar, keyCode);
      } catch (IOException var8) {
         var8.printStackTrace();
      }
   }

   public void handleMouseInput() throws IOException {
      int scrollAmount = 5;
      if (Mouse.getEventDWheel() > 0) {
         for (Panel p : rpanels) {
            p.y += scrollAmount;
         }
      }

      if (Mouse.getEventDWheel() < 0) {
         for (Panel p : rpanels) {
            p.y -= scrollAmount;
         }
      }

      super.handleMouseInput();
   }

   public void initGui() {
      if (OpenGlHelper.shadersSupported && this.mc.getRenderViewEntity() instanceof EntityPlayer && NewGui.blur.getValue()) {
         if (this.mc.entityRenderer.getShaderGroup() != null) {
            this.mc.entityRenderer.getShaderGroup().deleteShaderGroup();
         }

         this.mc.entityRenderer.loadShader(new ResourceLocation("shaders/post/blur.json"));
      }
   }

   public void onGuiClosed() {
      if (this.mc.entityRenderer.getShaderGroup() != null) {
         this.mc.entityRenderer.getShaderGroup().deleteShaderGroup();
      }

      for (Panel panel : rpanels) {
         if (panel.extended && panel.visible && panel.Elements != null) {
            for (ModuleButton b : panel.Elements) {
               if (b.extended) {
                  for (Element e : b.menuelements) {
                     if (e instanceof ElementSlider) {
                        ((ElementSlider)e).dragging = false;
                     }
                  }
               }
            }
         }
      }
   }

   public void closeAllSettings() {
      for (Panel p : rpanels) {
         if (p != null && p.visible && p.extended && p.Elements != null && p.Elements.size() > 0) {
            for (ModuleButton e : p.Elements) {
               e.extended = false;
            }
         }
      }
   }
}
