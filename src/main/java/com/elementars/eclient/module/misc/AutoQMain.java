package com.elementars.eclient.module.misc;

import com.elementars.eclient.command.Command;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;

public class AutoQMain extends Module {
   private final Value<Boolean> message = this.register(new Value<>("Debug Messages", this, false));
   private final Value<Integer> delay = this.register(new Value<>("Seconds", this, 120, 10, 600));
   private int wait;

   public AutoQMain() {
      super("AutoQMain", "Automatically sends /queue main", 0, Category.MISC, true);
   }

   @Override
   public void onEnable() {
      this.wait = 12000;
   }

   @Override
   public void onUpdate() {
      if (mc.getCurrentServerData() != null && (mc.getCurrentServerData() == null || mc.getCurrentServerData().serverIP.equals("2b2t.org"))) {
         if (this.wait <= 0) {
            mc.player.sendChatMessage("/queue main");
            if (this.message.getValue()) {
               Command.sendChatMessage("Did /queue main");
            }

            this.wait = this.delay.getValue();
         }

         this.wait--;
      } else {
         this.wait = 0;
         Command.sendChatMessage("Server not 2b2t.org, disabling...");
         this.disable();
      }
   }
}
