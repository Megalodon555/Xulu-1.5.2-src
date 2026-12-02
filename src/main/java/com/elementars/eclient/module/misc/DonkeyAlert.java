package com.elementars.eclient.module.misc;

import com.elementars.eclient.command.Command;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import net.minecraft.entity.passive.EntityDonkey;

public class DonkeyAlert extends Module {
   int delay;

   public DonkeyAlert() {
      super("DonkeyAlert", "Alerts you when a donkey is in your render distance", 0, Category.MISC, true);
   }

   @Override
   public void onEnable() {
      this.delay = 0;
   }

   @Override
   public void onUpdate() {
      if (this.delay > 0) {
         this.delay--;
      }

      mc.world.loadedEntityList.forEach(entity -> {
         if (entity instanceof EntityDonkey && this.delay == 0) {
            Command.sendChatMessage("Donkey spotted!");
            this.delay = 200;
         }
      });
   }
}
