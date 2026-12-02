package com.elementars.eclient.module.combat;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.entity.living.PotionColorCalculationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class StrengthDetectX extends Module {
   public static final Set<EntityPlayer> strengthPlayers = new HashSet<>();
   public static final Map<EntityPlayer, Integer> strMap = new HashMap<>();

   public StrengthDetectX() {
      super("StrengthDetectX", "Hope this works", 0, Category.COMBAT, true);
   }

   @Override
   public void onEnable() {
      EVENT_BUS.register(this);
   }

   @Override
   public void onDisable() {
      EVENT_BUS.unregister(this);
   }

   @SubscribeEvent
   public void onPotionColor(PotionColorCalculationEvent event) {
      if (event.getEntityLiving() instanceof EntityPlayer) {
         this.sendDebugMessage("Yo this event is being fired");
         boolean hasStrength = false;

         for (PotionEffect potionEffect : event.getEffects()) {
            if (potionEffect.getPotion() == MobEffects.STRENGTH) {
               strMap.put((EntityPlayer)event.getEntityLiving(), potionEffect.getAmplifier());
               this.sendRawDebugMessage(event.getEntityLiving().getName() + " has strength");
               hasStrength = true;
               break;
            }
         }

         if (strMap.containsKey((EntityPlayer)event.getEntityLiving()) && !hasStrength) {
            strMap.remove((EntityPlayer)event.getEntityLiving());
            this.sendRawDebugMessage(event.getEntityLiving().getName() + " no longer has strength");
         }
      }
   }
}
