package com.elementars.eclient.util;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.opengl.GL11;

public class XuluTessellator extends Tessellator {
   public static XuluTessellator INSTANCE = new XuluTessellator();

   public XuluTessellator() {
      super(2097152);
   }

   public static void prepare(int mode) {
      prepareGL();
      begin(mode);
   }

   public static void prepareGL() {
      GL11.glBlendFunc(770, 771);
      GlStateManager.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
      GlStateManager.glLineWidth(1.5F);
      GlStateManager.disableTexture2D();
      GlStateManager.depthMask(false);
      GlStateManager.enableBlend();
      GlStateManager.disableDepth();
      GlStateManager.disableLighting();
      GlStateManager.disableCull();
      GlStateManager.enableAlpha();
      GlStateManager.color(1.0F, 1.0F, 1.0F);
   }

   public static void begin(int mode) {
      INSTANCE.getBuffer().begin(mode, DefaultVertexFormats.POSITION_COLOR);
   }

   public static void release() {
      render();
      releaseGL();
   }

   public static void render() {
      INSTANCE.draw();
   }

   public static void releaseGL() {
      GlStateManager.enableCull();
      GlStateManager.depthMask(true);
      GlStateManager.enableTexture2D();
      GlStateManager.enableBlend();
      GlStateManager.enableDepth();
   }

   public static void drawRectDouble(double left, double top, double right, double bottom, int color) {
      if (left < right) {
         double i = left;
         left = right;
         right = i;
      }

      if (top < bottom) {
         double j = top;
         top = bottom;
         bottom = j;
      }

      float f3 = (color >> 24 & 0xFF) / 255.0F;
      float f = (color >> 16 & 0xFF) / 255.0F;
      float f1 = (color >> 8 & 0xFF) / 255.0F;
      float f2 = (color & 0xFF) / 255.0F;
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferbuilder = tessellator.getBuffer();
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
      GlStateManager.color(f, f1, f2, f3);
      bufferbuilder.begin(7, DefaultVertexFormats.POSITION);
      bufferbuilder.pos(left, bottom, 0.0).endVertex();
      bufferbuilder.pos(right, bottom, 0.0).endVertex();
      bufferbuilder.pos(right, top, 0.0).endVertex();
      bufferbuilder.pos(left, top, 0.0).endVertex();
      tessellator.draw();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
   }

   public static void drawRectGradient(double left, double top, double right, double bottom, int color, int color2) {
      if (left < right) {
         double i = left;
         left = right;
         right = i;
      }

      if (top < bottom) {
         double j = top;
         top = bottom;
         bottom = j;
      }

      float f3 = (color >> 24 & 0xFF) / 255.0F;
      float f = (color >> 16 & 0xFF) / 255.0F;
      float f1 = (color >> 8 & 0xFF) / 255.0F;
      float f2 = (color & 0xFF) / 255.0F;
      float a = (color2 >> 24 & 0xFF) / 255.0F;
      float r = (color2 >> 16 & 0xFF) / 255.0F;
      float g = (color2 >> 8 & 0xFF) / 255.0F;
      float b = (color2 & 0xFF) / 255.0F;
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferbuilder = tessellator.getBuffer();
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
      GlStateManager.pushMatrix();
      GlStateManager.color(f, f1, f2, f3);
      bufferbuilder.begin(7, DefaultVertexFormats.POSITION);
      bufferbuilder.pos(left, bottom, 0.0).endVertex();
      bufferbuilder.pos(right, bottom, 0.0).endVertex();
      bufferbuilder.pos(right, top, 0.0).endVertex();
      bufferbuilder.pos(left, top, 0.0).endVertex();
      tessellator.draw();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
      GlStateManager.popMatrix();
      GL11.glShadeModel(7424);
   }

   public static void drawOutlineLine(double left, double top, double right, double bottom, float width, int color) {
      GlStateManager.pushMatrix();
      GlStateManager.enableBlend();
      GlStateManager.disableDepth();
      GlStateManager.tryBlendFuncSeparate(770, 771, 0, 1);
      GlStateManager.disableTexture2D();
      GlStateManager.depthMask(false);
      GL11.glEnable(2848);
      GL11.glHint(3154, 4354);
      GL11.glLineWidth(width);
      if (left < right) {
         double i = left;
         left = right;
         right = i;
      }

      if (top < bottom) {
         double j = top;
         top = bottom;
         bottom = j;
      }

      float a = (color >> 24 & 0xFF) / 255.0F;
      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferbuilder = tessellator.getBuffer();
      bufferbuilder.begin(3, DefaultVertexFormats.POSITION_COLOR);
      bufferbuilder.pos(left, bottom, 0.0).color(r, g, b, a).endVertex();
      bufferbuilder.pos(right, bottom, 0.0).color(r, g, b, a).endVertex();
      bufferbuilder.pos(right, top, 0.0).color(r, g, b, a).endVertex();
      bufferbuilder.pos(left, top, 0.0).color(r, g, b, a).endVertex();
      bufferbuilder.pos(left, bottom, 0.0).color(r, g, b, a).endVertex();
      tessellator.draw();
      GL11.glDisable(2848);
      GlStateManager.depthMask(true);
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
      GlStateManager.popMatrix();
   }

   public static void drawRectOutline(double left, double top, double right, double bottom, double width, int color) {
      drawRectOutline(left - width, top - width, right + width, bottom + width, left, top, right, bottom, color);
   }

   public static void drawRectOutline(double left, double top, double right, double bottom, double left2, double top2, double right2, double bottom2, int color) {
      drawRectDouble(left, top, right, top2, color);
      drawRectDouble(right2, top2, right, bottom, color);
      drawRectDouble(left, bottom2, right2, bottom, color);
      drawRectDouble(left, top2, left2, bottom2, color);
   }

   public static void drawBox(BlockPos blockPos, int argb, int sides) {
      int a = argb >>> 24 & 0xFF;
      int r = argb >>> 16 & 0xFF;
      int g = argb >>> 8 & 0xFF;
      int b = argb & 0xFF;
      drawBox(blockPos, r, g, b, a, sides);
   }

   public static void drawBox(float x, float y, float z, int argb, int sides) {
      int a = argb >>> 24 & 0xFF;
      int r = argb >>> 16 & 0xFF;
      int g = argb >>> 8 & 0xFF;
      int b = argb & 0xFF;
      drawBox(INSTANCE.getBuffer(), x, y, z, 1.0F, 1.0F, 1.0F, r, g, b, a, sides);
   }

   public static void drawBox(BlockPos blockPos, int r, int g, int b, int a, int sides) {
      drawBox(INSTANCE.getBuffer(), blockPos.x, blockPos.y, blockPos.z, 1.0F, 1.0F, 1.0F, r, g, b, a, sides);
   }

   public static BufferBuilder getBufferBuilder() {
      return INSTANCE.getBuffer();
   }

   public static void drawBox(BufferBuilder buffer, float x, float y, float z, float w, float h, float d, int r, int g, int b, int a, int sides) {
      if ((sides & 1) != 0) {
         buffer.pos(x + w, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z).color(r, g, b, a).endVertex();
      }

      if ((sides & 2) != 0) {
         buffer.pos(x + w, y + h, z).color(r, g, b, a).endVertex();
         buffer.pos(x, y + h, z).color(r, g, b, a).endVertex();
         buffer.pos(x, y + h, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y + h, z + d).color(r, g, b, a).endVertex();
      }

      if ((sides & 4) != 0) {
         buffer.pos(x + w, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x, y + h, z).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y + h, z).color(r, g, b, a).endVertex();
      }

      if ((sides & 8) != 0) {
         buffer.pos(x, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y + h, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x, y + h, z + d).color(r, g, b, a).endVertex();
      }

      if ((sides & 16) != 0) {
         buffer.pos(x, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x, y + h, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x, y + h, z).color(r, g, b, a).endVertex();
      }

      if ((sides & 32) != 0) {
         buffer.pos(x + w, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y + h, z).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y + h, z + d).color(r, g, b, a).endVertex();
      }
   }

   public static void drawFace(BlockPos blockPos, int argb, int sides) {
      int a = argb >>> 24 & 0xFF;
      int r = argb >>> 16 & 0xFF;
      int g = argb >>> 8 & 0xFF;
      int b = argb & 0xFF;
      drawFace(blockPos, r, g, b, a, sides);
   }

   public static void drawFace(BlockPos blockPos, int r, int g, int b, int a, int sides) {
      drawFace(INSTANCE.getBuffer(), blockPos.x, blockPos.y, blockPos.z, 1.0F, 1.0F, 1.0F, r, g, b, a, sides);
   }

   public static void drawFace(BufferBuilder buffer, float x, float y, float z, float w, float h, float d, int r, int g, int b, int a, int sides) {
      if ((sides & 1) != 0) {
         buffer.pos(x + w, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z).color(r, g, b, a).endVertex();
      }
   }

   public static void drawFaceOutline(BlockPos blockPos, int r, int g, int b, int a, int sides) {
      drawFaceOutline(INSTANCE.getBuffer(), blockPos.x, blockPos.y, blockPos.z, 1.0F, 1.0F, 1.0F, r, g, b, a, sides);
   }

   public static void drawFaceOutline(BufferBuilder buffer, float x, float y, float z, float w, float h, float d, int r, int g, int b, int a, int sides) {
      if ((sides & 1) != 0) {
         buffer.pos(x + w, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y, z + 0.02).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z + 0.02).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x + 0.02, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x + 0.02, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y, z + d - 0.02).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z + d - 0.02).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x + w - 0.02, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x + w - 0.02, y, z).color(r, g, b, a).endVertex();
      }
   }

   public static void drawBoxOutline(BlockPos blockPos, int argb, int sides) {
      int a = argb >>> 24 & 0xFF;
      int r = argb >>> 16 & 0xFF;
      int g = argb >>> 8 & 0xFF;
      int b = argb & 0xFF;
      drawBoxOutline(blockPos, r, g, b, a, sides);
   }

   public static void drawBoxOutline(float x, float y, float z, int argb, int sides) {
      int a = argb >>> 24 & 0xFF;
      int r = argb >>> 16 & 0xFF;
      int g = argb >>> 8 & 0xFF;
      int b = argb & 0xFF;
      drawBoxOutline(INSTANCE.getBuffer(), x, y, z, 1.0F, 1.0F, 1.0F, r, g, b, a, sides);
   }

   public static void drawBoxOutline(BlockPos blockPos, int r, int g, int b, int a, int sides) {
      drawBoxOutline(INSTANCE.getBuffer(), blockPos.x, blockPos.y, blockPos.z, 1.0F, 1.0F, 1.0F, r, g, b, a, sides);
   }

   public static void drawBoxOutline(BufferBuilder buffer, float x, float y, float z, float w, float h, float d, int r, int g, int b, int a, int sides) {
      if ((sides & 1) != 0) {
         buffer.pos(x + w, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y, z + 0.02).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z + 0.02).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x + 0.02, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x + 0.02, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y, z + d - 0.02).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z + d - 0.02).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x + w - 0.02, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x + w - 0.02, y, z).color(r, g, b, a).endVertex();
      }
   }

   public static void drawLines(BlockPos blockPos, int argb, int sides) {
      int a = argb >>> 24 & 0xFF;
      int r = argb >>> 16 & 0xFF;
      int g = argb >>> 8 & 0xFF;
      int b = argb & 0xFF;
      drawLines(blockPos, r, g, b, a, sides);
   }

   public static void drawLines(BlockPos blockPos, int r, int g, int b, int a, int sides) {
      drawLines(INSTANCE.getBuffer(), blockPos.x, blockPos.y, blockPos.z, 1.0F, 1.0F, 1.0F, r, g, b, a, sides);
   }

   public static void drawLines(BufferBuilder buffer, float x, float y, float z, float w, float h, float d, int r, int g, int b, int a, int sides) {
      if ((sides & 17) != 0) {
         buffer.pos(x, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x, y, z + d).color(r, g, b, a).endVertex();
      }

      if ((sides & 18) != 0) {
         buffer.pos(x, y + h, z).color(r, g, b, a).endVertex();
         buffer.pos(x, y + h, z + d).color(r, g, b, a).endVertex();
      }

      if ((sides & 33) != 0) {
         buffer.pos(x + w, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y, z + d).color(r, g, b, a).endVertex();
      }

      if ((sides & 34) != 0) {
         buffer.pos(x + w, y + h, z).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y + h, z + d).color(r, g, b, a).endVertex();
      }

      if ((sides & 5) != 0) {
         buffer.pos(x, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y, z).color(r, g, b, a).endVertex();
      }

      if ((sides & 6) != 0) {
         buffer.pos(x, y + h, z).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y + h, z).color(r, g, b, a).endVertex();
      }

      if ((sides & 9) != 0) {
         buffer.pos(x, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y, z + d).color(r, g, b, a).endVertex();
      }

      if ((sides & 10) != 0) {
         buffer.pos(x, y + h, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y + h, z + d).color(r, g, b, a).endVertex();
      }

      if ((sides & 20) != 0) {
         buffer.pos(x, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x, y + h, z).color(r, g, b, a).endVertex();
      }

      if ((sides & 36) != 0) {
         buffer.pos(x + w, y, z).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y + h, z).color(r, g, b, a).endVertex();
      }

      if ((sides & 24) != 0) {
         buffer.pos(x, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x, y + h, z + d).color(r, g, b, a).endVertex();
      }

      if ((sides & 40) != 0) {
         buffer.pos(x + w, y, z + d).color(r, g, b, a).endVertex();
         buffer.pos(x + w, y + h, z + d).color(r, g, b, a).endVertex();
      }
   }

   public static void drawBox2(AxisAlignedBB bb, int argb, int sides) {
      int a = argb >>> 24 & 0xFF;
      int r = argb >>> 16 & 0xFF;
      int g = argb >>> 8 & 0xFF;
      int b = argb & 0xFF;
      drawBox2(bb, r, g, b, a, sides);
   }

   public static void drawBox2(AxisAlignedBB bb, int r, int g, int b, int a, int sides) {
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferBuilder = tessellator.getBuffer();
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_COLOR);
      if ((sides & 1) != 0) {
         bufferBuilder.pos(bb.maxX, bb.minY, bb.minZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.maxX, bb.minY, bb.maxZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.minX, bb.minY, bb.maxZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.minX, bb.minY, bb.minZ).color(r, g, b, a).endVertex();
      }

      if ((sides & 2) != 0) {
         bufferBuilder.pos(bb.maxX, bb.maxY, bb.minZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.minX, bb.maxY, bb.minZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.minX, bb.maxY, bb.maxZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.maxX, bb.maxY, bb.maxZ).color(r, g, b, a).endVertex();
      }

      if ((sides & 4) != 0) {
         bufferBuilder.pos(bb.maxX, bb.minY, bb.minZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.minX, bb.minY, bb.minZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.minX, bb.maxY, bb.minZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.maxX, bb.maxY, bb.minZ).color(r, g, b, a).endVertex();
      }

      if ((sides & 8) != 0) {
         bufferBuilder.pos(bb.minX, bb.minY, bb.maxZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.maxX, bb.minY, bb.maxZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.maxX, bb.maxY, bb.maxZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.minX, bb.maxY, bb.maxZ).color(r, g, b, a).endVertex();
      }

      if ((sides & 16) != 0) {
         bufferBuilder.pos(bb.minX, bb.minY, bb.minZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.minX, bb.minY, bb.maxZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.minX, bb.maxY, bb.maxZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.minX, bb.maxY, bb.minZ).color(r, g, b, a).endVertex();
      }

      if ((sides & 32) != 0) {
         bufferBuilder.pos(bb.maxX, bb.minY, bb.maxZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.maxX, bb.minY, bb.minZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.maxX, bb.maxY, bb.minZ).color(r, g, b, a).endVertex();
         bufferBuilder.pos(bb.maxX, bb.maxY, bb.maxZ).color(r, g, b, a).endVertex();
      }

      tessellator.draw();
   }

   public static void drawFullBox2(AxisAlignedBB bb, BlockPos blockPos, float width, int argb) {
      int a = argb >>> 24 & 0xFF;
      int r = argb >>> 16 & 0xFF;
      int g = argb >>> 8 & 0xFF;
      int b = argb & 0xFF;
      drawFullBox2(bb, blockPos, width, r, g, b, a, 255);
   }

   public static void drawFullBox2(AxisAlignedBB bb, BlockPos blockPos, float width, int argb, int alpha2) {
      int a = argb >>> 24 & 0xFF;
      int r = argb >>> 16 & 0xFF;
      int g = argb >>> 8 & 0xFF;
      int b = argb & 0xFF;
      drawFullBox2(bb, blockPos, width, r, g, b, a, alpha2);
   }

   public static void drawFullBox2(AxisAlignedBB bb, BlockPos blockPos, float width, int red, int green, int blue, int alpha, int alpha2) {
      prepare(7);
      drawBox2(bb, red, green, blue, alpha, 63);
      release();
      drawBoundingBox(bb, width, red, green, blue, alpha2);
   }

   public static void drawFullBox(AxisAlignedBB bb, BlockPos blockPos, float width, int argb, int alpha2) {
      int a = argb >>> 24 & 0xFF;
      int r = argb >>> 16 & 0xFF;
      int g = argb >>> 8 & 0xFF;
      int b = argb & 0xFF;
      drawFullBox(bb, blockPos, width, r, g, b, a, alpha2);
   }

   public static void drawFullBox(AxisAlignedBB bb, BlockPos blockPos, float width, int red, int green, int blue, int alpha, int alpha2) {
      prepare(7);
      drawBox(blockPos, red, green, blue, alpha, 63);
      release();
      drawBoundingBox(bb, width, red, green, blue, alpha2);
   }

   public static void drawFullBoxAA(AxisAlignedBB bb, float width, int argb, int alpha2) {
      int a = argb >>> 24 & 0xFF;
      int r = argb >>> 16 & 0xFF;
      int g = argb >>> 8 & 0xFF;
      int b = argb & 0xFF;
      drawFullBoxAA(bb, width, r, g, b, a, alpha2);
   }

   public static void drawFullBoxAA(AxisAlignedBB bb, float width, int red, int green, int blue, int alpha, int alpha2) {
      drawBox2(bb, red, green, blue, alpha, 63);
      drawBoundingBox(bb, width, red, green, blue, alpha2);
   }

   public static void drawFullFace(AxisAlignedBB bb, BlockPos blockPos, float width, int argb, int alpha2) {
      int a = argb >>> 24 & 0xFF;
      int r = argb >>> 16 & 0xFF;
      int g = argb >>> 8 & 0xFF;
      int b = argb & 0xFF;
      drawFullFace(bb, blockPos, width, r, g, b, a, alpha2);
   }

   public static void drawFullFace(AxisAlignedBB bb, BlockPos blockPos, float width, int red, int green, int blue, int alpha, int alpha2) {
      prepare(7);
      drawFace(blockPos, red, green, blue, alpha, 63);
      release();
      drawBoundingBoxFace(bb, width, red, green, blue, alpha2);
   }

   public static void drawBoundingBox(AxisAlignedBB bb, float width, int argb) {
      int a = argb >>> 24 & 0xFF;
      int r = argb >>> 16 & 0xFF;
      int g = argb >>> 8 & 0xFF;
      int b = argb & 0xFF;
      drawBoundingBox(bb, width, r, g, b, a);
   }

   public static void drawBoundingBox(AxisAlignedBB bb, float width, int red, int green, int blue, int alpha) {
      GlStateManager.pushMatrix();
      GlStateManager.enableBlend();
      GlStateManager.disableDepth();
      GlStateManager.tryBlendFuncSeparate(770, 771, 0, 1);
      GlStateManager.disableTexture2D();
      GlStateManager.depthMask(false);
      GL11.glEnable(2848);
      GL11.glHint(3154, 4354);
      GL11.glLineWidth(width);
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferbuilder = tessellator.getBuffer();
      bufferbuilder.begin(3, DefaultVertexFormats.POSITION_COLOR);
      bufferbuilder.pos(bb.minX, bb.minY, bb.minZ).color(red, green, blue, alpha).endVertex();
      bufferbuilder.pos(bb.maxX, bb.minY, bb.minZ).color(red, green, blue, alpha).endVertex();
      bufferbuilder.pos(bb.maxX, bb.minY, bb.maxZ).color(red, green, blue, alpha).endVertex();
      bufferbuilder.pos(bb.minX, bb.minY, bb.maxZ).color(red, green, blue, alpha).endVertex();
      bufferbuilder.pos(bb.minX, bb.minY, bb.minZ).color(red, green, blue, alpha).endVertex();
      bufferbuilder.pos(bb.minX, bb.maxY, bb.minZ).color(red, green, blue, alpha).endVertex();
      bufferbuilder.pos(bb.maxX, bb.maxY, bb.minZ).color(red, green, blue, alpha).endVertex();
      bufferbuilder.pos(bb.maxX, bb.minY, bb.minZ).color(red, green, blue, alpha).endVertex();
      tessellator.draw();
      bufferbuilder.begin(3, DefaultVertexFormats.POSITION_COLOR);
      bufferbuilder.pos(bb.minX, bb.maxY, bb.minZ).color(red, green, blue, alpha).endVertex();
      bufferbuilder.pos(bb.minX, bb.maxY, bb.maxZ).color(red, green, blue, alpha).endVertex();
      bufferbuilder.pos(bb.minX, bb.minY, bb.maxZ).color(red, green, blue, alpha).endVertex();
      tessellator.draw();
      bufferbuilder.begin(3, DefaultVertexFormats.POSITION_COLOR);
      bufferbuilder.pos(bb.minX, bb.maxY, bb.maxZ).color(red, green, blue, alpha).endVertex();
      bufferbuilder.pos(bb.maxX, bb.maxY, bb.maxZ).color(red, green, blue, alpha).endVertex();
      bufferbuilder.pos(bb.maxX, bb.minY, bb.maxZ).color(red, green, blue, alpha).endVertex();
      tessellator.draw();
      bufferbuilder.begin(3, DefaultVertexFormats.POSITION_COLOR);
      bufferbuilder.pos(bb.maxX, bb.maxY, bb.maxZ).color(red, green, blue, alpha).endVertex();
      bufferbuilder.pos(bb.maxX, bb.maxY, bb.minZ).color(red, green, blue, alpha).endVertex();
      tessellator.draw();
      GL11.glDisable(2848);
      GlStateManager.depthMask(true);
      GlStateManager.enableDepth();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
      GlStateManager.popMatrix();
   }

   public static void drawIndicator(AxisAlignedBB bb, int argb, int sides) {
      int a = argb >>> 24 & 0xFF;
      int r = argb >>> 16 & 0xFF;
      int g = argb >>> 8 & 0xFF;
      int b = argb & 0xFF;
      drawIndicator(bb, r, g, b, a, sides);
   }

   public static void drawIndicator(AxisAlignedBB bb, int r, int g, int b, int a, int sides) {
      GlStateManager.pushMatrix();
      GlStateManager.enableBlend();
      GlStateManager.disableDepth();
      GlStateManager.tryBlendFuncSeparate(770, 771, 0, 1);
      GlStateManager.disableTexture2D();
      GlStateManager.depthMask(false);
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferbuilder = tessellator.getBuffer();
      bufferbuilder.begin(7, DefaultVertexFormats.POSITION_COLOR);
      if ((sides & 1) != 0) {
         bufferbuilder.pos(bb.maxX, bb.minY, bb.minZ).color(r, g, b, a).endVertex();
         bufferbuilder.pos(bb.maxX, bb.minY, bb.maxZ).color(r, g, b, a).endVertex();
         bufferbuilder.pos(bb.minX, bb.minY, bb.maxZ).color(r, g, b, a).endVertex();
         bufferbuilder.pos(bb.minX, bb.minY, bb.minZ).color(r, g, b, a).endVertex();
      }

      if ((sides & 4) != 0) {
         bufferbuilder.pos(bb.maxX, bb.minY, bb.minZ).color(r, g, b, a).endVertex();
         bufferbuilder.pos(bb.minX, bb.minY, bb.minZ).color(r, g, b, a).endVertex();
         bufferbuilder.pos(bb.minX, bb.maxY, bb.minZ).color(r, g, b, 0).endVertex();
         bufferbuilder.pos(bb.maxX, bb.maxY, bb.minZ).color(r, g, b, 0).endVertex();
      }

      if ((sides & 8) != 0) {
         bufferbuilder.pos(bb.minX, bb.minY, bb.maxZ).color(r, g, b, a).endVertex();
         bufferbuilder.pos(bb.maxX, bb.minY, bb.maxZ).color(r, g, b, a).endVertex();
         bufferbuilder.pos(bb.maxX, bb.maxY, bb.maxZ).color(r, g, b, 0).endVertex();
         bufferbuilder.pos(bb.minX, bb.maxY, bb.maxZ).color(r, g, b, 0).endVertex();
      }

      if ((sides & 16) != 0) {
         bufferbuilder.pos(bb.minX, bb.minY, bb.minZ).color(r, g, b, a).endVertex();
         bufferbuilder.pos(bb.minX, bb.minY, bb.maxZ).color(r, g, b, a).endVertex();
         bufferbuilder.pos(bb.minX, bb.maxY, bb.maxZ).color(r, g, b, 0).endVertex();
         bufferbuilder.pos(bb.minX, bb.maxY, bb.minZ).color(r, g, b, 0).endVertex();
      }

      if ((sides & 32) != 0) {
         bufferbuilder.pos(bb.maxX, bb.minY, bb.maxZ).color(r, g, b, a).endVertex();
         bufferbuilder.pos(bb.maxX, bb.minY, bb.minZ).color(r, g, b, a).endVertex();
         bufferbuilder.pos(bb.maxX, bb.maxY, bb.minZ).color(r, g, b, 0).endVertex();
         bufferbuilder.pos(bb.maxX, bb.maxY, bb.maxZ).color(r, g, b, 0).endVertex();
      }

      tessellator.draw();
      GlStateManager.depthMask(true);
      GlStateManager.enableDepth();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
      GlStateManager.popMatrix();
   }

   public static void drawBoundingBoxFace(AxisAlignedBB bb, float width, int red, int green, int blue, int alpha) {
      GlStateManager.pushMatrix();
      GlStateManager.enableBlend();
      GlStateManager.disableDepth();
      GlStateManager.tryBlendFuncSeparate(770, 771, 0, 1);
      GlStateManager.disableTexture2D();
      GlStateManager.depthMask(false);
      GL11.glEnable(2848);
      GL11.glHint(3154, 4354);
      GL11.glLineWidth(width);
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferbuilder = tessellator.getBuffer();
      bufferbuilder.begin(3, DefaultVertexFormats.POSITION_COLOR);
      bufferbuilder.pos(bb.minX, bb.minY, bb.minZ).color(red, green, blue, alpha).endVertex();
      bufferbuilder.pos(bb.minX, bb.minY, bb.maxZ).color(red, green, blue, alpha).endVertex();
      bufferbuilder.pos(bb.maxX, bb.minY, bb.maxZ).color(red, green, blue, alpha).endVertex();
      bufferbuilder.pos(bb.maxX, bb.minY, bb.minZ).color(red, green, blue, alpha).endVertex();
      bufferbuilder.pos(bb.minX, bb.minY, bb.minZ).color(red, green, blue, alpha).endVertex();
      tessellator.draw();
      GL11.glDisable(2848);
      GlStateManager.depthMask(true);
      GlStateManager.enableDepth();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
      GlStateManager.popMatrix();
   }

   public static void drawForgehaxLines(BufferBuilder buffer, double x0, double y0, double z0, double x1, double y1, double z1, int sides, int argb) {
      int a = argb >>> 24 & 0xFF;
      int r = argb >>> 16 & 0xFF;
      int g = argb >>> 8 & 0xFF;
      int b = argb & 0xFF;
      drawForgehaxLines(buffer, x0, y0, z0, x1, y1, z1, sides, a, r, g, b);
   }

   public static void drawForgehaxLines(
      BufferBuilder buffer, double x0, double y0, double z0, double x1, double y1, double z1, int sides, int a, int r, int g, int b
   ) {
      if ((sides & 17) != 0) {
         buffer.pos(x0, y0, z0).color(r, g, b, a).endVertex();
         buffer.pos(x0, y0, z1).color(r, g, b, a).endVertex();
      }

      if ((sides & 18) != 0) {
         buffer.pos(x0, y1, z0).color(r, g, b, a).endVertex();
         buffer.pos(x0, y1, z1).color(r, g, b, a).endVertex();
      }

      if ((sides & 33) != 0) {
         buffer.pos(x1, y0, z0).color(r, g, b, a).endVertex();
         buffer.pos(x1, y0, z1).color(r, g, b, a).endVertex();
      }

      if ((sides & 34) != 0) {
         buffer.pos(x1, y1, z0).color(r, g, b, a).endVertex();
         buffer.pos(x1, y1, z1).color(r, g, b, a).endVertex();
      }

      if ((sides & 5) != 0) {
         buffer.pos(x0, y0, z0).color(r, g, b, a).endVertex();
         buffer.pos(x1, y0, z0).color(r, g, b, a).endVertex();
      }

      if ((sides & 6) != 0) {
         buffer.pos(x0, y1, z0).color(r, g, b, a).endVertex();
         buffer.pos(x1, y1, z0).color(r, g, b, a).endVertex();
      }

      if ((sides & 9) != 0) {
         buffer.pos(x0, y0, z1).color(r, g, b, a).endVertex();
         buffer.pos(x1, y0, z1).color(r, g, b, a).endVertex();
      }

      if ((sides & 10) != 0) {
         buffer.pos(x0, y1, z1).color(r, g, b, a).endVertex();
         buffer.pos(x1, y1, z1).color(r, g, b, a).endVertex();
      }

      if ((sides & 20) != 0) {
         buffer.pos(x0, y0, z0).color(r, g, b, a).endVertex();
         buffer.pos(x0, y1, z0).color(r, g, b, a).endVertex();
      }

      if ((sides & 36) != 0) {
         buffer.pos(x1, y0, z0).color(r, g, b, a).endVertex();
         buffer.pos(x1, y1, z0).color(r, g, b, a).endVertex();
      }

      if ((sides & 24) != 0) {
         buffer.pos(x0, y0, z1).color(r, g, b, a).endVertex();
         buffer.pos(x0, y1, z1).color(r, g, b, a).endVertex();
      }

      if ((sides & 40) != 0) {
         buffer.pos(x1, y0, z1).color(r, g, b, a).endVertex();
         buffer.pos(x1, y1, z1).color(r, g, b, a).endVertex();
      }
   }
}
