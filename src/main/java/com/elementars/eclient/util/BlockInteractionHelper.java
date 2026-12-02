package com.elementars.eclient.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class BlockInteractionHelper {
   public static final List blackList = Arrays.asList(
      Blocks.ENDER_CHEST,
      Blocks.CHEST,
      Blocks.TRAPPED_CHEST,
      Blocks.CRAFTING_TABLE,
      Blocks.ANVIL,
      Blocks.BREWING_STAND,
      Blocks.HOPPER,
      Blocks.DROPPER,
      Blocks.DISPENSER
   );
   public static final List shulkerList = Arrays.asList(
      Blocks.WHITE_SHULKER_BOX,
      Blocks.ORANGE_SHULKER_BOX,
      Blocks.MAGENTA_SHULKER_BOX,
      Blocks.LIGHT_BLUE_SHULKER_BOX,
      Blocks.YELLOW_SHULKER_BOX,
      Blocks.LIME_SHULKER_BOX,
      Blocks.PINK_SHULKER_BOX,
      Blocks.GRAY_SHULKER_BOX,
      Blocks.SILVER_SHULKER_BOX,
      Blocks.CYAN_SHULKER_BOX,
      Blocks.PURPLE_SHULKER_BOX,
      Blocks.BLUE_SHULKER_BOX,
      Blocks.BROWN_SHULKER_BOX,
      Blocks.GREEN_SHULKER_BOX,
      Blocks.RED_SHULKER_BOX,
      Blocks.BLACK_SHULKER_BOX
   );
   private static final Minecraft mc = Minecraft.getMinecraft();

   public static boolean hotbarSlotCheckEmpty(ItemStack stack) {
      return stack != ItemStack.EMPTY;
   }

   public static boolean blockCheckNonBlock(ItemStack stack) {
      return stack.getItem() instanceof ItemBlock;
   }

   public static void rotate(float yaw, float pitch) {
      Minecraft.getMinecraft().player.rotationYaw = yaw;
      Minecraft.getMinecraft().player.rotationPitch = pitch;
   }

   public static void rotate(double[] rotations) {
      Minecraft.getMinecraft().player.rotationYaw = (float)rotations[0];
      Minecraft.getMinecraft().player.rotationPitch = (float)rotations[1];
   }

   public static double[] calculateLookAt(double px, double py, double pz, EntityPlayer me) {
      double dirx = me.posX - px;
      double diry = me.posY - py;
      double dirz = me.posZ - pz;
      double len = Math.sqrt(dirx * dirx + diry * diry + dirz * dirz);
      dirx /= len;
      diry /= len;
      dirz /= len;
      double pitch = Math.asin(diry);
      double yaw = Math.atan2(dirz, dirx);
      pitch = pitch * 180.0 / Math.PI;
      yaw = yaw * 180.0 / Math.PI;
      yaw += 90.0;
      return new double[]{yaw, pitch};
   }

   public static void lookAtBlock(BlockPos blockToLookAt) {
      rotate(calculateLookAt(blockToLookAt.getX(), blockToLookAt.getY(), blockToLookAt.getZ(), Minecraft.getMinecraft().player));
   }

   public static void placeBlockScaffold(BlockPos pos) {
      Vec3d eyesPos = new Vec3d(Wrapper.getPlayer().posX, Wrapper.getPlayer().posY + Wrapper.getPlayer().getEyeHeight(), Wrapper.getPlayer().posZ);

      for (EnumFacing side : EnumFacing.values()) {
         BlockPos neighbor = pos.offset(side);
         EnumFacing side2 = side.getOpposite();
         if (canBeClicked(neighbor)) {
            Vec3d hitVec = new Vec3d(neighbor).add(0.5, 0.5, 0.5).add(new Vec3d(side2.getDirectionVec()).rotatePitch(0.5F));
            if (eyesPos.squareDistanceTo(hitVec) <= 18.0625) {
               faceVectorPacketInstant(hitVec);
               processRightClickBlock(neighbor, side2, hitVec);
               Wrapper.getPlayer().swingArm(EnumHand.MAIN_HAND);
               mc.rightClickDelayTimer = 4;
               return;
            }
         }
      }
   }

   private static float[] getLegitRotations(Vec3d vec) {
      Vec3d eyesPos = getEyesPos();
      double diffX = vec.x - eyesPos.x;
      double diffY = vec.y - eyesPos.y;
      double diffZ = vec.z - eyesPos.z;
      double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);
      float yaw = (float)Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0F;
      float pitch = (float)(-Math.toDegrees(Math.atan2(diffY, diffXZ)));
      return new float[]{
         Wrapper.getPlayer().rotationYaw + MathHelper.wrapDegrees(yaw - Wrapper.getPlayer().rotationYaw),
         Wrapper.getPlayer().rotationPitch + MathHelper.wrapDegrees(pitch - Wrapper.getPlayer().rotationPitch)
      };
   }

   private static Vec3d getEyesPos() {
      return new Vec3d(Wrapper.getPlayer().posX, Wrapper.getPlayer().posY + Wrapper.getPlayer().getEyeHeight(), Wrapper.getPlayer().posZ);
   }

   public static void faceVectorPacketInstant(Vec3d vec) {
      float[] rotations = getLegitRotations(vec);
      Wrapper.getPlayer()
         .connection
         .sendPacket(new net.minecraft.network.play.client.CPacketPlayer.Rotation(rotations[0], rotations[1], Wrapper.getPlayer().onGround));
   }

   private static void processRightClickBlock(BlockPos pos, EnumFacing side, Vec3d hitVec) {
      getPlayerController().processRightClickBlock(Wrapper.getPlayer(), mc.world, pos, side, hitVec, EnumHand.MAIN_HAND);
   }

   public static boolean canBeClicked(BlockPos pos) {
      return getBlock(pos).canCollideCheck(getState(pos), false);
   }

   private static Block getBlock(BlockPos pos) {
      return getState(pos).getBlock();
   }

   private static PlayerControllerMP getPlayerController() {
      return Minecraft.getMinecraft().playerController;
   }

   private static IBlockState getState(BlockPos pos) {
      return Wrapper.getWorld().getBlockState(pos);
   }

   public static boolean checkForNeighbours(BlockPos blockPos) {
      if (!hasNeighbour(blockPos)) {
         for (EnumFacing side : EnumFacing.values()) {
            BlockPos neighbour = blockPos.offset(side);
            if (hasNeighbour(neighbour)) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   public static List<BlockPos> getSphere(BlockPos loc, float r, int h, boolean hollow, boolean sphere, int plus_y) {
      List<BlockPos> circleblocks = new ArrayList<>();
      int cx = loc.getX();
      int cy = loc.getY();
      int cz = loc.getZ();

      for (int x = cx - (int)r; x <= cx + r; x++) {
         for (int z = cz - (int)r; z <= cz + r; z++) {
            for (int y = sphere ? cy - (int)r : cy; y < (sphere ? cy + r : cy + h); y++) {
               double dist = (cx - x) * (cx - x) + (cz - z) * (cz - z) + (sphere ? (cy - y) * (cy - y) : 0);
               if (dist < r * r && (!hollow || dist >= (r - 1.0F) * (r - 1.0F))) {
                  BlockPos l = new BlockPos(x, y + plus_y, z);
                  circleblocks.add(l);
               }
            }
         }
      }

      return circleblocks;
   }

   public static List<BlockPos> getCircle(BlockPos loc, int y, float r, boolean hollow) {
      List<BlockPos> circleblocks = new ArrayList<>();
      int cx = loc.getX();
      int cz = loc.getZ();

      for (int x = cx - (int)r; x <= cx + r; x++) {
         for (int z = cz - (int)r; z <= cz + r; z++) {
            double dist = (cx - x) * (cx - x) + (cz - z) * (cz - z);
            if (dist < r * r && (!hollow || dist >= (r - 1.0F) * (r - 1.0F))) {
               BlockPos l = new BlockPos(x, y, z);
               circleblocks.add(l);
            }
         }
      }

      return circleblocks;
   }

   private static boolean hasNeighbour(BlockPos blockPos) {
      for (EnumFacing side : EnumFacing.values()) {
         BlockPos neighbour = blockPos.offset(side);
         if (!Wrapper.getWorld().getBlockState(neighbour).getMaterial().isReplaceable()) {
            return true;
         }
      }

      return false;
   }

   public static EnumFacing getPlaceableSide(BlockPos pos) {
      for (EnumFacing side : EnumFacing.values()) {
         BlockPos neighbour = pos.offset(side);
         if (mc.world.getBlockState(neighbour).getBlock().canCollideCheck(mc.world.getBlockState(neighbour), false)) {
            IBlockState blockState = mc.world.getBlockState(neighbour);
            if (!blockState.getMaterial().isReplaceable()) {
               return side;
            }
         }
      }

      return null;
   }

   public static float[] getDirectionToBlock(int var0, int var1, int var2, EnumFacing var3) {
      EntityEgg var4 = new EntityEgg(mc.world);
      var4.posX = var0 + 0.5;
      var4.posY = var1 + 0.5;
      var4.posZ = var2 + 0.5;
      var4.posX = var4.posX + var3.getDirectionVec().getX() * 0.25;
      var4.posY = var4.posY + var3.getDirectionVec().getY() * 0.25;
      var4.posZ = var4.posZ + var3.getDirectionVec().getZ() * 0.25;
      return getDirectionToEntity(var4);
   }

   private static float[] getDirectionToEntity(Entity var0) {
      return new float[]{getYaw(var0) + mc.player.rotationYaw, getPitch(var0) + mc.player.rotationPitch};
   }

   public static float[] getRotationNeededForBlock(EntityPlayer paramEntityPlayer, BlockPos pos) {
      double d1 = pos.getX() - paramEntityPlayer.posX;
      double d2 = pos.getY() + 0.5 - (paramEntityPlayer.posY + paramEntityPlayer.getEyeHeight());
      double d3 = pos.getZ() - paramEntityPlayer.posZ;
      double d4 = Math.sqrt(d1 * d1 + d3 * d3);
      float f1 = (float)(Math.atan2(d3, d1) * 180.0 / Math.PI) - 90.0F;
      float f2 = (float)(-(Math.atan2(d2, d4) * 180.0 / Math.PI));
      return new float[]{f1, f2};
   }

   public static float getYaw(Entity var0) {
      double var1 = var0.posX - mc.player.posX;
      double var3 = var0.posZ - mc.player.posZ;
      double var5;
      if (var3 < 0.0 && var1 < 0.0) {
         var5 = 90.0 + Math.toDegrees(Math.atan(var3 / var1));
      } else if (var3 < 0.0 && var1 > 0.0) {
         var5 = -90.0 + Math.toDegrees(Math.atan(var3 / var1));
      } else {
         var5 = Math.toDegrees(-Math.atan(var1 / var3));
      }

      return MathHelper.wrapDegrees(-(mc.player.rotationYaw - (float)var5));
   }

   private static float wrapAngleTo180(float angle) {
      angle %= 360.0F;

      while (angle >= 180.0F) {
         angle -= 360.0F;
      }

      while (angle < -180.0F) {
         angle += 360.0F;
      }

      return angle;
   }

   public static float getPitch(Entity var0) {
      double var1 = var0.posX - mc.player.posX;
      double var3 = var0.posZ - mc.player.posZ;
      double var5 = var0.posY - 1.6 + var0.getEyeHeight() - mc.player.posY;
      double var7 = MathHelper.sqrt(var1 * var1 + var3 * var3);
      double var9 = -Math.toDegrees(Math.atan(var5 / var7));
      return -MathHelper.wrapDegrees(mc.player.rotationPitch - (float)var9);
   }
}
