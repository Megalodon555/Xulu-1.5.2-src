package com.elementars.eclient.module.combat;

import com.elementars.eclient.friend.Friends;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import java.util.List;
import java.util.concurrent.TimeUnit;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.CPacketPlayer.Rotation;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class AutoWeb extends Module {
   BlockPos head;
   BlockPos feet;
   int delay;
   public static EntityPlayer target;
   public static List<EntityPlayer> targets;
   public static float yaw;
   public static float pitch;

   public AutoWeb() {
      super("AutoWeb", "AutoTrap with webs", 0, Category.COMBAT, true);
   }

   public boolean isInBlockRange(Entity target) {
      return target.getDistance(mc.player) <= 4.0F;
   }

   public static boolean canBeClicked(BlockPos pos) {
      return mc.world.getBlockState(pos).getBlock().canCollideCheck(mc.world.getBlockState(pos), false);
   }

   private static void faceVectorPacket(Vec3d vec) {
      double diffX = vec.x - mc.player.posX;
      double diffY = vec.y - mc.player.posY + mc.player.getEyeHeight();
      double diffZ = vec.z - mc.player.posZ;
      double dist = MathHelper.sqrt(diffX * diffX + diffZ * diffZ);
      float yaw = (float)Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0F;
      float pitch = (float)(-Math.toDegrees(Math.atan2(diffY, dist)));
      mc.getConnection()
         .sendPacket(
            new Rotation(
               mc.player.rotationYaw + MathHelper.wrapDegrees(yaw - mc.player.rotationYaw),
               mc.player.rotationPitch + MathHelper.wrapDegrees(pitch - mc.player.rotationPitch),
               mc.player.onGround
            )
         );
   }

   public boolean isValid(EntityPlayer entity) {
      return entity instanceof EntityPlayer
         && this.isInBlockRange(entity)
         && entity.getHealth() > 0.0F
         && !entity.isDead
         && !entity.getName().startsWith("Body #")
         && !Friends.isFriend(entity.getName());
   }

   public void loadTargets() {
      for (EntityPlayer player : mc.world.playerEntities) {
         if (!(player instanceof EntityPlayerSP)) {
            if (this.isValid(player)) {
               targets.add(player);
            } else if (targets.contains(player)) {
               targets.remove(player);
            }
         }
      }
   }

   private boolean isStackObby(ItemStack stack) {
      return stack != null && stack.getItem() == Item.getItemById(30);
   }

   private boolean doesHotbarHaveObby() {
      for (int i = 36; i < 45; i++) {
         ItemStack stack = mc.player.inventoryContainer.getSlot(i).getStack();
         if (stack != null && this.isStackObby(stack)) {
            return true;
         }
      }

      return false;
   }

   public static Block getBlock(BlockPos pos) {
      return getState(pos).getBlock();
   }

   public static IBlockState getState(BlockPos pos) {
      return mc.world.getBlockState(pos);
   }

   public static boolean placeBlockLegit(BlockPos pos) {
      Vec3d eyesPos = new Vec3d(mc.player.posX, mc.player.posY + mc.player.getEyeHeight(), mc.player.posZ);
      Vec3d posVec = new Vec3d(pos).add(0.5, 0.5, 0.5);

      for (EnumFacing side : EnumFacing.values()) {
         BlockPos neighbor = pos.offset(side);
         if (canBeClicked(neighbor)) {
            Vec3d hitVec = posVec.add(new Vec3d(side.getDirectionVec()).scale(0.5));
            if (eyesPos.squareDistanceTo(hitVec) <= 36.0) {
               mc.playerController.processRightClickBlock(mc.player, mc.world, neighbor, side.getOpposite(), hitVec, EnumHand.MAIN_HAND);
               mc.player.swingArm(EnumHand.MAIN_HAND);

               try {
                  TimeUnit.MILLISECONDS.sleep(10L);
               } catch (InterruptedException var10) {
                  var10.printStackTrace();
               }

               return true;
            }
         }
      }

      return false;
   }

   @Override
   public void onUpdate() {
      if (!mc.player.isHandActive()) {
         if (!this.isValid(target) || target == null) {
            this.updateTarget();
         }

         for (EntityPlayer player : mc.world.playerEntities) {
            if (!(player instanceof EntityPlayerSP) && this.isValid(player) && player.getDistance(mc.player) < target.getDistance(mc.player)) {
               target = player;
               return;
            }
         }

         if (this.isValid(target) && mc.player.getDistance(target) < 4.0F) {
            this.trap(target);
         } else {
            this.delay = 0;
         }
      }
   }

   public static double roundToHalf(double d) {
      return Math.round(d * 2.0) / 2.0;
   }

   @Override
   public void onEnable() {
      this.delay = 0;
   }

   private void trap(EntityPlayer player) {
      if (player.moveForward == 0.0 && player.moveStrafing == 0.0 && player.moveVertical == 0.0) {
         this.delay++;
      }

      if (player.moveForward != 0.0 || player.moveStrafing != 0.0 || player.moveVertical != 0.0) {
         this.delay = 0;
      }

      if (!this.doesHotbarHaveObby()) {
         this.delay = 0;
      }

      if (this.delay == 2 && this.doesHotbarHaveObby()) {
         this.head = new BlockPos(player.posX, player.posY + 1.0, player.posZ);
         this.feet = new BlockPos(player.posX, player.posY, player.posZ);

         for (int i = 36; i < 45; i++) {
            ItemStack stack = mc.player.inventoryContainer.getSlot(i).getStack();
            if (stack != null && this.isStackObby(stack)) {
               int oldSlot = mc.player.inventory.currentItem;
               if (mc.world.getBlockState(this.head).getMaterial().isReplaceable() || mc.world.getBlockState(this.feet).getMaterial().isReplaceable()) {
                  mc.player.inventory.currentItem = i - 36;
                  if (mc.world.getBlockState(this.head).getMaterial().isReplaceable()) {
                     placeBlockLegit(this.head);
                  }

                  if (mc.world.getBlockState(this.feet).getMaterial().isReplaceable()) {
                     placeBlockLegit(this.feet);
                  }

                  mc.player.inventory.currentItem = oldSlot;
                  this.delay = 0;
                  break;
               }

               this.delay = 0;
            }

            this.delay = 0;
         }
      }
   }

   @Override
   public void onDisable() {
      this.delay = 0;
      yaw = mc.player.rotationYaw;
      pitch = mc.player.rotationPitch;
      target = null;
   }

   public void updateTarget() {
      for (EntityPlayer player : mc.world.playerEntities) {
         if (!(player instanceof EntityPlayerSP) && !(player instanceof EntityPlayerSP) && this.isValid(player)) {
            target = player;
         }
      }
   }

   public EnumFacing getEnumFacing(float posX, float posY, float posZ) {
      return EnumFacing.getFacingFromVector(posX, posY, posZ);
   }

   public BlockPos getBlockPos(double x, double y, double z) {
      return new BlockPos(x, y, z);
   }
}
