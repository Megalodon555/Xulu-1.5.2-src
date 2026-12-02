package com.elementars.eclient.util;

import com.elementars.eclient.core.Xulu;
import java.util.LinkedList;
import java.util.Queue;

public class TaskScheduler {
   private final Queue<Runnable> tasks = new LinkedList<>();
   private final Queue<Runnable> prioritizedTasks = new LinkedList<>();
   int delay;

   public void onUpdate() {
      if (this.delay > 0) {
         this.delay--;
      }

      if (this.prioritizedTasks.peek() != null) {
         this.prioritizedTasks.remove().run();
         this.delay = Xulu.VALUE_MANAGER.<Integer>getValueByName("Offhand Delay").getValue();
      } else {
         if (this.tasks.peek() != null && this.delay == 0) {
            this.tasks.remove().run();
            this.delay = Xulu.VALUE_MANAGER.<Integer>getValueByName("Offhand Delay").getValue();
         }
      }
   }

   public void addTask(Runnable r) {
      this.tasks.add(r);
   }

   public void addPrioritizedTask(Runnable r) {
      this.prioritizedTasks.add(r);
   }
}
