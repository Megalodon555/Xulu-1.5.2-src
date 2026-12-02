package com.elementars.eclient.module.player;

import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventReceivePacket;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.server.SPacketDisconnect;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientConnectedToServerEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent;

public class AntiVoid extends Module {
   private final Value<String> mode = this.register(new Value<>("Mode", this, "Normal", new String[]{"AFK Elytra", "Normal"}));
   private final Value<Integer> y_level = this.register(new Value<>("Y Level", this, 100, 0, 256));
   public Set<String> ipList = new HashSet<>();
   public static AntiVoid INSTANCE;
   private boolean wasElytraFlying;
   int delay;

   public AntiVoid() {
      super("AntiVoid", "Prevents death from afk flying", 0, Category.PLAYER, true);
      INSTANCE = this;
   }

   @Override
   public void onEnable() {
      FMLCommonHandler.instance().bus().register(this);
   }

   @Override
   public void onDisable() {
      FMLCommonHandler.instance().bus().unregister(this);
   }

   private boolean isOverVoid() {
      return mc.world.getBlockState(new BlockPos((int)mc.player.posX, 0, (int)mc.player.posZ)).getBlock() == Blocks.AIR;
   }

   @Override
   public void onUpdate() {
      if (mc.player != null && mc.world != null) {
         if (this.mode.getValue().equalsIgnoreCase("Normal")) {
            boolean isVoid = true;

            for (int i = (int)mc.player.posY; i > -1; i--) {
               if (mc.world.getBlockState(new BlockPos(mc.player.posX, i, mc.player.posZ)).getBlock() != Blocks.AIR) {
                  isVoid = false;
                  break;
               }
            }

            if (mc.player.posY < this.y_level.getValue().intValue() && isVoid) {
               mc.player.motionY = 0.0;
            }
         } else if (mc.player.isElytraFlying()) {
            this.wasElytraFlying = true;
         } else if (mc.player.posY < this.y_level.getValue().intValue() && this.wasElytraFlying && this.isOverVoid()) {
            mc.world.sendQuittingDisconnectingPacket();
            this.wasElytraFlying = false;
         }
      }
   }

   @EventTarget
   public void onPacket(EventReceivePacket event) {
      if (event.getPacket() instanceof SPacketDisconnect && mc.getCurrentServerData() != null && mc.player != null) {
         this.ipList.add(mc.getCurrentServerData().serverIP);
      }
   }

   @SubscribeEvent
   public void onDisconnect(ClientDisconnectionFromServerEvent event) {
      if (mc.getCurrentServerData() != null && mc.player != null) {
         this.ipList.add(mc.getCurrentServerData().serverIP);
      }
   }

   @SubscribeEvent
   public void onConnect(ClientConnectedToServerEvent event) {
      if (mc.getCurrentServerData() != null) {
         this.ipList.remove(mc.getCurrentServerData().serverIP);
      }
   }
}
