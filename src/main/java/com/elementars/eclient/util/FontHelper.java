package com.elementars.eclient.util;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.command.Command;
import com.elementars.eclient.gui.font.CFontManager;
import com.elementars.eclient.gui.font.XFontRenderer;
import com.elementars.eclient.gui.font.custom.CustomFont;
import java.awt.Font;

public class FontHelper {
   public static void setCFontRenderer(String stringIn, int style, int size, boolean antialias, boolean metrics) {
      try {
         if (Xulu.getCorrectFont(stringIn) == null) {
            Command.sendChatMessage("Invalid font!");
            return;
         }

         if (stringIn.equalsIgnoreCase("Comfortaa Regular")) {
            CFontManager.customFont = new CustomFont(new Font("Comfortaa Regular", style, size), antialias, metrics);
            return;
         }

         CFontManager.customFont = new CustomFont(new Font(Xulu.getCorrectFont(stringIn), style, size), antialias, metrics);
      } catch (Exception var6) {
         var6.printStackTrace();
      }
   }

   public static void setXdolfFontRenderer(String stringIn, int style, int size, boolean antialias) {
      try {
         if (Xulu.getCorrectFont(stringIn) == null && !stringIn.equalsIgnoreCase("Xulu")) {
            Command.sendChatMessage("Invalid font!");
            return;
         }

         CFontManager.xFontRenderer = new XFontRenderer(new Font(Xulu.getCorrectFont(stringIn), style, size), antialias, 8);
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }
}
