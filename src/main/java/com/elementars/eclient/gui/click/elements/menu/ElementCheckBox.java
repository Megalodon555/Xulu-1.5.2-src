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

public class ElementCheckBox extends Element {
   public ElementCheckBox(ModuleButton iparent, Value iset) {
      this.parent = iparent;
      this.set = iset;
      super.setup();
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if (NewGui.toggleSetting.getValue().equalsIgnoreCase("Checkbox")) {
         Color temp = ColorUtil.getClickGUIColor();
         if (NewGui.rainbowgui.getValue()) {
            temp = new Color(Xulu.rgb).darker();
         }

         int color = new Color(temp.getRed(), temp.getGreen(), temp.getBlue(), 225).getRGB();
         Gui.drawRect((int)this.x, (int)this.y, (int)(this.x + this.width), (int)(this.y + this.height), ColorUtils.changeAlpha(ColorUtils.Colors.BLACK, 60));
         if (NewGui.customfont.getValue()) {
            Xulu.cFontRenderer
               .drawStringWithShadow(
                  this.setstrg,
                  (float)(this.x + this.width - Xulu.cFontRenderer.getStringWidth(this.setstrg)),
                  (float)(this.y + this.height / 2.0 - 1.5) - 3.0F,
                  -1
               );
         } else {
            FontUtil.drawString(this.setstrg, this.x + this.width - FontUtil.getStringWidth(this.setstrg), this.y + FontUtil.getFontHeight() / 2 - 1.5, -1);
         }

         Gui.drawRect(
            (int)(this.x + 1.0),
            (int)(this.y + 1.0),
            (int)(this.x + 11.0),
            (int)(this.y + 11.0),
             (Boolean)this.set.getValue() ? color : ColorUtils.changeAlpha(-16777216, 150)
         );
         if (this.isCheckHovered(mouseX, mouseY)) {
            Gui.drawRect((int)(this.x + 1.0), (int)(this.y + 1.0), (int)(this.x + 11.0), (int)(this.y + 11.0), ColorUtils.changeAlpha(1427181841, 30));
         }
      } else if (NewGui.toggleSetting.getValue().equalsIgnoreCase("Full-box")) {
         Color tempx = ColorUtil.getClickGUIColor().darker();
         if (NewGui.rainbowgui.getValue()) {
            tempx = new Color(Xulu.rgb).darker();
         }

         int colorx = new Color(tempx.getRed(), tempx.getGreen(), tempx.getBlue(), 200).getRGB();
         Gui.drawRect(
            (int)this.x,
            (int)this.y,
            (int)(this.x + this.width),
            (int)(this.y + this.height),
             (Boolean)this.set.getValue() ? ColorUtils.changeAlpha(colorx, 225) : ColorUtils.changeAlpha(ColorUtils.Colors.BLACK, 60)
         );
         if (NewGui.customfont.getValue()) {
            Xulu.cFontRenderer
               .drawStringWithShadow(
                  this.setstrg,
                  (float)(this.x + this.width / 2.0 - Xulu.cFontRenderer.getStringWidth(this.setstrg) / 2),
                  (float)(this.y + Xulu.cFontRenderer.getHeight() / 2.0F - 1.5),
                  -1
               );
         } else {
            FontUtil.drawStringWithShadow(
               this.setstrg, this.x + this.width / 2.0 - FontUtil.getStringWidth(this.setstrg) / 2, this.y + FontUtil.getFontHeight() / 2 - 1.5, -1
            );
         }

         Gui.drawRect(
            (int)this.x,
            (int)(this.y + this.height - 1.0),
            (int)(this.x + this.width),
            (int)(this.y + this.height),
            ColorUtils.changeAlpha(ColorUtils.Colors.BLACK, 30)
         );
      }
   }

   @Override
   public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
      if (mouseButton == 0
         && (NewGui.toggleSetting.getValue().equalsIgnoreCase("Checkbox") ? this.isCheckHovered(mouseX, mouseY) : this.isHovered(mouseX, mouseY))) {
         this.set.setValue(!(Boolean)this.set.getValue());
         return true;
      } else {
         return super.mouseClicked(mouseX, mouseY, mouseButton);
      }
   }

   public boolean isCheckHovered(int mouseX, int mouseY) {
      return mouseX >= this.x + 1.0 && mouseX <= this.x + 11.0 && mouseY >= this.y + 1.0 && mouseY <= this.y + 11.0;
   }
}
