package com.elementars.eclient.module.render;

import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.EntityUtil;
import com.elementars.eclient.util.XuluTessellator;
import com.elementars.eclient.config.Value;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.RayTraceResult.Type;
import org.lwjgl.opengl.GL11;

public class EyeFinder extends Module {
   private final Value<Boolean> players = this.register(new Value<>("Players", this, true));
   private final Value<Boolean> mobs = this.register(new Value<>("Mobs", this, false));
   private final Value<Boolean> animals = this.register(new Value<>("Animals", this, false));

   public EyeFinder() {
      super("EyeFinder", "Draws line at an entity's eyes", 0, Category.RENDER, true);
   }

   @Override
   public void onWorldRender(RenderEvent event) {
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
         .forEach(this::drawLine);
   }

   private void drawLine(EntityLivingBase e) {
      RayTraceResult result = e.rayTrace(6.0, Minecraft.getMinecraft().getRenderPartialTicks());
      if (result != null) {
         Vec3d eyes = e.getPositionEyes(Minecraft.getMinecraft().getRenderPartialTicks());
         GlStateManager.enableDepth();
         GlStateManager.disableTexture2D();
         GlStateManager.disableLighting();
         double posx = eyes.x - mc.getRenderManager().renderPosX;
         double posy = eyes.y - mc.getRenderManager().renderPosY;
         double posz = eyes.z - mc.getRenderManager().renderPosZ;
         double posx2 = result.hitVec.x - mc.getRenderManager().renderPosX;
         double posy2 = result.hitVec.y - mc.getRenderManager().renderPosY;
         double posz2 = result.hitVec.z - mc.getRenderManager().renderPosZ;
         GL11.glColor4f(0.2F, 0.1F, 0.3F, 0.8F);
         GlStateManager.glLineWidth(1.5F);
         GL11.glBegin(1);
         GL11.glVertex3d(posx, posy, posz);
         GL11.glVertex3d(posx2, posy2, posz2);
         GL11.glVertex3d(posx2, posy2, posz2);
         GL11.glVertex3d(posx2, posy2, posz2);
         GL11.glEnd();
         if (result.typeOfHit == Type.BLOCK) {
            XuluTessellator.prepare(7);
            GL11.glEnable(2929);
            BlockPos b = result.getBlockPos();
            float x = b.x - 0.01F;
            float y = b.y - 0.01F;
            float z = b.z - 0.01F;
            XuluTessellator.drawBox(XuluTessellator.getBufferBuilder(), x, y, z, 1.01F, 1.01F, 1.01F, 51, 25, 73, 200, 63);
            XuluTessellator.release();
         }

         GlStateManager.enableTexture2D();
         GlStateManager.enableLighting();
      }
   }
}
