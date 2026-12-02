package com.elementars.eclient.gui.exeter.item.properties;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.render.NewGui;
import com.elementars.eclient.util.Timer;
import com.elementars.eclient.gui.exeter.item.Item;
import com.elementars.eclient.gui.click.util.FontUtil;
import com.elementars.eclient.config.TextBox;
import com.elementars.eclient.config.Value;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ChatAllowedCharacters;

public class TextButton extends Item {
   private boolean listening;
   private final Timer timer = new Timer();
   private boolean showCursor;
   private String currentString = "";

   public TextButton(Value property) {
      super(property.getName(), 15);
      this.setValue(property);
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawSettingBackground(mouseX, mouseY, false);

      String displayedText = this.currentString;
      if (this.listening) {
         if (this.timer.hasReached(500L)) {
            this.showCursor = !this.showCursor;
            this.timer.reset();
         }

         if (this.showCursor) {
            Gui.drawRect(
               (int)this.x + (NewGui.customfont.getValue() ? Xulu.cFontRenderer.getStringWidth(displayedText) : FontUtil.getStringWidth(displayedText)) + 3,
               (int)this.y + 1,
               (int)this.x + (NewGui.customfont.getValue() ? Xulu.cFontRenderer.getStringWidth(displayedText) : FontUtil.getStringWidth(displayedText)) + 4,
               (int)this.y + FontUtil.getFontHeight() + 5,
               -1
            );
         }
      } else {
         if (!displayedText.equals(((TextBox)this.property.getValue()).getText())) {
            this.currentString = ((TextBox)this.property.getValue()).getText();
         }

         this.showCursor = false;
      }

      this.drawLabel(displayedText, -1);
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      if (this.isHovering(mouseX, mouseY)) {
         playClickSound();

         if (mouseButton == 0) {
            this.currentString = ((TextBox)this.property.getValue()).getText();
            this.listening = true;
         }
      }
   }

   @Override
   public boolean keyTyped(char typedChar, int keyCode) {
      if (this.listening) {
         switch (keyCode) {
            case 1:
               return true;
            case 14:
               this.setString(removeLastChar(this.currentString));
               return true;
            case 28:
               this.enterString();
               return true;
            default:
               if (ChatAllowedCharacters.isAllowedCharacter(typedChar)) {
                  this.setString(this.currentString + typedChar);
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
      this.property.setValue(new TextBox(this.currentString));
      this.setString(((TextBox)this.property.getValue()).getText());
      this.listening = false;
   }

   public void setString(String newString) {
      this.currentString = newString;
   }
}
