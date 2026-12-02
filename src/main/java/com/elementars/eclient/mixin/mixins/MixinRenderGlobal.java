package com.elementars.eclient.mixin.mixins;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.misc.AntiSound;
import com.elementars.eclient.module.render.StorageESP;
import com.elementars.eclient.util.OutlineUtils2;
import com.elementars.eclient.util.Wrapper;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.entity.Entity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {RenderGlobal.class},
   priority = 9999
)
public class MixinRenderGlobal {
   @Shadow
   public ShaderGroup entityOutlineShader;
   @Shadow
   public boolean entityOutlinesRendered;
   @Shadow
   public WorldClient world;

   @Redirect(
      method = {"broadcastSound"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/WorldClient;playSound(DDDLnet/minecraft/util/SoundEvent;Lnet/minecraft/util/SoundCategory;FFZ)V"
      )
   )
   private void playWitherSpawn(
      WorldClient worldClient, double x, double y, double z, SoundEvent soundIn, SoundCategory category, float volume, float pitch, boolean distanceDelay
   ) {
      if (!Xulu.MODULE_MANAGER.getModule(AntiSound.class).isToggled() || !Xulu.MODULE_MANAGER.getModuleT(AntiSound.class).witherSpawn.getValue()) {
         this.world.playSound(x, y, z, soundIn, category, volume, pitch, distanceDelay);
      }
   }

   @Redirect(
      method = {"playEvent"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/WorldClient;playSound(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/SoundEvent;Lnet/minecraft/util/SoundCategory;FFZ)V",
         ordinal = 22
      )
   )
   private void playWitherShoot(
      WorldClient worldClient, BlockPos pos, SoundEvent soundIn, SoundCategory category, float volume, float pitch, boolean distanceDelay
   ) {
      if (!Xulu.MODULE_MANAGER.getModule(AntiSound.class).isToggled() || !Xulu.MODULE_MANAGER.getModuleT(AntiSound.class).wither.getValue()) {
         this.world.playSound(pos, soundIn, category, volume, pitch, distanceDelay);
      }
   }

   @Inject(
      method = {"renderEntities"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderGlobal;preRenderDamagedBlocks()V",
         shift = At.Shift.BEFORE
      )}
   )
   public void renderEntities(Entity entity, ICamera camera, float n, CallbackInfo callbackInfo) {
      if (Xulu.MODULE_MANAGER.getModuleByName("StorageESP") != null
         && Xulu.MODULE_MANAGER.getModuleByName("StorageESP").isToggled()
         && Xulu.VALUE_MANAGER.<String>getValueByMod(Xulu.MODULE_MANAGER.getModuleByName("StorageESP"), "Mode").getValue().equalsIgnoreCase("Shader")) {
         StorageESP storageESP = (StorageESP)Xulu.MODULE_MANAGER.getModuleByName("StorageESP");
         StorageESP.renderNormal(n);
         OutlineUtils2.VZWQ(Xulu.VALUE_MANAGER.<Float>getValueByMod(storageESP, "Line Width").getValue());
         StorageESP.renderNormal(n);
         OutlineUtils2.JLYv();
         StorageESP.renderColor(n);
         OutlineUtils2.feKn();
         OutlineUtils2.mptE(null);
         StorageESP.renderColor(n);
         OutlineUtils2.VdOT();
      }
   }

   public void renderNormal(float n) {
      RenderHelper.enableStandardItemLighting();

      for (Entity e : Wrapper.getMinecraft().world.loadedEntityList) {
         GL11.glPushMatrix();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         Wrapper.getMinecraft()
            .renderGlobal
            .renderManager
            .renderEntity(
               e,
               e.posX - Wrapper.getMinecraft().renderManager.renderPosX,
               e.posY - Wrapper.getMinecraft().renderManager.renderPosY,
               e.posZ - Wrapper.getMinecraft().renderManager.renderPosZ,
               e.rotationYaw,
               n,
               false
            );
         GL11.glPopMatrix();
      }
   }
}
