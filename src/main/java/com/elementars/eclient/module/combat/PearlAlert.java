package com.elementars.eclient.module.combat;

import com.elementars.eclient.command.Command;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.ColorTextUtils;
import com.elementars.eclient.config.Value;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.MinecraftForge;

public class PearlAlert extends Module {
   private final Value<Boolean> watermark = this.register(new Value<>("Watermark", this, true));
   private final Value<String> color = this.register(new Value<>("Color", this, "White", ColorTextUtils.colors));
   ConcurrentHashMap<UUID, Integer> uuidMap = new ConcurrentHashMap<>();

   public PearlAlert() {
      super("PearlAlert", "Alerts pearls thrown", 0, Category.COMBAT, true);
   }

   @Override
   public void onEnable() {
      MinecraftForge.EVENT_BUS.register(this);
   }

   @Override
   public void onDisable() {
      MinecraftForge.EVENT_BUS.unregister(this);
   }

   @Override
   public void onUpdate() {
      for (Entity entity : mc.world.loadedEntityList) {
         if (entity instanceof EntityEnderPearl) {
            EntityPlayer closest = null;

            for (EntityPlayer p : mc.world.playerEntities) {
               if (closest == null || entity.getDistance(p) < entity.getDistance(closest)) {
                  closest = p;
               }
            }

            if (closest != null
               && closest.getDistance(entity) < 2.0F
               && !this.uuidMap.containsKey(entity.getUniqueID())
               && !closest.getName().equalsIgnoreCase(mc.player.getName())) {
               this.uuidMap.put(entity.getUniqueID(), 200);
               if (this.watermark.getValue()) {
                  Command.sendChatMessage(
                     ColorTextUtils.getColor(this.color.getValue())
                        + closest.getName()
                        + " threw a pearl towards "
                        + this.getTitle(entity.getHorizontalFacing().getName())
                        + "!"
                  );
               } else {
                  Command.sendRawChatMessage(
                     ColorTextUtils.getColor(this.color.getValue())
                        + closest.getName()
                        + " threw a pearl towards "
                        + this.getTitle(entity.getHorizontalFacing().getName())
                        + "!"
                  );
               }
            }
         }
      }

      this.uuidMap.forEach((name, timeout) -> {
         if (timeout <= 0) {
            this.uuidMap.remove(name);
         } else {
            this.uuidMap.put(name, timeout - 1);
         }
      });
   }

   public String getTitle(String in) {
      if (in.equalsIgnoreCase("west")) {
         return "east";
      } else {
         return in.equalsIgnoreCase("east") ? "west" : in;
      }
   }
}
