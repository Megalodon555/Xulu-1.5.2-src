package com.elementars.eclient.module.render;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.friend.Friends;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.AngleHelper;
import com.elementars.eclient.util.EntityUtil;
import com.elementars.eclient.util.Plane;
import com.elementars.eclient.util.VectorUtils;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.util.Objects;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

public class Arrows extends Module {
   public final Value<Arrows.Mode> mode = this.register(new Value<>("Mode", this, Arrows.Mode.ARROWS, Arrows.Mode.values()));
   public final Value<Integer> sizeX = this.register(new Value<>("Dimension X", this, 450, 0, 1000));
   public final Value<Integer> sizeY = this.register(new Value<>("Dimension Y", this, 285, 0, 1000));
   public final Value<Float> sizeT = this.register(new Value<>("Triangle Size", this, 2.0F, 1.0F, 5.0F));
   public final Value<Boolean> rainbow = this.register(new Value<>("Rainbow Players", this, false));
   public final Value<String> colorMode = this.register(new Value<>("Color Mode", this, "RGB", new String[]{"RGB", "Tracers"}));
   public final Value<Integer> red = this.register(new Value<>("Player Red", this, 0, 0, 255))
      .visibleWhen(t -> this.colorMode.getValue().equalsIgnoreCase("RGB"));
   public final Value<Integer> green = this.register(new Value<>("Player Green", this, 255, 0, 255))
      .visibleWhen(t -> this.colorMode.getValue().equalsIgnoreCase("RGB"));
   public final Value<Integer> blue = this.register(new Value<>("Player Blue", this, 0, 0, 255))
      .visibleWhen(t -> this.colorMode.getValue().equalsIgnoreCase("RGB"));
   public final Value<Integer> Fr = this.register(new Value<>("Friend Red", this, 0, 0, 255));
   public final Value<Integer> Fg = this.register(new Value<>("Friend Green", this, 200, 0, 255));
   public final Value<Integer> Fb = this.register(new Value<>("Friend Blue", this, 255, 0, 255));
   public final Value<Integer> alpha = this.register(new Value<>("Alpha", this, 255, 0, 255));
   public final Value<Boolean> outline = this.register(new Value<>("Outline", this, false));
   public final Value<Boolean> black = this.register(new Value<>("Black Outline", this, true)).visibleWhen(aBoolean -> this.outline.getValue());
   public final Value<Boolean> antialias = this.register(new Value<>("Antialias", this, true));
   public final Value<Boolean> players = this.register(new Value<>("Players", this, true));
   public final Value<Boolean> hostile = this.register(new Value<>("Mobs", this, true));
   public final Value<Boolean> friendly = this.register(new Value<>("Animals", this, true));

   public Arrows() {
      super("Arrows", "2d Tracers", 0, Category.RENDER, true);
   }

   @Override
   public void onRender() {
      ScaledResolution sr = new ScaledResolution(mc);
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
      GlStateManager.disableTexture2D();
      GlStateManager.enableAlpha();
      if (this.antialias.getValue()) {
         GL11.glEnable(2881);
         GL11.glEnable(2848);
      }

      Arrows.Mode dm = this.mode.getValue();
      double cx = sr.getScaledWidth_double() / 2.0;
      double cy = sr.getScaledHeight_double() / 2.0;
      mc.world
         .loadedEntityList
         .stream()
         .filter(entity -> !Objects.equals(entity, mc.player))
         .filter(EntityLivingBase.class::isInstance)
         .map(x$0 -> new Arrows.EntityRelations(x$0))
         .filter(er -> !er.getRelationship().equals(Arrows.RelationState.INVALID))
         .filter(Arrows.EntityRelations::isOptionEnabled)
         .forEach(er -> {
            Entity entity = er.getEntity();
            Arrows.RelationState relationship = er.getRelationship();
            Vec3d entityPos = EntityUtil.getInterpolatedEyePos(entity, mc.getRenderPartialTicks());
            Plane screenPos = VectorUtils.toScreen(entityPos);
            Color color = er.getColor();
            if (this.colorMode.getValue().equalsIgnoreCase("Tracers")) {
               float distance = mc.player.getDistance(entity);
               if (distance <= 32.0F) {
                  Color c = new Color(1.0F - distance / 32.0F / 2.0F, distance / 32.0F, 0.0F);
                  GL11.glColor4f(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, this.alpha.getValue().intValue() / 255.0F);
               } else {
                  Color c = new Color(0.0F, 0.9F, 0.0F);
                  GL11.glColor4f(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, this.alpha.getValue().intValue() / 255.0F);
               }
            } else {
               GL11.glColor4f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, this.alpha.getValue().intValue() / 255.0F);
            }

            GlStateManager.translate(0.0F, 0.0F, er.getDepth());
            if ((dm.equals(Arrows.Mode.BOTH) || dm.equals(Arrows.Mode.ARROWS)) && !screenPos.isVisible()) {
               double dx = cx - this.sizeX.getValue().intValue();
               double dy = cy - this.sizeY.getValue().intValue();
               double ex = (screenPos.getX() - cx) / dx;
               double ey = (screenPos.getY() - cy) / dy;
               double m = Math.abs(Math.sqrt(ex * ex + ey * ey));
               double nx = ex / m;
               double ny = ey / m;
               double x = cx + nx * dx;
               double y = cy + ny * dy;
               double wx = x - cx;
               double wy = y - cy;
               double ux = sr.getScaledWidth_double();
               double uy = 0.0;
               double mu = Math.sqrt(ux * ux + uy * uy);
               double mw = Math.sqrt(wx * wx + wy * wy);
               double ang = Math.toDegrees(Math.acos((ux * wx + uy * wy) / (mu * mw)));
               if (ang == Double.NaN) {
                  ang = 0.0;
               }

               if (y < cy) {
                  ang *= -1.0;
               }

               ang = (float)AngleHelper.normalizeInDegrees(ang);
               int size = relationship.equals(Arrows.RelationState.PLAYER) ? 8 : 5;
               GlStateManager.pushMatrix();
               GlStateManager.translate(x, y, 0.0);
               GlStateManager.rotate((float)ang, 0.0F, 0.0F, size / 2.0F);
               if (this.colorMode.getValue().equalsIgnoreCase("Tracers")) {
                  float distance = mc.player.getDistance(entity);
                  if (distance <= 32.0F) {
                     Color c = new Color(1.0F - distance / 32.0F / 2.0F, distance / 32.0F, 0.0F);
                     GL11.glColor4f(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, this.alpha.getValue().intValue() / 255.0F);
                  } else {
                     Color c = new Color(0.0F, 0.9F, 0.0F);
                     GL11.glColor4f(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, this.alpha.getValue().intValue() / 255.0F);
                  }
               } else {
                  GL11.glColor4f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, this.alpha.getValue().intValue() / 255.0F);
               }

               GlStateManager.glBegin(4);
               GL11.glVertex2d(0.0, 0.0);
               GL11.glVertex2d(-size, -size / this.sizeT.getValue());
               GL11.glVertex2d(-size, size / this.sizeT.getValue());
               GlStateManager.glEnd();
               if (this.outline.getValue()) {
                  GL11.glPushAttrib(1048575);
                  GL11.glPolygonMode(1032, 6913);
                  GL11.glLineWidth(1.5F);
                  if (this.black.getValue()) {
                     GL11.glColor4f(0.0F, 0.0F, 0.0F, 1.0F);
                  }

                  GlStateManager.glBegin(4);
                  GL11.glVertex2d(0.0, 0.0);
                  GL11.glVertex2d(-size, -size / this.sizeT.getValue());
                  GL11.glVertex2d(-size, size / this.sizeT.getValue());
                  GlStateManager.glEnd();
                  GL11.glPopAttrib();
               }

               GlStateManager.popMatrix();
            }

            if (dm.equals(Arrows.Mode.BOTH) || dm.equals(Arrows.Mode.LINES)) {
               GlStateManager.glBegin(1);
               GL11.glVertex2d(cx, cy);
               GL11.glVertex2d(screenPos.getX(), screenPos.getY());
               GlStateManager.glEnd();
            }

            GlStateManager.translate(0.0F, 0.0F, -er.getDepth());
         });
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
      GL11.glDisable(2881);
      GL11.glDisable(2848);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private class EntityRelations implements Comparable<Arrows.EntityRelations> {
      private final Entity entity;
      private final Arrows.RelationState relationship;

      public EntityRelations(Entity entity) {
         Objects.requireNonNull(entity);
         this.entity = entity;
         if (EntityUtil.isFakeLocalPlayer(entity)) {
            this.relationship = Arrows.RelationState.INVALID;
         } else if (entity instanceof EntityPlayer) {
            this.relationship = Arrows.RelationState.PLAYER;
         } else if (EntityUtil.isPassive(entity)) {
            this.relationship = Arrows.RelationState.FRIENDLY;
         } else {
            this.relationship = Arrows.RelationState.HOSTILE;
         }
      }

      public Entity getEntity() {
         return this.entity;
      }

      public Arrows.RelationState getRelationship() {
         return this.relationship;
      }

      public Color getColor() {
         switch (this.relationship) {
            case PLAYER:
               if (Friends.isFriend(this.getEntity().getName())) {
                  return new Color(Arrows.this.Fr.getValue(), Arrows.this.Fg.getValue(), Arrows.this.Fb.getValue());
               } else {
                  if (Arrows.this.rainbow.getValue()) {
                     return new Color(Xulu.rgb);
                  }

                  return new Color(Arrows.this.red.getValue(), Arrows.this.green.getValue(), Arrows.this.blue.getValue());
               }
            case HOSTILE:
               return Color.RED;
            default:
               return Color.YELLOW;
         }
      }

      public float getDepth() {
         switch (this.relationship) {
            case PLAYER:
               return 15.0F;
            case HOSTILE:
               return 10.0F;
            default:
               return 0.0F;
         }
      }

      public boolean isOptionEnabled() {
         switch (this.relationship) {
            case PLAYER:
               return Arrows.this.players.getValue();
            case HOSTILE:
               return Arrows.this.hostile.getValue();
            default:
               return Arrows.this.friendly.getValue();
         }
      }

      public int compareTo(Arrows.EntityRelations o) {
         return this.getRelationship().compareTo(o.getRelationship());
      }
   }

   static enum Mode {
      ARROWS,
      LINES,
      BOTH;
   }

   public static enum RelationState {
      PLAYER,
      HOSTILE,
      FRIENDLY,
      INVALID;
   }
}
