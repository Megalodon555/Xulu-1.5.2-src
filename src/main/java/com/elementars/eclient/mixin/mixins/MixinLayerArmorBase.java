package com.elementars.eclient.mixin.mixins;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.render.EnchantColor;
import com.elementars.eclient.module.render.NoRender;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.layers.LayerArmorBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.EntityEquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LayerArmorBase.class})
public class MixinLayerArmorBase {
   @Redirect(
      method = {"renderEnchantedGlint"},
      at = @At(
         value = "INVOKE",
         target = "net/minecraft/client/renderer/GlStateManager.color(FFFF)V",
         ordinal = 1
      )
   )
   private static void renderEnchantedGlint(float red, float green, float blue, float alpha) {
      GlStateManager.color(
         Xulu.MODULE_MANAGER.getModule(EnchantColor.class).isToggled() ? EnchantColor.getColor(1L, 1.0F).getRed() : red,
         Xulu.MODULE_MANAGER.getModule(EnchantColor.class).isToggled() ? EnchantColor.getColor(1L, 1.0F).getGreen() : green,
         Xulu.MODULE_MANAGER.getModule(EnchantColor.class).isToggled() ? EnchantColor.getColor(1L, 1.0F).getBlue() : blue,
         Xulu.MODULE_MANAGER.getModule(EnchantColor.class).isToggled() ? EnchantColor.getColor(1L, 1.0F).getAlpha() : alpha
      );
   }

   @Inject(
      method = {"renderEnchantedGlint"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void renderGlint(
       RenderLivingBase<?> renderer,
       EntityLivingBase entity,
       ModelBase model,
       float limbSwing,
       float limbSwingAmount,
       float partialTicks,
       float ageInTicks,
       float netHeadYaw,
       float headPitch,
       float scale,
      CallbackInfo info
   ) {
      if (Xulu.MODULE_MANAGER.getModuleT(NoRender.class).armor.getValue() && Xulu.MODULE_MANAGER.getModule(NoRender.class).isToggled()) {
         info.cancel();
      }
   }

   @Inject(
      method = {"renderArmorLayer"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void renderArmorLayer(
      EntityLivingBase entityLivingBaseIn,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch,
      float scale,
      EntityEquipmentSlot slotIn,
      CallbackInfo info
   ) {
      if (Xulu.MODULE_MANAGER.getModuleT(NoRender.class).armor.getValue() && Xulu.MODULE_MANAGER.getModule(NoRender.class).isToggled()) {
         info.cancel();
      }
   }

   @Redirect(
      method = {"renderArmorLayer"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;color(FFFF)V",
         ordinal = 1
      )
   )
   private void color(float red, float green, float blue, float alpha) {
      NoRender noRender = Xulu.MODULE_MANAGER.getModuleT(NoRender.class);
      if (noRender.armorTrans.getValue() && noRender.isToggled()) {
         GlStateManager.color(red, green, blue, noRender.alpha.getValue().intValue() / 255.0F);
      } else {
         GlStateManager.color(red, green, blue, alpha);
      }
   }

   @Redirect(
      method = {"renderArmorLayer"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;color(FFFF)V",
         ordinal = 2
      )
   )
   private void color2(float red, float green, float blue, float alpha) {
      NoRender noRender = Xulu.MODULE_MANAGER.getModuleT(NoRender.class);
      if (noRender.armorTrans.getValue() && noRender.isToggled()) {
         GlStateManager.color(red, green, blue, noRender.alpha.getValue().intValue() / 255.0F);
      } else {
         GlStateManager.color(red, green, blue, alpha);
      }
   }
}
