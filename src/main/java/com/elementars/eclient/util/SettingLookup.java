package com.elementars.eclient.util;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;

public class SettingLookup {
   public static Value getSettingFromMod(Module module, String name) {
      for (Value setting : Xulu.VALUE_MANAGER.getValues()) {
         if (Xulu.VALUE_MANAGER.getSettingsByMod(module).contains(setting) && setting.getName().equals(name)) {
            return setting;
         }
      }

      System.err.println("[Xulu] Error Setting NOT found: '" + name + "'!");
      return null;
   }
}
