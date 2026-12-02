package com.elementars.eclient.module.misc;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.BlockInteractionHelper;
import com.elementars.eclient.util.EnumUtil;
import com.mojang.realmsclient.gui.ChatFormatting;
import com.elementars.eclient.config.Value;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockDeadBush;
import net.minecraft.block.BlockSoulSand;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.CPacketEntityAction;
import net.minecraft.network.play.client.CPacketEntityAction.Action;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class AutoWither extends Module {
   private static boolean isSneaking;
   private final Value<String> useMode = this.register(new Value<>("UseMode", this, "Spam", EnumUtil.enumConverter(AutoWither.UseMode.class)));
   private final Value<Float> placeRange = this.register(new Value<>("PlaceRange", this, 3.5F, 2.0F, 10.0F));
   private final Value<Integer> delay = this.register(new Value<>("Delay", this, 20, 12, 100));
   private final Value<Boolean> rotate = this.register(new Value<>("Rotate", this, true));
   private final Value<Boolean> debug = this.register(new Value<>("Debug", this, false));
   private BlockPos placeTarget;
   private boolean rotationPlaceableX;
   private boolean rotationPlaceableZ;
   private int bodySlot;
   private int headSlot;
   private int buildStage;
   private int delayStep;

   public AutoWither() {
      super("AutoWither", "Automatically places withers", 0, Category.MISC, true);
   }

   private static void placeBlock(BlockPos pos, boolean rotate) {
      EnumFacing side = getPlaceableSide(pos);
      if (side != null) {
         BlockPos neighbour = pos.offset(side);
         EnumFacing opposite = side.getOpposite();
         Vec3d hitVec = new Vec3d(neighbour).add(0.5, 0.5, 0.5).add(new Vec3d(opposite.getDirectionVec()).scale(0.5));
         Block neighbourBlock = mc.world.getBlockState(neighbour).getBlock();
         if (!isSneaking && (BlockInteractionHelper.blackList.contains(neighbourBlock) || BlockInteractionHelper.shulkerList.contains(neighbourBlock))) {
            mc.player.connection.sendPacket(new CPacketEntityAction(mc.player, Action.START_SNEAKING));
            isSneaking = true;
         }

         if (rotate) {
            BlockInteractionHelper.faceVectorPacketInstant(hitVec);
         }

         mc.playerController.processRightClickBlock(mc.player, mc.world, neighbour, opposite, hitVec, EnumHand.MAIN_HAND);
         mc.player.swingArm(EnumHand.MAIN_HAND);
         mc.rightClickDelayTimer = 4;
      }
   }

   private static EnumFacing getPlaceableSide(BlockPos pos) {
      for (EnumFacing side : EnumFacing.values()) {
         BlockPos neighbour = pos.offset(side);
         IBlockState blockState;
         if (mc.world.getBlockState(neighbour).getBlock().canCollideCheck(mc.world.getBlockState(neighbour), false)
            && !(blockState = mc.world.getBlockState(neighbour)).getMaterial().isReplaceable()
            && !(blockState.getBlock() instanceof BlockTallGrass)
            && !(blockState.getBlock() instanceof BlockDeadBush)) {
            return side;
         }
      }

      return null;
   }

   @Override
   public void onEnable() {
      if (mc.player == null) {
         this.disable();
      } else {
         this.buildStage = 1;
         this.delayStep = 1;
      }
   }

   private boolean checkBlocksInHotbar() {
      this.headSlot = -1;
      this.bodySlot = -1;

      for (int i = 0; i < 9; i++) {
         ItemStack stack = mc.player.inventory.getStackInSlot(i);
         if (stack != ItemStack.EMPTY) {
            if (stack.getItem() == Items.SKULL && stack.getItemDamage() == 1) {
               if (mc.player.inventory.getStackInSlot(i).stackSize >= 3) {
                  this.headSlot = i;
               }
            } else if (stack.getItem() instanceof ItemBlock) {
               Block block = ((ItemBlock)stack.getItem()).getBlock();
               if (block instanceof BlockSoulSand && mc.player.inventory.getStackInSlot(i).stackSize >= 4) {
                  this.bodySlot = i;
               }

               if (block == Blocks.SNOW && mc.player.inventory.getStackInSlot(i).stackSize >= 2) {
                  this.bodySlot = i;
               }
            }
         }
      }

      return this.bodySlot != -1 && this.headSlot != -1;
   }

   private boolean testStructure() {
      return this.testWitherStructure();
   }

   private boolean testWitherStructure() {
      boolean noRotationPlaceable = true;
      this.rotationPlaceableX = true;
      this.rotationPlaceableZ = true;
      boolean isShitGrass = false;
      if (mc.world.getBlockState(this.placeTarget) == null) {
         return false;
      } else {
         Block block = mc.world.getBlockState(this.placeTarget).getBlock();
         if (block instanceof BlockTallGrass || block instanceof BlockDeadBush) {
            isShitGrass = true;
         }

         if (getPlaceableSide(this.placeTarget.up()) == null) {
            return false;
         } else {
            for (BlockPos pos : AutoWither.BodyParts.bodyBase) {
               if (this.placingIsBlocked(this.placeTarget.add(pos))) {
                  noRotationPlaceable = false;
               }
            }

            for (BlockPos posx : AutoWither.BodyParts.ArmsX) {
               if (this.placingIsBlocked(this.placeTarget.add(posx)) || this.placingIsBlocked(this.placeTarget.add(posx.down()))) {
                  this.rotationPlaceableX = false;
               }
            }

            for (BlockPos posxx : AutoWither.BodyParts.ArmsZ) {
               if (this.placingIsBlocked(this.placeTarget.add(posxx)) || this.placingIsBlocked(this.placeTarget.add(posxx.down()))) {
                  this.rotationPlaceableZ = false;
               }
            }

            for (BlockPos posxxx : AutoWither.BodyParts.headsX) {
               if (this.placingIsBlocked(this.placeTarget.add(posxxx))) {
                  this.rotationPlaceableX = false;
               }
            }

            for (BlockPos posxxxx : AutoWither.BodyParts.headsZ) {
               if (this.placingIsBlocked(this.placeTarget.add(posxxxx))) {
                  this.rotationPlaceableZ = false;
               }
            }

            return !isShitGrass && noRotationPlaceable && (this.rotationPlaceableX || this.rotationPlaceableZ);
         }
      }
   }

   @Override
   public void onUpdate() {
      if (mc.player != null) {
         if (this.buildStage == 1) {
            isSneaking = false;
            this.rotationPlaceableX = false;
            this.rotationPlaceableZ = false;
            if (!this.checkBlocksInHotbar()) {
               this.sendDebugMessage("no blocks in hotbar");
               return;
            }

            List<BlockPos> blockPosList = BlockInteractionHelper.getSphere(
               mc.player.getPosition().down(), this.placeRange.getValue(), this.placeRange.getValue().intValue(), false, true, 0
            );
            boolean noPositionInArea = true;

            for (BlockPos pos : blockPosList) {
               this.placeTarget = pos.down();
               if (this.testStructure()) {
                  noPositionInArea = false;
                  break;
               }
            }

            if (noPositionInArea) {
               if (this.useMode.getValue().equalsIgnoreCase("Single")) {
                  if (this.debug.getValue()) {
                     this.sendDebugMessage(ChatFormatting.RED.toString() + "Position not valid, disabling.");
                  }

                  this.disable();
               }

               return;
            }

            mc.player.inventory.currentItem = this.bodySlot;

            for (BlockPos posx : AutoWither.BodyParts.bodyBase) {
               placeBlock(this.placeTarget.add(posx), this.rotate.getValue());
            }

            if (this.rotationPlaceableX) {
               for (BlockPos posx : AutoWither.BodyParts.ArmsX) {
                  placeBlock(this.placeTarget.add(posx), this.rotate.getValue());
               }
            } else if (this.rotationPlaceableZ) {
               for (BlockPos posx : AutoWither.BodyParts.ArmsZ) {
                  placeBlock(this.placeTarget.add(posx), this.rotate.getValue());
               }
            }

            this.buildStage = 2;
         } else if (this.buildStage == 2) {
            mc.player.inventory.currentItem = this.headSlot;
            if (this.rotationPlaceableX) {
               for (BlockPos posx : AutoWither.BodyParts.headsX) {
                  placeBlock(this.placeTarget.add(posx), this.rotate.getValue());
               }
            } else if (this.rotationPlaceableZ) {
               for (BlockPos posx : AutoWither.BodyParts.headsZ) {
                  placeBlock(this.placeTarget.add(posx), this.rotate.getValue());
               }
            }

            if (isSneaking) {
               mc.player.connection.sendPacket(new CPacketEntityAction(mc.player, Action.STOP_SNEAKING));
               isSneaking = false;
            }

            if (this.useMode.getValue().equalsIgnoreCase("Single")) {
               this.disable();
            }

            this.buildStage = 3;
         } else if (this.buildStage == 3) {
            if (this.delayStep < this.delay.getValue()) {
               this.delayStep++;
            } else {
               this.delayStep = 1;
               this.buildStage = 1;
            }
         }
      }
   }

   private boolean placingIsBlocked(BlockPos pos) {
      Block block = mc.world.getBlockState(pos).getBlock();
      if (!(block instanceof BlockAir)) {
         return true;
      } else {
         for (Entity entity : mc.world.getEntitiesWithinAABBExcludingEntity(null, new AxisAlignedBB(pos))) {
            if (!(entity instanceof EntityItem) && !(entity instanceof EntityXPOrb)) {
               return true;
            }
         }

         return false;
      }
   }

   private static class BodyParts {
      private static final BlockPos[] bodyBase = new BlockPos[]{new BlockPos(0, 1, 0), new BlockPos(0, 2, 0)};
      private static final BlockPos[] ArmsX = new BlockPos[]{new BlockPos(-1, 2, 0), new BlockPos(1, 2, 0)};
      private static final BlockPos[] ArmsZ = new BlockPos[]{new BlockPos(0, 2, -1), new BlockPos(0, 2, 1)};
      private static final BlockPos[] headsX = new BlockPos[]{new BlockPos(0, 3, 0), new BlockPos(-1, 3, 0), new BlockPos(1, 3, 0)};
      private static final BlockPos[] headsZ = new BlockPos[]{new BlockPos(0, 3, 0), new BlockPos(0, 3, -1), new BlockPos(0, 3, 1)};
      private static final BlockPos[] head = new BlockPos[]{new BlockPos(0, 3, 0)};
   }

   private static enum UseMode {
      SINGLE,
      SPAM;
   }
}
