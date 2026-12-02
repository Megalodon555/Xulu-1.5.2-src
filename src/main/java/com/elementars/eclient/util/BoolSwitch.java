package com.elementars.eclient.util;

public class BoolSwitch {
   boolean value;

   public BoolSwitch(boolean value) {
      this.value = value;
   }

   public boolean isValue() {
      return this.value;
   }

   public void setValue(boolean value) {
      this.value = value;
   }

   public void toggle() {
      this.value = !this.value;
   }
}
