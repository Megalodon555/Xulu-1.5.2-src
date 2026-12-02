package com.elementars.eclient.module.movement;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;
import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.network.play.client.CPacketEntityAction;
import net.minecraft.network.play.client.CPacketEntityAction.Action;

public class ForgeFly extends Module {
   private final Value<Boolean> fenable = this.register(new Value<>("Fly on Enable", this, false));
   private final Value<Double> speed = this.register(new Value<>("Speed", this, 0.05, 0.0, 10.0));

   public ForgeFly() {
      super("ForgeFly", "ForgeHax ElytraFlight", 0, Category.MOVEMENT, true);
   }

   private void enableFly() {
      if (mc.player != null && mc.player.capabilities != null) {
         mc.player.capabilities.allowFlying = true;
         mc.player.capabilities.isFlying = true;
      }
   }

   private void disableFly() {
      if (mc.player != null && mc.player.capabilities != null) {
         PlayerCapabilities gmCaps = new PlayerCapabilities();
         mc.playerController.getCurrentGameType().configurePlayerCapabilities(gmCaps);
         PlayerCapabilities capabilities = mc.player.capabilities;
         capabilities.allowFlying = gmCaps.allowFlying;
         capabilities.isFlying = gmCaps.allowFlying && capabilities.isFlying;
         capabilities.setFlySpeed(gmCaps.getFlySpeed());
      }
   }

   @Override
   public void onEnable() {
      if (this.fenable.getValue()) {
         mc.addScheduledTask(() -> {
            if (mc.player != null && !mc.player.isElytraFlying()) {
               mc.player.connection.sendPacket(new CPacketEntityAction(mc.player, Action.START_FALL_FLYING));
            }
         });
      }
   }

   @Override
   public void onDisable() {
      this.disableFly();
      if (mc.player != null) {
         mc.player.connection.sendPacket(new CPacketEntityAction(mc.player, Action.START_FALL_FLYING));
      }
   }

   @Override
   public void onUpdate() {
      if (mc.player.isElytraFlying()) {
         this.enableFly();
      }

      mc.player.capabilities.setFlySpeed(this.speed.getValue().floatValue());
   }
}
