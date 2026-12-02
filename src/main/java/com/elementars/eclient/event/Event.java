package com.elementars.eclient.event;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.util.Wrapper;
import java.lang.reflect.InvocationTargetException;

public abstract class Event {
   private Event.State state = Event.State.PRE;
   private boolean cancelled;
   private final float partialTicks = Wrapper.getMinecraft().getRenderPartialTicks();

   public float getPartialTicks() {
      return this.partialTicks;
   }

   public Event.State getEventState() {
      return this.state;
   }

   public void setState(Event.State state) {
      this.state = state;
   }

   public Event call() {
      this.cancelled = false;
      call(this);
      return this;
   }

   public boolean isCancelled() {
      return this.cancelled;
   }

   public void setCancelled(boolean cancelled) {
      this.cancelled = cancelled;
   }

   private static void call(Event event) {
      ArrayHelper<Data> dataList = Xulu.EVENT_MANAGER.get((Class<? extends Event>)event.getClass());
      if (dataList != null) {
         for (Data data : dataList) {
            try {
               data.target.invoke(data.source, event);
            } catch (IllegalAccessException var5) {
               var5.printStackTrace();
            } catch (InvocationTargetException var6) {
               var6.printStackTrace();
            }
         }
      }
   }

   public static enum State {
      PRE,
      POST;
   }
}
