package com.elementars.eclient.module.combat;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.command.Command;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventDrinkPotion;
import com.elementars.eclient.event.events.EventReceivePacket;
import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.EntityUtil;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.network.play.server.SPacketEntityEffect;
import net.minecraft.network.play.server.SPacketEntityStatus;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent.Finish;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class StrengthDetectW extends Module {
   public Set<EntityPlayer> strengthedPlayers;
   public Set<EntityPlayer> renderPlayers;

   public StrengthDetectW() {
      super("StrengthDetectW", "test", 0, Category.COMBAT, true);
   }

   @Override
   public void onEnable() {
      this.strengthedPlayers = new HashSet<>();
      this.renderPlayers = new HashSet<>();
      Xulu.EVENT_MANAGER.register(this);
      EVENT_BUS.register(this);
   }

   @Override
   public void onDisable() {
      Xulu.EVENT_MANAGER.unregister(this);
      EVENT_BUS.unregister(this);
   }

   @Override
   public void onUpdate() {
      if (StrengthDetect.mc.player != null) {
         for (EntityPlayer ent : StrengthDetect.mc.world.playerEntities) {
            if (EntityUtil.isLiving(ent) && !(ent.getHealth() <= 0.0F)) {
               if (ent.isPotionActive(MobEffects.STRENGTH) && !this.strengthedPlayers.contains(ent)) {
                  Command.sendChatMessage("Â§4[" + ent.getDisplayNameString() + "]Â§r is now strong");
                  this.strengthedPlayers.add(ent);
               }

               if (this.strengthedPlayers.contains(ent) && !ent.isPotionActive(MobEffects.STRENGTH)) {
                  Command.sendChatMessage("Â§3[" + ent.getDisplayNameString() + "]Â§r is no longer strong");
                  this.strengthedPlayers.remove(ent);
               }

               this.checkRender();
            }
         }
      }
   }

   @SubscribeEvent
   public void onUseItem(Finish event) {
      Command.sendChatMessage("finish use item");
      if (event.getEntityLiving() instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)event.getEntityLiving();
         if (event.getItem().getItem() == Items.POTIONITEM) {
            for (PotionEffect potioneffect : PotionUtils.getEffectsFromStack(event.getItem())) {
               if (potioneffect.getPotion().equals(MobEffects.STRENGTH)) {
                  this.strengthedPlayers.add(player);
               }
            }
         }
      }
   }

   @EventTarget
   public void onItem(EventDrinkPotion event) {
      Command.sendChatMessage("drink event");
      if (event.getEntityLivingBase() instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)event.getEntityLivingBase();
         if (event.getStack().getItem() == Items.POTIONITEM) {
            for (PotionEffect potioneffect : PotionUtils.getEffectsFromStack(event.getStack())) {
               if (potioneffect.getPotion().equals(MobEffects.STRENGTH)) {
                  this.strengthedPlayers.add(player);
               }
            }
         }
      }
   }

   @EventTarget
   public void onPacket(EventReceivePacket event) {
      if (event.getPacket() instanceof SPacketEntityEffect) {
         Command.sendChatMessage("OO");
         SPacketEntityEffect packet = (SPacketEntityEffect)event.getPacket();
         if (Potion.getPotionById(packet.getEffectId()) == MobEffects.STRENGTH) {
            Command.sendChatMessage("is this strength");
            EntityPlayer player = mc.world.getEntityByID(packet.getEntityId()) instanceof EntityPlayer
               ? (EntityPlayer)mc.world.getEntityByID(packet.getEntityId())
               : null;
            if (player != null) {
               Command.sendChatMessage("we got a player right?");
               this.strengthedPlayers.add(player);
            }
         }
      }

      if (event.getPacket() instanceof SPacketEntityStatus) {
         Command.sendChatMessage("status");
         SPacketEntityStatus packet = (SPacketEntityStatus)event.getPacket();
         if (packet.getOpCode() == 9 && packet.getEntity(world) instanceof EntityPlayer) {
            Command.sendChatMessage("use item status");
            EntityPlayer player = (EntityPlayer)packet.getEntity(world);
            if (player.getHeldItemMainhand().getItem() == Items.POTIONITEM) {
               Command.sendChatMessage("holding a potion?");

               for (PotionEffect potioneffect : PotionUtils.getEffectsFromStack(player.getHeldItemMainhand())) {
                  if (potioneffect.getPotion().equals(MobEffects.STRENGTH)) {
                     Command.sendChatMessage("we got strength");
                     this.strengthedPlayers.add(player);
                  }
               }
            }
         }
      }
   }

   public void checkRender() {
      try {
         this.renderPlayers.clear();

         for (EntityPlayer ent : StrengthDetect.mc.world.playerEntities) {
            if (EntityUtil.isLiving(ent) && !(ent.getHealth() <= 0.0F)) {
               this.renderPlayers.add(ent);
            }
         }

         for (EntityPlayer entx : this.strengthedPlayers) {
            if (!this.renderPlayers.contains(entx)) {
               Command.sendChatMessage("Â§3[" + entx.getDisplayNameString() + "]Â§r is (probably) no longer strong");
               this.strengthedPlayers.remove(entx);
            }
         }
      } catch (Exception var3) {
      }
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      if (mc.getRenderManager().options != null) {
         boolean isThirdPersonFrontal = mc.getRenderManager().options.thirdPersonView == 2;
         float viewerYaw = mc.getRenderManager().playerViewY;

         for (EntityPlayer e : this.strengthedPlayers) {
            if (e.getName() == StrengthDetect.mc.player.getName()) {
               return;
            }

            GlStateManager.pushMatrix();
            Vec3d pos = EntityUtil.getInterpolatedPos(e, event.getPartialTicks());
            GlStateManager.translate(
               pos.x - StrengthDetect.mc.getRenderManager().renderPosX,
               pos.y - StrengthDetect.mc.getRenderManager().renderPosY,
               pos.z - StrengthDetect.mc.getRenderManager().renderPosZ
            );
            GlStateManager.glNormal3f(0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(-viewerYaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(isThirdPersonFrontal ? -1 : 1, 1.0F, 0.0F, 0.0F);
            GlStateManager.disableLighting();
            GlStateManager.depthMask(false);
            GlStateManager.disableDepth();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
            GL11.glColor3f(1.0F, 0.2F, 0.2F);
            GlStateManager.disableTexture2D();
            GL11.glLineWidth(4.0F);
            GL11.glEnable(2848);
            GL11.glBegin(2);
            GL11.glVertex2d(-e.width / 2.0F, 0.0);
            GL11.glVertex2d(-e.width / 2.0F, e.height);
            GL11.glVertex2d(e.width / 2.0F, e.height);
            GL11.glVertex2d(e.width / 2.0F, 0.0);
            GL11.glEnd();
            GlStateManager.popMatrix();
         }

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
