package com.elementars.eclient.module.combat;

import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.LocalPlayerUpdateEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.google.common.collect.Maps;
import com.elementars.eclient.config.Value;
import java.util.Map;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;

public class Offhand extends Module {
   private Map<String, Item> itemMap = Maps.newHashMap();
   private final Value<String> item = this.register(new Value<>("Item", this, "Crystals", new String[]{"Crystals", "Gapples"}));
   public final Value<Boolean> conserveGapples = this.register(new Value<>("Conserve Gap", this, true));
   private final Value<Boolean> gapOnSword = this.register(new Value<>("Gap On Sword", this, false));
   private final Value<Integer> delay = this.register(new Value<>("Delay", this, 1, 0, 5));
   public static boolean switchInProgress = false;
   boolean didFirst = false;
   int switchDelay1 = -1;
   int switchDelay2 = -1;
   int slot = -1;

   public Offhand() {
      super("Offhand", "Automatically places items in your offhand", 0, Category.COMBAT, true);
      this.itemMap.put("Crystals", Items.END_CRYSTAL);
      this.itemMap.put("Gapples", Items.GOLDEN_APPLE);
   }

   @Override
   public void onUpdate() {
      if (!switchInProgress) {
         if (!(mc.currentScreen instanceof GuiContainer)) {
            if (AutoTotem.offhand_delay == 0) {
               if (this.isOk() && mc.player.getHeldItemOffhand().getItem() != this.itemMap.get(this.getItem())) {
                  int slot = this.getSlot() < 9 ? this.getSlot() + 36 : this.getSlot();
                  if (this.getSlot() != -1) {
                     this.slot = slot;
                     switchInProgress = true;
                  }
               }
            }
         }
      }
   }

   @EventTarget
   public void onPlayerUpdate(LocalPlayerUpdateEvent event) {
      if (switchInProgress) {
         if (this.switchDelay1 > 0) {
            this.switchDelay1--;
         }

         if (this.switchDelay2 > 0) {
            this.switchDelay2--;
         }

         if (!this.didFirst) {
            mc.playerController.windowClick(0, this.slot, 0, ClickType.PICKUP, mc.player);
            this.switchDelay1 = this.delay.getValue();
            this.didFirst = true;
            return;
         }

         if (this.switchDelay1 == 0) {
            mc.playerController.windowClick(0, 45, 0, ClickType.PICKUP, mc.player);
            this.switchDelay1 = -1;
            this.switchDelay2 = this.delay.getValue();
            return;
         }

         if (this.switchDelay2 == 0) {
            mc.playerController.windowClick(0, this.slot, 0, ClickType.PICKUP, mc.player);
            this.switchDelay1 = -1;
            this.switchDelay2 = -1;
            this.slot = -1;
            switchInProgress = false;
            this.didFirst = false;
         }
      }
   }

   private boolean isOk() {
      return mc.player.getHealth() + mc.player.getAbsorptionAmount() > getModuleT(AutoTotem.class).health.getValue().intValue()
         && mc.player.getItemStackFromSlot(EntityEquipmentSlot.CHEST).getItem() != Items.ELYTRA;
   }

   String getItem() {
      return this.gapOnSword.getValue() && mc.player.getHeldItemMainhand().getItem() == Items.DIAMOND_SWORD ? "Gapples" : this.item.getValue();
   }

   int getSlot() {
      int slot = -1;

      for (int i = 45; i > -1; i--) {
         if (mc.player.inventory.getStackInSlot(i).getItem() == this.itemMap.get(this.getItem())) {
            slot = i;
            break;
         }
      }

      return slot;
   }

   @Override
   public String getHudInfo() {
      int items = 0;

      for (int i = 45; i > -1; i--) {
         if (mc.player.inventory.getStackInSlot(i).getItem() == this.itemMap.get(this.item.getValue())) {
            items += mc.player.inventory.getStackInSlot(i).getCount();
         }
      }

      return items + "";
   }
}
