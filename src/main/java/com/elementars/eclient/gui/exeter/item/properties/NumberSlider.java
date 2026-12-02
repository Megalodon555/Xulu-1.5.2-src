package com.elementars.eclient.gui.exeter.item.properties;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.render.ExeterGui;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.XuluTessellator;
import com.elementars.eclient.gui.exeter.item.Item;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.config.Value;
import net.minecraft.util.math.MathHelper;

public class NumberSlider extends Item {
   private boolean dragging;

   public NumberSlider(Value numberProperty) {
      super(numberProperty.getName(), 0);
      this.setValue(numberProperty);
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      String displayval;
      if (this.property.getValue() instanceof Integer) {
         displayval = "" + Math.round(((Integer)this.property.getValue()).intValue() * 100.0) / 100.0;
      } else if (this.property.getValue() instanceof Short) {
         displayval = "" + Math.round(((Short)this.property.getValue()).shortValue() * 100.0) / 100.0;
      } else if (this.property.getValue() instanceof Long) {
         displayval = "" + Math.round(((Long)this.property.getValue()).longValue() * 100.0) / 100.0;
      } else if (this.property.getValue() instanceof Float) {
         displayval = "" + Math.round(((Float)this.property.getValue()).floatValue() * 100.0) / 100.0;
      } else if (this.property.getValue() instanceof Double) {
         displayval = "" + Math.round((Double)this.property.getValue() * 100.0) / 100.0;
      } else {
         displayval = "";
      }

      double percentBar;
      if (this.property.getValue() instanceof Integer) {
         double value = ((Integer)this.property.getValue()).intValue();
         percentBar = (value - ((Integer)this.property.getMin()).intValue()) / ((Integer)this.property.getMax() - (Integer)this.property.getMin());
      } else if (this.property.getValue() instanceof Short) {
         double value = ((Short)this.property.getValue()).shortValue();
         percentBar = (value - ((Short)this.property.getMin()).shortValue()) / ((Short)this.property.getMax() - (Short)this.property.getMin());
      } else if (this.property.getValue() instanceof Long) {
         double value = ((Long)this.property.getValue()).longValue();
         percentBar = (value - ((Long)this.property.getMin()).longValue()) / ((Long)this.property.getMax() - (Long)this.property.getMin());
      } else if (this.property.getValue() instanceof Float) {
         percentBar = ((Float)this.property.getValue() - (Float)this.property.getMin()) / ((Float)this.property.getMax() - (Float)this.property.getMin());
      } else if (this.property.getValue() instanceof Double) {
         percentBar = ((Double)this.property.getValue() - (Double)this.property.getMin()) / ((Double)this.property.getMax() - (Double)this.property.getMin());
      } else {
         percentBar = 0.0;
      }

      XuluTessellator.drawRectGradient(
         this.x,
         this.y,
         this.x + percentBar * (this.width + 7.4F),
         this.y + this.height,
         ColorUtils.changeAlpha(ColorUtil.getClickGUIColor().getRGB(), 200),
         -1
      );
      if (this.isHovering(mouseX, mouseY)) {
         XuluTessellator.drawRectGradient(this.x, this.y, this.x + this.width, this.y + this.height, ColorUtils.changeAlpha(ColorUtils.Colors.BLACK, 25), -1);
      }

      if (ExeterGui.getCF()) {
         Xulu.cFontRenderer.drawStringWithShadow(String.format("%s§7 %s", this.getLabel(), displayval), this.x + 2.3F, this.y + 3.0F, -1);
      } else {
         fontRenderer.drawStringWithShadow(String.format("%s§7 %s", this.getLabel(), displayval), this.x + 2.3F, this.y + 4.0F, -1);
      }

      if (this.dragging) {
         Number val;
         if (this.property.getValue() instanceof Integer) {
            int diff = (Integer)this.property.getMax() - (Integer)this.property.getMin();
            val = ((Integer)this.property.getMin()).intValue() + MathHelper.clamp((mouseX - this.x) / (this.width + 7.4F), 0.0F, 1.0F) * diff;
         } else if (this.property.getValue() instanceof Short) {
            short diff = (short)((Short)this.property.getMax() - (Short)this.property.getMin());
            val = ((Short)this.property.getMin()).shortValue() + MathHelper.clamp((mouseX - this.x) / (this.width + 7.4F), 0.0F, 1.0F) * diff;
         } else if (this.property.getValue() instanceof Long) {
            long diff = (Long)this.property.getMax() - (Long)this.property.getMin();
            val = (float)((Long)this.property.getMin()).longValue() + MathHelper.clamp((mouseX - this.x) / (this.width + 7.4F), 0.0F, 1.0F) * (float)diff;
         } else if (this.property.getValue() instanceof Float) {
            float diff = (Float)this.property.getMax() - (Float)this.property.getMin();
            val = (Float)this.property.getMin() + MathHelper.clamp((mouseX - this.x) / (this.width + 7.4F), 0.0F, 1.0F) * diff;
         } else if (this.property.getValue() instanceof Double) {
            double diff = (Double)this.property.getMax() - (Double)this.property.getMin();
            val = (Double)this.property.getMin() + MathHelper.clamp((mouseX - this.x) / (this.width + 7.4F), 0.0F, 1.0F) * diff;
         } else {
            val = 0.0;
         }

         Number type;
         if (this.property.getValue() instanceof Integer) {
            type = val.intValue();
         } else if (this.property.getValue() instanceof Short) {
            type = val.shortValue();
         } else if (this.property.getValue() instanceof Long) {
            type = val.longValue();
         } else if (this.property.getValue() instanceof Float) {
            type = val.floatValue();
         } else if (this.property.getValue() instanceof Double) {
            type = val.doubleValue();
         } else {
            type = 0;
         }

         this.property.setValue(type);
      }
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      if (this.isHovering(mouseX, mouseY) && mouseButton == 0) {
         playClickSound();
         this.dragging = true;
      }
   }

   @Override
   public void mouseReleased(int mouseX, int mouseY, int state) {
      this.dragging = false;
   }

   private float getValueWidth() {
      return ((Number)this.property.getMax()).floatValue() - ((Number)this.property.getMin()).floatValue() + ((Number)this.property.getValue()).floatValue();
   }
}
