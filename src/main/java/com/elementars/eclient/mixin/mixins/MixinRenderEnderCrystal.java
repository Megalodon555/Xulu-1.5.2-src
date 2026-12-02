package com.elementars.eclient.mixin.mixins;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.render.Chams;
import com.elementars.eclient.module.render.OutlineESP;
import com.elementars.eclient.util.OutlineUtils;
import com.elementars.eclient.util.Wrapper;
import com.elementars.eclient.gui.click.util.ColorUtil;
import java.awt.Color;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderEnderCrystal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({RenderEnderCrystal.class})
public abstract class MixinRenderEnderCrystal {
   @Shadow
   public ModelBase modelEnderCrystal;
   @Shadow
   public ModelBase modelEnderCrystalNoBase;
   @Final
   @Shadow
   private static ResourceLocation ENDER_CRYSTAL_TEXTURES;

   @Shadow
   public abstract void doRender(EntityEnderCrystal var1, double var2, double var4, double var6, float var8, float var9);

   @Redirect(
      method = {"doRender(Lnet/minecraft/entity/item/EntityEnderCrystal;DDDFF)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/model/ModelBase;render(Lnet/minecraft/entity/Entity;FFFFFF)V"
      )
   )
   private void render1(
      ModelBase modelBase, Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale
   ) {
      if (!Xulu.MODULE_MANAGER.getModuleT(Chams.class).isToggled() || !Chams.crystals.getValue() || !Chams.mode.getValue().equalsIgnoreCase("ESP")) {
         if (!Xulu.MODULE_MANAGER.getModuleT(OutlineESP.class).isToggled() || Xulu.MODULE_MANAGER.getModuleT(OutlineESP.class).renderCrystals.getValue()) {
            modelBase.render(entityIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
         }
      }
   }

   @Redirect(
      method = {"doRender(Lnet/minecraft/entity/item/EntityEnderCrystal;DDDFF)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/model/ModelBase;render(Lnet/minecraft/entity/Entity;FFFFFF)V",
         ordinal = 1
      )
   )
   private void render2(
      ModelBase modelBase, Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale
   ) {
      if (!Xulu.MODULE_MANAGER.getModuleT(Chams.class).isToggled() || !Chams.crystals.getValue() || !Chams.mode.getValue().equalsIgnoreCase("ESP")) {
         if (!Xulu.MODULE_MANAGER.getModuleT(OutlineESP.class).isToggled() || Xulu.MODULE_MANAGER.getModuleT(OutlineESP.class).renderCrystals.getValue()) {
            modelBase.render(entityIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
         }
      }
   }

   @Inject(
      method = {"doRender(Lnet/minecraft/entity/item/EntityEnderCrystal;DDDFF)V"},
      at = {@At("RETURN")},
      cancellable = true
   )
   public void IdoRender(EntityEnderCrystal entity, double x, double y, double z, float entityYaw, float partialTicks, CallbackInfo callback) {
      OutlineESP outlineESP = Xulu.MODULE_MANAGER.getModuleT(OutlineESP.class);
      Chams chams = Xulu.MODULE_MANAGER.getModuleT(Chams.class);
      if (outlineESP != null && chams != null) {
         if (chams.isToggled() && Chams.crystals.getValue() && Chams.mode.getValue().equalsIgnoreCase("ESP")) {
            Color c = chams.rainbow.getValue() ? new Color(Xulu.rgb) : new Color(chams.r.getValue(), chams.g.getValue(), chams.b.getValue());
            GL11.glPushMatrix();
            float f = entity.innerRotation + partialTicks;
            GlStateManager.translate(x, y, z);
            Wrapper.getMinecraft().renderManager.renderEngine.bindTexture(ENDER_CRYSTAL_TEXTURES);
            float f1 = MathHelper.sin(f * 0.2F) / 2.0F + 0.5F;
            f1 = f1 * f1 + f1;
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

            if (entity.shouldShowBottom()) {
               this.modelEnderCrystal.render(entity, 0.0F, f * 3.0F, f1 * 0.2F, 0.0F, 0.0F, 0.0625F);
            } else {
               this.modelEnderCrystalNoBase.render(entity, 0.0F, f * 3.0F, f1 * 0.2F, 0.0F, 0.0F, 0.0625F);
            }

            GL11.glPopAttrib();
            GL11.glPolygonOffset(1.0F, 100000.0F);
            GL11.glDisable(32823);
            GL11.glPopMatrix();
         } else if (chams.isToggled() && Chams.crystals.getValue() && Chams.mode.getValue().equalsIgnoreCase("Walls")) {
            GL11.glPushMatrix();
            float fx = entity.innerRotation + partialTicks;
            GlStateManager.translate(x, y, z);
            Wrapper.getMinecraft().renderManager.renderEngine.bindTexture(ENDER_CRYSTAL_TEXTURES);
            float f1x = MathHelper.sin(fx * 0.2F) / 2.0F + 0.5F;
            f1x = f1x * f1x + f1x;
            GL11.glDisable(2929);
            GL11.glColor4f(chams.Wr.getValue().intValue() / 255.0F, chams.Wg.getValue().intValue() / 255.0F, chams.Wb.getValue().intValue() / 255.0F, 1.0F);
            GL11.glDisable(3553);
            if (entity.shouldShowBottom()) {
               this.modelEnderCrystal.render(entity, 0.0F, fx * 3.0F, f1x * 0.2F, 0.0F, 0.0F, 0.0625F);
            } else {
               this.modelEnderCrystalNoBase.render(entity, 0.0F, fx * 3.0F, f1x * 0.2F, 0.0F, 0.0F, 0.0625F);
            }

            GL11.glEnable(2929);
            GL11.glColor4f(chams.Vr.getValue().intValue() / 255.0F, chams.Vg.getValue().intValue() / 255.0F, chams.Vb.getValue().intValue() / 255.0F, 1.0F);
            if (entity.shouldShowBottom()) {
               this.modelEnderCrystal.render(entity, 0.0F, fx * 3.0F, f1x * 0.2F, 0.0F, 0.0F, 0.0625F);
            } else {
               this.modelEnderCrystalNoBase.render(entity, 0.0F, fx * 3.0F, f1x * 0.2F, 0.0F, 0.0F, 0.0625F);
            }

            GL11.glEnable(3553);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
         }

         if (outlineESP.mode.getValue().equalsIgnoreCase("Shader") && outlineESP.crystals.getValue() && outlineESP.isToggled()) {
            entity.setGlowing(true);
         } else {
            entity.setGlowing(false);
            if (outlineESP.crystals.getValue() && outlineESP.isToggled()) {
               if (outlineESP.mode.getValue().equalsIgnoreCase("Outline")) {
                  float fxx = entity.innerRotation + partialTicks;
                  GlStateManager.pushMatrix();
                  GlStateManager.translate(x, y, z);
                  Wrapper.getMinecraft().renderManager.renderEngine.bindTexture(ENDER_CRYSTAL_TEXTURES);
                  float f1xx = MathHelper.sin(fxx * 0.2F) / 2.0F + 0.5F;
                  f1xx = f1xx * f1xx + f1xx;
                  GL11.glLineWidth(5.0F);
                  if (entity.shouldShowBottom()) {
                     this.modelEnderCrystal.render(entity, 0.0F, fxx * 3.0F, f1xx * 0.2F, 0.0F, 0.0F, 0.0625F);
                  } else {
                     this.modelEnderCrystalNoBase.render(entity, 0.0F, fxx * 3.0F, f1xx * 0.2F, 0.0F, 0.0F, 0.0625F);
                  }

                  OutlineUtils.renderOne(outlineESP.width.getValue());
                  if (entity.shouldShowBottom()) {
                     this.modelEnderCrystal.render(entity, 0.0F, fxx * 3.0F, f1xx * 0.2F, 0.0F, 0.0F, 0.0625F);
                  } else {
                     this.modelEnderCrystalNoBase.render(entity, 0.0F, fxx * 3.0F, f1xx * 0.2F, 0.0F, 0.0F, 0.0625F);
                  }

                  OutlineUtils.renderTwo();
                  if (entity.shouldShowBottom()) {
                     this.modelEnderCrystal.render(entity, 0.0F, fxx * 3.0F, f1xx * 0.2F, 0.0F, 0.0F, 0.0625F);
                  } else {
                     this.modelEnderCrystalNoBase.render(entity, 0.0F, fxx * 3.0F, f1xx * 0.2F, 0.0F, 0.0F, 0.0625F);
                  }

                  OutlineUtils.renderThree();
                  OutlineUtils.renderFour(outlineESP.color.getValue().equalsIgnoreCase("Rainbow") ? new Color(Xulu.rgb) : ColorUtil.getClickGUIColor());
                  if (entity.shouldShowBottom()) {
                     this.modelEnderCrystal.render(entity, 0.0F, fxx * 3.0F, f1xx * 0.2F, 0.0F, 0.0F, 0.0625F);
                  } else {
                     this.modelEnderCrystalNoBase.render(entity, 0.0F, fxx * 3.0F, f1xx * 0.2F, 0.0F, 0.0F, 0.0625F);
                  }

                  OutlineUtils.renderFive();
                  GlStateManager.popMatrix();
               } else {
                  float fxxx = entity.innerRotation + partialTicks;
                  GlStateManager.pushMatrix();
                  GlStateManager.translate(x, y, z);
                  Wrapper.getMinecraft().renderManager.renderEngine.bindTexture(ENDER_CRYSTAL_TEXTURES);
                  float f1xxx = MathHelper.sin(fxxx * 0.2F) / 2.0F + 0.5F;
                  f1xxx = f1xxx * f1xxx + f1xxx;
                  GL11.glPushAttrib(1048575);
                  GL11.glPolygonMode(1032, 6913);
                  GL11.glDisable(3553);
                  GL11.glDisable(2896);
                  GL11.glDisable(2929);
                  GL11.glEnable(2848);
                  GL11.glEnable(3042);
                  GL11.glBlendFunc(770, 771);
                  OutlineUtils.setColor(ColorUtil.getClickGUIColor());
                  GL11.glLineWidth(outlineESP.width.getValue());
                  if (entity.shouldShowBottom()) {
                     this.modelEnderCrystal.render(entity, 0.0F, fxxx * 3.0F, f1xxx * 0.2F, 0.0F, 0.0F, 0.0625F);
                  } else {
                     this.modelEnderCrystalNoBase.render(entity, 0.0F, fxxx * 3.0F, f1xxx * 0.2F, 0.0F, 0.0F, 0.0625F);
                  }

                  GL11.glPopAttrib();
                  GL11.glPopMatrix();
               }
            }
         }
      }
   }
}
