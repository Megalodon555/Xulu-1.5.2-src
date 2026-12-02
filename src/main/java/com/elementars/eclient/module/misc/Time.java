package com.elementars.eclient.module.misc;

import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventReceivePacket;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;
import net.minecraft.network.play.server.SPacketTimeUpdate;

public class Time extends Module {
   long oldTime;
   private final Value<Long> time = this.register(new Value<>("Time", this, 0L, 0L, 24000L));

   public Time() {
      super("Time", "Clientside sets the time", 0, Category.MISC, true);
   }

   @EventTarget
   public void onTime(EventReceivePacket event) {
      if (event.getPacket() instanceof SPacketTimeUpdate) {
         this.oldTime = ((SPacketTimeUpdate)event.getPacket()).getWorldTime();
         event.setCancelled(true);
      }
   }

   @Override
   public void onUpdate() {
      if (mc.world != null) {
         mc.world.setWorldTime(this.time.getValue());
      }
   }

   @Override
   public void onEnable() {
      this.oldTime = mc.world.getWorldTime();
   }

   @Override
   public void onDisable() {
      mc.world.setWorldTime(this.oldTime);
   }
}
