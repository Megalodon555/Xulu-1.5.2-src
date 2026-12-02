package com.elementars.eclient.module.player;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;

public class TpsSync extends Module {
   private static TpsSync INSTANCE;

   public TpsSync() {
      super("TpsSync", "Syncs client with the tps", 0, Category.PLAYER, true);
      INSTANCE = this;
   }

   public static boolean isSync() {
      return INSTANCE.isToggled();
   }
}
