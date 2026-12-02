package com.elementars.eclient.gui.click;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.core.Global;
import com.elementars.eclient.module.render.NewGui;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.XuluTessellator;
import com.elementars.eclient.gui.click.elements.Element;
import com.elementars.eclient.gui.click.elements.ModuleButton;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.gui.click.util.FontUtil;
import java.awt.Color;
import java.util.ArrayList;
import net.minecraft.client.gui.Gui;

public class Panel {
   public String title;
   public double x;
   public double y;
   private double x2;
   private double y2;
   public double width;
   public double height;
   public boolean dragging;
   public boolean extended;
   public boolean visible;
   public ArrayList<ModuleButton> Elements = new ArrayList<>();
   public NewGUI clickgui;
   public int rgb;

   public Panel(String ititle, double ix, double iy, double iwidth, double iheight, boolean iextended, NewGUI parent) {
      this.title = ititle;
      this.x = ix;
      this.y = iy;
      this.width = iwidth;
      this.height = iheight;
      this.extended = iextended;
      this.dragging = false;
      this.visible = true;
      this.clickgui = parent;
      this.setup();
   }

   public void setup() {
   }

   public int updateRainbow(int IN) {
      float hue2 = Color.RGBtoHSB(new Color(IN).getRed(), new Color(IN).getGreen(), new Color(IN).getBlue(), null)[0];
      hue2 += NewGui.rainbowspeed.getValue().intValue() / 1000.0F;
      if (hue2 > 1.0F) {
         hue2--;
      }

      return Color.HSBtoRGB(hue2, Global.rainbowSaturation.getValue().intValue() / 255.0F, Global.rainbowLightness.getValue().intValue() / 255.0F);
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if (this.visible) {
         if (this.dragging) {
            this.x = this.x2 + mouseX;
            this.y = this.y2 + mouseY;
         }

         this.rgb = Xulu.rgb;
         Color temp = ColorUtil.getClickGUIColor();
         int outlineColor = new Color(temp.getRed(), temp.getGreen(), temp.getBlue(), 200).getRGB();
         if (NewGui.rainbowgui.getValue()) {
            outlineColor = ColorUtils.changeAlpha(this.rgb, 200);
         }

         int trueOutline = ColorUtils.changeAlpha(outlineColor, 225);
         Gui.drawRect((int)this.x, (int)this.y, (int)(this.x + this.width), (int)(this.y + this.height), ColorUtils.changeAlpha(ColorUtils.Colors.BLACK, 225));
         Gui.drawRect((int)this.x, (int)this.y, (int)(this.x + this.width), (int)(this.y + this.height), outlineColor);
         Gui.drawRect((int)(this.x + 4.0), (int)(this.y + 2.0), (int)(this.x + 4.3), (int)(this.y + this.height - 2.0), -5592406);
         if (this.extended) {
            Gui.drawRect(
               (int)this.x,
               (int)(this.y + this.height - 1.0),
               (int)(this.x + this.width),
               (int)(this.y + this.height),
               ColorUtils.changeAlpha(ColorUtils.Colors.BLACK, 30)
            );
         }

         if (NewGui.outline.getValue()) {
            if (this.extended) {
               XuluTessellator.drawRectOutline(
                  (int)this.x - 1,
                  (int)this.y - 1,
                  (int)(this.x + this.width) + 1,
                  (int)(this.y + this.height),
                  (int)this.x,
                  (int)this.y,
                  (int)(this.x + this.width),
                  (int)(this.y + this.height),
                  trueOutline
               );
            } else {
               XuluTessellator.drawRectOutline((int)this.x, (int)this.y, (int)(this.x + this.width), (int)(this.y + this.height), 1.0, trueOutline);
            }
         }

         if (NewGui.customfont.getValue()) {
            Xulu.cFontRenderer.drawStringWithShadow(this.title, (float)(this.x + 4.0), (float)(this.y + this.height / 2.0 - 4.0), -1052689);
         } else {
            FontUtil.drawStringWithShadow(this.title, this.x + 4.0, this.y + this.height / 2.0 - 4.0, -1052689);
         }

         if (this.extended && !this.Elements.isEmpty()) {
            double startY = this.y + this.height;
            int epanelcolor = ColorUtils.changeAlpha(ColorUtils.Colors.BLACK, NewGui.bgAlpha.getValue());
            int mcolor = ColorUtils.changeAlpha(ColorUtil.getClickGUIColor().getRGB(), 30);

            for (ModuleButton et : this.Elements) {
               if (NewGui.rainbowgui.getValue()) {
                  trueOutline = ColorUtils.changeAlpha(this.rgb = this.updateRainbow(this.rgb), 225);
               }

               Gui.drawRect((int)this.x, (int)startY, (int)(this.x + this.width), (int)(startY + et.height + 1.0), epanelcolor);
               if (NewGui.outline.getValue()) {
                  if (this.Elements.indexOf(et) == this.Elements.size() - 1 && !et.extended) {
                     XuluTessellator.drawRectOutline(
                        (int)this.x - 1,
                        (int)startY,
                        (int)(this.x + this.width) + 1,
                        (int)(startY + et.height + 1.0) + 1,
                        (int)this.x,
                        (int)startY,
                        (int)(this.x + this.width),
                        (int)(startY + et.height + 1.0),
                        trueOutline
                     );
                  } else {
                     XuluTessellator.drawRectOutline(
                        (int)this.x - 1,
                        (int)startY,
                        (int)(this.x + this.width) + 1,
                        (int)(startY + et.height + 1.0),
                        (int)this.x,
                        (int)startY,
                        (int)(this.x + this.width),
                        (int)(startY + et.height + 1.0),
                        trueOutline
                     );
                  }
               }

               if (NewGui.moduleSetting.getValue().equalsIgnoreCase("MiniButton")) {
                  Gui.drawRect((int)this.x + 2, (int)startY + 1, (int)(this.x + this.width) - 2, (int)(startY + et.height), mcolor);
               }

               et.x = this.x + 2.0;
               et.y = startY;
               et.width = this.width - 4.0;
               et.drawScreen(mouseX, mouseY, partialTicks);
               startY += et.height + 1.0;
               if (et.extended) {
                  for (Element e : et.menuelements) {
                     if (e.set.isVisible()) {
                        Gui.drawRect((int)this.x, (int)startY, (int)(this.x + this.width), (int)(startY + et.height + 1.0), epanelcolor);
                        if (NewGui.outline.getValue()) {
                           if (this.Elements.indexOf(et) == this.Elements.size() - 1 && et.menuelements.indexOf(e) == et.menuelements.size() - 1) {
                              XuluTessellator.drawRectOutline(
                                 (int)this.x - 1,
                                 (int)startY,
                                 (int)(this.x + this.width) + 1,
                                 (int)(startY + et.height + 1.0) + 1,
                                 (int)this.x,
                                 (int)startY,
                                 (int)(this.x + this.width),
                                 (int)(startY + et.height + 1.0),
                                 trueOutline
                              );
                           } else {
                              XuluTessellator.drawRectOutline(
                                 (int)this.x - 1,
                                 (int)startY,
                                 (int)(this.x + this.width) + 1,
                                 (int)(startY + et.height + 1.0),
                                 (int)this.x,
                                 (int)startY,
                                 (int)(this.x + this.width),
                                 (int)(startY + et.height + 1.0),
                                 trueOutline
                              );
                           }
                        }

                        startY += et.height + 1.0;
                     }
                  }
               }
            }

            Gui.drawRect((int)this.x, (int)(startY + 1.0), (int)(this.x + this.width), (int)(startY + 1.0), epanelcolor);
         }
      }
   }

   public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
      if (!this.visible) {
         return false;
      } else if (mouseButton == 0 && this.isHovered(mouseX, mouseY)) {
         this.x2 = this.x - mouseX;
         this.y2 = this.y - mouseY;
         this.dragging = true;
         return true;
      } else if (mouseButton == 1 && this.isHovered(mouseX, mouseY)) {
         this.extended = !this.extended;
         return true;
      } else {
         if (this.extended) {
            for (ModuleButton et : this.Elements) {
               if (et.mouseClicked(mouseX, mouseY, mouseButton)) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public void mouseReleased(int mouseX, int mouseY, int state) {
      if (this.visible) {
         if (state == 0) {
            this.dragging = false;
         }
      }
   }

   public boolean isHovered(int mouseX, int mouseY) {
      return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y && mouseY <= this.y + this.height;
   }
}
