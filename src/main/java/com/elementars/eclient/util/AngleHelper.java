package com.elementars.eclient.util;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class AngleHelper {
   public static final long DEFAULT_N = 1000000000L;
   public static final double DEFAULT_EPSILON = 1.0E-9;
   public static final double TWO_PI = Math.PI * 2;
   public static final double HALF_PI = Math.PI / 2;
   public static final double QUARTER_PI = Math.PI / 4;

   public static double roundAngle(double a, long n) {
      return (double)Math.round(a * n) / n;
   }

   public static double roundAngle(double a) {
      return roundAngle(a, 1000000000L);
   }

   public static boolean isAngleEqual(double a1, double a2, double epsilon) {
      return Double.compare(a1, a2) == 0 || Math.abs(a1 - a2) < epsilon;
   }

   public static boolean isAngleEqual(double a1, double a2) {
      return isAngleEqual(a1, a2, 1.0E-4);
   }

   public static boolean isEqual(Angle ang1, Angle ang2) {
      Angle a1 = ang1.normalize();
      Angle a2 = ang2.same(a1).normalize();
      return isAngleEqual(a1.getPitch(), a2.getPitch()) && isAngleEqual(a1.getYaw(), a2.getYaw()) && isAngleEqual(a1.getRoll(), a2.getRoll());
   }

   public static double normalizeInRadians(double ang) {
      while (ang > Math.PI) {
         ang -= Math.PI * 2;
      }

      while (ang < -Math.PI) {
         ang += Math.PI * 2;
      }

      return ang;
   }

   public static float normalizeInRadians(float ang) {
      while (ang > Math.PI) {
         ang = (float)(ang - (Math.PI * 2));
      }

      while (ang < -Math.PI) {
         ang = (float)(ang + (Math.PI * 2));
      }

      return ang;
   }

   public static double normalizeInDegrees(double ang) {
      return MathHelper.wrapDegrees(ang);
   }

   public static float normalizeInDegrees(float ang) {
      return MathHelper.wrapDegrees(ang);
   }

   public static Angle getAngleFacingInRadians(Vec3d vector) {
      double pitch;
      double yaw;
      if (vector.x == 0.0 && vector.z == 0.0) {
         yaw = 0.0;
         pitch = Math.PI / 2;
      } else {
         yaw = Math.atan2(vector.z, vector.x) - (Math.PI / 2);
         double mag = Math.sqrt(vector.x * vector.x + vector.z * vector.z);
         pitch = -Math.atan2(vector.y, mag);
      }

      return Angle.radians((float)pitch, (float)yaw);
   }

   public static Angle getAngleFacingInDegrees(Vec3d vector) {
      return getAngleFacingInRadians(vector).inDegrees();
   }
}
