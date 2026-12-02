package com.elementars.eclient.util;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

public class RenderUtils {
   private final Map<Integer, Boolean> glCapMap = new HashMap<>();

   public void glColor(int red, int green, int blue, int alpha) {
      GlStateManager.color(red / 255.0F, green / 255.0F, blue / 255.0F, alpha / 255.0F);
   }

   public void glColor(Color color) {
      float red = color.getRed() / 255.0F;
      float green = color.getGreen() / 255.0F;
      float blue = color.getBlue() / 255.0F;
      float alpha = color.getAlpha() / 255.0F;
      GlStateManager.color(red, green, blue, alpha);
   }

   private void glColor(int hex) {
      float alpha = (hex >> 24 & 0xFF) / 255.0F;
      float red = (hex >> 16 & 0xFF) / 255.0F;
      float green = (hex >> 8 & 0xFF) / 255.0F;
      float blue = (hex & 0xFF) / 255.0F;
      GlStateManager.color(red, green, blue, alpha);
   }

   public void resetCaps() {
      this.glCapMap.forEach(this::setGlState);
   }

   public void enableGlCap(int cap) {
      this.setGlCap(cap, true);
   }

   public void enableGlCap(int... caps) {
      for (int cap : caps) {
         this.setGlCap(cap, true);
      }
   }

   public void disableGlCap(int cap) {
      this.setGlCap(cap, false);
   }

   public void disableGlCap(int... caps) {
      for (int cap : caps) {
         this.setGlCap(cap, false);
      }
   }

   public void setGlCap(int cap, boolean state) {
      this.glCapMap.put(cap, GL11.glGetBoolean(cap));
      this.setGlState(cap, state);
   }

   public void setGlState(int cap, boolean state) {
      if (state) {
         GL11.glEnable(cap);
      } else {
         GL11.glDisable(cap);
      }
   }
}
