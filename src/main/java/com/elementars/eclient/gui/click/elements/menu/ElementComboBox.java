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

public class ElementComboBox extends Element {
   public ElementComboBox(ModuleButton iparent, Value iset) {
      this.parent = iparent;
      this.set = iset;
      super.setup();
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      Color temp = ColorUtil.getClickGUIColor();
      int color = new Color(temp.getRed(), temp.getGreen(), temp.getBlue(), 150).getRGB();
      Gui.drawRect((int)this.x, (int)this.y, (int)(this.x + this.width), (int)(this.y + this.height), ColorUtils.changeAlpha(ColorUtils.Colors.BLACK, 60));
      if (NewGui.customfont.getValue()) {
         Xulu.cFontRenderer.drawStringWithShadow(this.setstrg, (float)(this.x + 2.0), (float)this.y + 2.0F, -1);
      } else {
         FontUtil.drawStringWithShadow(this.setstrg, this.x + 2.0, this.y + 2.0, -1);
      }

      int clr2 = temp.getRGB();
      Gui.drawRect(
         (int)this.x, (int)(this.y + this.height - 1.0), (int)(this.x + this.width), (int)(this.y + this.height), ColorUtils.changeAlpha(1996488704, 30)
      );
      String s = this.set.getValue() instanceof String ? (String)this.set.getValue() : this.set.getValue().toString();
      if (NewGui.customfont.getValue()) {
         Xulu.cFontRenderer
            .drawStringWithShadow(
               s, (float)(this.x + 8.0 + Xulu.cFontRenderer.getStringWidth(this.setstrg)), (float)this.y + 2.0F, new Color(-1).darker().darker().getRGB()
            );
      } else {
         FontUtil.drawStringWithShadow(s, this.x + 8.0 + FontUtil.getStringWidth(this.setstrg), this.y + 2.0, new Color(-1).darker().darker().getRGB());
      }
   }

   @Override
   public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
      String s = this.set.getValue() instanceof String ? (String)this.set.getValue() : this.set.getValue().toString();
      if (mouseButton == 0 && this.isButtonHovered(mouseX, mouseY)) {
         try {
            if (!this.set.getCorrectString(s).equalsIgnoreCase(this.set.getOptions().get(this.set.getOptions().size() - 1).toString())) {
               this.set.setValue(this.set.getOptions().get(this.set.getOptions().indexOf(this.set.getCorrectString(s)) + 1));
            } else {
               this.set.setValue(this.set.getOptions().get(0));
            }
         } catch (Exception var6) {
            System.err.println("Error with invalid combo");
            var6.printStackTrace();
            this.set.setValue(this.set.getOptions().get(0));
         }

         return true;
      } else if (mouseButton == 1 && this.isButtonHovered(mouseX, mouseY)) {
         try {
            if (this.set.getOptions().listIterator(this.set.getOptions().indexOf(this.set.getCorrectString(s))).hasPrevious()) {
               this.set.setValue(this.set.getOptions().listIterator(this.set.getOptions().indexOf(this.set.getCorrectString(s))).previous());
            } else {
               this.set.setValue(this.set.getOptions().get(this.set.getOptions().size() - 1));
            }
         } catch (Exception var7) {
            System.err.println("Error with invalid combo");
            var7.printStackTrace();
            this.set.setValue(this.set.getOptions().get(0));
         }

         return true;
      } else {
         return super.mouseClicked(mouseX, mouseY, mouseButton);
      }
   }

   public boolean isButtonHovered(int mouseX, int mouseY) {
      return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y && mouseY <= this.y + this.height;
   }
}
