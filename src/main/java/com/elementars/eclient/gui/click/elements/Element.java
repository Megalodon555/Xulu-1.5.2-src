package com.elementars.eclient.gui.click.elements;

import com.elementars.eclient.gui.click.NewGUI;
import com.elementars.eclient.gui.click.util.FontUtil;
import com.elementars.eclient.config.Value;
import java.io.IOException;

public class Element {
   public NewGUI clickgui;
   public ModuleButton parent;
   public Value set;
   public double offset;
   public double x;
   public double y;
   public double width;
   public double height;
   public String setstrg;
   public boolean comboextended;

   public void setup() {
      this.clickgui = this.parent.parent.clickgui;
   }

   public void update() {
      this.x = this.parent.x - 2.0;
      this.y = this.parent.y + this.offset;
      this.width = this.parent.width + 4.0;
      this.height = this.parent.height + 1.0;
      String sname = this.set.getName();
      if (this.set.isToggle()) {
         this.setstrg = sname.substring(0, 1).toUpperCase() + sname.substring(1, sname.length());
         double textx = this.x + this.width - FontUtil.getStringWidth(this.setstrg);
         if (textx < this.x + 13.0) {
            this.width = this.width + (this.x + 13.0 - textx + 1.0);
         }
      } else if (this.set.isMode()) {
         this.setstrg = sname.substring(0, 1).toUpperCase() + sname.substring(1, sname.length());
      } else if (this.set.isNumber()) {
         this.setstrg = sname.substring(0, 1).toUpperCase() + sname.substring(1, sname.length());
         String displaymax;
         if (this.set.getValue() instanceof Integer) {
            displaymax = "" + Math.round(((Integer)this.set.getMax()).intValue() * 100.0) / 100.0;
         } else if (this.set.getValue() instanceof Short) {
            displaymax = "" + Math.round(((Short)this.set.getMax()).shortValue() * 100.0) / 100.0;
         } else if (this.set.getValue() instanceof Long) {
            displaymax = "" + Math.round(((Long)this.set.getMax()).longValue() * 100.0) / 100.0;
         } else if (this.set.getValue() instanceof Float) {
            displaymax = "" + Math.round(((Float)this.set.getMax()).floatValue() * 100.0) / 100.0;
         } else if (this.set.getValue() instanceof Double) {
            displaymax = "" + Math.round((Double)this.set.getMax() * 100.0) / 100.0;
         } else {
            displaymax = "";
         }

         double textx = this.x + this.width - FontUtil.getStringWidth(this.setstrg) - FontUtil.getStringWidth(displaymax) - 4.0;
         if (textx < this.x) {
            this.width = this.width + (this.x - textx + 1.0);
         }
      } else if (this.set.isBind()) {
         this.setstrg = sname.substring(0, 1).toUpperCase() + sname.substring(1, sname.length());
      }
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
   }

   public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
      return this.isHovered(mouseX, mouseY);
   }

   public void mouseReleased(int mouseX, int mouseY, int state) {
   }

   public boolean keyTyped(char typedChar, int keyCode) throws IOException {
      return false;
   }

   public boolean isHovered(int mouseX, int mouseY) {
      return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y && mouseY <= this.y + this.height;
   }
}
