package com.elementars.eclient.module.render;

import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventReceivePacket;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.SPacketSpawnExperienceOrb;
import net.minecraft.network.play.server.SPacketSpawnGlobalEntity;
import net.minecraft.network.play.server.SPacketSpawnMob;
import net.minecraft.network.play.server.SPacketSpawnObject;
import net.minecraft.network.play.server.SPacketSpawnPainting;
import net.minecraftforge.client.event.RenderBlockOverlayEvent;
import net.minecraftforge.client.event.RenderBlockOverlayEvent.OverlayType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class NoRender extends Module {
   private final Value<Boolean> mob = this.register(new Value<>("Mob", this, false));
   private final Value<Boolean> gentity = this.register(new Value<>("GEntity", this, false));
   public final Value<Boolean> armor = this.register(new Value<>("Armor", this, false));
   public final Value<Boolean> armorTrans = this.register(new Value<>("Armor Transparency", this, false));
   public final Value<Integer> alpha = this.register(new Value<>("Transparency", this, 255, 0, 255));
   private final Value<Boolean> object = this.register(new Value<>("Object", this, false));
   private final Value<Boolean> xp = this.register(new Value<>("XP", this, false));
   private final Value<Boolean> paint = this.register(new Value<>("Paintings", this, false));
   private final Value<Boolean> fire = this.register(new Value<>("Fire", this, true));

   public NoRender() {
      super("NoRender", "Prevents rendering of certain things", 0, Category.RENDER, true);
   }

   @Override
   public void onEnable() {
      MinecraftForge.EVENT_BUS.register(this);
   }

   @Override
   public void onDisable() {
      MinecraftForge.EVENT_BUS.unregister(this);
   }

   @EventTarget
   public void onPacket(EventReceivePacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof SPacketSpawnMob && this.mob.getValue()
         || packet instanceof SPacketSpawnGlobalEntity && this.gentity.getValue()
         || packet instanceof SPacketSpawnObject && this.object.getValue()
         || packet instanceof SPacketSpawnExperienceOrb && this.xp.getValue()
         || packet instanceof SPacketSpawnPainting && this.paint.getValue()) {
         event.setCancelled(true);
      }
   }

   @SubscribeEvent
   public void onBlockOverlay(RenderBlockOverlayEvent event) {
      if (this.fire.getValue() && event.getOverlayType() == OverlayType.FIRE) {
         event.setCanceled(true);
      }
   }
}
