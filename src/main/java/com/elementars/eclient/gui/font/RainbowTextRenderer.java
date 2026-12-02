package com.elementars.eclient.gui.font;

import com.elementars.eclient.module.core.Global;
import com.elementars.eclient.util.Helper;
import java.awt.Color;

public class RainbowTextRenderer implements Helper {
   private static int rgb;
   public static int a;
   public static int r;
   public static int g;
   public static int b;
   static float hue = 0.01F;
   public int FONT_HEIGHT = 9;

   public void updateRainbow() {
      rgb = Color.HSBtoRGB(hue, Global.rainbowSaturation.getValue().intValue() / 255.0F, Global.rainbowLightness.getValue().intValue() / 255.0F);
      a = rgb >>> 24 & 0xFF;
      r = rgb >>> 16 & 0xFF;
      g = rgb >>> 8 & 0xFF;
      b = rgb & 0xFF;
      hue += 1.0E-5F;
      if (hue > 1.0F) {
         hue--;
      }
   }

   public int updateRainbow(int IN) {
      float hue2 = Color.RGBtoHSB(new Color(IN).getRed(), new Color(IN).getGreen(), new Color(IN).getBlue(), null)[0];
      hue2 += Global.rainbowAmount.getValue().intValue() / 1000.0F;
      if (hue2 > 1.0F) {
         hue2--;
      }

      return Color.HSBtoRGB(hue2, Global.rainbowSaturation.getValue().intValue() / 255.0F, Global.rainbowLightness.getValue().intValue() / 255.0F);
   }

   public int drawStringWithShadow(String text, float x, float y, int color) {
      if (color == -1) {
         color = rgb;
         this.updateRainbow();
      } else {
         color = this.updateRainbow(color);
      }

      fontRenderer.drawStringWithShadow(text, x, y, color);
      return color;
   }

   public int drawString(String text, int x, int y, int color) {
      if (color == -1) {
         color = rgb;
      }

      this.updateRainbow();
      fontRenderer.drawString(text, x, y, color);
      return color;
   }

   public int getStringWidth(String text) {
      return fontRenderer.getStringWidth(text);
   }

   public int getCharWidth(char character) {
      return fontRenderer.getCharWidth(character);
   }

   public int getHeight() {
      return this.FONT_HEIGHT;
   }
}
