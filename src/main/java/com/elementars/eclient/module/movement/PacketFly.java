package com.elementars.eclient.module.movement;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;
import net.minecraft.network.play.client.CPacketConfirmTeleport;
import net.minecraft.network.play.client.CPacketPlayer.Position;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;

public class PacketFly extends Module {
   private final Value<Boolean> defaults = this.register(new Value<>("Defaults", this, false));
   private final Value<Short> cooldown = this.register(new Value<>("Cooldown", this, (short)0, (short)0, (short)10));
   private final Value<Float> fallSpeed = this.register(new Value<>("Fall Speed", this, 0.005F, 0.0F, 10.0F));
   private final Value<Float> upSpeed = this.register(new Value<>("Up Speed", this, 0.05F, 0.0F, 10.0F));
   private float counter = 0.0F;
   int j;

   public PacketFly() {
      super("PacketFly", "Flies with packets", 0, Category.MOVEMENT, true);
   }

   @Override
   public void onUpdate() {
      if (this.defaults.getValue()) {
         this.cooldown.setValue((short)0);
         this.fallSpeed.setValue(0.005F);
         this.upSpeed.setValue(0.05F);
      }
   }

   @Override
   public void onEnable() {
      MinecraftForge.EVENT_BUS.register(this);
      this.j = 0;
   }

   @Override
   public void onDisable() {
      MinecraftForge.EVENT_BUS.unregister(this);
   }

   @SubscribeEvent
   public void onTick(ClientTickEvent event) {
      if (mc.player != null) {
         if (event.phase == Phase.END) {
            if (!mc.player.isElytraFlying()) {
               if (this.counter < 1.0F) {
                  this.counter = this.counter + this.cooldown.getValue().shortValue();
                  mc.player.connection.sendPacket(new Position(mc.player.posX, mc.player.posY, mc.player.posZ, mc.player.onGround));
                  mc.player.connection.sendPacket(new Position(mc.player.posX, mc.player.posY - 0.03, mc.player.posZ, mc.player.onGround));
                  mc.player.connection.sendPacket(new CPacketConfirmTeleport(++this.j));
               } else {
                  this.counter--;
               }
            }
         } else if (mc.gameSettings.keyBindJump.isPressed()) {
            mc.player.motionY = this.upSpeed.getValue().floatValue();
         } else {
            mc.player.motionY = -this.fallSpeed.getValue();
         }
      }
   }
}
