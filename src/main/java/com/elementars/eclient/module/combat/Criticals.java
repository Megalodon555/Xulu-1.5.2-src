package com.elementars.eclient.module.combat;

import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventSendPacket;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.play.client.CPacketUseEntity;
import net.minecraft.network.play.client.CPacketPlayer.Position;
import net.minecraft.network.play.client.CPacketUseEntity.Action;

public class Criticals extends Module {
   private final Value<String> mode = this.register(new Value<>("Mode", this, "Packet", new String[]{"Jump", "Packet"}));

   public Criticals() {
      super("Criticals", "Automatically crits people", 0, Category.COMBAT, true);
   }

   @EventTarget
   public void sendPacket(EventSendPacket event) {
      if (event.getPacket() instanceof CPacketUseEntity) {
         CPacketUseEntity packet = (CPacketUseEntity)event.getPacket();
         if (packet.getAction() == Action.ATTACK
            && mc.player.onGround
            && !mc.gameSettings.keyBindJump.isKeyDown()
            && packet.getEntityFromWorld(mc.world) instanceof EntityLivingBase) {
            if (this.mode.getValue().equalsIgnoreCase("Packet")) {
               mc.player.connection.sendPacket(new Position(mc.player.posX, mc.player.posY + 0.1F, mc.player.posZ, false));
               mc.player.connection.sendPacket(new Position(mc.player.posX, mc.player.posY, mc.player.posZ, false));
            } else {
               mc.player.jump();
            }
         }
      }
   }
}
