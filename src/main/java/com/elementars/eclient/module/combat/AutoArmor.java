package com.elementars.eclient.module.combat;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.Timer;
import com.elementars.eclient.config.Value;
import java.util.Arrays;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.inventory.ClickType;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

public class AutoArmor extends Module {
   private Timer timer = new Timer();
   private int[] bestArmorDamage;
   private int[] bestArmorSlots;
   private Value<Boolean> pif = this.register(new Value<>("Pickup If Full", this, true));
   private Value<Boolean> replace = this.register(new Value<>("Replace Empty", this, true));
   private Value<Boolean> preserve = this.register(new Value<>("Preserve Damaged", this, false));
   private Value<Integer> preserveDMG = this.register(new Value<>("Damage %", this, 5, 0, 100));
   private Value<Integer> ms = this.register(new Value<>("MS delay", this, 500, 0, 1000));

   public AutoArmor() {
      super("AutoArmor", "Automatically refills armor", 0, Category.COMBAT, true);
   }

   @Override
   public void onUpdate() {
      if (!(mc.currentScreen instanceof GuiContainer) || mc.currentScreen instanceof InventoryEffectRenderer) {
         this.searchSlots();

         for (int i = 0; i < 4; i++) {
            if (this.bestArmorSlots[i] != -1) {
               int bestSlot = this.bestArmorSlots[i];
               if (bestSlot < 9) {
                  bestSlot += 36;
               }

               if (!mc.player.inventory.armorItemInSlot(i).isEmpty()) {
                  if (mc.player.inventory.getFirstEmptyStack() == -1
                     && !AutoTotem.switchInProgress
                     && !Offhand.switchInProgress
                     && !MiddleClickPearl.switchInProgress
                     && this.pif.getValue()) {
                     mc.playerController.windowClick(mc.player.inventoryContainer.windowId, 8 - i, 0, ClickType.PICKUP, mc.player);
                     mc.playerController.windowClick(mc.player.inventoryContainer.windowId, bestSlot, 0, ClickType.PICKUP, mc.player);
                     mc.playerController.windowClick(mc.player.inventoryContainer.windowId, 8 - i, 0, ClickType.PICKUP, mc.player);
                     continue;
                  }

                  mc.playerController.windowClick(mc.player.inventoryContainer.windowId, 8 - i, 0, ClickType.QUICK_MOVE, mc.player);
                  if (!this.timer.hasReached(this.ms.getValue().intValue())) {
                     return;
                  }
               }

               mc.playerController.windowClick(mc.player.inventoryContainer.windowId, bestSlot, 0, ClickType.QUICK_MOVE, mc.player);
               this.timer.reset();
            }
         }
      }
   }

   private void searchSlots() {
      this.bestArmorDamage = new int[4];
      this.bestArmorSlots = new int[4];
      Arrays.fill(this.bestArmorDamage, -1);
      Arrays.fill(this.bestArmorSlots, -1);

      for (int i = 0; i < this.bestArmorSlots.length; i++) {
         ItemStack itemStack = mc.player.inventory.armorItemInSlot(i);
         if (itemStack.getItem() instanceof ItemArmor) {
            ItemArmor armor = (ItemArmor)itemStack.getItem();
            if (this.preserve.getValue()) {
               float dmg = ((float)itemStack.getMaxDamage() - itemStack.getItemDamage()) / itemStack.getMaxDamage();
               int percent = (int)(dmg * 100.0F);
               if (percent > this.preserveDMG.getValue()) {
                  this.bestArmorDamage[i] = armor.damageReduceAmount;
               }
            } else {
               this.bestArmorDamage[i] = armor.damageReduceAmount;
            }
         } else if (itemStack.isEmpty() && !this.replace.getValue()) {
            this.bestArmorDamage[i] = Integer.MAX_VALUE;
         }
      }

      for (int ix = 0; ix < 36; ix++) {
         ItemStack itemStack = mc.player.inventory.getStackInSlot(ix);
         if (itemStack.getCount() <= 1 && itemStack.getItem() instanceof ItemArmor) {
            ItemArmor armor = (ItemArmor)itemStack.getItem();
            int armorType = armor.armorType.ordinal() - 2;
            if (this.bestArmorDamage[armorType] < armor.damageReduceAmount) {
               this.bestArmorDamage[armorType] = armor.damageReduceAmount;
               this.bestArmorSlots[armorType] = ix;
            }
         }
      }
   }
}
