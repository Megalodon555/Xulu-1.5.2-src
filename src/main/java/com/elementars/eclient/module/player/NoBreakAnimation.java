package com.elementars.eclient.module.player;

import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventSendPacket;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.network.play.client.CPacketPlayerDigging;
import net.minecraft.network.play.client.CPacketPlayerDigging.Action;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

public class NoBreakAnimation extends Module {
   private boolean isMining = false;
   private BlockPos lastPos = null;
   private EnumFacing lastFacing = null;

   public NoBreakAnimation() {
      super("NoBreakAnimation", "Prevents block break animation server side", 0, Category.PLAYER, true);
   }

   @EventTarget
   public void onSend(EventSendPacket event) {
      if (event.getPacket() instanceof CPacketPlayerDigging) {
         CPacketPlayerDigging cPacketPlayerDigging = (CPacketPlayerDigging)event.getPacket();

         for (Entity entity : mc.world.getEntitiesWithinAABBExcludingEntity((Entity)null, new AxisAlignedBB(cPacketPlayerDigging.getPosition()))) {
            if (entity instanceof EntityEnderCrystal) {
               this.resetMining();
               return;
            }

            if (entity instanceof EntityLivingBase) {
               this.resetMining();
               return;
            }
         }

         if (cPacketPlayerDigging.getAction().equals(Action.START_DESTROY_BLOCK)) {
            this.isMining = true;
            this.setMiningInfo(cPacketPlayerDigging.getPosition(), cPacketPlayerDigging.getFacing());
         }

         if (cPacketPlayerDigging.getAction().equals(Action.STOP_DESTROY_BLOCK)) {
            this.resetMining();
         }
      }
   }

   @Override
   public void onUpdate() {
      if (!mc.gameSettings.keyBindAttack.isKeyDown()) {
         this.resetMining();
      } else {
         if (this.isMining && this.lastPos != null && this.lastFacing != null) {
            mc.player.connection.sendPacket(new CPacketPlayerDigging(Action.ABORT_DESTROY_BLOCK, this.lastPos, this.lastFacing));
         }
      }
   }

   private void setMiningInfo(BlockPos lastPos, EnumFacing lastFacing) {
      this.lastPos = lastPos;
      this.lastFacing = lastFacing;
   }

   public void resetMining() {
      this.isMining = false;
      this.lastPos = null;
      this.lastFacing = null;
   }
}
