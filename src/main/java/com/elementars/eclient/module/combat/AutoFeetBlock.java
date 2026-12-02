package com.elementars.eclient.module.combat;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.BlockInteractionHelper;
import com.elementars.eclient.util.Timer;
import com.elementars.eclient.config.Value;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockObsidian;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.CPacketEntityAction;
import net.minecraft.network.play.client.CPacketPlayerDigging;
import net.minecraft.network.play.client.CPacketEntityAction.Action;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameType;

public class AutoFeetBlock extends Module {
   private final Value<Long> delay = this.register(new Value<>("MS Delay", this, 160L, 0L, 1000L));
   private final Value<Boolean> rotate = this.register(new Value<>("Rotate", this, true));
   private final Value<Boolean> noGlitchBlocks = this.register(new Value<>("NoGlitchBlocks", this, true));
   Timer timer = new Timer();
   int lastHotbarSlot;
   int playerHotbarSlot;
   boolean isSneaking;

   public AutoFeetBlock() {
      super("AutoFeetBlock", "Automatically phases yourself into a block", 0, Category.COMBAT, true);
   }

   @Override
   public void onEnable() {
      if (mc.player == null) {
         this.disable();
      } else {
         this.playerHotbarSlot = mc.player.inventory.currentItem;
         this.lastHotbarSlot = -1;
         mc.player.jump();
         this.timer.reset();
      }
   }

   @Override
   public void onDisable() {
      if (mc.player != null) {
         if (this.lastHotbarSlot != this.playerHotbarSlot && this.playerHotbarSlot != -1) {
            mc.player.inventory.currentItem = this.playerHotbarSlot;
         }

         if (this.isSneaking) {
            mc.player.connection.sendPacket(new CPacketEntityAction(mc.player, Action.STOP_SNEAKING));
            this.isSneaking = false;
         }

         this.playerHotbarSlot = -1;
         this.lastHotbarSlot = -1;
      }
   }

   @Override
   public void onUpdate() {
      if (this.timer.hasReached(this.delay.getValue())) {
         BlockPos offsetPos = new BlockPos(0, -1, 0);
         BlockPos targetPos = new BlockPos(mc.player.getPositionVector()).add(offsetPos.x, offsetPos.y, offsetPos.z);
         if (this.placeBlock(targetPos)) {
            if (this.lastHotbarSlot != this.playerHotbarSlot && this.playerHotbarSlot != -1) {
               mc.player.inventory.currentItem = this.playerHotbarSlot;
               this.lastHotbarSlot = this.playerHotbarSlot;
            }

            if (this.isSneaking) {
               mc.player.connection.sendPacket(new CPacketEntityAction(mc.player, Action.STOP_SNEAKING));
               this.isSneaking = false;
            }

            mc.player.onGround = false;
            mc.player.motionY = 20.0;
         }

         this.disable();
      }
   }

   private boolean placeBlock(BlockPos pos) {
      Block block = mc.world.getBlockState(pos).getBlock();
      if (!(block instanceof BlockAir) && !(block instanceof BlockLiquid)) {
         return false;
      } else {
         for (Entity entity : mc.world.getEntitiesWithinAABBExcludingEntity(null, new AxisAlignedBB(pos))) {
            if (!(entity instanceof EntityItem) && !(entity instanceof EntityXPOrb)) {
               return false;
            }
         }

         EnumFacing side = BlockInteractionHelper.getPlaceableSide(pos);
         if (side == null) {
            return false;
         } else {
            BlockPos neighbour = pos.offset(side);
            EnumFacing opposite = side.getOpposite();
            if (!BlockInteractionHelper.canBeClicked(neighbour)) {
               return false;
            } else {
               Vec3d hitVec = new Vec3d(neighbour).add(0.5, 0.5, 0.5).add(new Vec3d(opposite.getDirectionVec()).scale(0.5));
               Block neighbourBlock = mc.world.getBlockState(neighbour).getBlock();
               int obiSlot = this.findObiInHotbar();
               if (obiSlot == -1) {
                  this.disable();
               }

               if (this.lastHotbarSlot != obiSlot) {
                  mc.player.inventory.currentItem = obiSlot;
                  this.lastHotbarSlot = obiSlot;
               }

               if (!this.isSneaking && BlockInteractionHelper.blackList.contains(neighbourBlock) || BlockInteractionHelper.shulkerList.contains(neighbourBlock)
                  )
                {
                  mc.player.connection.sendPacket(new CPacketEntityAction(mc.player, Action.START_SNEAKING));
                  this.isSneaking = true;
               }

               if (this.rotate.getValue()) {
                  BlockInteractionHelper.faceVectorPacketInstant(hitVec);
               }

               mc.playerController.processRightClickBlock(mc.player, mc.world, neighbour, opposite, hitVec, EnumHand.MAIN_HAND);
               mc.player.swingArm(EnumHand.MAIN_HAND);
               mc.rightClickDelayTimer = 4;
               if (this.noGlitchBlocks.getValue() && !mc.playerController.getCurrentGameType().equals(GameType.CREATIVE)) {
                  mc.player
                     .connection
                     .sendPacket(
                        new CPacketPlayerDigging(net.minecraft.network.play.client.CPacketPlayerDigging.Action.START_DESTROY_BLOCK, neighbour, opposite)
                     );
               }

               return true;
            }
         }
      }
   }

   public int findObiInHotbar() {
      int slot = -1;

      for (int i = 0; i < 9; i++) {
         ItemStack stack = mc.player.inventory.getStackInSlot(i);
         if (stack != ItemStack.EMPTY && stack.getItem() instanceof ItemBlock) {
            Block block = ((ItemBlock)stack.getItem()).getBlock();
            if (block instanceof BlockObsidian) {
               slot = i;
               break;
            }
         }
      }

      return slot;
   }
}
