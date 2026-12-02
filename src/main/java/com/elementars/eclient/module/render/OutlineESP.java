package com.elementars.eclient.module.render;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.event.Event;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventModelRender;
import com.elementars.eclient.event.events.EventPostRenderLayers;
import com.elementars.eclient.friend.Friends;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.EntityUtil;
import com.elementars.eclient.util.MathUtil;
import com.elementars.eclient.util.OutlineUtils;
import com.elementars.eclient.util.OutlineUtils2;
import com.elementars.eclient.util.TargetPlayers;
import com.elementars.eclient.util.Wrapper;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

public class OutlineESP extends Module {
   public static boolean feQE;
   public static boolean krOE;
   public final Value<String> mode = this.register(
      new Value<>("Mode", this, "Outline", new ArrayList<>(Arrays.asList("Outline", "Wireframe", "Solid", "Shader")))
   );
   public final Value<Float> width = this.register(new Value<>("Line Width", this, 1.0F, 0.0F, 10.0F));
   public final Value<Boolean> chams = this.register(new Value<>("Chams", this, false));
   public final Value<Boolean> onTop = this.register(new Value<>("OnTop", this, true));
   public final Value<Boolean> players = this.register(new Value<>("Players", this, true));
   public final Value<Boolean> animals = this.register(new Value<>("Animals", this, true));
   public final Value<Boolean> mobs = this.register(new Value<>("Mobs", this, true));
   public final Value<Boolean> crystals = this.register(new Value<>("Crystals", this, true));
   public final Value<String> color = this.register(new Value<>("Color Mode", this, "Tracers", new String[]{"ClickGui", "Tracers", "Target", "Rainbow"}));
   public final Value<Boolean> renderEntities = this.register(new Value<>("Render Entities", this, true));
   public final Value<Boolean> renderCrystals = this.register(new Value<>("Render Crystals", this, true));
   public final Value<Boolean> friends = this.register(new Value<>("Friends", this, true));
   private final Value<Integer> red = this.register(new Value<>("Target Red", this, 255, 0, 255));
   private final Value<Integer> green = this.register(new Value<>("Target Green", this, 0, 0, 255));
   private final Value<Integer> blue = this.register(new Value<>("TargetBlue", this, 0, 0, 255));
   public static Value<Boolean> future;
   boolean fancyGraphics;
   float gamma;
   ICamera camera = new Frustum();

   public OutlineESP() {
      super("OutlineESP", "Outlines entities", 0, Category.RENDER, true);
      future = this.register(new Value<>("Future Colors", this, true));
   }

   @EventTarget
   public void onModelRender(EventModelRender event) {
      Vec3d view = MathUtil.interpolateEntity(mc.player, event.getPartialTicks());
      this.camera.setPosition(view.x, view.y, view.z);
      if (this.camera.isBoundingBoxInFrustum(event.entity.getEntityBoundingBox())) {
         if (event.getEventState() == Event.State.PRE) {
            this.fancyGraphics = mc.gameSettings.fancyGraphics;
            mc.gameSettings.fancyGraphics = false;
            this.gamma = mc.gameSettings.gammaSetting;
            mc.gameSettings.gammaSetting = 10000.0F;
            if (this.onTop.getValue() && this.renderEntities.getValue()) {
               event.modelBase
                  .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
            }

            if (this.mode.getValue().equalsIgnoreCase("Shader")) {
               if (event.entity instanceof EntityOtherPlayerMP && this.players.getValue()) {
                  event.entity.setGlowing(true);
               } else if (this.animals.getValue() && EntityUtil.isPassive(event.entity)) {
                  event.entity.setGlowing(true);
               } else if (this.mobs.getValue() && !EntityUtil.isPassive(event.entity)) {
                  event.entity.setGlowing(true);
               } else {
                  event.entity.setGlowing(false);
               }
            } else {
               event.entity.setGlowing(false);
               if (!this.mode.getValue().equalsIgnoreCase("Outline")) {
                  if (event.entity instanceof EntityOtherPlayerMP && this.players.getValue()) {
                     GL11.glPushMatrix();
                     GL11.glEnable(32823);
                     GL11.glPolygonOffset(1.0F, -100000.0F);
                     GL11.glPushAttrib(1048575);
                     if (this.mode.getValue().equalsIgnoreCase("Solid")) {
                        GL11.glPolygonMode(1028, 6913);
                     } else {
                        GL11.glPolygonMode(1032, 6913);
                     }

                     GL11.glDisable(3553);
                     GL11.glDisable(2896);
                     GL11.glDisable(2929);
                     GL11.glEnable(2848);
                     GL11.glEnable(3042);
                     GL11.glBlendFunc(770, 771);
                     OutlineUtils.setColor(this.getColor((EntityOtherPlayerMP)event.entity));
                     GL11.glLineWidth(this.width.getValue());
                     event.modelBase
                        .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
                     GL11.glPopAttrib();
                     GL11.glPolygonOffset(1.0F, 100000.0F);
                     GL11.glDisable(32823);
                     GL11.glPopMatrix();
                  } else if (this.animals.getValue() && EntityUtil.isPassive(event.entity)) {
                     GL11.glPushMatrix();
                     GL11.glPushAttrib(1048575);
                     GL11.glPolygonMode(1032, 6913);
                     GL11.glDisable(3553);
                     GL11.glDisable(2896);
                     GL11.glDisable(2929);
                     GL11.glEnable(2848);
                     GL11.glEnable(3042);
                     GL11.glBlendFunc(770, 771);
                     OutlineUtils.setColor(getEntityColor(event.entity));
                     GL11.glLineWidth(this.width.getValue());
                     event.modelBase
                        .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
                     GL11.glPopAttrib();
                     GL11.glPopMatrix();
                  } else if (this.mobs.getValue() && !EntityUtil.isPassive(event.entity)) {
                     GL11.glPushMatrix();
                     GL11.glPushAttrib(1048575);
                     GL11.glPolygonMode(1032, 6913);
                     GL11.glDisable(3553);
                     GL11.glDisable(2896);
                     GL11.glDisable(2929);
                     GL11.glEnable(2848);
                     GL11.glEnable(3042);
                     GL11.glBlendFunc(770, 771);
                     OutlineUtils.setColor(getEntityColor(event.entity));
                     GL11.glLineWidth(this.width.getValue());
                     event.modelBase
                        .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
                     GL11.glPopAttrib();
                     GL11.glPopMatrix();
                  }
               } else if (event.entity instanceof EntityOtherPlayerMP && this.players.getValue()) {
                  Color n = this.getColor((EntityOtherPlayerMP)event.entity);
                  event.modelBase
                     .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
                  OutlineUtils.renderOne(this.width.getValue());
                  event.modelBase
                     .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
                  OutlineUtils.renderTwo();
                  event.modelBase
                     .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
                  OutlineUtils.renderThree();
                  OutlineUtils.renderFour(n);
                  OutlineUtils.setColor(n);
                  event.modelBase
                     .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
                  OutlineUtils.renderFive();
                  OutlineUtils.setColor(Color.WHITE);
               } else if (this.animals.getValue() && EntityUtil.isPassive(event.entity)) {
                  Color n;
                  if (future.getValue()) {
                     n = new Color(0, 196, 0);
                  } else {
                     n = new Color(5, 255, 240);
                  }

                  GL11.glLineWidth(5.0F);
                  event.modelBase
                     .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
                  OutlineUtils.renderOne(this.width.getValue());
                  event.modelBase
                     .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
                  OutlineUtils.renderTwo();
                  event.modelBase
                     .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
                  OutlineUtils.renderThree();
                  OutlineUtils.renderFour(n);
                  event.modelBase
                     .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
                  OutlineUtils.renderFive();
               } else if (this.mobs.getValue() && !EntityUtil.isPassive(event.entity) && !(event.entity instanceof EntityPlayer)) {
                  Color n;
                  if (future.getValue()) {
                     n = new Color(191, 57, 59);
                  } else {
                     n = new Color(255, 0, 102);
                  }

                  GL11.glLineWidth(5.0F);
                  event.modelBase
                     .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
                  OutlineUtils.renderOne(this.width.getValue());
                  event.modelBase
                     .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
                  OutlineUtils.renderTwo();
                  event.modelBase
                     .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
                  OutlineUtils.renderThree();
                  OutlineUtils.renderFour(n);
                  event.modelBase
                     .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
                  OutlineUtils.renderFive();
               }
            }

            if (!this.onTop.getValue() && this.renderEntities.getValue()) {
               event.modelBase
                  .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
            }

            OutlineUtils.setColor(Color.WHITE);
            mc.gameSettings.fancyGraphics = this.fancyGraphics;
            mc.gameSettings.gammaSetting = this.gamma;
            event.setCancelled(true);
         }
      }
   }

   @EventTarget
   public void renderPost(EventPostRenderLayers event) {
      if (event.renderer.bindEntityTexture(event.entity)) {
         Vec3d view = MathUtil.interpolateEntity(mc.player, event.getPartialTicks());
         this.camera.setPosition(view.x, view.y, view.z);
         if (this.camera.isBoundingBoxInFrustum(event.entity.getEntityBoundingBox())) {
            if (event.getEventState() == Event.State.PRE) {
               this.fancyGraphics = mc.gameSettings.fancyGraphics;
               mc.gameSettings.fancyGraphics = false;
               this.gamma = mc.gameSettings.gammaSetting;
               mc.gameSettings.gammaSetting = 10000.0F;
               if (this.onTop.getValue() && this.renderEntities.getValue()) {
                  event.modelBase
                     .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
               }

               if (this.mode.getValue().equalsIgnoreCase("Shader")) {
                  if (event.entity instanceof EntityOtherPlayerMP && this.players.getValue()) {
                     event.entity.setGlowing(true);
                  } else if (this.animals.getValue() && EntityUtil.isPassive(event.entity)) {
                     event.entity.setGlowing(true);
                  } else if (this.mobs.getValue() && !EntityUtil.isPassive(event.entity)) {
                     event.entity.setGlowing(true);
                  } else {
                     event.entity.setGlowing(false);
                  }
               } else {
                  event.entity.setGlowing(false);
                  if (!this.mode.getValue().equalsIgnoreCase("Outline")) {
                     if (event.entity instanceof EntityOtherPlayerMP && this.players.getValue()) {
                        GL11.glPushMatrix();
                        GL11.glEnable(32823);
                        GL11.glPolygonOffset(1.0F, -100000.0F);
                        GL11.glPushAttrib(1048575);
                        if (this.mode.getValue().equalsIgnoreCase("Solid")) {
                           GL11.glPolygonMode(1028, 6913);
                        } else {
                           GL11.glPolygonMode(1032, 6913);
                        }

                        GL11.glDisable(3553);
                        GL11.glDisable(2896);
                        GL11.glDisable(2929);
                        GL11.glEnable(2848);
                        GL11.glEnable(3042);
                        GL11.glBlendFunc(770, 771);
                        OutlineUtils.setColor(this.getColor((EntityOtherPlayerMP)event.entity));
                        GL11.glLineWidth(this.width.getValue());
                        event.modelBase
                           .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
                        GL11.glPopAttrib();
                        GL11.glPolygonOffset(1.0F, 100000.0F);
                        GL11.glDisable(32823);
                        GL11.glPopMatrix();
                     } else if (this.animals.getValue() && EntityUtil.isPassive(event.entity)) {
                        GL11.glPushMatrix();
                        GL11.glPushAttrib(1048575);
                        GL11.glPolygonMode(1032, 6913);
                        GL11.glDisable(3553);
                        GL11.glDisable(2896);
                        GL11.glDisable(2929);
                        GL11.glEnable(2848);
                        GL11.glEnable(3042);
                        GL11.glBlendFunc(770, 771);
                        OutlineUtils.setColor(getEntityColor(event.entity));
                        GL11.glLineWidth(this.width.getValue());
                        event.modelBase
                           .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
                        GL11.glPopAttrib();
                        GL11.glPopMatrix();
                     } else if (this.mobs.getValue() && !EntityUtil.isPassive(event.entity)) {
                        GL11.glPushMatrix();
                        GL11.glPushAttrib(1048575);
                        GL11.glPolygonMode(1032, 6913);
                        GL11.glDisable(3553);
                        GL11.glDisable(2896);
                        GL11.glDisable(2929);
                        GL11.glEnable(2848);
                        GL11.glEnable(3042);
                        GL11.glBlendFunc(770, 771);
                        OutlineUtils.setColor(getEntityColor(event.entity));
                        GL11.glLineWidth(this.width.getValue());
                        event.modelBase
                           .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
                        GL11.glPopAttrib();
                        GL11.glPopMatrix();
                     }
                  } else if (event.entity instanceof EntityOtherPlayerMP && this.players.getValue()) {
                     Color n = this.getColor((EntityOtherPlayerMP)event.entity);
                     event.modelBase
                        .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
                     OutlineUtils.renderOne(this.width.getValue());
                     event.modelBase
                        .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
                     OutlineUtils.renderTwo();
                     event.modelBase
                        .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
                     OutlineUtils.renderThree();
                     OutlineUtils.renderFour(n);
                     OutlineUtils.setColor(n);
                     event.modelBase
                        .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
                     OutlineUtils.renderFive();
                     OutlineUtils.setColor(Color.WHITE);
                  } else if (this.animals.getValue() && EntityUtil.isPassive(event.entity)) {
                     Color n;
                     if (future.getValue()) {
                        n = new Color(0, 196, 0);
                     } else {
                        n = new Color(5, 255, 240);
                     }

                     GL11.glLineWidth(5.0F);
                     event.modelBase
                        .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
                     OutlineUtils.renderOne(this.width.getValue());
                     event.modelBase
                        .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
                     OutlineUtils.renderTwo();
                     event.modelBase
                        .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
                     OutlineUtils.renderThree();
                     OutlineUtils.renderFour(n);
                     event.modelBase
                        .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
                     OutlineUtils.renderFive();
                  } else if (this.mobs.getValue() && !EntityUtil.isPassive(event.entity) && !(event.entity instanceof EntityPlayer)) {
                     Color n;
                     if (future.getValue()) {
                        n = new Color(191, 57, 59);
                     } else {
                        n = new Color(255, 0, 102);
                     }

                     GL11.glLineWidth(5.0F);
                     event.modelBase
                        .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
                     OutlineUtils.renderOne(this.width.getValue());
                     event.modelBase
                        .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
                     OutlineUtils.renderTwo();
                     event.modelBase
                        .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
                     OutlineUtils.renderThree();
                     OutlineUtils.renderFour(n);
                     event.modelBase
                        .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
                     OutlineUtils.renderFive();
                  }
               }

               if (!this.onTop.getValue() && this.renderEntities.getValue()) {
                  event.modelBase
                     .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
               }

               OutlineUtils.setColor(Color.WHITE);
               mc.gameSettings.fancyGraphics = this.fancyGraphics;
               mc.gameSettings.gammaSetting = this.gamma;
               event.setCancelled(true);
            }
         }
      }
   }

   private Color getColor(EntityPlayer entity) {
      if (Friends.isFriend(entity.getName()) && this.friends.getValue()) {
         return new Color(0.27F, 0.7F, 0.92F);
      } else if (this.color.getValue().equalsIgnoreCase("ClickGui")) {
         return ColorUtil.getClickGUIColor();
      } else if (this.color.getValue().equalsIgnoreCase("Tracers")) {
         float distance = mc.player.getDistance(entity);
         return distance <= 32.0F ? new Color(1.0F - distance / 32.0F / 2.0F, distance / 32.0F, 0.0F) : new Color(0.0F, 0.9F, 0.0F);
      } else if (this.color.getValue().equalsIgnoreCase("Target")) {
         return TargetPlayers.targettedplayers.containsKey(entity.getName())
            ? new Color(this.red.getValue().intValue() / 255.0F, this.green.getValue().intValue() / 255.0F, this.blue.getValue().intValue() / 255.0F)
            : ColorUtil.getClickGUIColor();
      } else {
         return this.color.getValue().equalsIgnoreCase("Rainbow") ? new Color(Xulu.rgb) : new Color(1.0F, 1.0F, 1.0F);
      }
   }

   public static void renderNormal2(float n) {
      for (Entity entity : Wrapper.getMinecraft().world.loadedEntityList) {
         if (entity != Wrapper.getMinecraft().getRenderViewEntity() && entity instanceof EntityPlayer) {
            Render entityRenderObject = Wrapper.getMinecraft().getRenderManager().getEntityRenderObject(entity);
            RenderLivingBase renderer = entityRenderObject instanceof RenderLivingBase ? (RenderLivingBase)entityRenderObject : null;
            double n2 = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * n;
            double n3 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * n;
            double n4 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * n;
            if (renderer != null) {
               renderer.doRender(
                  (EntityPlayer)entity,
                  n2 - mc.renderManager.renderPosX,
                  n3 - mc.renderManager.renderPosY,
                  n4 - mc.renderManager.renderPosZ,
                  entity.rotationYaw,
                  mc.getRenderPartialTicks()
               );
            }
         }
      }
   }

   public static void renderColor2(float n) {
      for (Entity entity : Wrapper.getMinecraft().world.loadedEntityList) {
         if (entity != Wrapper.getMinecraft().getRenderViewEntity() && entity instanceof EntityPlayer) {
            Render entityRenderObject = Wrapper.getMinecraft().getRenderManager().getEntityRenderObject(entity);
            RenderLivingBase renderer = entityRenderObject instanceof RenderLivingBase ? (RenderLivingBase)entityRenderObject : null;
            if (entity instanceof EntityPlayer) {
               GL11.glColor3f(5.0F, 255.0F, 240.0F);
            } else if (entity instanceof EntityEnderCrystal) {
               OutlineUtils2.setColor(ColorUtil.getClickGUIColor());
            } else if (EntityUtil.isPassive(entity)) {
               if (future.getValue()) {
                  OutlineUtils2.setColor(new Color(0, 196, 0));
               } else {
                  OutlineUtils2.setColor(new Color(5, 255, 240));
               }
            } else if (EntityUtil.isPassive(entity) && !(entity instanceof EntitySpider)) {
               OutlineUtils2.setColor(new Color(1.0F, 1.0F, 0.0F));
            } else if (future.getValue()) {
               OutlineUtils2.setColor(new Color(191, 57, 59));
            } else {
               OutlineUtils2.setColor(new Color(255, 0, 102));
            }

            double n2 = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * n;
            double n3 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * n;
            double n4 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * n;
            if (renderer != null) {
               renderer.doRender((EntityPlayer)entity, n2, n3, n4, entity.rotationYaw, mc.getRenderPartialTicks());
            }
         }
      }
   }

   public static void renderNormal(float n) {
      for (Entity entity : Wrapper.getMinecraft().world.loadedEntityList) {
         if (entity != Wrapper.getMinecraft().getRenderViewEntity() && entity instanceof AbstractClientPlayer) {
            AbstractClientPlayer player = (AbstractClientPlayer)entity;
            double n2 = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * n;
            double n3 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * n;
            double n4 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * n;
            mc.renderGlobal
               .renderManager
               .playerRenderer
               .doRender(player, n2 - mc.renderManager.renderPosX, n3 - mc.renderManager.renderPosY, n4 - mc.renderManager.renderPosZ, entity.rotationYaw, n);
         }
      }
   }

   public static void renderColor(float n) {
      for (Entity entity : Wrapper.getMinecraft().world.loadedEntityList) {
         if (entity != Wrapper.getMinecraft().getRenderViewEntity() && entity instanceof AbstractClientPlayer) {
            AbstractClientPlayer player = (AbstractClientPlayer)entity;
            double n2 = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * n;
            double n3 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * n;
            double n4 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * n;
            if (entity instanceof EntityPlayer) {
               GL11.glColor3f(5.0F, 255.0F, 240.0F);
            } else if (entity instanceof EntityEnderCrystal) {
               OutlineUtils2.setColor(ColorUtil.getClickGUIColor());
            } else if (EntityUtil.isPassive(entity)) {
               if (future.getValue()) {
                  OutlineUtils2.setColor(new Color(0, 196, 0));
               } else {
                  OutlineUtils2.setColor(new Color(5, 255, 240));
               }
            } else if (EntityUtil.isPassive(entity) && !(entity instanceof EntitySpider)) {
               OutlineUtils2.setColor(new Color(1.0F, 1.0F, 0.0F));
            } else if (future.getValue()) {
               OutlineUtils2.setColor(new Color(191, 57, 59));
            } else {
               OutlineUtils2.setColor(new Color(255, 0, 102));
            }

            mc.renderGlobal
               .renderManager
               .playerRenderer
               .doRender(player, n2 - mc.renderManager.renderPosX, n3 - mc.renderManager.renderPosY, n4 - mc.renderManager.renderPosZ, entity.rotationYaw, n);
         }
      }
   }

   public static void oisD(Color color) {
      GL11.glColor4f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
   }

   public static Color getEntityColor(Entity entity) {
      if (entity instanceof EntityPlayer) {
         if (Friends.isFriend(entity.getName())) {
            return new Color(0.27F, 0.7F, 0.92F);
         } else {
            float distance = mc.player.getDistance(entity);
            return distance <= 32.0F ? new Color(1.0F - distance / 32.0F / 2.0F, distance / 32.0F, 0.0F) : new Color(0.0F, 0.9F, 0.0F);
         }
      } else if (entity instanceof EntityEnderCrystal) {
         return ColorUtil.getClickGUIColor();
      } else if (EntityUtil.isPassive(entity)) {
         return future.getValue() ? new Color(0, 196, 0) : new Color(5, 255, 240);
      } else if (EntityUtil.isPassive(entity) && !(entity instanceof EntitySpider)) {
         return new Color(1.0F, 1.0F, 0.0F);
      } else {
         return future.getValue() ? new Color(191, 57, 59) : new Color(255, 0, 102);
      }
   }
}
