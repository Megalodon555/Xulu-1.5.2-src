package com.elementars.eclient.dummy;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;

public class DummyMod extends Module {
   String info;

   public DummyMod(String name) {
      super(name, "Dummy", 0, Category.DUMMY, true);
   }

   public DummyMod(String name, String info) {
      super(name, "Dummy", 0, Category.DUMMY, true);
      this.info = info;
   }

   @Override
   public String getHudInfo() {
      return this.info;
   }
}
