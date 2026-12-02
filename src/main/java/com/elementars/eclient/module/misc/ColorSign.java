package com.elementars.eclient.module.misc;

import com.elementars.eclient.command.Command;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.GuiScreenEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiEditSign;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.text.TextComponentString;

public class ColorSign extends Module {
   public ColorSign() {
      super("ColorSign", "Allows writing with colors on signs", 0, Category.MISC, true);
   }

   @EventTarget
   private void onGui(GuiScreenEvent.Displayed event) {
      if (event.getScreen() instanceof GuiEditSign && this.isToggled()) {
         event.setScreen(new ColorSign.KamiGuiEditSign(((GuiEditSign)event.getScreen()).tileSign));
      }
   }

   private class KamiGuiEditSign extends GuiEditSign {
      public KamiGuiEditSign(TileEntitySign teSign) {
         super(teSign);
      }

      public void initGui() {
         super.initGui();
      }

      protected void actionPerformed(GuiButton button) throws IOException {
         if (button.id == 0) {
            this.tileSign.signText[this.editLine] = new TextComponentString(
               this.tileSign.signText[this.editLine].getFormattedText().replaceAll("(" + Command.SECTIONSIGN() + ")(.)", "$1$1$2$2")
            );
         }

         super.actionPerformed(button);
      }

      protected void keyTyped(char typedChar, int keyCode) throws IOException {
         super.keyTyped(typedChar, keyCode);
         String s = ((TextComponentString)this.tileSign.signText[this.editLine]).getText();
         s = s.replace("&", Command.SECTIONSIGN() + "");
         this.tileSign.signText[this.editLine] = new TextComponentString(s);
      }
   }
}
