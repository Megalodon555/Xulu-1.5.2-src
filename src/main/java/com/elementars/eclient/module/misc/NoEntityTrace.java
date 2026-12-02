package com.elementars.eclient.module.misc;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;
import java.util.ArrayList;
import java.util.Arrays;
import net.minecraft.init.Items;

public class NoEntityTrace extends Module {
   private ArrayList<String> options;
   private final Value<String> mode = this.register(new Value<>("Mode", this, "Dynamic", new ArrayList<>(Arrays.asList("Dynamic", "Static"))));
   private final Value<Boolean> pickaxe = this.register(new Value<>("Pickaxe Only", this, true));
   private static NoEntityTrace INSTANCE;

   public NoEntityTrace() {
      super("NoEntityTrace", "Keeps mining through an entity", 0, Category.MISC, true);
      INSTANCE = this;
   }

   public static boolean shouldBlock() {
      return INSTANCE.isToggled()
         && (INSTANCE.mode.getValue().equalsIgnoreCase("Static") || mc.playerController.isHittingBlock)
         && (!INSTANCE.pickaxe.getValue() || mc.player.getHeldItemMainhand().getItem() == Items.DIAMOND_PICKAXE);
   }
}
