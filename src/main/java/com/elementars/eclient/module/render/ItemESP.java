package com.elementars.eclient.module.render;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.EntityUtil;
import com.elementars.eclient.util.OutlineUtils2;
import com.elementars.eclient.util.RainbowUtils;
import com.elementars.eclient.util.XuluTessellator;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.Timer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

public class ItemESP extends Module {
   public final Value<String> mode = this.register(new Value<>("Mode", this, "Box", new ArrayList<>(Arrays.asList("Box", "Text", "Shader", "Chams"))));
   private final Value<Integer> outlinewidth = this.register(new Value<>("Shader Width", this, 1, 1, 10));
   private final Value<Boolean> rainbow = this.register(new Value<>("Rainbow", this, false));
   private final Value<Boolean> items = this.register(new Value<>("Items", this, true));
   private final Value<Boolean> xpbottles = this.register(new Value<>("EXP Bottles", this, true));
   private final Value<Boolean> pearls = this.register(new Value<>("Pearls", this, true));
   private final Value<Integer> red = this.register(new Value<>("Red", this, 255, 0, 255));
   private final Value<Integer> green = this.register(new Value<>("Green", this, 0, 0, 255));
   private final Value<Integer> blue = this.register(new Value<>("Blue", this, 0, 0, 255));
   private final Value<Integer> alpha = this.register(new Value<>("Alpha", this, 80, 0, 255));
   private final Value<Integer> alphaF = this.register(new Value<>("Full Alpha", this, 80, 0, 255));
   private final Value<Integer> pred = this.register(new Value<>("Pearl Red", this, 255, 0, 255));
   private final Value<Integer> pgreen = this.register(new Value<>("Pearl Green", this, 255, 0, 255));
   private final Value<Integer> pblue = this.register(new Value<>("Pearl Blue", this, 255, 0, 255));
   private final Value<Integer> palpha = this.register(new Value<>("Pearl Alpha", this, 255, 0, 255));
   private final Value<ItemESP.RenderMode> outline = this.register(new Value<>("Render Mode", this, ItemESP.RenderMode.SOLID, ItemESP.RenderMode.values()));
   private final Value<Integer> width = this.register(new Value<>("Width", this, 1, 1, 10));
   public static ItemESP INSTANCE;

   public ItemESP() {
      super("ItemESP", "Highlights items", 0, Category.RENDER, true);
      INSTANCE = this;
   }

   @Override
   public void onDisable() {
      mc.world
         .loadedEntityList
         .stream()
         .filter(
            entity -> entity instanceof EntityItem && this.items.getValue()
               || entity instanceof EntityExpBottle && this.xpbottles.getValue()
               || entity instanceof EntityEnderPearl && this.pearls.getValue()
         )
         .forEach(entity -> entity.setGlowing(false));
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      int r;
      int g;
      int b;
      if (this.rainbow.getValue()) {
         r = RainbowUtils.r;
         g = RainbowUtils.g;
         b = RainbowUtils.b;
      } else {
         r = this.red.getValue();
         g = this.green.getValue();
         b = this.blue.getValue();
      }

      XuluTessellator.prepare(7);
      mc.world
         .loadedEntityList
         .stream()
         .filter(
            entity -> entity instanceof EntityItem && this.items.getValue()
               || entity instanceof EntityExpBottle && this.xpbottles.getValue()
               || entity instanceof EntityEnderPearl && this.pearls.getValue()
         )
         .forEach(
            entity -> {
               if (this.mode.getValue().equalsIgnoreCase("text")) {
                  this.drawText(entity);
               } else if (this.mode.getValue().equalsIgnoreCase("shader")) {
                  entity.setGlowing(true);
               } else if (!this.mode.getValue().equalsIgnoreCase("chams")) {
                  entity.setGlowing(false);
                  RenderManager renderManager = mc.renderManager;
                  Timer timer = mc.timer;
                  double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * timer.renderPartialTicks - renderManager.renderPosX;
                  double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * timer.renderPartialTicks - renderManager.renderPosY;
                  double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * timer.renderPartialTicks - renderManager.renderPosZ;
                  AxisAlignedBB entityBox = entity.getEntityBoundingBox();
                  AxisAlignedBB axisAlignedBB = new AxisAlignedBB(
                     entityBox.minX - entity.posX + x - 0.05,
                     entityBox.minY - entity.posY + y,
                     entityBox.minZ - entity.posZ + z - 0.05,
                     entityBox.maxX - entity.posX + x + 0.05,
                     entityBox.maxY - entity.posY + y + 0.15,
                     entityBox.maxZ - entity.posZ + z + 0.05
                  );
                  if (entity instanceof EntityEnderPearl) {
                     if (this.rainbow.getValue()) {
                        switch ((ItemESP.RenderMode)this.outline.getValue()) {
                           case SOLID:
                              XuluTessellator.drawBox2(axisAlignedBB, RainbowUtils.r, RainbowUtils.g, RainbowUtils.b, this.palpha.getValue(), 63);
                              break;
                           case OUTLINE:
                              XuluTessellator.drawBoundingBox(
                                 axisAlignedBB, this.width.getValue().intValue(), RainbowUtils.r, RainbowUtils.g, RainbowUtils.b, this.palpha.getValue()
                              );
                              break;
                           case FULL:
                              XuluTessellator.drawFullBoxAA(
                                 axisAlignedBB,
                                 this.width.getValue().intValue(),
                                 RainbowUtils.r,
                                 RainbowUtils.g,
                                 RainbowUtils.b,
                                 this.palpha.getValue(),
                                 this.alphaF.getValue()
                              );
                        }
                     } else {
                        switch ((ItemESP.RenderMode)this.outline.getValue()) {
                           case SOLID:
                              XuluTessellator.drawBox2(
                                 axisAlignedBB, this.pred.getValue(), this.pgreen.getValue(), this.pblue.getValue(), this.palpha.getValue(), 63
                              );
                              break;
                           case OUTLINE:
                              XuluTessellator.drawBoundingBox(
                                 axisAlignedBB,
                                 this.width.getValue().intValue(),
                                 this.pred.getValue(),
                                 this.pgreen.getValue(),
                                 this.pblue.getValue(),
                                 this.palpha.getValue()
                              );
                              break;
                           case FULL:
                              XuluTessellator.drawFullBoxAA(
                                 axisAlignedBB,
                                 this.width.getValue().intValue(),
                                 this.pred.getValue(),
                                 this.pgreen.getValue(),
                                 this.pblue.getValue(),
                                 this.palpha.getValue(),
                                 this.alphaF.getValue()
                              );
                        }
                     }
                  } else {
                     switch ((ItemESP.RenderMode)this.outline.getValue()) {
                        case SOLID:
                           XuluTessellator.drawBox2(axisAlignedBB, r, g, b, this.alpha.getValue(), 63);
                           break;
                        case OUTLINE:
                           XuluTessellator.drawBoundingBox(axisAlignedBB, this.width.getValue().intValue(), r, g, b, this.alpha.getValue());
                           break;
                        case FULL:
                           XuluTessellator.drawFullBoxAA(
                              axisAlignedBB, this.width.getValue().intValue(), r, g, b, this.alpha.getValue(), this.alphaF.getValue()
                           );
                     }
                  }
               }
            }
         );
      XuluTessellator.release();
   }

   private void drawText(Entity entityIn) {
      GlStateManager.pushMatrix();
      double scale = 1.0;
      String name = entityIn instanceof EntityItem
         ? ((EntityItem)entityIn).getItem().getDisplayName()
         : (entityIn instanceof EntityEnderPearl ? "Thrown Ender Pearl" : (entityIn instanceof EntityExpBottle ? "Thrown Exp Bottle" : "null"));
      Vec3d interp = EntityUtil.getInterpolatedRenderPos(entityIn, mc.getRenderPartialTicks());
      float yAdd = entityIn.height / 2.0F + 0.5F;
      double x = interp.x;
      double y = interp.y + yAdd;
      double z = interp.z;
      float viewerYaw = mc.getRenderManager().playerViewY;
      float viewerPitch = mc.getRenderManager().playerViewX;
      boolean isThirdPersonFrontal = mc.getRenderManager().options.thirdPersonView == 2;
      GlStateManager.translate(x, y, z);
      GlStateManager.rotate(-viewerYaw, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate((isThirdPersonFrontal ? -1 : 1) * viewerPitch, 1.0F, 0.0F, 0.0F);
      float f = mc.player.getDistance(entityIn);
      float m = f / 8.0F * (float)Math.pow(1.2589254F, scale);
      GlStateManager.scale(m, m, m);
      FontRenderer fontRendererIn = mc.fontRenderer;
      GlStateManager.scale(-0.025F, -0.025F, 0.025F);
      String str = name + (entityIn instanceof EntityItem ? " x" + ((EntityItem)entityIn).getItem().getCount() : "");
      int i = fontRendererIn.getStringWidth(str) / 2;
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
      GlStateManager.glNormal3f(0.0F, 1.0F, 0.0F);
      if (Xulu.CustomFont) {
         Xulu.cFontRenderer.drawStringWithShadow(str, -i, 9.0, ColorUtils.Colors.WHITE);
      } else {
         GlStateManager.enableTexture2D();
         fontRendererIn.drawStringWithShadow(str, -i, 9.0F, ColorUtils.Colors.WHITE);
         GlStateManager.disableTexture2D();
      }

      GlStateManager.glNormal3f(0.0F, 0.0F, 0.0F);
      GlStateManager.popMatrix();
   }

   public void render1(float n) {
      RenderHelper.enableStandardItemLighting();

      for (Entity entity : mc.world.loadedEntityList) {
         if (entity instanceof EntityItem) {
            EntityItem item = (EntityItem)entity;
            GL11.glPushMatrix();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            mc.getRenderManager().renderShadow = false;
            mc.getRenderManager().renderEntityStatic(item, n, true);
            GL11.glPopMatrix();
         }
      }
   }

   public void render2(float n) {
      RenderHelper.enableStandardItemLighting();
      int r;
      int g;
      int b;
      if (this.rainbow.getValue()) {
         r = RainbowUtils.r;
         g = RainbowUtils.g;
         b = RainbowUtils.b;
      } else {
         r = this.red.getValue();
         g = this.green.getValue();
         b = this.blue.getValue();
      }

      for (Entity entity : mc.world.loadedEntityList) {
         if (entity instanceof EntityItem) {
            EntityItem item = (EntityItem)entity;
            GlStateManager.pushMatrix();
            OutlineUtils2.setColor(new Color(r, g, b));
            mc.getRenderManager().renderShadow = false;
            mc.getRenderManager().renderEntityStatic(item, n, true);
            GlStateManager.popMatrix();
         }
      }
   }

   private static enum RenderMode {
      SOLID,
      OUTLINE,
      FULL;
   }
}
