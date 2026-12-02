package com.elementars.eclient.module.misc;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;
import net.minecraftforge.client.event.EntityViewRenderEvent.FOVModifier;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class FovSlider extends Module {
   private final Value<Integer> FOV = this.register(new Value<>("FOV", this, 110, 90, 200));
   private final Value<String> mode = this.register(new Value<>("Mode", this, "Fov Changer", new String[]{"Fov Changer", "Hand Changer"}));
   private float fov;

   public FovSlider() {
      super("FovSlider", "Better FOV slider", 0, Category.MISC, true);
   }

   @SubscribeEvent
   public void fovOn(FOVModifier e) {
      if (this.mode.getValue().equalsIgnoreCase("Hand Changer")) {
         e.setFOV(this.FOV.getValue().intValue());
      }
   }

   @Override
   public void onEnable() {
      EVENT_BUS.register(this);
      this.fov = mc.gameSettings.fovSetting;
   }

   @Override
   public void onDisable() {
      EVENT_BUS.unregister(this);
      mc.gameSettings.fovSetting = this.fov;
   }

   @Override
   public void onUpdate() {
      if (this.isToggled() && mc.world != null) {
         if (this.mode.getValue().equalsIgnoreCase("Fov Changer")) {
            mc.gameSettings.fovSetting = this.FOV.getValue().intValue();
         }
      }
   }
}
