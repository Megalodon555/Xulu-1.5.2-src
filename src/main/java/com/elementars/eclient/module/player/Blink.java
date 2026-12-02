package com.elementars.eclient.module.player;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventSendPacket;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import java.util.LinkedList;
import java.util.Queue;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketPlayer;

public class Blink extends Module {
   Queue<CPacketPlayer> packets = new LinkedList<>();
   private EntityOtherPlayerMP clonedPlayer;

   public Blink() {
      super("Blink", "Hides movement for a short distance", 0, Category.PLAYER, true);
   }

   @EventTarget
   public void onPacket(EventSendPacket event) {
      if (this.isToggled() && event.getPacket() instanceof CPacketPlayer) {
         event.setCancelled(true);
         this.packets.add((CPacketPlayer)event.getPacket());
      }
   }

   @Override
   public void onEnable() {
      Xulu.EVENT_MANAGER.register(this);
      if (mc.player != null) {
         this.clonedPlayer = new EntityOtherPlayerMP(mc.world, mc.getSession().getProfile());
         this.clonedPlayer.copyLocationAndAnglesFrom(mc.player);
         this.clonedPlayer.rotationYawHead = mc.player.rotationYawHead;
         mc.world.addEntityToWorld(-100, this.clonedPlayer);
      }
   }

   @Override
   public void onDisable() {
      Xulu.EVENT_MANAGER.unregister(this);

      while (!this.packets.isEmpty()) {
         mc.player.connection.sendPacket((Packet)this.packets.poll());
      }

      EntityPlayer localPlayer = mc.player;
      if (localPlayer != null) {
         mc.world.removeEntityFromWorld(-100);
         this.clonedPlayer = null;
      }
   }

   @Override
   public String getHudInfo() {
      return String.valueOf(this.packets.size());
   }
}
