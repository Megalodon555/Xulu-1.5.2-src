package com.elementars.eclient.config;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.ValueList;
import java.util.ArrayList;

public class ValueManager {
   private ArrayList<Value<?>> values = new ArrayList<>();

   public <T> Value<T> register(Value<T> in) {
      this.values.add(in);
      return in;
   }

   public ArrayList<Value<?>> getValues() {
      return this.values;
   }

   public ArrayList<Value<?>> getSettingsByMod(Module mod) {
      ArrayList<Value<?>> out = new ArrayList<>();

      for (Value<?> s : this.getValues()) {
         if (s.getParentMod().equals(mod)) {
            out.add(s);
         }
      }

      return out.isEmpty() ? null : out;
   }

   public ArrayList<Value<?>> getValuesByMod(Module mod) {
      ValueList out = new ValueList();

      for (Value<?> s : this.getValues()) {
         if (s.getParentMod().equals(mod)) {
            out.add(s);
         }
      }

      return out.isEmpty() ? null : out;
   }

   public <T> Value<T> getValueByMod(Module mod, String name) {
      for (Value s : this.getValues()) {
         if (s.getParentMod().equals(mod) && s.getName().equalsIgnoreCase(name)) {
            return s;
         }
      }

      return null;
   }

   public <T> Value<T> getValueByName(String name) {
      for (Value<?> set : this.getValues()) {
         if (set.getName().equalsIgnoreCase(name)) {
            return (Value<T>)set;
         }
      }

      System.err.println("[Xulu] Error Setting NOT found: '" + name + "'!");
      return null;
   }

   public <T> Value<T> getValueT(String name, Class<? extends Module> modClazz) {
      for (Value<?> set : this.getValues()) {
         if (set.getName().equalsIgnoreCase(name) && set.getParentMod().equals(Xulu.MODULE_MANAGER.getModule(modClazz))) {
            return (Value<T>)set;
         }
      }

      System.err.println("[Xulu] Error Setting NOT found: '" + name + "'!");
      return null;
   }
}
