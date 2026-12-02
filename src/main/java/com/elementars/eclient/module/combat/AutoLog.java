package com.elementars.eclient.module.combat;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.network.play.server.SPacketDisconnect;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class AutoLog extends Module {
   private Value<Integer> health = this.register(new Value<>("Health", this, 6, 0, 36));
   private boolean shouldLog = false;
   long lastLog = System.currentTimeMillis();

   public AutoLog() {
      super("AutoLog", "Automatically Logs", 0, Category.COMBAT, true);
   }

   @Override
   public void onEnable() {
      super.onEnable();
   }

   @Override
   public void onDisable() {
      super.onDisable();
   }

   @SubscribeEvent
   private void onEntity(EntityJoinWorldEvent event) {
      if (mc.player != null) {
         if (event.getEntity() instanceof EntityEnderCrystal
            && mc.player.getHealth() - AutoCrystal.calculateDamage((EntityEnderCrystal)event.getEntity(), mc.player) < this.health.getValue().intValue()) {
            this.log();
         }
      }
   }

   @Override
   public void onUpdate() {
      if (this.shouldLog) {
         this.shouldLog = false;
         if (System.currentTimeMillis() - this.lastLog < 2000L) {
            return;
         }

         Minecraft.getMinecraft().getConnection().handleDisconnect(new SPacketDisconnect(new TextComponentString("AutoLogged")));
      }
   }

   private void log() {
      Xulu.MODULE_MANAGER.getModuleByName("AutoReconnect").disable();
      this.shouldLog = true;
      this.lastLog = System.currentTimeMillis();
   }
}
