package com.elementars.eclient.event;

import com.elementars.eclient.util.Wrapper;

public class EclientEvent {
   private EclientEvent.Era era = EclientEvent.Era.PRE;
   private final float partialTicks = Wrapper.getMinecraft().getRenderPartialTicks();

   public EclientEvent.Era getEra() {
      return this.era;
   }

   public float getPartialTicks() {
      return this.partialTicks;
   }

   public static enum Era {
      PRE,
      PERI,
      POST;
   }
}
