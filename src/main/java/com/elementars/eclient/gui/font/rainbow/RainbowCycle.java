package com.elementars.eclient.gui.font.rainbow;

public class RainbowCycle implements Cloneable {
   public ColorChangeType red = ColorChangeType.INCREASE;
   public ColorChangeType green = ColorChangeType.NONE;
   public ColorChangeType blue = ColorChangeType.NONE;
   public int r = 0;
   public int g = 0;
   public int b = 0;

   public RainbowCycle clone() {
      try {
         return (RainbowCycle)super.clone();
      } catch (CloneNotSupportedException var2) {
         var2.printStackTrace();
         return this;
      }
   }
}
