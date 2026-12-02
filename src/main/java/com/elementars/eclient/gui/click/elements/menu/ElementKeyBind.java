package com.elementars.eclient.gui.click.elements.menu;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.render.NewGui;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.gui.click.elements.Element;
import com.elementars.eclient.gui.click.elements.ModuleButton;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.gui.click.util.FontUtil;
import com.elementars.eclient.config.Bind;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.io.IOException;
import net.minecraft.client.gui.Gui;
import org.lwjgl.input.Keyboard;

public class ElementKeyBind extends Element {
   private boolean listening;

   public ElementKeyBind(ModuleButton iparent, Value iset) {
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
      String s = this.listening ? "..." : Keyboard.getKeyName(((Bind)this.set.getValue()).getNum());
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
      if (this.isButtonHovered(mouseX, mouseY)) {
         if (mouseButton == 0) {
            this.listening = true;
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean keyTyped(char typedChar, int keyCode) throws IOException {
      if (this.listening) {
         if (keyCode != 1) {
            this.parent.mod.setKey(keyCode);
         } else {
            this.parent.mod.setKey(0);
         }

         this.listening = false;
         return true;
      } else {
         return super.keyTyped(typedChar, keyCode);
      }
   }

   public boolean isButtonHovered(int mouseX, int mouseY) {
      return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y && mouseY <= this.y + this.height;
   }
}
