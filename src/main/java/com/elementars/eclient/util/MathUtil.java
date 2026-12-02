package com.elementars.eclient.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class MathUtil {
   public static Vec3d interpolateEntity(Entity entity, float time) {
      return new Vec3d(
         entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * time,
         entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * time,
         entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * time
      );
   }

   public static double radToDeg(double rad) {
      return rad * (float) (180.0 / Math.PI);
   }

   public static double degToRad(double deg) {
      return deg * (float) (Math.PI / 180.0);
   }

   public static Vec3d direction(float yaw) {
      return new Vec3d(Math.cos(degToRad(yaw + 90.0F)), 0.0, Math.sin(degToRad(yaw + 90.0F)));
   }

   public static float[] calcAngle(Vec3d from, Vec3d to) {
      double difX = to.x - from.x;
      double difY = (to.y - from.y) * -1.0;
      double difZ = to.z - from.z;
      double dist = MathHelper.sqrt(difX * difX + difZ * difZ);
      return new float[]{
         (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(difZ, difX)) - 90.0), (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(difY, dist)))
      };
   }

   public static double[] directionSpeed(double speed) {
      Minecraft mc = Minecraft.getMinecraft();
      float forward = mc.player.movementInput.moveForward;
      float side = mc.player.movementInput.moveStrafe;
      float yaw = mc.player.prevRotationYaw + (mc.player.rotationYaw - mc.player.prevRotationYaw) * mc.getRenderPartialTicks();
      if (forward != 0.0F) {
         if (side > 0.0F) {
            yaw += forward > 0.0F ? -45 : 45;
         } else if (side < 0.0F) {
            yaw += forward > 0.0F ? 45 : -45;
         }

         side = 0.0F;
         if (forward > 0.0F) {
            forward = 1.0F;
         } else if (forward < 0.0F) {
            forward = -1.0F;
         }
      }

      double sin = Math.sin(Math.toRadians(yaw + 90.0F));
      double cos = Math.cos(Math.toRadians(yaw + 90.0F));
      double posX = forward * speed * cos + side * speed * sin;
      double posZ = forward * speed * sin - side * speed * cos;
      return new double[]{posX, posZ};
   }

   public static Vec3d mult(Vec3d factor, Vec3d multiplier) {
      return new Vec3d(factor.x * multiplier.x, factor.y * multiplier.y, factor.z * multiplier.z);
   }

   public static Vec3d mult(Vec3d factor, float multiplier) {
      return new Vec3d(factor.x * multiplier, factor.y * multiplier, factor.z * multiplier);
   }

   public static Vec3d div(Vec3d factor, Vec3d divisor) {
      return new Vec3d(factor.x / divisor.x, factor.y / divisor.y, factor.z / divisor.z);
   }

   public static Vec3d div(Vec3d factor, float divisor) {
      return new Vec3d(factor.x / divisor, factor.y / divisor, factor.z / divisor);
   }

   public static double round(double value, int places) {
      return places < 0 ? value : new BigDecimal(value).setScale(places, RoundingMode.HALF_UP).doubleValue();
   }

   public static float clamp(float val, float min, float max) {
      if (val <= min) {
         val = min;
      }

      if (val >= max) {
         val = max;
      }

      return val;
   }

   public static int ensureRange(int value, int min, int max) {
      return Math.min(Math.max(value, min), max);
   }

   public static float wrap(float val) {
      val %= 360.0F;
      if (val >= 180.0F) {
         val -= 360.0F;
      }

      if (val < -180.0F) {
         val += 360.0F;
      }

      return val;
   }

   public static double map(double value, double a, double b, double c, double d) {
      value = (value - a) / (b - a);
      return c + value * (d - c);
   }

   public static double linear(double from, double to, double incline) {
      return from < to - incline ? from + incline : (from > to + incline ? from - incline : to);
   }

   public static double parabolic(double from, double to, double incline) {
      return from + (to - from) / incline;
   }

   public static double getDistance(Vec3d pos, double x, double y, double z) {
      double deltaX = pos.x - x;
      double deltaY = pos.y - y;
      double deltaZ = pos.z - z;
      return MathHelper.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
   }
}
