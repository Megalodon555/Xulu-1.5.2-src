package com.elementars.eclient.module.misc;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import net.minecraft.entity.player.EnumPlayerModelParts;

public class SkinFlicker extends Module {
   private final Value<String> mode = this.register(new Value<>("Mode", this, "Horizontal", new ArrayList<>(Arrays.asList("Horizontal", "Vertical", "Random"))));
   private final Value<Integer> slowness = this.register(new Value<>("Slowness", this, 2, 1, 5));
   private static final EnumPlayerModelParts[] PARTS_HORIZONTAL = new EnumPlayerModelParts[]{
      EnumPlayerModelParts.LEFT_SLEEVE,
      EnumPlayerModelParts.JACKET,
      EnumPlayerModelParts.HAT,
      EnumPlayerModelParts.LEFT_PANTS_LEG,
      EnumPlayerModelParts.RIGHT_PANTS_LEG,
      EnumPlayerModelParts.RIGHT_SLEEVE
   };
   private static final EnumPlayerModelParts[] PARTS_VERTICAL = new EnumPlayerModelParts[]{
      EnumPlayerModelParts.HAT,
      EnumPlayerModelParts.JACKET,
      EnumPlayerModelParts.LEFT_SLEEVE,
      EnumPlayerModelParts.RIGHT_SLEEVE,
      EnumPlayerModelParts.LEFT_PANTS_LEG,
      EnumPlayerModelParts.RIGHT_PANTS_LEG
   };
   private Random r = new Random();
   private int len = EnumPlayerModelParts.values().length;

   public SkinFlicker() {
      super("SkinFlicker", "Toggles skin layers", 0, Category.MISC, true);
   }

   @Override
   public void onUpdate() {
      if (this.mode.getValue().equalsIgnoreCase("Random")) {
         if (mc.player.ticksExisted % this.slowness.getValue() != 0) {
            return;
         }

         mc.gameSettings.switchModelPartEnabled(EnumPlayerModelParts.values()[this.r.nextInt(this.len)]);
      } else {
         int i = mc.player.ticksExisted / this.slowness.getValue() % (PARTS_HORIZONTAL.length * 2);
         boolean on = false;
         if (i >= PARTS_HORIZONTAL.length) {
            on = true;
            i -= PARTS_HORIZONTAL.length;
         }

         mc.gameSettings.setModelPartEnabled(this.mode.getValue().equalsIgnoreCase("Vertical") ? PARTS_VERTICAL[i] : PARTS_HORIZONTAL[i], on);
      }
   }
}
