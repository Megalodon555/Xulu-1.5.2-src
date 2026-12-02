package com.elementars.eclient.util;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;

public class OutlineUtils2 {
   public static void VZWQ(float width) {
      MqiP();
      GL11.glPushAttrib(1048575);
      GL11.glDisable(3008);
      GL11.glDisable(3553);
      GL11.glDisable(2896);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glLineWidth(width);
      GL11.glEnable(2848);
      GL11.glEnable(2960);
      GL11.glClear(1024);
      GL11.glClearStencil(15);
      GL11.glStencilFunc(512, 1, 15);
      GL11.glStencilOp(7681, 7681, 7681);
      GL11.glPolygonMode(1032, 6913);
   }

   public static void JLYv() {
      GL11.glStencilFunc(512, 0, 15);
      GL11.glStencilOp(7681, 7681, 7681);
      GL11.glPolygonMode(1032, 6914);
   }

   public static void feKn() {
      GL11.glStencilFunc(514, 1, 15);
      GL11.glStencilOp(7680, 7680, 7680);
      GL11.glPolygonMode(1032, 6913);
   }

   public static void mptE(EntityLivingBase entityLivingBase) {
      GL11.glDepthMask(false);
      GL11.glDisable(2929);
      GL11.glEnable(10754);
      GL11.glPolygonOffset(1.0F, -2000000.0F);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
   }

   public static void SnYv(Boolean b, Boolean b2, Boolean b3) {
      if (b && !b2 && !b3) {
         GL11.glColor3f(145.0F, 0.0F, 255.0F);
      } else if (!b && b2 && !b3) {
         GL11.glColor3f(255.0F, 0.0F, 0.0F);
      } else if (!b && !b2 && b3) {
         GL11.glColor3f(1.0F, 0.7F, 0.0F);
      }

      GL11.glDepthMask(false);
      GL11.glDisable(2929);
      GL11.glEnable(10754);
      GL11.glPolygonOffset(1.0F, -2000000.0F);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
   }

   public static void jdrH(EntityLivingBase entityLivingBase) {
      if (entityLivingBase.isInvisible()) {
      }

      if (!entityLivingBase.isPlayerSleeping() && !entityLivingBase.isSneaking() && !entityLivingBase.isInvisible()) {
         GL11.glColor3f(1.0F, 0.0F, 0.0F);
      }

      if (entityLivingBase.isSneaking() && !entityLivingBase.isInvisible()) {
         GL11.glColor3f(0.0F, 0.0F, 1.0F);
      } else {
         GL11.glColor3f(255.0F, 137.0F, 0.0F);
      }
   }

   public static void VdOT() {
      GL11.glPolygonOffset(1.0F, 2000000.0F);
      GL11.glDisable(10754);
      GL11.glEnable(2929);
      GL11.glDepthMask(true);
      GL11.glDisable(2960);
      GL11.glDisable(2848);
      GL11.glHint(3154, 4352);
      GL11.glEnable(3042);
      GL11.glEnable(2896);
      GL11.glEnable(3553);
      GL11.glEnable(3008);
      GL11.glPopAttrib();
   }

   public static void zTaX(Color color) {
      GL11.glColor4d(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
   }

   public static void setColor(Color c) {
      GL11.glColor3f(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F);
   }

   public static void MqiP() {
      Framebuffer framebuffer = Minecraft.getMinecraft().getFramebuffer();
      if (framebuffer != null && framebuffer.depthBuffer > -1) {
         Cvvp(framebuffer);
         framebuffer.depthBuffer = -1;
      }
   }

   public static void Cvvp(Framebuffer framebuffer) {
      EXTFramebufferObject.glDeleteRenderbuffersEXT(framebuffer.depthBuffer);
      int glGenRenderbuffersEXT = EXTFramebufferObject.glGenRenderbuffersEXT();
      EXTFramebufferObject.glBindRenderbufferEXT(36161, glGenRenderbuffersEXT);
      EXTFramebufferObject.glRenderbufferStorageEXT(36161, 34041, Minecraft.getMinecraft().displayWidth, Minecraft.getMinecraft().displayHeight);
      EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36128, 36161, glGenRenderbuffersEXT);
      EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36096, 36161, glGenRenderbuffersEXT);
   }
}
