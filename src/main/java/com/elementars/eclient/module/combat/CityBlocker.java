package com.elementars.eclient.module.combat;

import com.elementars.eclient.core.Xulu;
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

public class CityBlocker extends Module {
   private ArrayList<String> options;
   private final Value<Boolean> triggerable = this.register(new Value<>("Triggerable", this, true));
   private final Value<Boolean> turnOffCauras = this.register(new Value<>("Toggle Other Cauras", this, true));
   private final Value<Integer> timeoutTicks = this.register(new Value<>("TimeoutTicks", this, 40, 1, 100));
   private final Value<Integer> blocksPerTick = this.register(new Value<>("BlocksPerTick", this, 4, 1, 9));
   private final Value<Integer> tickDelay = this.register(new Value<>("TickDelay", this, 0, 0, 10));
   private final Value<Boolean> rotate = this.register(new Value<>("Rotate", this, true));
   private final Value<Boolean> noGlitchBlocks = this.register(new Value<>("NoGlitchBlocks", this, true));
   private final Value<Boolean> announceUsage = this.register(new Value<>("AnnounceUsage", this, true));
   private int playerHotbarSlot;
   private int lastHotbarSlot;
   private int offsetStep;
   private int delayStep;
   private int totalTicksRunning;
   private boolean firstRun;
   private boolean isSneaking;
   double oldY;
   int cDelay = 0;
   String caura;
   boolean isDisabling;
   boolean hasDisabled;

   public CityBlocker() {
      super("CityBlocker", "Prevents city traps", 0, Category.COMBAT, true);
      this.playerHotbarSlot = -1;
      this.lastHotbarSlot = -1;
      this.offsetStep = 0;
      this.delayStep = 0;
      this.totalTicksRunning = 0;
      this.isSneaking = false;
   }

   @Override
   public void onEnable() {
      if (Surround.mc.player == null) {
         this.disable();
      } else {
         this.hasDisabled = false;
         this.oldY = mc.player.posY;
         this.firstRun = true;
         this.playerHotbarSlot = Surround.mc.player.inventory.currentItem;
         this.lastHotbarSlot = -1;
         if (this.announceUsage.getValue()) {
            this.sendDebugMessage(ChatFormatting.GREEN.toString() + "Enabled!");
         }
      }
   }

   @Override
   public void onDisable() {
      if (Surround.mc.player != null) {
         if (this.lastHotbarSlot != this.playerHotbarSlot && this.playerHotbarSlot != -1) {
            Surround.mc.player.inventory.currentItem = this.playerHotbarSlot;
         }

         if (this.isSneaking) {
            Surround.mc.player.connection.sendPacket(new CPacketEntityAction(Surround.mc.player, Action.STOP_SNEAKING));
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
      if (this.cDelay > 0) {
         this.cDelay--;
      }

      if (this.cDelay == 0 && this.isDisabling) {
         Xulu.MODULE_MANAGER.getModuleByName(this.caura).toggle();
         this.isDisabling = false;
         this.hasDisabled = true;
      }

      if (Surround.mc.player != null && !ModuleManager.isModuleEnabled("Freecam")) {
         if (Xulu.MODULE_MANAGER.getModuleByName("AutoCrystal") != null
            && Xulu.MODULE_MANAGER.getModuleByName("AutoCrystal").isToggled()
            && this.turnOffCauras.getValue()
            && !this.hasDisabled) {
            this.caura = "AutoCrystal";
            this.cDelay = 19;
            this.isDisabling = true;
            Xulu.MODULE_MANAGER.getModuleByName(this.caura).toggle();
         }

         if (Xulu.MODULE_MANAGER.getModuleByName("AutoCrystalO") != null
            && Xulu.MODULE_MANAGER.getModuleByName("AutoCrystalO").isToggled()
            && this.turnOffCauras.getValue()
            && !this.hasDisabled) {
            this.caura = "AutoCrystalO";
            this.cDelay = 19;
            this.isDisabling = true;
            Xulu.MODULE_MANAGER.getModuleByName(this.caura).toggle();
         }

         if (Xulu.MODULE_MANAGER.getModuleByName("AutoCrystalX") != null
            && Xulu.MODULE_MANAGER.getModuleByName("AutoCrystalX").isToggled()
            && this.turnOffCauras.getValue()
            && !this.hasDisabled) {
            this.caura = "AutoCrystalX";
            this.cDelay = 19;
            this.isDisabling = true;
            Xulu.MODULE_MANAGER.getModuleByName(this.caura).toggle();
         }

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
               offsetPattern = CityBlocker.Offsets.SURROUND;
               maxSteps = CityBlocker.Offsets.SURROUND.length;
               if (this.offsetStep >= maxSteps) {
                  this.offsetStep = 0;
                  break;
               }

               BlockPos offsetPos = new BlockPos(offsetPattern[this.offsetStep]);
               BlockPos targetPos = new BlockPos(Surround.mc.player.getPositionVector()).add(offsetPos.x, offsetPos.y, offsetPos.z);
               if (this.placeBlock(targetPos)) {
                  blocksPlaced++;
               }
            }

            if (blocksPlaced > 0) {
               if (this.lastHotbarSlot != this.playerHotbarSlot && this.playerHotbarSlot != -1) {
                  Surround.mc.player.inventory.currentItem = this.playerHotbarSlot;
                  this.lastHotbarSlot = this.playerHotbarSlot;
               }

               if (this.isSneaking) {
                  Surround.mc.player.connection.sendPacket(new CPacketEntityAction(Surround.mc.player, Action.STOP_SNEAKING));
                  this.isSneaking = false;
               }
            }

            this.totalTicksRunning++;
         }
      }
   }

   private boolean placeBlock(BlockPos pos) {
      Block block = Surround.mc.world.getBlockState(pos).getBlock();
      if (!(block instanceof BlockAir) && !(block instanceof BlockLiquid)) {
         return false;
      } else {
         for (Entity entity : Surround.mc.world.getEntitiesWithinAABBExcludingEntity(null, new AxisAlignedBB(pos))) {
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
               Block neighbourBlock = Surround.mc.world.getBlockState(neighbour).getBlock();
               int obiSlot = this.findObiInHotbar();
               if (obiSlot == -1) {
                  this.disable();
               }

               if (this.lastHotbarSlot != obiSlot) {
                  Surround.mc.player.inventory.currentItem = obiSlot;
                  this.lastHotbarSlot = obiSlot;
               }

               if (!this.isSneaking && BlockInteractionHelper.blackList.contains(neighbourBlock) || BlockInteractionHelper.shulkerList.contains(neighbourBlock)
                  )
                {
                  Surround.mc.player.connection.sendPacket(new CPacketEntityAction(Surround.mc.player, Action.START_SNEAKING));
                  this.isSneaking = true;
               }

               if (this.rotate.getValue()) {
                  BlockInteractionHelper.faceVectorPacketInstant(hitVec);
               }

               Surround.mc.playerController.processRightClickBlock(Surround.mc.player, Surround.mc.world, neighbour, opposite, hitVec, EnumHand.MAIN_HAND);
               Surround.mc.player.swingArm(EnumHand.MAIN_HAND);
               Surround.mc.rightClickDelayTimer = 4;
               if (this.noGlitchBlocks.getValue() && !Surround.mc.playerController.getCurrentGameType().equals(GameType.CREATIVE)) {
                  Surround.mc
                     .player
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
         ItemStack stack = Surround.mc.player.inventory.getStackInSlot(i);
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

   private static enum Mode {
      SURROUND,
      FULL;
   }

   private static class Offsets {
      private static final Vec3d[] SURROUND = new Vec3d[]{
         new Vec3d(2.0, 0.0, 0.0), new Vec3d(0.0, 0.0, 2.0), new Vec3d(-2.0, 0.0, 0.0), new Vec3d(0.0, 0.0, -2.0)
      };
   }
}
