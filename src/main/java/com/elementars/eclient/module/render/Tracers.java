package com.elementars.eclient.module.render;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.friend.Friends;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.EntityUtil;
import com.elementars.eclient.util.HueCycler;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

public class Tracers extends Module {
   private final Value<Boolean> spine = this.register(new Value<>("Spine", this, false));
   private final Value<Boolean> players = this.register(new Value<>("Players", this, true));
   private final Value<Boolean> friends = this.register(new Value<>("Friends", this, true));
   private final Value<Boolean> animals = this.register(new Value<>("Animals", this, false));
   private final Value<Boolean> mobs = this.register(new Value<>("Mobs", this, false));
   private final Value<Float> range = this.register(new Value<>("Range", this, 200.0F, 1.0F, 1000.0F));
   private final Value<Float> opacity = this.register(new Value<>("Opacity", this, 1.0F, 0.0F, 1.0F));
   HueCycler cycler = new HueCycler(3600);

   public Tracers() {
      super("Tracers", "Draws a line to entities in render distance", 0, Category.RENDER, true);
   }

   @Override
   public void onEnable() {
      EVENT_BUS.register(this);
   }

   @Override
   public void onDisable() {
      EVENT_BUS.unregister(this);
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      GlStateManager.pushMatrix();
      Minecraft.getMinecraft()
         .world
         .loadedEntityList
         .stream()
         .filter(EntityUtil::isLiving)
         .filter(entity -> !EntityUtil.isFakeLocalPlayer(entity))
         .filter(
            entity -> entity instanceof EntityPlayer
               ? this.players.getValue() && mc.player != entity
               : (EntityUtil.isPassive(entity) ? this.animals.getValue() : this.mobs.getValue())
         )
         .filter(entity -> mc.player.getDistance(entity) < this.range.getValue())
         .forEach(entity -> {
            int colour = this.getColour(entity);
            if (colour == Integer.MIN_VALUE) {
               if (!this.friends.getValue()) {
                  return;
               }

               colour = this.cycler.current();
            }

            float r = (colour >>> 16 & 0xFF) / 255.0F;
            float g = (colour >>> 8 & 0xFF) / 255.0F;
            float b = (colour & 0xFF) / 255.0F;
            drawLineToEntity(entity, r, g, b, this.opacity.getValue());
         });
      GlStateManager.popMatrix();
   }

   @Override
   public void onUpdate() {
      this.cycler.next();
   }

   private void drawRainbowToEntity(Entity entity, float opacity) {
      Vec3d eyes = new Vec3d(0.0, 0.0, 1.0)
         .rotatePitch(-((float)Math.toRadians(Minecraft.getMinecraft().player.rotationPitch)))
         .rotateYaw(-((float)Math.toRadians(Minecraft.getMinecraft().player.rotationYaw)));
      double[] xyz = interpolate(entity);
      double posx = xyz[0];
      double posy = xyz[1];
      double posz = xyz[2];
      double posx2 = eyes.x;
      double posy2 = eyes.y + mc.player.getEyeHeight();
      double posz2 = eyes.z;
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(3042);
      GL11.glLineWidth(1.5F);
      GL11.glDisable(3553);
      GL11.glDisable(2929);
      GL11.glDepthMask(false);
      this.cycler.reset();
      this.cycler.setNext(opacity);
      GlStateManager.disableLighting();
      GL11.glLoadIdentity();
      mc.entityRenderer.orientCamera(mc.getRenderPartialTicks());
      GL11.glBegin(1);
      GL11.glVertex3d(posx, posy, posz);
      GL11.glVertex3d(posx2, posy2, posz2);
      this.cycler.setNext(opacity);
      GL11.glVertex3d(posx2, posy2, posz2);
      GL11.glVertex3d(posx2, posy2, posz2);
      GL11.glEnd();
      GL11.glEnable(3553);
      GL11.glEnable(2929);
      GL11.glDepthMask(true);
      GL11.glDisable(3042);
      GL11.glColor3d(1.0, 1.0, 1.0);
      GlStateManager.enableLighting();
   }

   private int getColour(Entity entity) {
      if (entity instanceof EntityPlayer) {
         if (Friends.isFriend(entity.getName())) {
            return new Color(0.27F, 0.7F, 0.92F).getRGB();
         } else {
            float distance = mc.player.getDistance(entity);
            return distance <= 32.0F ? new Color(1.0F - distance / 32.0F / 2.0F, distance / 32.0F, 0.0F).getRGB() : new Color(0.0F, 0.9F, 0.0F).getRGB();
         }
      } else {
         return EntityUtil.isPassive(entity) ? ColorUtils.Colors.GREEN : ColorUtils.Colors.RED;
      }
   }

   public static double interpolate(double now, double then) {
      return then + (now - then) * mc.getRenderPartialTicks();
   }

   public static double[] interpolate(Entity entity) {
      double posX = interpolate(entity.posX, entity.lastTickPosX) - mc.getRenderManager().renderPosX;
      double posY = interpolate(entity.posY, entity.lastTickPosY) - mc.getRenderManager().renderPosY;
      double posZ = interpolate(entity.posZ, entity.lastTickPosZ) - mc.getRenderManager().renderPosZ;
      return new double[]{posX, posY, posZ};
   }

   public static void drawLineToEntity(Entity e, float red, float green, float blue, float opacity) {
      double[] xyz = interpolate(e);
      drawLine(xyz[0], xyz[1], xyz[2], e.height, red, green, blue, opacity);
   }

   public static void drawLine(double posx, double posy, double posz, double up, float red, float green, float blue, float opacity) {
      Vec3d eyes = new Vec3d(0.0, 0.0, 1.0)
         .rotatePitch(-((float)Math.toRadians(Minecraft.getMinecraft().player.rotationPitch)))
         .rotateYaw(-((float)Math.toRadians(Minecraft.getMinecraft().player.rotationYaw)));
      drawLineFromPosToPos(eyes.x, eyes.y + mc.player.getEyeHeight(), eyes.z, posx, posy, posz, up, red, green, blue, opacity);
   }

   public static void drawLineFromPosToPos(
      double posx, double posy, double posz, double posx2, double posy2, double posz2, double up, float red, float green, float blue, float opacity
   ) {
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(3042);
      GL11.glLineWidth(1.5F);
      GL11.glDisable(3553);
      GL11.glDisable(2929);
      GL11.glDepthMask(false);
      GL11.glColor4f(red, green, blue, opacity);
      GL11.glEnable(2848);
      GL11.glHint(3154, 4354);
      GL11.glLoadIdentity();
      boolean bobbing = mc.gameSettings.viewBobbing;
      mc.gameSettings.viewBobbing = false;
      mc.entityRenderer.orientCamera(mc.getRenderPartialTicks());
      GL11.glBegin(1);
      GL11.glVertex3d(posx, posy, posz);
      GL11.glVertex3d(posx2, posy2, posz2);
      if (Xulu.MODULE_MANAGER.getModuleT(Tracers.class).spine.getValue()) {
         GL11.glVertex3d(posx2, posy2, posz2);
         GL11.glVertex3d(posx2, posy2 + up, posz2);
      }

      GL11.glEnd();
      GL11.glEnable(3553);
      GL11.glEnable(2929);
      GL11.glDepthMask(true);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
      GL11.glColor3d(1.0, 1.0, 1.0);
      mc.gameSettings.viewBobbing = bobbing;
   }

   private Tracers.EntityType getType(Entity entity) {
      if (EntityUtil.isDrivenByPlayer(entity) || EntityUtil.isFakeLocalPlayer(entity)) {
         return Tracers.EntityType.INVALID;
      } else if (EntityUtil.isPlayer(entity)) {
         return Tracers.EntityType.PLAYER;
      } else if (EntityUtil.isPassive(entity)) {
         return Tracers.EntityType.ANIMAL;
      } else {
         return EntityUtil.isPassive(entity) && !(entity instanceof EntitySpider) ? Tracers.EntityType.HOSTILE : Tracers.EntityType.HOSTILE;
      }
   }

   private class EntityRelations implements Comparable<Tracers.EntityRelations> {
      private final Entity entity;
      private final Tracers.EntityType entityType;

      public EntityRelations(Entity entity) {
         Objects.requireNonNull(entity);
         this.entity = entity;
         this.entityType = Tracers.this.getType(entity);
      }

      public Entity getEntity() {
         return this.entity;
      }

      public Tracers.EntityType getEntityType() {
         return this.entityType;
      }

      public Color getColor() {
         switch (this.entityType) {
            case PLAYER:
               return Color.YELLOW;
            case HOSTILE:
               return Color.RED;
            default:
               return Color.GREEN;
         }
      }

      public float getDepth() {
         switch (this.entityType) {
            case PLAYER:
               return 15.0F;
            case HOSTILE:
               return 10.0F;
            case ANIMAL:
               return 5.0F;
            default:
               return 0.0F;
         }
      }

      public boolean isOptionEnabled() {
         switch (this.entityType) {
            case PLAYER:
               return Tracers.this.players.getValue();
            case HOSTILE:
               return Tracers.this.mobs.getValue();
            default:
               return Tracers.this.animals.getValue();
         }
      }

      public int compareTo(Tracers.EntityRelations o) {
         return this.getEntityType().compareTo(o.getEntityType());
      }
   }

   private static enum EntityType {
      PLAYER,
      HOSTILE,
      ANIMAL,
      INVALID;
   }
}
