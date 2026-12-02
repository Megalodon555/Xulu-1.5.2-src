package com.elementars.eclient.module.render;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.friend.Friends;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.TargetPlayers;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.util.HashMap;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

public class Skeleton extends Module {
   private final Value<String> color = this.register(
      new Value<>("Color Mode", this, "White", new String[]{"White", "ClickGui", "Tracers", "Target", "Rainbow"})
   );
   private final Value<Boolean> friends = this.register(new Value<>("Friends", this, true));
   private final Value<Float> width = this.register(new Value<>("Width", this, 1.5F, 0.0F, 10.0F));
   private final Value<Integer> red = this.register(new Value<>("Target Red", this, 255, 0, 255));
   private final Value<Integer> green = this.register(new Value<>("Target Green", this, 0, 0, 255));
   private final Value<Integer> blue = this.register(new Value<>("TargetBlue", this, 0, 0, 255));
   private ICamera camera = new Frustum();
   private static final HashMap<EntityPlayer, float[][]> entities = new HashMap<>();

   public Skeleton() {
      super("Skeleton", "Renders player entities skeletons", 0, Category.RENDER, true);
   }

   private Vec3d getVec3(RenderEvent event, EntityPlayer e) {
      float pt = event.getPartialTicks();
      double x = e.lastTickPosX + (e.posX - e.lastTickPosX) * pt;
      double y = e.lastTickPosY + (e.posY - e.lastTickPosY) * pt;
      double z = e.lastTickPosZ + (e.posZ - e.lastTickPosZ) * pt;
      return new Vec3d(x, y, z);
   }

   private void glColor(EntityPlayer entity) {
      if (Friends.isFriend(entity.getName()) && this.friends.getValue()) {
         GlStateManager.color(0.27F, 0.7F, 0.92F, 1.0F);
      } else {
         if (this.color.getValue().equalsIgnoreCase("ClickGui")) {
            GlStateManager.color(
               ColorUtil.getClickGUIColor().getRed() / 255.0F,
               ColorUtil.getClickGUIColor().getGreen() / 255.0F,
               ColorUtil.getClickGUIColor().getBlue() / 255.0F,
               1.0F
            );
         } else if (this.color.getValue().equalsIgnoreCase("Tracers")) {
            float distance = mc.player.getDistance(entity);
            if (distance <= 32.0F) {
               GlStateManager.color(1.0F - distance / 32.0F / 2.0F, distance / 32.0F, 0.0F, 1.0F);
            } else {
               GlStateManager.color(0.0F, 0.9F, 0.0F, 1.0F);
            }
         } else if (this.color.getValue().equalsIgnoreCase("Target")) {
            if (TargetPlayers.targettedplayers.containsKey(entity.getName())) {
               GlStateManager.color(
                  this.red.getValue().intValue() / 255.0F, this.green.getValue().intValue() / 255.0F, this.blue.getValue().intValue() / 255.0F, 1.0F
               );
            } else {
               GlStateManager.color(
                  ColorUtil.getClickGUIColor().getRed() / 255.0F,
                  ColorUtil.getClickGUIColor().getGreen() / 255.0F,
                  ColorUtil.getClickGUIColor().getBlue() / 255.0F,
                  1.0F
               );
            }
         } else if (this.color.getValue().equalsIgnoreCase("Rainbow")) {
            Color c = new Color(Xulu.rgb);
            GlStateManager.color(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, c.getAlpha() / 255.0F);
         } else {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      if (mc.getRenderManager() != null && mc.getRenderManager().options != null) {
         this.startEnd(true);
         GL11.glEnable(2903);
         GL11.glDisable(2848);
         entities.keySet().removeIf(this::doesntContain);
         mc.world.playerEntities.forEach(e -> this.drawSkeleton(event, e));
         Gui.drawRect(0, 0, 0, 0, 0);
         this.startEnd(false);
      }
   }

   private void drawSkeleton(RenderEvent event, EntityPlayer e) {
      double d3 = mc.player.lastTickPosX + (mc.player.posX - mc.player.lastTickPosX) * event.getPartialTicks();
      double d4 = mc.player.lastTickPosY + (mc.player.posY - mc.player.lastTickPosY) * event.getPartialTicks();
      double d5 = mc.player.lastTickPosZ + (mc.player.posZ - mc.player.lastTickPosZ) * event.getPartialTicks();
      this.camera.setPosition(d3, d4, d5);
      float[][] entPos = entities.get(e);
      if (entPos != null
         && e.isEntityAlive()
         && this.camera.isBoundingBoxInFrustum(e.getEntityBoundingBox())
         && !e.isDead
         && e != mc.player
         && !e.isPlayerSleeping()) {
         GL11.glPushMatrix();
         GL11.glEnable(2848);
         GL11.glLineWidth(this.width.getValue());
         this.glColor(e);
         Vec3d vec = this.getVec3(event, e);
         double x = vec.x - mc.getRenderManager().renderPosX;
         double y = vec.y - mc.getRenderManager().renderPosY;
         double z = vec.z - mc.getRenderManager().renderPosZ;
         GL11.glTranslated(x, y, z);
         float xOff = e.prevRenderYawOffset + (e.renderYawOffset - e.prevRenderYawOffset) * event.getPartialTicks();
         GL11.glRotatef(-xOff, 0.0F, 1.0F, 0.0F);
         GL11.glTranslated(0.0, 0.0, e.isSneaking() ? -0.235 : 0.0);
         float yOff = e.isSneaking() ? 0.6F : 0.75F;
         GL11.glPushMatrix();
         this.glColor(e);
         GL11.glTranslated(-0.125, yOff, 0.0);
         if (entPos[3][0] != 0.0F) {
            GL11.glRotatef(entPos[3][0] * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
         }

         if (entPos[3][1] != 0.0F) {
            GL11.glRotatef(entPos[3][1] * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
         }

         if (entPos[3][2] != 0.0F) {
            GL11.glRotatef(entPos[3][2] * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
         }

         GL11.glBegin(3);
         GL11.glVertex3d(0.0, 0.0, 0.0);
         GL11.glVertex3d(0.0, -yOff, 0.0);
         GL11.glEnd();
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         this.glColor(e);
         GL11.glTranslated(0.125, yOff, 0.0);
         if (entPos[4][0] != 0.0F) {
            GL11.glRotatef(entPos[4][0] * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
         }

         if (entPos[4][1] != 0.0F) {
            GL11.glRotatef(entPos[4][1] * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
         }

         if (entPos[4][2] != 0.0F) {
            GL11.glRotatef(entPos[4][2] * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
         }

         GL11.glBegin(3);
         GL11.glVertex3d(0.0, 0.0, 0.0);
         GL11.glVertex3d(0.0, -yOff, 0.0);
         GL11.glEnd();
         GL11.glPopMatrix();
         GL11.glTranslated(0.0, 0.0, e.isSneaking() ? 0.25 : 0.0);
         GL11.glPushMatrix();
         this.glColor(e);
         GL11.glTranslated(0.0, e.isSneaking() ? -0.05 : 0.0, e.isSneaking() ? -0.01725 : 0.0);
         GL11.glPushMatrix();
         this.glColor(e);
         GL11.glTranslated(-0.375, yOff + 0.55, 0.0);
         if (entPos[1][0] != 0.0F) {
            GL11.glRotatef(entPos[1][0] * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
         }

         if (entPos[1][1] != 0.0F) {
            GL11.glRotatef(entPos[1][1] * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
         }

         if (entPos[1][2] != 0.0F) {
            GL11.glRotatef(-entPos[1][2] * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
         }

         GL11.glBegin(3);
         GL11.glVertex3d(0.0, 0.0, 0.0);
         GL11.glVertex3d(0.0, -0.5, 0.0);
         GL11.glEnd();
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.375, yOff + 0.55, 0.0);
         if (entPos[2][0] != 0.0F) {
            GL11.glRotatef(entPos[2][0] * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
         }

         if (entPos[2][1] != 0.0F) {
            GL11.glRotatef(entPos[2][1] * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
         }

         if (entPos[2][2] != 0.0F) {
            GL11.glRotatef(-entPos[2][2] * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
         }

         GL11.glBegin(3);
         GL11.glVertex3d(0.0, 0.0, 0.0);
         GL11.glVertex3d(0.0, -0.5, 0.0);
         GL11.glEnd();
         GL11.glPopMatrix();
         GL11.glRotatef(xOff - e.rotationYawHead, 0.0F, 1.0F, 0.0F);
         GL11.glPushMatrix();
         this.glColor(e);
         GL11.glTranslated(0.0, yOff + 0.55, 0.0);
         if (entPos[0][0] != 0.0F) {
            GL11.glRotatef(entPos[0][0] * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
         }

         GL11.glBegin(3);
         GL11.glVertex3d(0.0, 0.0, 0.0);
         GL11.glVertex3d(0.0, 0.3, 0.0);
         GL11.glEnd();
         GL11.glPopMatrix();
         GL11.glPopMatrix();
         GL11.glRotatef(e.isSneaking() ? 25.0F : 0.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslated(0.0, e.isSneaking() ? -0.16175 : 0.0, e.isSneaking() ? -0.48025 : 0.0);
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, yOff, 0.0);
         GL11.glBegin(3);
         GL11.glVertex3d(-0.125, 0.0, 0.0);
         GL11.glVertex3d(0.125, 0.0, 0.0);
         GL11.glEnd();
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         this.glColor(e);
         GL11.glTranslated(0.0, yOff, 0.0);
         GL11.glBegin(3);
         GL11.glVertex3d(0.0, 0.0, 0.0);
         GL11.glVertex3d(0.0, 0.55, 0.0);
         GL11.glEnd();
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, yOff + 0.55, 0.0);
         GL11.glBegin(3);
         GL11.glVertex3d(-0.375, 0.0, 0.0);
         GL11.glVertex3d(0.375, 0.0, 0.0);
         GL11.glEnd();
         GL11.glPopMatrix();
         GL11.glPopMatrix();
      }
   }

   private void startEnd(boolean revert) {
      if (revert) {
         GlStateManager.pushMatrix();
         GlStateManager.enableBlend();
         GL11.glEnable(2848);
         GlStateManager.disableDepth();
         GlStateManager.disableTexture2D();
         GL11.glHint(3154, 4354);
      } else {
         GlStateManager.disableBlend();
         GlStateManager.enableTexture2D();
         GL11.glDisable(2848);
         GlStateManager.enableDepth();
         GlStateManager.popMatrix();
      }

      GlStateManager.depthMask(!revert);
   }

   public static void addEntity(EntityPlayer e, ModelPlayer model) {
      entities.put(
         e,
         new float[][]{
            {model.bipedHead.rotateAngleX, model.bipedHead.rotateAngleY, model.bipedHead.rotateAngleZ},
            {model.bipedRightArm.rotateAngleX, model.bipedRightArm.rotateAngleY, model.bipedRightArm.rotateAngleZ},
            {model.bipedLeftLeg.rotateAngleX, model.bipedLeftLeg.rotateAngleY, model.bipedLeftLeg.rotateAngleZ},
            {model.bipedRightLeg.rotateAngleX, model.bipedRightLeg.rotateAngleY, model.bipedRightLeg.rotateAngleZ},
            {model.bipedLeftLeg.rotateAngleX, model.bipedLeftLeg.rotateAngleY, model.bipedLeftLeg.rotateAngleZ}
         }
      );
   }

   private boolean doesntContain(EntityPlayer var0) {
      return !mc.world.playerEntities.contains(var0);
   }
}
