package com.elementars.eclient.util;

import java.util.Objects;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public abstract class Angle {
   public static final Angle ZERO = degrees(0.0F, 0.0F, 0.0F);
   private final float pitch;
   private final float yaw;
   private final float roll;

   public static Angle radians(float pitch, float yaw, float roll) {
      return new Angle.Radians(pitch, yaw, roll);
   }

   public static Angle radians(float pitch, float yaw) {
      return radians(pitch, yaw, 0.0F);
   }

   public static Angle radians(double pitch, double yaw, double roll) {
      return radians((float)AngleHelper.roundAngle(pitch), (float)AngleHelper.roundAngle(yaw), (float)AngleHelper.roundAngle(roll));
   }

   public static Angle radians(double pitch, double yaw) {
      return radians(pitch, yaw, 0.0);
   }

   public static Angle degrees(float pitch, float yaw, float roll) {
      return new Angle.Degrees(pitch, yaw, roll);
   }

   public static Angle degrees(float pitch, float yaw) {
      return degrees(pitch, yaw, 0.0F);
   }

   public static Angle degrees(double pitch, double yaw, double roll) {
      return degrees((float)AngleHelper.roundAngle(pitch), (float)AngleHelper.roundAngle(yaw), (float)AngleHelper.roundAngle(roll));
   }

   public static Angle degrees(double pitch, double yaw) {
      return degrees(pitch, yaw, 0.0);
   }

   public static Angle copy(Angle ang) {
      return ang.newInstance(ang.getPitch(), ang.getYaw(), ang.getRoll());
   }

   private Angle(float pitch, float yaw, float roll) {
      this.pitch = pitch;
      this.yaw = yaw;
      this.roll = roll;
   }

   public float getPitch() {
      return this.pitch;
   }

   public float getYaw() {
      return this.yaw;
   }

   public float getRoll() {
      return this.roll;
   }

   public Angle setPitch(float pitch) {
      return this.newInstance(pitch, this.getYaw(), this.getRoll());
   }

   public Angle setYaw(float yaw) {
      return this.newInstance(this.getPitch(), yaw, this.getRoll());
   }

   public Angle setRoll(float roll) {
      return this.newInstance(this.getPitch(), this.getYaw(), roll);
   }

   public abstract boolean isInDegrees();

   public boolean isInRadians() {
      return !this.isInDegrees();
   }

   public Angle add(Angle ang) {
      return this.newInstance(this.getPitch() + ang.same(this).getPitch(), this.getYaw() + ang.same(this).getYaw(), this.getRoll() + ang.same(this).getRoll());
   }

   public Angle add(float p, float y, float r) {
      return this.add(this.newInstance(p, y, r));
   }

   public Angle add(float p, float y) {
      return this.add(p, y, 0.0F);
   }

   public Angle sub(Angle ang) {
      return this.add(ang.scale(-1.0F));
   }

   public Angle sub(float p, float y, float r) {
      return this.add(-p, -y, -r);
   }

   public Angle sub(float p, float y) {
      return this.sub(p, y, 0.0F);
   }

   public Angle scale(float factor) {
      return this.newInstance(this.getPitch() * factor, this.getYaw() * factor, this.getRoll() * factor);
   }

   public abstract Angle normalize();

   public double[] getForwardVector() {
      double kps = Math.sin(this.inRadians().getPitch());
      double kpc = Math.cos(this.inRadians().getPitch());
      double kys = Math.sin(this.inRadians().getYaw());
      double kyc = Math.cos(this.inRadians().getYaw());
      return new double[]{kpc * kyc, kps, kpc * kys};
   }

   public Vec3d getDirectionVector() {
      float cy = MathHelper.cos(-this.inDegrees().getYaw() * (float) (Math.PI / 180.0) - (float) Math.PI);
      float sy = MathHelper.sin(-this.inDegrees().getYaw() * (float) (Math.PI / 180.0) - (float) Math.PI);
      float cp = -MathHelper.cos(-this.inDegrees().getPitch() * (float) (Math.PI / 180.0));
      float sp = MathHelper.sin(-this.inDegrees().getPitch() * (float) (Math.PI / 180.0));
      return new Vec3d(sy * cp, sp, cy * cp);
   }

   public float[] toArray() {
      return new float[]{this.getPitch(), this.getYaw(), this.getRoll()};
   }

   public abstract Angle inRadians();

   public abstract Angle inDegrees();

   protected Angle same(Angle other) {
      return other.isInDegrees() ? this.inDegrees() : this.inRadians();
   }

   protected abstract Angle newInstance(float var1, float var2, float var3);

   @Override
   public boolean equals(Object obj) {
      return this == obj || obj instanceof Angle && AngleHelper.isEqual(this, (Angle)obj);
   }

   @Override
   public int hashCode() {
      Angle a = this.normalize().inDegrees();
      return Objects.hash(a.getPitch(), a.getYaw(), a.getRoll());
   }

   @Override
   public String toString() {
      return String.format("(%.15f, %.15f, %.15f)[%s]", this.getPitch(), this.getYaw(), this.getRoll(), this.isInRadians() ? "rad" : "deg");
   }

   static class Degrees extends Angle {
      private Angle.Radians radians = null;

      private Degrees(float pitch, float yaw, float roll) {
         super(pitch, yaw, roll);
      }

      @Override
      public boolean isInDegrees() {
         return true;
      }

      @Override
      public Angle normalize() {
         return this.newInstance(
            AngleHelper.normalizeInDegrees(this.getPitch()), AngleHelper.normalizeInDegrees(this.getYaw()), AngleHelper.normalizeInDegrees(this.getRoll())
         );
      }

      @Override
      public Angle inRadians() {
         return this.radians == null
            ? (this.radians = (Angle.Radians)radians(Math.toRadians(this.getPitch()), Math.toRadians(this.getYaw()), Math.toRadians(this.getRoll())))
            : this.radians;
      }

      @Override
      public Angle inDegrees() {
         return this;
      }

      @Override
      protected Angle newInstance(float pitch, float yaw, float roll) {
         return new Angle.Degrees(pitch, yaw, roll);
      }
   }

   static class Radians extends Angle {
      private Angle.Degrees degrees = null;

      private Radians(float pitch, float yaw, float roll) {
         super(pitch, yaw, roll);
      }

      @Override
      public boolean isInDegrees() {
         return false;
      }

      @Override
      public Angle normalize() {
         return this.newInstance(
            AngleHelper.normalizeInRadians(this.getPitch()), AngleHelper.normalizeInRadians(this.getYaw()), AngleHelper.normalizeInRadians(this.getRoll())
         );
      }

      @Override
      public Angle inRadians() {
         return this;
      }

      @Override
      public Angle inDegrees() {
         return this.degrees == null
            ? (this.degrees = (Angle.Degrees)degrees(Math.toDegrees(this.getPitch()), Math.toDegrees(this.getYaw()), Math.toDegrees(this.getRoll())))
            : this.degrees;
      }

      @Override
      protected Angle newInstance(float pitch, float yaw, float roll) {
         return new Angle.Radians(pitch, yaw, roll);
      }
   }
}
