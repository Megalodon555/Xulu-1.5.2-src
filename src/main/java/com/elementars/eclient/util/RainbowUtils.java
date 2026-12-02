package com.elementars.eclient.util;

import com.elementars.eclient.module.core.Global;
import java.awt.Color;

public class RainbowUtils {
   private static int rgb;
   public static int a;
   public static int r;
   public static int g;
   public static int b;
   static float hue = 0.01F;

   public static void updateRainbow() {
      rgb = Color.HSBtoRGB(hue, Global.rainbowSaturation.getValue().intValue() / 255.0F, Global.rainbowLightness.getValue().intValue() / 255.0F);
      a = rgb >>> 24 & 0xFF;
      r = rgb >>> 16 & 0xFF;
      g = rgb >>> 8 & 0xFF;
      b = rgb & 0xFF;
      hue = hue + Global.rainbowspeed.getValue().intValue() / 1000.0F;
      if (hue > 1.0F) {
         hue--;
      }
   }
}
