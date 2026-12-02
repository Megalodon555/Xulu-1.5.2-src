package com.elementars.eclient.gui.font;

import com.elementars.eclient.gui.font.custom.CustomFont;
import com.elementars.eclient.util.Wrapper;
import java.awt.Font;
import java.util.regex.Pattern;

public class CFontManager {
   private static final Pattern COLOR_CODE_PATTERN = Pattern.compile("§[0123456789abcdefklmnor]");
   private final int[] colorCodes = new int[]{
      0, 170, 43520, 43690, 11141120, 11141290, 16755200, 11184810, 5592405, 5592575, 5635925, 5636095, 16733525, 16733695, 16777045, 16777215
   };
   public static CustomFont customFont = new CustomFont(new Font("Verdana", 0, 18), true, false);
   public static XFontRenderer xFontRenderer = new XFontRenderer(new Font("Verdana", 0, 36), true, 8);
   public static RainbowTextRenderer rainbowTextRenderer = new RainbowTextRenderer();

   public float drawStringWithShadow(String text, double x, double y, int color, boolean isRainbow) {
      if (com.elementars.eclient.module.core.CustomFont.customFontMode.getValue().equalsIgnoreCase("Normal")) {
         return customFont.drawStringWithShadow(text, x, y - com.elementars.eclient.module.core.CustomFont.fontOffset.getValue().intValue(), color);
      } else if (com.elementars.eclient.module.core.CustomFont.customFontMode.getValue().equalsIgnoreCase("Xdolf")) {
         xFontRenderer.drawStringWithShadow(text, (int)x, (int)y - com.elementars.eclient.module.core.CustomFont.fontOffset.getValue(), color);
         return 0.0F;
      } else if (!com.elementars.eclient.module.core.CustomFont.customFontMode.getValue().equalsIgnoreCase("Rainbow")) {
         return 0.0F;
      } else {
         int rgb = isRainbow ? color : -1;
         int displayColor = 0;
         char[] characters = text.toCharArray();
         String[] parts = COLOR_CODE_PATTERN.split(text);
         int index = 0;

         for (String s : parts) {
            String[] parts2 = s.split("");

            for (String s1 : parts2) {
               if (displayColor == 0) {
                  rgb = rainbowTextRenderer.drawStringWithShadow(s1, (float)x, (float)y, rgb);
               } else {
                  rgb = rainbowTextRenderer.updateRainbow(rgb);
                  Wrapper.getMinecraft().fontRenderer.drawStringWithShadow(s1, (float)x, (float)y, displayColor);
               }

               try {
                  x += rainbowTextRenderer.getCharWidth(s1.charAt(0));
               } catch (Exception var23) {
                  var23.printStackTrace();
               }

               index++;
            }

            if (index < characters.length) {
               char colorCode = characters[index];
               if (colorCode == 167) {
                  char colorChar = characters[index + 1];
                  int codeIndex = "0123456789abcdef".indexOf(colorChar);
                  if (codeIndex < 0) {
                     if (colorChar == 'r') {
                        displayColor = 0;
                     }
                  } else {
                     displayColor = this.colorCodes[codeIndex];
                  }

                  index += 2;
               }
            }
         }

         return 0.0F;
      }
   }

   public float drawStringWithShadow(String text, double x, double y, int color) {
      return this.drawStringWithShadow(text, x, y, color, false);
   }

   public float drawString(String text, float x, float y, int color) {
      return com.elementars.eclient.module.core.CustomFont.customFontMode.getValue().equalsIgnoreCase("Normal")
         ? customFont.drawString(text, x, y - com.elementars.eclient.module.core.CustomFont.fontOffset.getValue().intValue(), color)
         : xFontRenderer.drawStringWithShadow(text, x, y - com.elementars.eclient.module.core.CustomFont.fontOffset.getValue().intValue(), color);
   }

   public float drawCenteredStringWithShadow(String text, float x, float y, int color) {
      if (com.elementars.eclient.module.core.CustomFont.customFontMode.getValue().equalsIgnoreCase("Normal")) {
         return customFont.drawCenteredStringWithShadow(text, x, y, color);
      } else {
         xFontRenderer.drawCenteredString(text, (int)x, (int)y, color, true);
         return 0.0F;
      }
   }

   public float drawCenteredString(String text, float x, float y, int color) {
      if (com.elementars.eclient.module.core.CustomFont.customFontMode.getValue().equalsIgnoreCase("Normal")) {
         return customFont.drawCenteredString(text, x, y, color);
      } else {
         xFontRenderer.drawCenteredString(text, (int)x, (int)y, color);
         return 0.0F;
      }
   }

   public float drawString(String text, double x, double y, int color, boolean shadow) {
      if (com.elementars.eclient.module.core.CustomFont.customFontMode.getValue().equalsIgnoreCase("Normal")) {
         return customFont.drawString(text, x, y, color, shadow);
      } else {
         return shadow ? xFontRenderer.drawStringWithShadow(text, (float)x, (float)y, color) : xFontRenderer.drawString(text, (float)x, (float)y, color);
      }
   }

   public float getHeight() {
      if (com.elementars.eclient.module.core.CustomFont.customFontMode.getValue().equalsIgnoreCase("Normal")) {
         return customFont.getHeight();
      } else {
         return com.elementars.eclient.module.core.CustomFont.customFontMode.getValue().equalsIgnoreCase("Rainbow")
            ? rainbowTextRenderer.getHeight()
            : xFontRenderer.getHeight();
      }
   }

   public int getStringWidth(String text) {
      if (com.elementars.eclient.module.core.CustomFont.customFontMode.getValue().equalsIgnoreCase("Normal")) {
         return customFont.getStringWidth(text);
      } else if (com.elementars.eclient.module.core.CustomFont.customFontMode.getValue().equalsIgnoreCase("Rainbow")) {
         return rainbowTextRenderer.getStringWidth(text);
      } else {
         return com.elementars.eclient.module.core.CustomFont.customFontMode.getValue().equalsIgnoreCase("Xdolf") ? xFontRenderer.getStringWidth(text) : 0;
      }
   }
}
