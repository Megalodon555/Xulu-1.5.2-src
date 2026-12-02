package com.elementars.eclient.module.combat;

import com.elementars.eclient.command.Command;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventReceivePacket;
import com.elementars.eclient.event.events.EventTotemPop;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.ColorTextUtils;
import com.elementars.eclient.util.TargetPlayers;
import com.elementars.eclient.config.Value;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.server.SPacketEntityStatus;

public class PopCounter extends Module {
   public ConcurrentHashMap<EntityPlayer, Integer> popMap = new ConcurrentHashMap<>();
   private final Value<Boolean> onlyTargets = this.register(new Value<>("Only Targets", this, true));
   private final Value<Boolean> chat = this.register(new Value<>("Send Message", this, true));
   private final Value<Boolean> watermark = this.register(new Value<>("Watermark", this, true));
   private final Value<String> color = this.register(new Value<>("Color", this, "White", ColorTextUtils.colors));
   private final Value<String> ncolor = this.register(new Value<>("Number Color", this, "White", ColorTextUtils.colors));
   public static PopCounter INSTANCE;

   public PopCounter() {
      super("PopCounter", "Counts how many times your enemy pops", 0, Category.COMBAT, true);
      INSTANCE = this;
   }

   @Override
   public void onUpdate() {
      for (EntityPlayer player : mc.world.playerEntities) {
         if (player.getHealth() == 0.0F && this.popMap.containsKey(player)) {
            if (this.chat.getValue()) {
               this.sendChatMessage(player.getName() + " has died!");
            }

            this.popMap.remove(player);
         }
      }
   }

   @EventTarget
   public void onPop(EventTotemPop event) {
      if (TargetPlayers.targettedplayers.containsKey(event.getPlayer().getName()) || !this.onlyTargets.getValue()) {
         int pops = this.popMap.getOrDefault(event.getPlayer(), 0) + 1;
         if (this.chat.getValue()) {
            this.sendChatMessage(
               event.getPlayer().getName()
                  + " has popped "
                  + ColorTextUtils.getColor(this.ncolor.getValue())
                  + pops
                  + ColorTextUtils.getColor(this.color.getValue())
                  + " times!"
            );
         }

         this.popMap.put(event.getPlayer(), pops);
      }
   }

   @EventTarget
   public void onPacket(EventReceivePacket event) {
      if (event.getPacket() instanceof SPacketEntityStatus) {
         SPacketEntityStatus packet = (SPacketEntityStatus)event.getPacket();
         if (packet.getOpCode() == 35 && packet.getEntity(mc.world) instanceof EntityPlayer) {
            EntityPlayer entity = (EntityPlayer)packet.getEntity(mc.world);
            EventTotemPop eventTotemPop = new EventTotemPop(entity);
            eventTotemPop.call();
         }
      }
   }

   public void sendChatMessage(String message) {
      if (this.watermark.getValue()) {
         Command.sendChatMessage(ColorTextUtils.getColor(this.color.getValue()) + message);
      } else {
         Command.sendRawChatMessage(ColorTextUtils.getColor(this.color.getValue()) + message);
      }
   }
}
