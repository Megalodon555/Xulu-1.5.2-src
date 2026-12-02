package com.elementars.eclient.module.combat;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.EntityUtil;
import com.elementars.eclient.util.TargetPlayers;
import com.elementars.eclient.config.Value;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class AutoEz extends Module {
   private ArrayList<String> dummy = new ArrayList<>(Arrays.asList("Change this in the settings"));
   private final Value<String> message = this.register(new Value<>("Message", this, "NAME has been put in the montage", this.dummy));
   private final Value<Boolean> mode = this.register(new Value<>("Names", this, true));
   private final Value<Boolean> autocityboss = this.register(new Value<>("AutoCityboss", this, false));
   private final Value<String> acmessage = this.register(new Value<>("AC message", this, "NAME ez pop", this.dummy));
   private final Value<Boolean> acmode = this.register(new Value<>("AC Names", this, true));
   private final Value<Boolean> autoezhelmet = this.register(new Value<>("AutoEZHelmet", this, false));
   private final Value<String> ahmessage = this.register(new Value<>("AH message", this, "NAME ez helmet", this.dummy));
   private final Value<Boolean> ahmode = this.register(new Value<>("AH Names", this, true));
   private EntityPlayer target;
   private ConcurrentHashMap<String, Integer> targettedplayers = new ConcurrentHashMap<>();
   private ArrayList<EntityPlayer> targets;
   private EntityEnderCrystal crystal;
   private int hasBeenCombat;
   private ConcurrentHashMap<String, Integer> totemplayers = new ConcurrentHashMap<>();
   private ConcurrentHashMap<String, Integer> helmetplayers = new ConcurrentHashMap<>();
   private int acdelay;
   private int ahdelay;
   public static AutoEz INSTANCE;

   public AutoEz() {
      super("AutoEZ", "Sends toxic messages for you (use NAME like in Welcome)", 0, Category.COMBAT, true);
      INSTANCE = this;
   }

   @Override
   public void onEnable() {
      MinecraftForge.EVENT_BUS.register(this);
   }

   @Override
   public void onDisable() {
      MinecraftForge.EVENT_BUS.unregister(this);
   }

   @SubscribeEvent
   public void onAttack(AttackEntityEvent event) {
      if (this.isToggled() && event.getTarget() instanceof EntityEnderCrystal) {
         this.crystal = (EntityEnderCrystal)event.getTarget();
      }

      if (this.isToggled() && event.getTarget() instanceof EntityPlayer) {
         EntityPlayer target = (EntityPlayer)event.getTarget();
         if (target.getHealth() <= 0.0F || target.isDead) {
            if (this.mode.getValue()) {
               this.sendChatMessage(this.message.getValue(), target.getName());
            } else {
               this.sendChatMessage(this.message.getValue(), null);
            }
         }
      }
   }

   @SubscribeEvent
   public void onDeath(LivingDeathEvent event) {
      if (mc.player != null) {
         EntityLivingBase entity = event.getEntityLiving();
         if (entity != null && EntityUtil.isPlayer(entity)) {
            EntityPlayer target = (EntityPlayer)entity;
            if (target.getHealth() <= 0.0F) {
               String name = target.getName();
               if (TargetPlayers.targettedplayers.containsKey(name)) {
                  if (this.mode.getValue()) {
                     this.sendChatMessage(this.message.getValue(), name);
                  } else {
                     this.sendChatMessage(this.message.getValue(), null);
                  }

                  TargetPlayers.targettedplayers.remove(name);
               }
            }
         }
      }
   }

   @Override
   public void onUpdate() {
      if (mc.player.isDead) {
         this.hasBeenCombat = 0;
      }

      for (Entity entity : mc.world.getLoadedEntityList()) {
         if (EntityUtil.isPlayer(entity)) {
            EntityPlayer player = (EntityPlayer)entity;
            if (!(player.getHealth() > 0.0F)) {
               String name2 = player.getName();
               if (TargetPlayers.targettedplayers.containsKey(name2)) {
                  if (this.mode.getValue()) {
                     this.sendChatMessage(this.message.getValue(), name2);
                  } else {
                     this.sendChatMessage(this.message.getValue(), null);
                  }

                  TargetPlayers.targettedplayers.remove(name2);
               }
            }
         }
      }

      if (this.autocityboss.getValue() && this.acdelay == 0) {
         for (Entity entityx : mc.world.getLoadedEntityList()) {
            if (EntityUtil.isPlayer(entityx)) {
               EntityPlayer player = (EntityPlayer)entityx;
               if (player.getHeldItemOffhand().getItem() == Items.TOTEM_OF_UNDYING) {
                  this.totemplayers.put(player.getName(), 20);
               } else {
                  String name2 = player.getName();
                  if (TargetPlayers.targettedplayers.containsKey(name2) && this.totemplayers.containsKey(name2) && mc.world.playerEntities.contains(player)) {
                     if (this.acmode.getValue()) {
                        this.sendChatMessage(this.acmessage.getValue(), name2);
                     } else {
                        this.sendChatMessage(this.acmessage.getValue(), null);
                     }

                     TargetPlayers.targettedplayers.remove(name2);
                     this.totemplayers.remove(name2);
                     this.acdelay = 1500;
                     break;
                  }
               }
            }
         }
      }

      if (this.autoezhelmet.getValue() && this.ahdelay == 0) {
         for (Entity entityxx : mc.world.getLoadedEntityList()) {
            if (EntityUtil.isPlayer(entityxx)) {
               EntityPlayer player = (EntityPlayer)entityxx;
               boolean helmet = false;

               for (ItemStack itemStack : player.getArmorInventoryList()) {
                  if (itemStack != null && itemStack.getItem() == Items.DIAMOND_HELMET) {
                     helmet = true;
                  }
               }

               if (helmet) {
                  this.helmetplayers.put(player.getName(), 20);
               } else {
                  String name2 = player.getName();
                  if (TargetPlayers.targettedplayers.containsKey(name2) && this.helmetplayers.containsKey(name2) && mc.world.playerEntities.contains(player)) {
                     if (this.acmode.getValue()) {
                        this.sendChatMessage(this.ahmessage.getValue(), name2);
                     } else {
                        this.sendChatMessage(this.ahmessage.getValue(), null);
                     }

                     TargetPlayers.targettedplayers.remove(name2);
                     this.helmetplayers.remove(name2);
                     this.ahdelay = 1500;
                     break;
                  }
               }
            }
         }
      }

      this.totemplayers.forEach((name, timeout) -> {
         if (timeout <= 0) {
            this.totemplayers.remove(name);
         } else {
            this.totemplayers.put(name, timeout - 1);
         }
      });
      this.helmetplayers.forEach((name, timeout) -> {
         if (timeout <= 0) {
            this.helmetplayers.remove(name);
         } else {
            this.helmetplayers.put(name, timeout - 1);
         }
      });
      if (this.acdelay > 0) {
         this.acdelay--;
      }

      if (this.ahdelay > 0) {
         this.ahdelay--;
      }
   }

   private void sendChatMessage(String message, @Nullable String name) {
      String text = name == null ? message : message.replaceAll("NAME", name);
      mc.player.sendChatMessage(text);
   }
}
