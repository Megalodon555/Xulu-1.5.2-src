package com.elementars.eclient.module.player;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.module.movement.Strafe;
import com.elementars.eclient.util.EntityUtil;
import com.elementars.eclient.config.Value;

public class FastFall extends Module {
   public final Value<Boolean> falling = this.register(new Value<>("Fast Fall", this, true));
   public final Value<Boolean> webs = this.register(new Value<>("Fast Web", this, true));
   public final Value<String> fallMode = this.register(new Value<>("Fall Mode", this, "Normal", new String[]{"Normal", "2b2t"}));
   public final Value<String> webMode = this.register(new Value<>("Web Mode", this, "Normal", new String[]{"Normal", "2b2t"}));
   int delay;

   public FastFall() {
      super("FastFall", "Immediately hits terminal velocity when falling", 0, Category.PLAYER, true);
   }

   @Override
   public void onUpdate() {
      if (this.delay > 0) {
         this.delay--;
      }

      if (this.webs.getValue() && mc.player.isInWeb) {
         mc.player.motionY = this.webMode.getValue().equalsIgnoreCase("Normal") ? -3.9200038147008747 : -0.22000000000000003;
      }

      if (this.falling.getValue()) {
         if (mc.player.motionY > -0.06F) {
            this.delay = 20;
         }

         if (mc.player.fallDistance > 0.0F
            && mc.player.fallDistance < 1.0F
            && this.delay == 0
            && !Xulu.MODULE_MANAGER.getModule(Strafe.class).isToggled()
            && !EntityUtil.isInWater(mc.player)) {
            mc.player.motionY = this.fallMode.getValue().equalsIgnoreCase("Normal") ? -3.9200038147008747 : -0.22000000000000003;
         }
      }
   }
}
