package com.elementars.eclient.mixin.mixins;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.render.EnchantColor;
import com.elementars.eclient.module.render.ViewmodelChanger;
import com.elementars.eclient.util.Wrapper;
import java.awt.Color;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({RenderItem.class})
public class MixinRenderItem {
   @Shadow
   private void renderModel(IBakedModel model, int color, ItemStack stack) {
   }

   @ModifyArg(
      method = {"renderEffect"},
      at = @At(
         value = "INVOKE",
         target = "net/minecraft/client/renderer/RenderItem.renderModel(Lnet/minecraft/client/renderer/block/model/IBakedModel;I)V"
      ),
      index = 1
   )
   private int renderEffect(int oldValue) {
      return Xulu.MODULE_MANAGER.getModule(EnchantColor.class).isToggled() ? EnchantColor.getColor(1L, 1.0F).getRGB() : oldValue;
   }

   @Inject(
      method = {"renderItemModel"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderItem;renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/renderer/block/model/IBakedModel;)V",
         shift = At.Shift.BEFORE
      )}
   )
   private void test(ItemStack stack, IBakedModel bakedmodel, TransformType transform, boolean leftHanded, CallbackInfo ci) {
      if (Xulu.MODULE_MANAGER.getModule(ViewmodelChanger.class) != null
         && Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).mode.getValue().isOK(leftHanded)
         && Xulu.MODULE_MANAGER.getModule(ViewmodelChanger.class).isToggled()
         && Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).item.getValue()
         && (
            !Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).pause.getValue()
               || !Wrapper.getMinecraft().player.isHandActive()
               || this.isHandGood(Wrapper.getMinecraft().player.getActiveHand(), leftHanded)
         )) {
         GlStateManager.scale(
            Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).sizex.getValue(),
            Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).sizey.getValue(),
            Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).sizez.getValue()
         );
         GlStateManager.rotate(Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).x.getValue() * 360.0F, 1.0F, 0.0F, 0.0F);
         GlStateManager.rotate(Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).y.getValue() * 360.0F, 0.0F, 1.0F, 0.0F);
         GlStateManager.rotate(Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).z.getValue() * 360.0F, 0.0F, 0.0F, 1.0F);
         GlStateManager.translate(
            Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).posX.getValue(),
            Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).posY.getValue(),
            Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).posZ.getValue()
         );
      }
   }

   private boolean isHandGood(EnumHand activeHand, boolean leftHandedRenderHand) {
      switch (activeHand) {
         case MAIN_HAND:
            return leftHandedRenderHand;
         case OFF_HAND:
            return !leftHandedRenderHand;
         default:
            return false;
      }
   }

   @Redirect(
      method = {"renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/renderer/block/model/IBakedModel;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;color(FFFF)V"
      )
   )
   private void color(float colorRed, float colorGreen, float colorBlue, float colorAlpha) {
      if (Xulu.MODULE_MANAGER.getModule(ViewmodelChanger.class) != null && Xulu.MODULE_MANAGER.getModule(ViewmodelChanger.class).isToggled()) {
         GlStateManager.color(colorRed, colorGreen, colorBlue, Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).alpha.getValue());
      } else {
         GlStateManager.color(colorRed, colorGreen, colorBlue, colorAlpha);
      }
   }

   @Redirect(
      method = {"renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/renderer/block/model/IBakedModel;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderItem;renderModel(Lnet/minecraft/client/renderer/block/model/IBakedModel;Lnet/minecraft/item/ItemStack;)V"
      )
   )
   private void renderModelColor(RenderItem renderItem, IBakedModel model, ItemStack stack) {
      if (Xulu.MODULE_MANAGER.getModule(ViewmodelChanger.class) != null && Xulu.MODULE_MANAGER.getModule(ViewmodelChanger.class).isToggled()) {
         this.renderModel(model, new Color(1.0F, 1.0F, 1.0F, Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).alpha.getValue()).getRGB(), stack);
      } else {
         this.renderModel(model, -1, stack);
      }
   }
}
