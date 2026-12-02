package com.elementars.eclient.module.misc;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;

public class Avoid extends Module {
   public static Value<Boolean> cactus;
   public static Value<Boolean> fire;
   public static Value<Boolean> lava;
   public static Value<Boolean> webs;

   public Avoid() {
      super("Avoid", "Avoids interactions with certain things", 0, Category.MISC, true);
      cactus = this.register(new Value<>("Cactus", this, true));
      fire = this.register(new Value<>("Fire", this, true));
      lava = this.register(new Value<>("Lava", this, true));
      webs = this.register(new Value<>("Webs", this, true));
   }
}
