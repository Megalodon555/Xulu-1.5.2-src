package com.elementars.eclient.module.combat;

import com.elementars.eclient.command.Command;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventReceivePacket;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.ColorTextUtils;
import com.elementars.eclient.config.Value;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemPotion;
import net.minecraft.network.play.server.SPacketEntityStatus;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.math.AxisAlignedBB;

public class StrengthDetect extends Module {
   private final Value<Boolean> watermark = this.register(new Value<>("Watermark", this, true));
   private final Value<String> color = this.register(new Value<>("Color", this, "White", ColorTextUtils.colors));
   public static List<EntityPlayer> drinkSet = new ArrayList<>();
   public static List<EntityPlayer> strPlayers = new ArrayList<>();

   public StrengthDetect() {
      super("StrengthDetect", "Detects when someone has strength (BUGGY)", 0, Category.COMBAT, true);
   }

   @Override
   public void onUpdate() {
      if (mc.player != null) {
         for (EntityPlayer entityPlayer : mc.world.playerEntities) {
            for (PotionEffect potionEffect : entityPlayer.getActivePotionEffects()) {
               boolean flag = true;
               if (potionEffect.getPotion() == MobEffects.STRENGTH) {
                  strPlayers.add(entityPlayer);
                  flag = false;
               }

               if (flag) {
                  strPlayers.remove(entityPlayer);
               }
            }

            if (entityPlayer.getHealth() == 0.0F && strPlayers.contains(entityPlayer)) {
               strPlayers.remove(entityPlayer);
            }
         }
      }
   }

   @EventTarget
   public void onPacket(EventReceivePacket event) {
      if (event.getPacket() instanceof SPacketEntityStatus) {
         SPacketEntityStatus packet = (SPacketEntityStatus)event.getPacket();
         if (packet.getOpCode() == 35 && packet.getEntity(mc.world) instanceof EntityPlayer) {
            EntityPlayer entity = (EntityPlayer)packet.getEntity(mc.world);
            strPlayers.remove(entity);
            Command.sendRawChatMessage(ColorTextUtils.getColor(this.color.getValue()) + entity.getName() + " no longer has strength!");
         }
      }

      if (event.getPacket() instanceof SPacketSoundEffect) {
         SPacketSoundEffect packet = (SPacketSoundEffect)event.getPacket();
         if (packet.sound.getSoundName().toString().equalsIgnoreCase("minecraft:entity.generic.drink")) {
            List<EntityPlayer> players = mc.world
               .getEntitiesWithinAABB(
                  EntityPlayer.class,
                  new AxisAlignedBB(
                     packet.getX() - 1.0, packet.getY() - 1.0, packet.getZ() - 1.0, packet.getX() + 1.0, packet.getY() + 1.0, packet.getZ() + 1.0
                  )
               );
            EntityPlayer drinker = null;
            if (players.size() > 1) {
               for (EntityPlayer player : players) {
                  if (drinker == null
                     || player.getDistance(packet.getX(), packet.getY(), packet.getZ()) < drinker.getDistance(packet.getX(), packet.getY(), packet.getZ())) {
                     drinker = player;
                  }
               }
            } else {
               drinker = players.get(0);
            }

            if (drinker.getHeldItemMainhand().getItem() instanceof ItemPotion) {
               for (PotionEffect p : PotionUtils.getEffectsFromStack(drinker.getHeldItemMainhand())) {
                  if (p.getPotion() == MobEffects.STRENGTH) {
                     drinkSet.add(drinker);
                  }
               }
            }
         } else if (packet.sound.getSoundName().toString().equalsIgnoreCase("minecraft:item.armor.equip_generic")) {
            List<EntityPlayer> playersx = mc.world
               .getEntitiesWithinAABB(
                  EntityPlayer.class,
                  new AxisAlignedBB(
                     packet.getX() - 1.0, packet.getY() - 1.0, packet.getZ() - 1.0, packet.getX() + 1.0, packet.getY() + 1.0, packet.getZ() + 1.0
                  )
               );
            EntityPlayer drinkerx = null;
            if (playersx.size() > 1) {
               for (EntityPlayer playerx : playersx) {
                  if (drinkerx == null
                     || playerx.getDistance(packet.getX(), packet.getY(), packet.getZ()) < drinkerx.getDistance(packet.getX(), packet.getY(), packet.getZ())) {
                     drinkerx = playerx;
                  }
               }
            } else {
               drinkerx = playersx.get(0);
            }

            if (drinkSet.contains(drinkerx) && drinkerx.getHeldItemMainhand().getItem() == Items.GLASS_BOTTLE) {
               strPlayers.add(drinkerx);
               drinkSet.remove(drinkerx);
               Command.sendRawChatMessage(ColorTextUtils.getColor(this.color.getValue()) + drinkerx.getName() + " has drank a strength pot!");
            }
         }
      }
   }
}
