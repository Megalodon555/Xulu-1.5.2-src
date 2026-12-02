package com.elementars.eclient.module.render;

import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.EntityUtil;
import com.elementars.eclient.util.Wrapper;
import com.elementars.eclient.config.Value;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

public class ESP extends Module {
   private final Value<Boolean> players = this.register(new Value<>("Players", this, true));
   private final Value<Boolean> animals = this.register(new Value<>("Animals", this, false));
   private final Value<Boolean> mobs = this.register(new Value<>("Mobs", this, false));

   public ESP() {
      super("ESP", "Highlights entities", 0, Category.RENDER, true);
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      if (Wrapper.getMinecraft().getRenderManager().options != null) {
         boolean isThirdPersonFrontal = Wrapper.getMinecraft().getRenderManager().options.thirdPersonView == 2;
         float viewerYaw = Wrapper.getMinecraft().getRenderManager().playerViewY;
         mc.world
            .loadedEntityList
            .stream()
            .filter(EntityUtil::isLiving)
            .filter(entity -> mc.player != entity)
            .map(entity -> (EntityLivingBase)entity)
            .filter(entityLivingBase -> !entityLivingBase.isDead)
            .filter(
               entity -> this.players.getValue() && entity instanceof EntityPlayer
                  || EntityUtil.isPassive(entity) ? this.animals.getValue() : this.mobs.getValue()
            )
            .forEach(
               e -> {
                  GlStateManager.pushMatrix();
                  Vec3d pos = EntityUtil.getInterpolatedPos(e, event.getPartialTicks());
                  GlStateManager.translate(
                     pos.x - mc.getRenderManager().renderPosX, pos.y - mc.getRenderManager().renderPosY, pos.z - mc.getRenderManager().renderPosZ
                  );
                  GlStateManager.glNormal3f(0.0F, 1.0F, 0.0F);
                  GlStateManager.rotate(-viewerYaw, 0.0F, 1.0F, 0.0F);
                  GlStateManager.rotate(isThirdPersonFrontal ? -1 : 1, 1.0F, 0.0F, 0.0F);
                  GlStateManager.disableLighting();
                  GlStateManager.depthMask(false);
                  GlStateManager.disableDepth();
                  GlStateManager.enableBlend();
                  GlStateManager.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
                  if (e instanceof EntityPlayer) {
                     GL11.glColor3f(1.0F, 1.0F, 1.0F);
                  } else if (EntityUtil.isPassive(e)) {
                     GL11.glColor3f(0.11F, 0.9F, 0.11F);
                  } else {
                     GL11.glColor3f(0.9F, 0.1F, 0.1F);
                  }

                  GlStateManager.disableTexture2D();
                  GL11.glLineWidth(2.0F);
                  GL11.glEnable(2848);
                  GL11.glBegin(2);
                  GL11.glVertex2d(-e.width / 2.0F, 0.0);
                  GL11.glVertex2d(-e.width / 2.0F, e.height);
                  GL11.glVertex2d(e.width / 2.0F, e.height);
                  GL11.glVertex2d(e.width / 2.0F, 0.0);
                  GL11.glEnd();
                  GlStateManager.popMatrix();
               }
            );
         GlStateManager.enableDepth();
         GlStateManager.depthMask(true);
         GlStateManager.disableTexture2D();
         GlStateManager.enableBlend();
         GlStateManager.disableAlpha();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.shadeModel(7425);
         GlStateManager.disableDepth();
         GlStateManager.enableCull();
         GlStateManager.glLineWidth(1.0F);
         GL11.glColor3f(1.0F, 1.0F, 1.0F);
      }
   }
}
