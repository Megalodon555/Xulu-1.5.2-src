package com.elementars.eclient.module.render;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;

public class FullBright extends Module {
   float oldBrightness;

   public FullBright() {
      super("Fullbright", "Permanent brightness", 0, Category.RENDER, true);
   }

   @Override
   public void onEnable() {
      this.oldBrightness = mc.gameSettings.gammaSetting;
      mc.gameSettings.gammaSetting = 1000.0F;
   }

   @Override
   public void onDisable() {
      mc.gameSettings.gammaSetting = this.oldBrightness;
   }

   @Override
   public void onUpdate() {
      if (mc.gameSettings.gammaSetting != 1000.0F) {
         mc.gameSettings.gammaSetting = 1000.0F;
      }
   }
}
