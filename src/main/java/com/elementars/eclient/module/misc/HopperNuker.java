package com.elementars.eclient.module.misc;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import java.util.ArrayList;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;

public class HopperNuker extends Module {
   public ArrayList<BlockPos> hoppers = new ArrayList<>();
   int pickaxeSlot;

   public HopperNuker() {
      super("HopperNuker", "Nuker for hoppers", 0, Category.MISC, true);
   }

   @Override
   public void onUpdate() {
      if (this.isToggled()) {
         for (BlockPos pos : BlockPos.getAllInBox(mc.player.getPosition().add(-5, -5, -5), mc.player.getPosition().add(5, 5, 5))) {
            if (mc.world.getBlockState(pos).getBlock() == Blocks.HOPPER) {
               this.pickaxeSlot = -1;

               for (int i = 0; i < 9 && this.pickaxeSlot == -1; i++) {
                  ItemStack stack = mc.player.inventory.getStackInSlot(i);
                  if (stack != ItemStack.EMPTY && stack.getItem() instanceof ItemPickaxe) {
                     ItemPickaxe pickaxe = (ItemPickaxe)stack.getItem();
                     this.pickaxeSlot = i;
                  }
               }

               if (this.pickaxeSlot != -1) {
                  mc.player.inventory.currentItem = this.pickaxeSlot;
               }

               mc.playerController.onPlayerDamageBlock(pos, mc.player.getHorizontalFacing());
               mc.player.swingArm(EnumHand.MAIN_HAND);
            }
         }
      }
   }
}
