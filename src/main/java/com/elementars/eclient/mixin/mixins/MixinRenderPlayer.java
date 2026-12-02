package com.elementars.eclient.mixin.mixins;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.render.Chams;
import com.elementars.eclient.module.render.Nametags;
import com.elementars.eclient.module.render.ViewmodelChanger;
import java.awt.Color;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({RenderPlayer.class})
public class MixinRenderPlayer {
   @Shadow
   public ModelPlayer getMainModel() {
      return new ModelPlayer(0.0F, false);
   }

   @Inject(
      method = {"renderEntityName"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void renderLivingLabel(AbstractClientPlayer entityIn, double x, double y, double z, String name, double distanceSq, CallbackInfo info) {
      if (Nametags.INSTANCE.isToggled()) {
         info.cancel();
      }
   }

   @Redirect(
      method = {"renderRightArm"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/model/ModelRenderer;render(F)V"
      )
   )
   private void renderRightArm(ModelRenderer modelRenderer, float scale) {
      Chams chams = Xulu.MODULE_MANAGER.getModuleT(Chams.class);
      Color c = chams.rainbow.getValue() ? new Color(Xulu.rgb) : new Color(chams.r.getValue(), chams.g.getValue(), chams.b.getValue());
      if (chams.hand.getValue() && chams.isToggled() && Chams.mode.getValue().equalsIgnoreCase("ESP")) {
         GL11.glPushMatrix();
         GL11.glEnable(32823);
         GL11.glPolygonOffset(1.0F, -1.0E7F);
         GL11.glPushAttrib(1048575);
         if (!chams.lines.getValue()) {
            GL11.glPolygonMode(1028, 6914);
         } else {
            GL11.glPolygonMode(1028, 6913);
         }

         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glDisable(2929);
         GL11.glEnable(2848);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glColor4f(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, chams.a.getValue().intValue() / 255.0F);
         if (chams.lines.getValue()) {
            GL11.glLineWidth(chams.width.getValue());
         }
      }

      if (Xulu.MODULE_MANAGER.getModule(ViewmodelChanger.class) != null
         && Xulu.MODULE_MANAGER.getModule(ViewmodelChanger.class).isToggled()
         && Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).hand.getValue()) {
         ModelPlayer modelplayer = this.getMainModel();
         modelplayer.bipedRightArm.rotateAngleX = Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).x.getValue() * 8.0F;
         modelplayer.bipedRightArm.rotateAngleY = Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).y.getValue() * 8.0F;
         modelplayer.bipedRightArm.rotateAngleZ = Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).z.getValue() * 8.0F;
         modelplayer.bipedRightArm.render(scale);
      } else {
         modelRenderer.render(scale);
      }

      if (chams.hand.getValue() && chams.isToggled() && Chams.mode.getValue().equalsIgnoreCase("ESP")) {
         GL11.glPopAttrib();
         GL11.glPolygonOffset(1.0F, 100000.0F);
         GL11.glDisable(32823);
         GL11.glPopMatrix();
      }
   }

   @Redirect(
      method = {"renderRightArm"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/model/ModelRenderer;render(F)V",
         ordinal = 1
      )
   )
   private void renderRightArmWear(ModelRenderer modelRenderer, float scale) {
      Chams chams = Xulu.MODULE_MANAGER.getModuleT(Chams.class);
      Color c = chams.rainbow.getValue() ? new Color(Xulu.rgb) : new Color(chams.r.getValue(), chams.g.getValue(), chams.b.getValue());
      if (chams.hand.getValue() && chams.isToggled() && Chams.mode.getValue().equalsIgnoreCase("ESP")) {
         GL11.glPushMatrix();
         GL11.glEnable(32823);
         GL11.glPolygonOffset(1.0F, -1.0E7F);
         GL11.glPushAttrib(1048575);
         if (!chams.lines.getValue()) {
            GL11.glPolygonMode(1028, 6914);
         } else {
            GL11.glPolygonMode(1028, 6913);
         }

         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glDisable(2929);
         GL11.glEnable(2848);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glColor4f(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, chams.a.getValue().intValue() / 255.0F);
         if (chams.lines.getValue()) {
            GL11.glLineWidth(chams.width.getValue());
         }
      }

      if (Xulu.MODULE_MANAGER.getModule(ViewmodelChanger.class) != null
         && Xulu.MODULE_MANAGER.getModule(ViewmodelChanger.class).isToggled()
         && Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).hand.getValue()) {
         ModelPlayer modelplayer = this.getMainModel();
         modelplayer.bipedRightArmwear.rotateAngleX = Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).x.getValue() * 4.0F;
         modelplayer.bipedRightArmwear.rotateAngleY = Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).y.getValue() * 4.0F;
         modelplayer.bipedRightArmwear.rotateAngleZ = Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).z.getValue() * 4.0F;
         modelplayer.bipedRightArmwear.render(scale);
      } else {
         modelRenderer.render(scale);
      }

      if (chams.hand.getValue() && chams.isToggled() && Chams.mode.getValue().equalsIgnoreCase("ESP")) {
         GL11.glPopAttrib();
         GL11.glPolygonOffset(1.0F, 100000.0F);
         GL11.glDisable(32823);
         GL11.glPopMatrix();
      }
   }

   @Redirect(
      method = {"renderLeftArm"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/model/ModelRenderer;render(F)V"
      )
   )
   private void renderLeftArm(ModelRenderer modelRenderer, float scale) {
      Chams chams = Xulu.MODULE_MANAGER.getModuleT(Chams.class);
      Color c = chams.rainbow.getValue() ? new Color(Xulu.rgb) : new Color(chams.r.getValue(), chams.g.getValue(), chams.b.getValue());
      if (chams.hand.getValue() && chams.isToggled() && Chams.mode.getValue().equalsIgnoreCase("ESP")) {
         GL11.glPushMatrix();
         GL11.glEnable(32823);
         GL11.glPolygonOffset(1.0F, -1.0E7F);
         GL11.glPushAttrib(1048575);
         if (!chams.lines.getValue()) {
            GL11.glPolygonMode(1028, 6914);
         } else {
            GL11.glPolygonMode(1028, 6913);
         }

         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glDisable(2929);
         GL11.glEnable(2848);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glColor4f(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, chams.a.getValue().intValue() / 255.0F);
         if (chams.lines.getValue()) {
            GL11.glLineWidth(chams.width.getValue());
         }
      }

      if (Xulu.MODULE_MANAGER.getModule(ViewmodelChanger.class) != null
         && Xulu.MODULE_MANAGER.getModule(ViewmodelChanger.class).isToggled()
         && Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).hand.getValue()) {
         ModelPlayer modelplayer = this.getMainModel();
         modelplayer.bipedLeftArm.rotateAngleX = Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).x.getValue() * 8.0F;
         modelplayer.bipedLeftArm.rotateAngleY = Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).y.getValue() * 8.0F;
         modelplayer.bipedLeftArm.rotateAngleZ = Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).z.getValue() * 8.0F;
         modelplayer.bipedLeftArm.render(scale);
      } else {
         modelRenderer.render(scale);
      }

      if (chams.hand.getValue() && chams.isToggled() && Chams.mode.getValue().equalsIgnoreCase("ESP")) {
         GL11.glPopAttrib();
         GL11.glPolygonOffset(1.0F, 100000.0F);
         GL11.glDisable(32823);
         GL11.glPopMatrix();
      }
   }

   @Redirect(
      method = {"renderLeftArm"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/model/ModelRenderer;render(F)V",
         ordinal = 1
      )
   )
   private void renderLeftArmWear(ModelRenderer modelRenderer, float scale) {
      Chams chams = Xulu.MODULE_MANAGER.getModuleT(Chams.class);
      Color c = chams.rainbow.getValue() ? new Color(Xulu.rgb) : new Color(chams.r.getValue(), chams.g.getValue(), chams.b.getValue());
      if (chams.hand.getValue() && chams.isToggled() && Chams.mode.getValue().equalsIgnoreCase("ESP")) {
         GL11.glPushMatrix();
         GL11.glEnable(32823);
         GL11.glPolygonOffset(1.0F, -1.0E7F);
         GL11.glPushAttrib(1048575);
         if (!chams.lines.getValue()) {
            GL11.glPolygonMode(1028, 6914);
         } else {
            GL11.glPolygonMode(1028, 6913);
         }

         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glDisable(2929);
         GL11.glEnable(2848);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glColor4f(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, chams.a.getValue().intValue() / 255.0F);
         if (chams.lines.getValue()) {
            GL11.glLineWidth(chams.width.getValue());
         }
      }

      if (Xulu.MODULE_MANAGER.getModule(ViewmodelChanger.class) != null
         && Xulu.MODULE_MANAGER.getModule(ViewmodelChanger.class).isToggled()
         && Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).hand.getValue()) {
         ModelPlayer modelplayer = this.getMainModel();
         modelplayer.bipedLeftArmwear.rotateAngleX = Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).x.getValue() * 8.0F;
         modelplayer.bipedLeftArmwear.rotateAngleY = Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).y.getValue() * 8.0F;
         modelplayer.bipedLeftArmwear.rotateAngleZ = Xulu.MODULE_MANAGER.getModuleT(ViewmodelChanger.class).z.getValue() * 8.0F;
         modelplayer.bipedLeftArmwear.render(scale);
      } else {
         modelRenderer.render(scale);
      }

      if (chams.hand.getValue() && chams.isToggled() && Chams.mode.getValue().equalsIgnoreCase("ESP")) {
         GL11.glPopAttrib();
         GL11.glPolygonOffset(1.0F, 100000.0F);
         GL11.glDisable(32823);
         GL11.glPopMatrix();
      }
   }
}
