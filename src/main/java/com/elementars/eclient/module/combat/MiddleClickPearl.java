package com.elementars.eclient.module.combat;

import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventMiddleClick;
import com.elementars.eclient.event.events.LocalPlayerUpdateEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.module.misc.MCF;
import com.elementars.eclient.config.Value;
import net.minecraft.block.Block;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ClickType;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.CPacketHeldItemChange;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceResult.Type;

public class MiddleClickPearl extends Module {
   private final Value<String> mode = this.register(new Value<>("Mode", this, "Switch", new String[]{"Switch", "Instant"}));
   private final Value<Integer> delayA = this.register(new Value<>("Click Delay", this, 1, 0, 5))
      .visibleWhen(integer -> this.mode.getValue().equalsIgnoreCase("Switch"));
   private final Value<Integer> delay = this.register(new Value<>("Switch Delay", this, 10, 0, 80))
      .visibleWhen(integer -> this.mode.getValue().equalsIgnoreCase("Switch"));
   private int slot = -1;
   private int slot2 = -1;
   int time;
   boolean hasClicked = false;
   boolean isFinishingTask = false;
   boolean isThrowingPearl = false;
   public static boolean switchInProgress = false;
   boolean didFirst = false;
   int switchDelay1 = -1;
   int switchDelay2 = -1;

   public MiddleClickPearl() {
      super("MiddleClickPearl", "Throws a pearl without it being in your hotbar", 0, Category.COMBAT, true);
   }

   @EventTarget
   public void onMiddleClick(EventMiddleClick event) {
      if (!(mc.currentScreen instanceof GuiContainer)) {
         RayTraceResult ray = MCF.mc.objectMouseOver;
         if (ray.typeOfHit != Type.ENTITY) {
            if (ray.typeOfHit != Type.BLOCK) {
               if (this.mode.getValue().equalsIgnoreCase("Instant")) {
                  this.throwPearl();
               } else {
                  this.slot = this.getSlot() < 9 ? this.getSlot() + 36 : this.getSlot();
                  this.slot2 = this.getSlot2() < 9 ? this.getSlot2() + 36 : this.getSlot2();
                  if (this.getSlot() == -1) {
                     this.sendDebugMessage("No pearl found!");
                  } else {
                     if (this.getSlot() != -1 && this.getSlot2() != -1 && mc.player.getHeldItemMainhand().getItem() != Items.ENDER_PEARL) {
                        mc.addScheduledTask(() -> {
                           switchInProgress = true;
                           this.isThrowingPearl = true;
                        });
                        this.hasClicked = true;
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onUpdate() {
      if (switchInProgress) {
         if (this.switchDelay1 > 0) {
            this.switchDelay1--;
         }

         if (this.switchDelay2 > 0) {
            this.switchDelay2--;
         }

         if (!this.didFirst) {
            mc.playerController.windowClick(0, this.slot, 0, ClickType.PICKUP, mc.player);
            this.switchDelay1 = this.delayA.getValue();
            this.didFirst = true;
            return;
         }

         if (this.switchDelay1 == 0) {
            mc.playerController.windowClick(0, this.slot2, 0, ClickType.PICKUP, mc.player);
            this.switchDelay1 = -1;
            this.switchDelay2 = this.delayA.getValue();
            return;
         }

         if (this.switchDelay2 == 0) {
            mc.playerController.windowClick(0, this.slot, 0, ClickType.PICKUP, mc.player);
            this.switchDelay1 = -1;
            this.switchDelay2 = -1;
            switchInProgress = false;
            this.didFirst = false;
            if (this.isThrowingPearl) {
               mc.playerController.processRightClick(mc.player, mc.world, EnumHand.MAIN_HAND);
               mc.player.swingArm(EnumHand.MAIN_HAND);
               this.isThrowingPearl = false;
            }

            if (this.isFinishingTask) {
               this.slot = -1;
               this.slot2 = -1;
               this.time = 0;
               this.hasClicked = false;
               this.isFinishingTask = false;
               mc.playerController.updateController();
            }
         }
      }
   }

   @EventTarget
   public void onPlayerUpdate(LocalPlayerUpdateEvent event) {
      if (mc.player.getHeldItemMainhand().getItem() == Items.ENDER_PEARL && this.hasClicked) {
         this.time++;
         if (this.time < this.delay.getValue()) {
            return;
         }

         mc.addScheduledTask(() -> {
            switchInProgress = true;
            this.isFinishingTask = true;
         });
      } else if (this.getSlot() == -1 && this.hasClicked) {
         mc.addScheduledTask(() -> {
            switchInProgress = true;
            this.isFinishingTask = true;
         });
      }
   }

   int getSlot() {
      int slot = -1;

      for (int i = 45; i > -1; i--) {
         if (mc.player.inventory.getStackInSlot(i).getItem() == Items.ENDER_PEARL) {
            slot = i;
            break;
         }
      }

      return slot;
   }

   int getSlot2() {
      int slot = -1;

      for (int i = 45; i > -1; i--) {
         if (mc.player.inventory.getStackInSlot(i) == mc.player.getHeldItemMainhand()) {
            slot = i;
            break;
         }
      }

      return slot;
   }

   private void throwPearl() {
      int pearlSlot = findHotbarBlock(ItemEnderPearl.class);
      boolean offhand = mc.player.getHeldItemOffhand().getItem() == Items.ENDER_PEARL;
      if (pearlSlot != -1 || offhand) {
         int oldslot = mc.player.inventory.currentItem;
         if (!offhand) {
            switchToHotbarSlot(pearlSlot, false);
         }

         mc.playerController.processRightClick(mc.player, mc.world, offhand ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND);
         if (!offhand) {
            switchToHotbarSlot(oldslot, false);
         }
      }
   }

   public static void switchToHotbarSlot(int slot, boolean silent) {
      if (mc.player.inventory.currentItem != slot && slot >= 0) {
         if (silent) {
            mc.player.connection.sendPacket(new CPacketHeldItemChange(slot));
            mc.playerController.updateController();
         } else {
            mc.player.connection.sendPacket(new CPacketHeldItemChange(slot));
            mc.player.inventory.currentItem = slot;
            mc.playerController.updateController();
         }
      }
   }

   public static void switchToHotbarSlot(Class clazz, boolean silent) {
      int slot = findHotbarBlock(clazz);
      if (slot > -1) {
         switchToHotbarSlot(slot, silent);
      }
   }

   public static int findHotbarBlock(Class clazz) {
      for (int i = 0; i < 9; i++) {
         ItemStack stack = mc.player.inventory.getStackInSlot(i);
         if (stack != ItemStack.EMPTY) {
            if (clazz.isInstance(stack.getItem())) {
               return i;
            }

            if (stack.getItem() instanceof ItemBlock) {
               Block block = ((ItemBlock)stack.getItem()).getBlock();
               if (clazz.isInstance(block)) {
                  return i;
               }
            }
         }
      }

      return -1;
   }
}
