package com.elementars.eclient.module.movement;

import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.LocalPlayerUpdateEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

public class HoleTP extends Module {
   private static final float DEFAULT_STEP_HEIGHT = 0.6F;
   float lastStep;
   private final BlockPos[] xd = new BlockPos[]{
      new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0), new BlockPos(0, 0, 1), new BlockPos(0, 0, -1), new BlockPos(0, -1, 0)
   };
   private boolean wasOnGround = false;

   public HoleTP() {
      super("HoleTP", "Reverse step for holes", 0, Category.MOVEMENT, true);
   }

   @Override
   public void onEnable() {
      if (mc.player != null) {
         this.wasOnGround = mc.player.onGround;
      }
   }

   @Override
   public void onDisable() {
      if (mc.player != null) {
         mc.player.stepHeight = 0.6F;
      }

      if (mc.player != null && mc.player.getRidingEntity() != null) {
         mc.player.getRidingEntity().stepHeight = 1.0F;
      }
   }

   private void updateStepHeight(EntityPlayer player) {
      player.stepHeight = player.onGround ? 1.2F : 0.6F;
   }

   private boolean shouldUnstep(BlockPos pos) {
      boolean should = true;

      for (BlockPos position : this.xd) {
         if (mc.world.getBlockState(pos.add(position)).getBlock() != Blocks.BEDROCK && mc.world.getBlockState(pos.add(position)).getBlock() != Blocks.OBSIDIAN) {
            should = false;
         }
      }

      return should;
   }

   private void unstep(EntityPlayer player) {
      if (this.shouldUnstep(new BlockPos(player.getPositionVector()))) {
         AxisAlignedBB range = player.getEntityBoundingBox().expand(0.0, -1.2F, 0.0).contract(0.0, player.height, 0.0);
         if (player.world.collidesWithAnyBlock(range)) {
            List<AxisAlignedBB> collisionBoxes = player.world.getCollisionBoxes(player, range);
            AtomicReference<Double> newY = new AtomicReference<>(0.0);
            collisionBoxes.forEach(box -> newY.set(Math.max(newY.get(), box.maxY)));
            player.setPositionAndUpdate(player.posX, newY.get(), player.posZ);
         }
      }
   }

   private void updateUnstep(EntityPlayer player) {
      try {
         if (this.wasOnGround && !player.onGround && player.motionY <= 0.0) {
            this.unstep(player);
         }
      } finally {
         this.wasOnGround = player.onGround;
      }
   }

   @EventTarget
   public void onLocalPlayerUpdate(LocalPlayerUpdateEvent event) {
      EntityPlayer player = (EntityPlayer)event.getEntityLivingBase();
      if (player != null) {
         this.updateUnstep(player);
      }
   }
}
