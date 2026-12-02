package com.elementars.eclient.module.misc;

import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventReceivePacket;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;
import net.minecraft.init.SoundEvents;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.util.SoundEvent;

public class AntiSound extends Module {
   public final Value<Boolean> wither = this.register(new Value<>("Wither Ambient", this, true));
   private final Value<Boolean> witherHurt = this.register(new Value<>("Wither Hurt", this, true));
   public final Value<Boolean> witherSpawn = this.register(new Value<>("Wither Spawn", this, false));
   private final Value<Boolean> witherDeath = this.register(new Value<>("Wither Death", this, false));
   private final Value<Boolean> punches = this.register(new Value<>("Punches", this, true));
   private final Value<Boolean> punchW = this.register(new Value<>("Weak Punch", this, true));
   private final Value<Boolean> punchKB = this.register(new Value<>("Knockback Punch", this, true));
   private final Value<Boolean> explosion = this.register(new Value<>("Explosion", this, false));
   public final Value<Boolean> totem = this.register(new Value<>("Totem Pop", this, false));
   public final Value<Boolean> elytra = this.register(new Value<>("Elytra Wind", this, true));
   public final Value<Boolean> portal = this.register(new Value<>("Nether Portal", this, true));

   public AntiSound() {
      super("AntiSound", "Blacklists certain annoying sounds", 0, Category.MISC, true);
   }

   @Override
   public void onEnable() {
      EVENT_BUS.register(this);
   }

   @Override
   public void onDisable() {
      EVENT_BUS.unregister(this);
   }

   @EventTarget
   public void onRecieve(EventReceivePacket event) {
      if (event.getPacket() instanceof SPacketSoundEffect) {
         SPacketSoundEffect packet = (SPacketSoundEffect)event.getPacket();
         if (this.shouldCancelSound(packet.getSound())) {
            event.setCancelled(true);
         }
      }
   }

   private boolean shouldCancelSound(SoundEvent soundEvent) {
      if (soundEvent == SoundEvents.ENTITY_WITHER_AMBIENT && this.wither.getValue()) {
         return true;
      } else if (soundEvent == SoundEvents.ENTITY_WITHER_SPAWN && this.witherSpawn.getValue()) {
         return true;
      } else if (soundEvent == SoundEvents.ENTITY_WITHER_HURT && this.witherHurt.getValue()) {
         return true;
      } else if (soundEvent == SoundEvents.ENTITY_WITHER_DEATH && this.witherDeath.getValue()) {
         return true;
      } else if (soundEvent == SoundEvents.ENTITY_PLAYER_ATTACK_NODAMAGE && this.punches.getValue()) {
         return true;
      } else if (soundEvent == SoundEvents.ENTITY_PLAYER_ATTACK_WEAK && this.punchW.getValue()) {
         return true;
      } else {
         return soundEvent == SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK && this.punchKB.getValue()
            ? true
            : soundEvent == SoundEvents.ENTITY_GENERIC_EXPLODE && this.explosion.getValue();
      }
   }
}
