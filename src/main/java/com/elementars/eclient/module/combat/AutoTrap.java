package com.elementars.eclient.module.combat;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.friend.Friends;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.module.ModuleManager;
import com.elementars.eclient.util.BlockInteractionHelper;
import com.elementars.eclient.util.EntityUtil;
import com.elementars.eclient.util.MathUtil;
import com.elementars.eclient.util.XuluTessellator;
import com.mojang.realmsclient.gui.ChatFormatting;
import com.elementars.eclient.config.Value;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockObsidian;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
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

public class AutoTrap extends Module {
   private ArrayList<String> options;
   private final Value<Float> range = this.register(new Value<>("Range", this, 4.5F, 3.5F, 32.0F));
   private final Value<Integer> blocksPerTick = this.register(new Value<>("BlocksPerTick", this, 2, 1, 23));
   private final Value<Integer> tickDelay = this.register(new Value<>("TickDelay", this, 2, 0, 10));
   private final Value<String> cage = this.register(
      new Value<>(
         "Cage", this, "Trap", new ArrayList<>(Arrays.asList("Trap", "TrapTop", "TrapFullRoof", "TrapFullRoofTop", "Crystalexa", "Crystal", "CrystalFullRoof"))
      )
   );
   private final Value<Boolean> rotate = this.register(new Value<>("Rotate", this, false));
   private final Value<Boolean> noGlitchBlocks = this.register(new Value<>("NoGlitchBlocks", this, true));
   private final Value<Boolean> activeInFreecam = this.register(new Value<>("ActiveInFreecam", this, true));
   private final Value<Boolean> announceUsage = this.register(new Value<>("AnnounceUsage", this, true));
   private final Value<Boolean> toggleoff = this.register(new Value<>("Toggle Off", this, false));
   private final Value<Boolean> turnOffCauras = this.register(new Value<>("Toggle Other Cauras", this, false));
   private final Value<Boolean> esp = this.register(new Value<>("Show esp", this, false));
   private final Value<String> mode = this.register(new Value<>("Esp Mode", this, "Solid", new String[]{"Solid", "Outline", "Full"}));
   private final Value<Integer> red = this.register(new Value<>("Red", this, 0, 0, 255));
   private final Value<Integer> green = this.register(new Value<>("Green", this, 255, 0, 255));
   private final Value<Integer> blue = this.register(new Value<>("Blue", this, 255, 0, 255));
   private final Value<Integer> alpha = this.register(new Value<>("Alpha", this, 70, 0, 255));
   private final Value<Integer> oalpha = this.register(new Value<>("Outline Alpha", this, 70, 0, 255));
   private EntityPlayer closestTarget;
   private String lastTickTargetName;
   private int playerHotbarSlot;
   private int lastHotbarSlot;
   private int delayStep;
   private boolean isSneaking;
   private int offsetStep;
   private boolean firstRun;
   private int test;
   private Set<BlockPos> placeList = new HashSet<>();
   int cDelay = 0;
   String caura;
   boolean isDisabling;
   boolean hasDisabled;

   public AutoTrap() {
      super("AutoTrap", "Automatically traps people", 0, Category.COMBAT, true);
      this.playerHotbarSlot = -1;
      this.lastHotbarSlot = -1;
      this.delayStep = 0;
      this.isSneaking = false;
      this.offsetStep = 0;
   }

   @Override
   public void onEnable() {
      this.test = 0;
      if (mc.player == null) {
         this.disable();
      } else {
         this.hasDisabled = false;
         this.firstRun = true;
         this.playerHotbarSlot = mc.player.inventory.currentItem;
         this.lastHotbarSlot = -1;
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
         this.placeList.clear();
         if (this.announceUsage.getValue()) {
            this.sendDebugMessage(ChatFormatting.RED.toString() + "Disabled!");
         }
      }
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      if (this.esp.getValue()) {
         int color1 = this.red.getValue();
         int color2 = this.green.getValue();
         int color3 = this.blue.getValue();

         for (BlockPos pos : this.placeList) {
            if (this.mode.getValue().equalsIgnoreCase("Solid")) {
               XuluTessellator.prepare(7);
               XuluTessellator.drawBox(pos, color1, color2, color3, this.alpha.getValue(), 63);
               XuluTessellator.release();
            } else if (this.mode.getValue().equalsIgnoreCase("Outline")) {
               IBlockState iBlockState2 = mc.world.getBlockState(pos);
               Vec3d interp2 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
               XuluTessellator.drawBoundingBox(
                  iBlockState2.getSelectedBoundingBox(mc.world, pos).grow(0.002F).offset(-interp2.x, -interp2.y, -interp2.z),
                  1.5F,
                  color1,
                  color2,
                  color3,
                  this.alpha.getValue()
               );
            } else if (this.mode.getValue().equalsIgnoreCase("Full")) {
               IBlockState iBlockState3 = mc.world.getBlockState(pos);
               Vec3d interp3 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
               XuluTessellator.drawFullBox(
                  iBlockState3.getSelectedBoundingBox(mc.world, pos).grow(0.002F).offset(-interp3.x, -interp3.y, -interp3.z),
                  pos,
                  1.5F,
                  color1,
                  color2,
                  color3,
                  this.alpha.getValue(),
                  this.oalpha.getValue()
               );
            }
         }
      }
   }

   @Override
   public void onUpdate() {
      if (this.cDelay > 0) {
         this.cDelay--;
      }

      if (this.cDelay == 0 && this.isDisabling && Xulu.MODULE_MANAGER.getModuleByName(this.caura) != null) {
         Xulu.MODULE_MANAGER.getModuleByName(this.caura).toggle();
         this.isDisabling = false;
         this.hasDisabled = true;
      }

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

      if (this.toggleoff.getValue()) {
         this.test++;
         if (this.test == 20) {
            super.toggle();
         }
      }

      if (mc.player != null) {
         if (this.activeInFreecam.getValue() || !ModuleManager.isModuleEnabled("Freecam")) {
            if (!this.firstRun) {
               if (this.delayStep < this.tickDelay.getValue()) {
                  this.delayStep++;
                  return;
               }

               this.delayStep = 0;
            }

            this.findClosestTarget();
            if (this.closestTarget == null) {
               if (this.firstRun) {
                  this.firstRun = false;
                  if (this.announceUsage.getValue()) {
                     this.sendDebugMessage(ChatFormatting.GREEN + "enabled" + ChatFormatting.RESET + ", waiting for target.");
                  }
               }
            } else {
               if (this.firstRun) {
                  this.firstRun = false;
                  this.lastTickTargetName = this.closestTarget.getName();
                  if (this.announceUsage.getValue()) {
                     this.sendDebugMessage(ChatFormatting.GREEN + "enabled" + ChatFormatting.RESET + ", target: " + this.lastTickTargetName);
                  }
               } else if (!this.lastTickTargetName.equals(this.closestTarget.getName())) {
                  this.lastTickTargetName = this.closestTarget.getName();
                  this.offsetStep = 0;
                  if (this.announceUsage.getValue()) {
                     this.sendDebugMessage("New target: " + this.lastTickTargetName);
                  }
               }

               List<Vec3d> placeTargets = new ArrayList<>();
               if (this.cage.getValue().equalsIgnoreCase("Trap")) {
                  Collections.addAll(placeTargets, AutoTrap.Offsets.TRAP);
               }

               if (this.cage.getValue().equalsIgnoreCase("TrapTop")) {
                  Collections.addAll(placeTargets, AutoTrap.Offsets.TRAPTOP);
               }

               if (this.cage.getValue().equalsIgnoreCase("TrapFullRoof")) {
                  Collections.addAll(placeTargets, AutoTrap.Offsets.TRAPFULLROOF);
               }

               if (this.cage.getValue().equalsIgnoreCase("TrapFullRoofTop")) {
                  Collections.addAll(placeTargets, AutoTrap.Offsets.TRAPFULLROOFTOP);
               }

               if (this.cage.getValue().equalsIgnoreCase("Crystalexa")) {
                  Collections.addAll(placeTargets, AutoTrap.Offsets.CRYSTALEXA);
               }

               if (this.cage.getValue().equalsIgnoreCase("Crystal")) {
                  Collections.addAll(placeTargets, AutoTrap.Offsets.CRYSTAL);
               }

               if (this.cage.getValue().equalsIgnoreCase("CrystalFullRoof")) {
                  Collections.addAll(placeTargets, AutoTrap.Offsets.CRYSTALFULLROOF);
               }

               int blocksPlaced;
               for (blocksPlaced = 0; blocksPlaced < this.blocksPerTick.getValue(); this.offsetStep++) {
                  if (this.offsetStep >= placeTargets.size()) {
                     this.offsetStep = 0;
                     break;
                  }

                  BlockPos offsetPos = new BlockPos(placeTargets.get(this.offsetStep));
                  BlockPos targetPos = new BlockPos(this.closestTarget.getPositionVector()).down().add(offsetPos.x, offsetPos.y, offsetPos.z);
                  this.placeList.add(targetPos);
                  if (this.placeBlockInRange(targetPos, this.range.getValue().floatValue())) {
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
            }
         }
      }
   }

   private boolean placeBlockInRange(BlockPos pos, double range) {
      Block block = mc.world.getBlockState(pos).getBlock();
      if (!(block instanceof BlockAir) && !(block instanceof BlockLiquid)) {
         this.placeList.remove(pos);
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
               if (mc.player.getPositionVector().distanceTo(hitVec) > range) {
                  return false;
               } else {
                  int obiSlot = this.findObiInHotbar();
                  if (obiSlot == -1) {
                     this.disable();
                  }

                  if (this.lastHotbarSlot != obiSlot) {
                     mc.player.inventory.currentItem = obiSlot;
                     this.lastHotbarSlot = obiSlot;
                  }

                  if (!this.isSneaking && BlockInteractionHelper.blackList.contains(neighbourBlock)
                     || BlockInteractionHelper.shulkerList.contains(neighbourBlock)) {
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

   private void findClosestTarget() {
      List<EntityPlayer> playerList = mc.world.playerEntities;
      this.closestTarget = null;

      for (EntityPlayer target : playerList) {
         if (target != mc.player && !Friends.isFriend(target.getName()) && EntityUtil.isLiving(target) && !(target.getHealth() <= 0.0F)) {
            if (this.closestTarget == null) {
               this.closestTarget = target;
            } else if (!(mc.player.getDistance(target) >= mc.player.getDistance(this.closestTarget))) {
               this.closestTarget = target;
            }
         }
      }
   }

   @Override
   public String getHudInfo() {
      return this.closestTarget != null ? this.closestTarget.getName().toUpperCase() : null;
   }

   private static enum Cage {
      TRAP,
      TRAPTOP,
      TRAPFULLROOF,
      TRAPFULLROOFTOP,
      CRYSTALEXA,
      CRYSTAL,
      CRYSTALFULLROOF;
   }

   private static class Offsets {
      private static final Vec3d[] TRAP = new Vec3d[]{
         new Vec3d(0.0, 0.0, -1.0),
         new Vec3d(1.0, 0.0, 0.0),
         new Vec3d(0.0, 0.0, 1.0),
         new Vec3d(-1.0, 0.0, 0.0),
         new Vec3d(0.0, 1.0, -1.0),
         new Vec3d(1.0, 1.0, 0.0),
         new Vec3d(0.0, 1.0, 1.0),
         new Vec3d(-1.0, 1.0, 0.0),
         new Vec3d(0.0, 2.0, -1.0),
         new Vec3d(1.0, 2.0, 0.0),
         new Vec3d(0.0, 2.0, 1.0),
         new Vec3d(-1.0, 2.0, 0.0),
         new Vec3d(0.0, 3.0, -1.0),
         new Vec3d(0.0, 3.0, 0.0)
      };
      private static final Vec3d[] TRAPTOP = new Vec3d[]{
         new Vec3d(0.0, 0.0, -1.0),
         new Vec3d(1.0, 0.0, 0.0),
         new Vec3d(0.0, 0.0, 1.0),
         new Vec3d(-1.0, 0.0, 0.0),
         new Vec3d(0.0, 1.0, -1.0),
         new Vec3d(1.0, 1.0, 0.0),
         new Vec3d(0.0, 1.0, 1.0),
         new Vec3d(-1.0, 1.0, 0.0),
         new Vec3d(0.0, 2.0, -1.0),
         new Vec3d(1.0, 2.0, 0.0),
         new Vec3d(0.0, 2.0, 1.0),
         new Vec3d(-1.0, 2.0, 0.0),
         new Vec3d(0.0, 3.0, -1.0),
         new Vec3d(0.0, 3.0, 0.0),
         new Vec3d(0.0, 4.0, 0.0)
      };
      private static final Vec3d[] TRAPFULLROOF = new Vec3d[]{
         new Vec3d(0.0, 0.0, -1.0),
         new Vec3d(1.0, 0.0, 0.0),
         new Vec3d(0.0, 0.0, 1.0),
         new Vec3d(-1.0, 0.0, 0.0),
         new Vec3d(0.0, 1.0, -1.0),
         new Vec3d(1.0, 1.0, 0.0),
         new Vec3d(0.0, 1.0, 1.0),
         new Vec3d(-1.0, 1.0, 0.0),
         new Vec3d(0.0, 2.0, -1.0),
         new Vec3d(1.0, 2.0, 0.0),
         new Vec3d(0.0, 2.0, 1.0),
         new Vec3d(-1.0, 2.0, 0.0),
         new Vec3d(0.0, 3.0, -1.0),
         new Vec3d(1.0, 3.0, 0.0),
         new Vec3d(0.0, 3.0, 1.0),
         new Vec3d(-1.0, 3.0, 0.0),
         new Vec3d(0.0, 3.0, 0.0)
      };
      private static final Vec3d[] TRAPFULLROOFTOP = new Vec3d[]{
         new Vec3d(0.0, 0.0, -1.0),
         new Vec3d(1.0, 0.0, 0.0),
         new Vec3d(0.0, 0.0, 1.0),
         new Vec3d(-1.0, 0.0, 0.0),
         new Vec3d(0.0, 1.0, -1.0),
         new Vec3d(1.0, 1.0, 0.0),
         new Vec3d(0.0, 1.0, 1.0),
         new Vec3d(-1.0, 1.0, 0.0),
         new Vec3d(0.0, 2.0, -1.0),
         new Vec3d(1.0, 2.0, 0.0),
         new Vec3d(0.0, 2.0, 1.0),
         new Vec3d(-1.0, 2.0, 0.0),
         new Vec3d(0.0, 3.0, -1.0),
         new Vec3d(1.0, 3.0, 0.0),
         new Vec3d(0.0, 3.0, 1.0),
         new Vec3d(-1.0, 3.0, 0.0),
         new Vec3d(0.0, 3.0, 0.0),
         new Vec3d(0.0, 4.0, 0.0)
      };
      private static final Vec3d[] CRYSTALEXA = new Vec3d[]{
         new Vec3d(0.0, 0.0, -1.0),
         new Vec3d(0.0, 1.0, -1.0),
         new Vec3d(0.0, 2.0, -1.0),
         new Vec3d(1.0, 2.0, 0.0),
         new Vec3d(0.0, 2.0, 1.0),
         new Vec3d(-1.0, 2.0, 0.0),
         new Vec3d(-1.0, 2.0, -1.0),
         new Vec3d(1.0, 2.0, 1.0),
         new Vec3d(1.0, 2.0, -1.0),
         new Vec3d(-1.0, 2.0, 1.0),
         new Vec3d(0.0, 3.0, -1.0),
         new Vec3d(0.0, 3.0, 0.0)
      };
      private static final Vec3d[] CRYSTAL = new Vec3d[]{
         new Vec3d(0.0, 0.0, -1.0),
         new Vec3d(1.0, 0.0, 0.0),
         new Vec3d(0.0, 0.0, 1.0),
         new Vec3d(-1.0, 0.0, 0.0),
         new Vec3d(-1.0, 0.0, 1.0),
         new Vec3d(1.0, 0.0, -1.0),
         new Vec3d(-1.0, 0.0, -1.0),
         new Vec3d(1.0, 0.0, 1.0),
         new Vec3d(-1.0, 1.0, -1.0),
         new Vec3d(1.0, 1.0, 1.0),
         new Vec3d(-1.0, 1.0, 1.0),
         new Vec3d(1.0, 1.0, -1.0),
         new Vec3d(0.0, 2.0, -1.0),
         new Vec3d(1.0, 2.0, 0.0),
         new Vec3d(0.0, 2.0, 1.0),
         new Vec3d(-1.0, 2.0, 0.0),
         new Vec3d(-1.0, 2.0, 1.0),
         new Vec3d(1.0, 2.0, -1.0),
         new Vec3d(0.0, 3.0, -1.0),
         new Vec3d(0.0, 3.0, 0.0)
      };
      private static final Vec3d[] CRYSTALFULLROOF = new Vec3d[]{
         new Vec3d(0.0, 0.0, -1.0),
         new Vec3d(1.0, 0.0, 0.0),
         new Vec3d(0.0, 0.0, 1.0),
         new Vec3d(-1.0, 0.0, 0.0),
         new Vec3d(-1.0, 0.0, 1.0),
         new Vec3d(1.0, 0.0, -1.0),
         new Vec3d(-1.0, 0.0, -1.0),
         new Vec3d(1.0, 0.0, 1.0),
         new Vec3d(-1.0, 1.0, -1.0),
         new Vec3d(1.0, 1.0, 1.0),
         new Vec3d(-1.0, 1.0, 1.0),
         new Vec3d(1.0, 1.0, -1.0),
         new Vec3d(0.0, 2.0, -1.0),
         new Vec3d(1.0, 2.0, 0.0),
         new Vec3d(0.0, 2.0, 1.0),
         new Vec3d(-1.0, 2.0, 0.0),
         new Vec3d(-1.0, 2.0, 1.0),
         new Vec3d(1.0, 2.0, -1.0),
         new Vec3d(0.0, 3.0, -1.0),
         new Vec3d(1.0, 3.0, 0.0),
         new Vec3d(0.0, 3.0, 1.0),
         new Vec3d(-1.0, 3.0, 0.0),
         new Vec3d(0.0, 3.0, 0.0)
      };
   }
}
