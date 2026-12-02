package com.elementars.eclient.event.events;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.command.Command;
import com.elementars.eclient.command.CommandManager;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.module.ModuleManager;
import com.elementars.eclient.util.Helper;
import com.elementars.eclient.util.RainbowUtils;
import com.elementars.eclient.util.TargetPlayers;
import com.elementars.eclient.util.Wrapper;
import com.elementars.eclient.util.XuluTessellator;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Post;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent.KeyInputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import org.lwjgl.opengl.GL11;

public class KeyRegistry implements Helper {
   @SubscribeEvent
   public void onKeyPress(KeyInputEvent event) {
      for (Module module : Xulu.MODULE_MANAGER.getModules()) {
         if (module.keybind != null && module.keybind.isPressed()) {
            module.toggle();
         }
      }
   }

   @SubscribeEvent
   public void onPlayerUpdate(LivingUpdateEvent event) {
      if (Wrapper.getMinecraft().world != null && event.getEntity().getEntityWorld().isRemote && event.getEntityLiving().equals(Wrapper.getPlayer())) {
         LocalPlayerUpdateEvent ev = new LocalPlayerUpdateEvent(event.getEntityLiving());
         ev.call();
      }
   }

   @SubscribeEvent
   public void onRender(Post event) {
      if (!event.isCanceled()) {
         ElementType target = ElementType.EXPERIENCE;
         if (!Wrapper.getPlayer().isCreative() && Wrapper.getPlayer().getRidingEntity() instanceof AbstractHorse) {
            target = ElementType.HEALTHMOUNT;
         }

         if (event.getType() == target) {
            ModuleManager.onRender();
            GL11.glPushMatrix();
            GL11.glPopMatrix();
            XuluTessellator.releaseGL();
         }
      }
   }

   @SubscribeEvent
   public void onTick(ClientTickEvent event) {
      if (mc.player != null) {
         ModuleManager.onUpdate();
         TargetPlayers.onUpdate();
         RainbowUtils.updateRainbow();
      }
   }

   @SubscribeEvent
   public void onAttack(AttackEntityEvent event) {
      TargetPlayers.onAttack(event);
   }

   @SubscribeEvent
   public void onWorldRender(RenderWorldLastEvent event) {
      if (!event.isCanceled()) {
         ModuleManager.onWorldRender(event);
      }
   }

   @SubscribeEvent
   public void onChatMessage(ClientChatEvent event) {
      if (event.getMessage().startsWith(Command.getPrefix())) {
         String message = event.getMessage();
         event.setCanceled(true);
         CommandManager.runCommand(message.substring(Command.getPrefix().length()));
      }
   }

   @SubscribeEvent
   public void onRenderPre(Pre event) {
      if (event.getType() == ElementType.BOSSINFO && Xulu.MODULE_MANAGER.getModuleByName("BossStack").isToggled()) {
         event.setCanceled(true);
      }
   }
}
