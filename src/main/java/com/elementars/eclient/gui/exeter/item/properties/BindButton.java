package com.elementars.eclient.gui.exeter.item.properties;

import com.elementars.eclient.config.Bind;
import com.elementars.eclient.config.Value;
import com.elementars.eclient.gui.exeter.item.Item;
import java.io.IOException;
import org.lwjgl.input.Keyboard;

public class BindButton extends Item {
   private boolean listening;

   public BindButton(Value property) {
      super(property.getName(), 15);
      this.setValue(property);
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawSettingBackground(mouseX, mouseY, false);
      String key = this.listening ? "..." : Keyboard.getKeyName(((Bind)this.property.getValue()).getNum());
      this.drawLabel(String.format("%s§7 %s", this.getLabel(), key), -1);
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      if (this.isHovering(mouseX, mouseY)) {
         playClickSound();
         if (mouseButton == 0) {
            this.listening = true;
         }
      }
   }

   @Override
   public boolean keyTyped(char typedChar, int keyCode) throws IOException {
      if (this.listening) {
         if (keyCode != 1) {
            this.property.getParentMod().setKey(keyCode);
         } else {
            this.property.getParentMod().setKey(0);
         }

         this.listening = false;
         return true;
      } else {
         return super.keyTyped(typedChar, keyCode);
      }
   }
}
