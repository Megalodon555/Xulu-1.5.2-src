package com.elementars.eclient.module.misc;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;

public class Timer extends Module {
   private final Value<Float> tickSpeed = this.register(new Value<>("Speed", this, 4.0F, 0.0F, 10.0F));

   public Timer() {
      super("Timer", "Modifies the game speed", 0, Category.MISC, true);
   }

   @Override
   public void onDisable() {
      mc.timer.tickLength = 50.0F;
   }

   @Override
   public void onUpdate() {
      mc.timer.tickLength = 50.0F / (this.tickSpeed.getValue() == 0.0F ? 0.1F : this.tickSpeed.getValue());
   }
}
