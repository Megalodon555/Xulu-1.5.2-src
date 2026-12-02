package com.elementars.eclient.mixin.mixins;

import com.elementars.eclient.event.events.EntityEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   value = {Entity.class},
   priority = 9999
)
public abstract class MixinEntity {
   @Shadow
   public float entityCollisionReduction;
   @Shadow
   public double posX;
   @Shadow
   public double posY;
   @Shadow
   public double posZ;
   @Shadow
   public double prevPosX;
   @Shadow
   public double prevPosY;
   @Shadow
   public double prevPosZ;
   @Shadow
   public double lastTickPosX;
   @Shadow
   public double lastTickPosY;
   @Shadow
   public double lastTickPosZ;
   @Shadow
   public float prevRotationYaw;
   @Shadow
   public float prevRotationPitch;
   @Shadow
   public float rotationPitch;
   @Shadow
   public float rotationYaw;
   @Shadow
   public boolean onGround;
   @Shadow
   public double motionX;
   @Shadow
   public double motionY;
   @Shadow
   public double motionZ;

   @Redirect(
      method = {"applyEntityCollision"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/Entity;addVelocity(DDD)V"
      )
   )
   public void addVelocity(Entity entity, double x, double y, double z) {
      EntityEvent.EntityCollision entityCollisionEvent = new EntityEvent.EntityCollision(entity, x, y, z);
      entityCollisionEvent.call();
      if (!entityCollisionEvent.isCancelled()) {
         entity.motionX += x;
         entity.motionY += y;
         entity.motionZ += z;
         entity.isAirBorne = true;
      }
   }

   @Shadow
   @Override
   public abstract boolean equals(Object var1);

   @Shadow
   public abstract boolean isSprinting();

   @Shadow
   public abstract boolean isRiding();

   @Shadow
   public void move(MoverType type, double x, double y, double z) {
   }
}
