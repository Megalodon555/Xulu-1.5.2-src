package com.elementars.eclient.gui.click.elements.menu;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.render.NewGui;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.gui.click.elements.Element;
import com.elementars.eclient.gui.click.elements.ModuleButton;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.gui.click.util.FontUtil;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.math.MathHelper;

public class ElementSlider extends Element {
   public boolean dragging;

   public ElementSlider(ModuleButton iparent, Value iset) {
      this.parent = iparent;
      this.set = iset;
      this.dragging = false;
      super.setup();
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if (NewGui.sliderSetting.getValue().equalsIgnoreCase("Line")) {
         String displayval;
         if (this.set.getValue() instanceof Integer) {
            displayval = "" + Math.round(((Integer)this.set.getValue()).intValue() * 100.0) / 100.0;
         } else if (this.set.getValue() instanceof Short) {
            displayval = "" + Math.round(((Short)this.set.getValue()).shortValue() * 100.0) / 100.0;
         } else if (this.set.getValue() instanceof Long) {
            displayval = "" + Math.round(((Long)this.set.getValue()).longValue() * 100.0) / 100.0;
         } else if (this.set.getValue() instanceof Float) {
            displayval = "" + Math.round(((Float)this.set.getValue()).floatValue() * 100.0) / 100.0;
         } else if (this.set.getValue() instanceof Double) {
            displayval = "" + Math.round((Double)this.set.getValue() * 100.0) / 100.0;
         } else {
            displayval = "";
         }

         boolean hoveredORdragged = this.isSliderHovered(mouseX, mouseY) || this.dragging;
         Color temp = ColorUtil.getClickGUIColor();
         if (NewGui.rainbowgui.getValue()) {
            temp = new Color(Xulu.rgb).darker();
         }

         int color = new Color(temp.getRed(), temp.getGreen(), temp.getBlue(), hoveredORdragged ? 225 : 225).getRGB();
         int color2 = new Color(temp.getRed(), temp.getGreen(), temp.getBlue(), hoveredORdragged ? 225 : 225).getRGB();
         double percentBar;
         if (this.set.getValue() instanceof Integer) {
            double value = ((Integer)this.set.getValue()).intValue();
            percentBar = (value - ((Integer)this.set.getMin()).intValue()) / ((Integer)this.set.getMax() - (Integer)this.set.getMin());
         } else if (this.set.getValue() instanceof Short) {
            double value = ((Short)this.set.getValue()).shortValue();
            percentBar = (value - ((Short)this.set.getMin()).shortValue()) / ((Short)this.set.getMax() - (Short)this.set.getMin());
         } else if (this.set.getValue() instanceof Long) {
            double value = ((Long)this.set.getValue()).longValue();
            percentBar = (value - ((Long)this.set.getMin()).longValue()) / ((Long)this.set.getMax() - (Long)this.set.getMin());
         } else if (this.set.getValue() instanceof Float) {
            percentBar = ((Float)this.set.getValue() - (Float)this.set.getMin()) / ((Float)this.set.getMax() - (Float)this.set.getMin());
         } else if (this.set.getValue() instanceof Double) {
            percentBar = ((Double)this.set.getValue() - (Double)this.set.getMin()) / ((Double)this.set.getMax() - (Double)this.set.getMin());
         } else {
            percentBar = 0.0;
         }

         Gui.drawRect((int)this.x, (int)this.y, (int)(this.x + this.width), (int)(this.y + this.height), ColorUtils.changeAlpha(ColorUtils.Colors.BLACK, 30));
         if (NewGui.customfont.getValue()) {
            Xulu.cFontRenderer.drawString(this.setstrg, (float)(this.x + 2.0), (float)(this.y + 2.0), -1);
            Xulu.cFontRenderer.drawString(displayval, (float)(this.x + this.width - Xulu.cFontRenderer.getStringWidth(displayval)), (float)(this.y + 2.0), -1);
         } else {
            FontUtil.drawString(this.setstrg, this.x + 2.0, this.y + 2.0, -1);
            FontUtil.drawString(displayval, this.x + this.width - FontUtil.getStringWidth(displayval), this.y + 2.0, -1);
         }

         Gui.drawRect((int)this.x, (int)(this.y + 12.0), (int)(this.x + this.width), (int)(this.y + 13.5), ColorUtils.changeAlpha(-15724528, 30));
         Gui.drawRect((int)this.x, (int)(this.y + 12.0), (int)(this.x + percentBar * this.width), (int)(this.y + 13.5), color);
         if (percentBar > 0.0 && percentBar < 1.0) {
            Gui.drawRect(
               (int)(this.x + percentBar * this.width - 1.0),
               (int)(this.y + 12.0),
               (int)(this.x + Math.min(percentBar * this.width, this.width)),
               (int)(this.y + 13.5),
               color2
            );
         }

         if (this.dragging) {
            Double val;
            if (this.set.getValue() instanceof Integer) {
               int diff = (Integer)this.set.getMax() - (Integer)this.set.getMin();
               val = ((Integer)this.set.getMin()).intValue() + MathHelper.clamp((mouseX - this.x) / this.width, 0.0, 1.0) * diff;
            } else if (this.set.getValue() instanceof Short) {
               short diff = (short)((Short)this.set.getMax() - (Short)this.set.getMin());
               val = ((Short)this.set.getMin()).shortValue() + MathHelper.clamp((mouseX - this.x) / this.width, 0.0, 1.0) * diff;
            } else if (this.set.getValue() instanceof Long) {
               long diff = (Long)this.set.getMax() - (Long)this.set.getMin();
               val = ((Long)this.set.getMin()).longValue() + MathHelper.clamp((mouseX - this.x) / this.width, 0.0, 1.0) * diff;
            } else if (this.set.getValue() instanceof Float) {
               float diff = (Float)this.set.getMax() - (Float)this.set.getMin();
               val = ((Float)this.set.getMin()).floatValue() + MathHelper.clamp((mouseX - this.x) / this.width, 0.0, 1.0) * diff;
            } else if (this.set.getValue() instanceof Double) {
               double diff = (Double)this.set.getMax() - (Double)this.set.getMin();
               val = (Double)this.set.getMin() + MathHelper.clamp((mouseX - this.x) / this.width, 0.0, 1.0) * diff;
            } else {
               val = 0.0;
            }

            Number type;
            if (this.set.getValue() instanceof Integer) {
               type = val.intValue();
            } else if (this.set.getValue() instanceof Short) {
               type = val.shortValue();
            } else if (this.set.getValue() instanceof Long) {
               type = val.longValue();
            } else if (this.set.getValue() instanceof Float) {
               type = val.floatValue();
            } else if (this.set.getValue() instanceof Double) {
               type = val;
            } else {
               type = 0;
            }

            this.set.setValue(type);
         }
      } else if (NewGui.sliderSetting.getValue().equalsIgnoreCase("Box")) {
         String displayvalx;
         if (this.set.getValue() instanceof Integer) {
            displayvalx = "" + Math.round(((Integer)this.set.getValue()).intValue() * 100.0) / 100.0;
         } else if (this.set.getValue() instanceof Short) {
            displayvalx = "" + Math.round(((Short)this.set.getValue()).shortValue() * 100.0) / 100.0;
         } else if (this.set.getValue() instanceof Long) {
            displayvalx = "" + Math.round(((Long)this.set.getValue()).longValue() * 100.0) / 100.0;
         } else if (this.set.getValue() instanceof Float) {
            displayvalx = "" + Math.round(((Float)this.set.getValue()).floatValue() * 100.0) / 100.0;
         } else if (this.set.getValue() instanceof Double) {
            displayvalx = "" + Math.round((Double)this.set.getValue() * 100.0) / 100.0;
         } else {
            displayvalx = "";
         }

         boolean hoveredORdraggedx = (
               NewGui.sliderSetting.getValue().equalsIgnoreCase("Line") ? this.isSliderHovered(mouseX, mouseY) : this.isHovered(mouseX, mouseY)
            )
            || this.dragging;
         Color tempx = ColorUtil.getClickGUIColor().darker();
         if (NewGui.rainbowgui.getValue()) {
            tempx = new Color(Xulu.rgb).darker();
         }

         int colorx = new Color(tempx.getRed(), tempx.getGreen(), tempx.getBlue(), hoveredORdraggedx ? 50 : 30).getRGB();
         int color2x = new Color(tempx.getRed(), tempx.getGreen(), tempx.getBlue(), hoveredORdraggedx ? 255 : 230).getRGB();
         double percentBarx;
         if (this.set.getValue() instanceof Integer) {
            double value = ((Integer)this.set.getValue()).intValue();
            percentBarx = (value - ((Integer)this.set.getMin()).intValue()) / ((Integer)this.set.getMax() - (Integer)this.set.getMin());
         } else if (this.set.getValue() instanceof Short) {
            double value = ((Short)this.set.getValue()).shortValue();
            percentBarx = (value - ((Short)this.set.getMin()).shortValue()) / ((Short)this.set.getMax() - (Short)this.set.getMin());
         } else if (this.set.getValue() instanceof Long) {
            double value = ((Long)this.set.getValue()).longValue();
            percentBarx = (value - ((Long)this.set.getMin()).longValue()) / ((Long)this.set.getMax() - (Long)this.set.getMin());
         } else if (this.set.getValue() instanceof Float) {
            percentBarx = ((Float)this.set.getValue() - (Float)this.set.getMin()) / ((Float)this.set.getMax() - (Float)this.set.getMin());
         } else if (this.set.getValue() instanceof Double) {
            percentBarx = ((Double)this.set.getValue() - (Double)this.set.getMin()) / ((Double)this.set.getMax() - (Double)this.set.getMin());
         } else {
            percentBarx = 0.0;
         }

         Gui.drawRect(
            (int)(this.x + percentBarx * this.width),
            (int)this.y,
            (int)(this.x + this.width),
            (int)(this.y + this.height),
            ColorUtils.changeAlpha(ColorUtils.Colors.BLACK, 60)
         );
         Gui.drawRect((int)this.x, (int)this.y, (int)(this.x + percentBarx * this.width), (int)(this.y + this.height), ColorUtils.changeAlpha(colorx, 225));
         if (NewGui.customfont.getValue()) {
            Xulu.cFontRenderer.drawStringWithShadow(this.setstrg, (float)(this.x + 2.0), (float)(this.y + 2.0), -1);
            Xulu.cFontRenderer
               .drawStringWithShadow(displayvalx, (float)(this.x + this.width - Xulu.cFontRenderer.getStringWidth(displayvalx)), (float)(this.y + 2.0), -1);
         } else {
            FontUtil.drawStringWithShadow(this.setstrg, this.x + 2.0, this.y + 2.0, -1);
            FontUtil.drawStringWithShadow(displayvalx, this.x + this.width - FontUtil.getStringWidth(displayvalx), this.y + 2.0, -1);
         }

         if (this.dragging) {
            Double valx;
            if (this.set.getValue() instanceof Integer) {
               int diff = (Integer)this.set.getMax() - (Integer)this.set.getMin();
               valx = ((Integer)this.set.getMin()).intValue() + MathHelper.clamp((mouseX - this.x) / this.width, 0.0, 1.0) * diff;
            } else if (this.set.getValue() instanceof Short) {
               short diff = (short)((Short)this.set.getMax() - (Short)this.set.getMin());
               valx = ((Short)this.set.getMin()).shortValue() + MathHelper.clamp((mouseX - this.x) / this.width, 0.0, 1.0) * diff;
            } else if (this.set.getValue() instanceof Long) {
               long diff = (Long)this.set.getMax() - (Long)this.set.getMin();
               valx = ((Long)this.set.getMin()).longValue() + MathHelper.clamp((mouseX - this.x) / this.width, 0.0, 1.0) * diff;
            } else if (this.set.getValue() instanceof Float) {
               float diff = (Float)this.set.getMax() - (Float)this.set.getMin();
               valx = ((Float)this.set.getMin()).floatValue() + MathHelper.clamp((mouseX - this.x) / this.width, 0.0, 1.0) * diff;
            } else if (this.set.getValue() instanceof Double) {
               double diff = (Double)this.set.getMax() - (Double)this.set.getMin();
               valx = (Double)this.set.getMin() + MathHelper.clamp((mouseX - this.x) / this.width, 0.0, 1.0) * diff;
            } else {
               valx = 0.0;
            }

            Number type;
            if (this.set.getValue() instanceof Integer) {
               type = valx.intValue();
            } else if (this.set.getValue() instanceof Short) {
               type = valx.shortValue();
            } else if (this.set.getValue() instanceof Long) {
               type = valx.longValue();
            } else if (this.set.getValue() instanceof Float) {
               type = valx.floatValue();
            } else if (this.set.getValue() instanceof Double) {
               type = valx;
            } else {
               type = 0;
            }

            this.set.setValue(type);
         }
      }
   }

   @Override
   public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
      if (mouseButton != 0
         || (NewGui.sliderSetting.getValue().equalsIgnoreCase("Line") ? !this.isSliderHovered(mouseX, mouseY) : !this.isHovered(mouseX, mouseY))) {
         return super.mouseClicked(mouseX, mouseY, mouseButton);
      } else {
         this.dragging = true;
         return true;
      }
   }

   @Override
   public void mouseReleased(int mouseX, int mouseY, int state) {
      this.dragging = false;
   }

   public boolean isSliderHovered(int mouseX, int mouseY) {
      return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y + 11.0 && mouseY <= this.y + 14.0;
   }
}
