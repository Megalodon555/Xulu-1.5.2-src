package com.elementars.eclient.module.combat;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.module.ModuleManager;
import com.elementars.eclient.util.BlockInteractionHelper;
import com.mojang.realmsclient.gui.ChatFormatting;
import com.elementars.eclient.config.Value;
import java.util.ArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockObsidian;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.init.Blocks;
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

public class HoleBlocker extends Module {
   private ArrayList<String> options;
   private final Value<Boolean> triggerable = this.register(new Value<>("Triggerable", this, true));
   private final Value<Integer> timeoutTicks = this.register(new Value<>("TimeoutTicks", this, 40, 1, 100));
   private final Value<Integer> blocksPerTick = this.register(new Value<>("BlocksPerTick", this, 4, 1, 9));
   private final Value<Integer> tickDelay = this.register(new Value<>("TickDelay", this, 0, 0, 10));
   private final Value<Boolean> rotate = this.register(new Value<>("Rotate", this, true));
   private final Value<Boolean> noGlitchBlocks = this.register(new Value<>("NoGlitchBlocks", this, true));
   private final Value<Boolean> announceUsage = this.register(new Value<>("AnnounceUsage", this, true));
   private int playerHotbarSlot = -1;
   private int lastHotbarSlot = -1;
   private int offsetStep = 0;
   private int delayStep = 0;
   private int totalTicksRunning = 0;
   private boolean firstRun;
   private boolean isSneaking = false;
   double oldY;

   public HoleBlocker() {
      super("HoleBlocker", "Blocks others from entering your hole", 0, Category.COMBAT, true);
   }

   @Override
   public void onEnable() {
      if (mc.player == null) {
         this.disable();
      } else {
         this.oldY = mc.player.posY;
         this.firstRun = true;
         this.playerHotbarSlot = mc.player.inventory.currentItem;
         this.lastHotbarSlot = -1;
         if (this.announceUsage.getValue()) {
            this.sendDebugMessage(ChatFormatting.GREEN.toString() + "Enabled!");
         }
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
         if (this.announceUsage.getValue()) {
            this.sendDebugMessage(ChatFormatting.RED.toString() + "Disabled!");
         }
      }
   }

   @Override
   public void onUpdate() {
      if (mc.player != null && !ModuleManager.isModuleEnabled("Freecam")) {
         if (this.triggerable.getValue() && this.totalTicksRunning >= this.timeoutTicks.getValue()) {
            this.totalTicksRunning = 0;
            this.disable();
         } else if (mc.player.posY != this.oldY) {
            this.disable();
         } else {
            if (!this.firstRun) {
               if (this.delayStep < this.tickDelay.getValue()) {
                  this.delayStep++;
                  return;
               }

               this.delayStep = 0;
            }

            if (this.firstRun) {
               this.firstRun = false;
            }

            int blocksPlaced;
            for (blocksPlaced = 0; blocksPlaced < this.blocksPerTick.getValue(); this.offsetStep++) {
               Vec3d[] offsetPattern = new Vec3d[0];
               int maxSteps = 0;
               String facing = mc.player.getHorizontalFacing().getName().toUpperCase();
               if (facing.equalsIgnoreCase("NORTH")) {
                  offsetPattern = HoleBlocker.Offsets.NORTH;
                  maxSteps = HoleBlocker.Offsets.NORTH.length;
               } else if (facing.equalsIgnoreCase("EAST")) {
                  offsetPattern = HoleBlocker.Offsets.EAST;
                  maxSteps = HoleBlocker.Offsets.EAST.length;
               } else if (facing.equalsIgnoreCase("SOUTH")) {
                  offsetPattern = HoleBlocker.Offsets.SOUTH;
                  maxSteps = HoleBlocker.Offsets.SOUTH.length;
               } else if (facing.equalsIgnoreCase("WEST")) {
                  offsetPattern = HoleBlocker.Offsets.WEST;
                  maxSteps = HoleBlocker.Offsets.WEST.length;
               } else {
                  offsetPattern = HoleBlocker.Offsets.EAST;
                  maxSteps = HoleBlocker.Offsets.EAST.length;
               }

               if (this.offsetStep >= maxSteps) {
                  this.offsetStep = 0;
                  break;
               }

               BlockPos offsetPos = new BlockPos(offsetPattern[this.offsetStep]);
               BlockPos targetPos = new BlockPos(mc.player.getPositionVector()).add(offsetPos.x, offsetPos.y, offsetPos.z);
               if (this.placeBlock(targetPos)) {
                  blocksPlaced++;
               }
            }

            if (blocksPlaced > 0) {
               if (this.lastHotbarSlot != this.playerHotbarSlot && this.playerHotbarSlot != -1) {
                  mc.player.inventory.currentItem = this.playerHotbarSlot;
                  this.lastHotbarSlot = this.playerHotbarSlot;
               }

               if (this.isSneaking) {
                  mc.player.connection.sendPacket(new CPacketEntityAction(mc.player, Action.STOP_SNEAKING));
                  this.isSneaking = false;
               }
            }

            this.totalTicksRunning++;
         }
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

   private int findObiInHotbar() {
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

   public static boolean isExposed() {
      if (mc.world == null) {
         return false;
      } else {
         BlockPos playerPos = new BlockPos(mc.player.getPositionVector());
         switch (mc.player.getHorizontalFacing()) {
            case NORTH:
               for (Vec3d vec3dxxx : HoleBlocker.Offsets.NORTH) {
                  if (mc.world.getBlockState(playerPos.add(vec3dxxx.x, vec3dxxx.y, vec3dxxx.z)).getBlock() == Blocks.AIR) {
                     return true;
                  }
               }
               break;
            case SOUTH:
               for (Vec3d vec3dxx : HoleBlocker.Offsets.SOUTH) {
                  if (mc.world.getBlockState(playerPos.add(vec3dxx.x, vec3dxx.y, vec3dxx.z)).getBlock() == Blocks.AIR) {
                     return true;
                  }
               }
               break;
            case EAST:
               for (Vec3d vec3dx : HoleBlocker.Offsets.EAST) {
                  if (mc.world.getBlockState(playerPos.add(vec3dx.x, vec3dx.y, vec3dx.z)).getBlock() == Blocks.AIR) {
                     return true;
                  }
               }
               break;
            case WEST:
               for (Vec3d vec3d : HoleBlocker.Offsets.WEST) {
                  if (mc.world.getBlockState(playerPos.add(vec3d.x, vec3d.y, vec3d.z)).getBlock() == Blocks.AIR) {
                     return true;
                  }
               }
         }

         return false;
      }
   }

   private static class Offsets {
      private static final Vec3d[] NORTH = new Vec3d[]{new Vec3d(0.0, 1.0, 1.0), new Vec3d(0.0, 2.0, 1.0), new Vec3d(0.0, 2.0, 0.0)};
      private static final Vec3d[] EAST = new Vec3d[]{new Vec3d(-1.0, 1.0, 0.0), new Vec3d(-1.0, 2.0, 0.0), new Vec3d(0.0, 2.0, 0.0)};
      private static final Vec3d[] SOUTH = new Vec3d[]{new Vec3d(0.0, 1.0, -1.0), new Vec3d(0.0, 2.0, -1.0), new Vec3d(0.0, 2.0, 0.0)};
      private static final Vec3d[] WEST = new Vec3d[]{new Vec3d(1.0, 1.0, 0.0), new Vec3d(1.0, 2.0, 0.0), new Vec3d(0.0, 2.0, 0.0)};
   }
}
