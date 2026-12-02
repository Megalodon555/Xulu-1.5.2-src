package com.elementars.eclient.mixin.mixins;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.misc.NoEntityTrace;
import com.elementars.eclient.module.render.NoHurtCam;
import com.google.common.base.Predicate;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {EntityRenderer.class},
   priority = Integer.MAX_VALUE
)
public class MixinEntityRenderer {
   private boolean nightVision = false;

   @Redirect(
      method = {"orientCamera"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/WorldClient;rayTraceBlocks(Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/RayTraceResult;"
      )
   )
   public RayTraceResult rayTraceBlocks(WorldClient world, Vec3d start, Vec3d end) {
      return Xulu.MODULE_MANAGER.getModuleByName("CameraClip").isToggled() ? null : world.rayTraceBlocks(start, end);
   }

   @Inject(
      method = {"hurtCameraEffect"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void hurtCameraEffect(float ticks, CallbackInfo info) {
      if (NoHurtCam.shouldDisable()) {
         info.cancel();
      }
   }

   @Redirect(
      method = {"getMouseOver"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/WorldClient;getEntitiesInAABBexcluding(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/AxisAlignedBB;Lcom/google/common/base/Predicate;)Ljava/util/List;"
      )
   )
   public List<Entity> getEntitiesInAABBexcluding(WorldClient worldClient, Entity entityIn, AxisAlignedBB boundingBox, Predicate predicate) {
      return (List<Entity>)(NoEntityTrace.shouldBlock() ? new ArrayList<>() : worldClient.getEntitiesInAABBexcluding(entityIn, boundingBox, predicate));
   }
}
