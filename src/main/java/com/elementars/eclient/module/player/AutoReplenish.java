package com.elementars.eclient.module.player;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.Pair;
import com.elementars.eclient.config.Value;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ClickType;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class AutoReplenish extends Module {
   Value<String> mode = this.register(new Value<>("Mode", this, "All", new String[]{"All", "Crystals", "Xp", "Both"}));
   Value<Integer> threshold = this.register(new Value<>("Threshold", this, 32, 1, 63));
   Value<Integer> tickdelay = this.register(new Value<>("Delay", this, 2, 1, 10));
   private int delay_step = 0;

   public AutoReplenish() {
      super("AutoReplenish", "Automatically replenishes stacks in the hotbar", 0, Category.PLAYER, true);
   }

   @Override
   public void onUpdate() {
      if (!(mc.currentScreen instanceof GuiContainer)) {
         if (this.delay_step < this.tickdelay.getValue()) {
            this.delay_step++;
         } else {
            this.delay_step = 0;
            Pair<Integer, Integer> slots = this.findReplenishableHotbarSlot();
            if (slots != null) {
               int inventorySlot = slots.getKey();
               int hotbarSlot = slots.getValue();
               mc.playerController.windowClick(0, inventorySlot, 0, ClickType.PICKUP, mc.player);
               mc.playerController.windowClick(0, hotbarSlot, 0, ClickType.PICKUP, mc.player);
               mc.playerController.windowClick(0, inventorySlot, 0, ClickType.PICKUP, mc.player);
               mc.playerController.updateController();
            }
         }
      }
   }

   private Pair<Integer, Integer> findReplenishableHotbarSlot() {
      Pair<Integer, Integer> returnPair = null;

      for (Entry<Integer, ItemStack> hotbarSlot : this.get_hotbar().entrySet()) {
         ItemStack stack = hotbarSlot.getValue();
         if (!stack.isEmpty && stack.getItem() != Items.AIR && stack.isStackable()) {
            switch (this.mode.getValue()) {
               case "Crystals":
                  if (stack.getItem() != Items.END_CRYSTAL) {
                     continue;
                  }
                  break;
               case "Xp":
                  if (stack.getItem() != Items.EXPERIENCE_BOTTLE) {
                     continue;
                  }
                  break;
               case "Both":
                  if (stack.getItem() != Items.END_CRYSTAL || stack.getItem() != Items.EXPERIENCE_BOTTLE) {
                     continue;
                  }
            }

            if (stack.stackSize < stack.getMaxStackSize() && stack.stackSize <= this.threshold.getValue()) {
               int inventorySlot = this.findCompatibleInventorySlot(stack);
               if (inventorySlot != -1) {
                  returnPair = new Pair<>(inventorySlot, hotbarSlot.getKey());
               }
            }
         }
      }

      return returnPair;
   }

   private int findCompatibleInventorySlot(ItemStack hotbarStack) {
      int inventorySlot = -1;
      int smallestStackSize = 999;

      for (Entry<Integer, ItemStack> entry : this.get_inventory().entrySet()) {
         ItemStack inventoryStack = entry.getValue();
         if (!inventoryStack.isEmpty && inventoryStack.getItem() != Items.AIR && this.isCompatibleStacks(hotbarStack, inventoryStack)) {
            int currentStackSize = ((ItemStack)mc.player.inventoryContainer.getInventory().get(entry.getKey())).stackSize;
            if (smallestStackSize > currentStackSize) {
               smallestStackSize = currentStackSize;
               inventorySlot = entry.getKey();
            }
         }
      }

      return inventorySlot;
   }

   private boolean isCompatibleStacks(ItemStack stack1, ItemStack stack2) {
      if (!stack1.getItem().equals(stack2.getItem())) {
         return false;
      } else {
         if (stack1.getItem() instanceof ItemBlock && stack2.getItem() instanceof ItemBlock) {
            Block block1 = ((ItemBlock)stack1.getItem()).getBlock();
            Block block2 = ((ItemBlock)stack2.getItem()).getBlock();
            if (!block1.material.equals(block2.material)) {
               return false;
            }
         }

         return stack1.getDisplayName().equals(stack2.getDisplayName()) && stack1.getItemDamage() == stack2.getItemDamage();
      }
   }

   private Map<Integer, ItemStack> get_inventory() {
      return this.get_inv_slots(9, 35);
   }

   private Map<Integer, ItemStack> get_hotbar() {
      return this.get_inv_slots(36, 44);
   }

   private Map<Integer, ItemStack> get_inv_slots(int current, int last) {
      Map<Integer, ItemStack> fullInventorySlots = new HashMap<>();

      while (current <= last) {
         fullInventorySlots.put(current, (ItemStack)mc.player.inventoryContainer.getInventory().get(current));
         current++;
      }

      return fullInventorySlots;
   }
}
