package com.elementars.eclient.gui.click.elements.menu;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.render.NewGui;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.Timer;
import com.elementars.eclient.gui.click.elements.Element;
import com.elementars.eclient.gui.click.elements.ModuleButton;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.gui.click.util.FontUtil;
import com.elementars.eclient.config.TextBox;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ChatAllowedCharacters;

public class ElementTextBox extends Element {
   private boolean listening;
   private Timer timer = new Timer();
   private boolean showCursor;
   private ElementTextBox.CurrentString currentString = new ElementTextBox.CurrentString("");

   public ElementTextBox(ModuleButton iparent, Value iset) {
      this.parent = iparent;
      this.set = iset;
      this.currentString = new ElementTextBox.CurrentString(((TextBox)iset.getValue()).getText());
      super.setup();
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      Color temp = ColorUtil.getClickGUIColor();
      int color = new Color(temp.getRed(), temp.getGreen(), temp.getBlue(), 150).getRGB();
      Gui.drawRect((int)this.x, (int)this.y, (int)(this.x + this.width), (int)(this.y + this.height), ColorUtils.changeAlpha(ColorUtils.Colors.BLACK, 60));
      Gui.drawRect(
         (int)this.x, (int)(this.y + this.height - 1.0), (int)(this.x + this.width), (int)(this.y + this.height), ColorUtils.changeAlpha(1996488704, 30)
      );
      String s = this.currentString.getString();
      if (this.listening) {
         if (this.timer.hasReached(500L)) {
            this.showCursor = !this.showCursor;
            this.timer.reset();
         }

         if (this.showCursor) {
            Gui.drawRect(
               (int)this.x + (NewGui.customfont.getValue() ? Xulu.cFontRenderer.getStringWidth(s) : FontUtil.getStringWidth(s)) + 2,
               (int)this.y,
               (int)this.x + (NewGui.customfont.getValue() ? Xulu.cFontRenderer.getStringWidth(s) : FontUtil.getStringWidth(s)) + 3,
               (int)this.y + FontUtil.getFontHeight() + 2,
               -1
            );
         }
      } else {
         if (!s.equals(((TextBox)this.set.getValue()).getText())) {
            this.currentString = new ElementTextBox.CurrentString(((TextBox)this.set.getValue()).getText());
         }

         this.showCursor = false;
      }

      if (NewGui.customfont.getValue()) {
         Xulu.cFontRenderer.drawStringWithShadow(s, (float)(this.x + 2.0), (float)this.y + 2.0F, -1);
      } else {
         FontUtil.drawStringWithShadow(s, this.x + 2.0, this.y + 2.0, -1);
      }
   }

   @Override
   public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
      if (this.isButtonHovered(mouseX, mouseY)) {
         if (mouseButton == 0) {
            this.currentString = new ElementTextBox.CurrentString(((TextBox)this.set.getValue()).getText());
            this.listening = true;
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean keyTyped(char typedChar, int keyCode) {
      if (this.listening) {
         switch (keyCode) {
            case 1:
               return true;
            case 14:
               this.setString(removeLastChar(this.currentString.getString()));
               return true;
            case 28:
               this.enterString();
               return true;
            default:
               if (ChatAllowedCharacters.isAllowedCharacter(typedChar)) {
                  this.setString(this.currentString.getString() + typedChar);
                  return true;
               } else {
                  return false;
               }
         }
      } else {
         return false;
      }
   }

   public static String removeLastChar(String str) {
      String output = "";
      if (str != null && str.length() > 0) {
         output = str.substring(0, str.length() - 1);
      }

      return output;
   }

   private void enterString() {
      this.set.setValue(new TextBox(this.currentString.getString()));
      this.setString(((TextBox)this.set.getValue()).getText());
      this.listening = false;
   }

   public void setString(String newString) {
      this.currentString = new ElementTextBox.CurrentString(newString);
   }

   public boolean isButtonHovered(int mouseX, int mouseY) {
      return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y && mouseY <= this.y + this.height;
   }

   public static class CurrentString {
      private String string;

      public CurrentString(String string) {
         this.string = string;
      }

      public String getString() {
         return this.string;
      }
   }
}
