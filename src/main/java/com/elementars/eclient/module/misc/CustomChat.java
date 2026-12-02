package com.elementars.eclient.module.misc;

import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventSendPacket;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;
import net.minecraft.network.play.client.CPacketChatMessage;

public class CustomChat extends Module {
   private final Value<Boolean> commands = this.register(new Value<>("Commands", this, false));
   private final Value<Boolean> mode = this.register(new Value<>("2b2t Mode", this, false));
   private final String suffix1 = " ⏐ ᙭ ᑌ ᒪ ᑌ";
   private final String suffix2 = " | X U L U";

   public CustomChat() {
      super("CustomChat", "Appends XULU to the end of your chat messages", 0, Category.MISC, true);
   }

   @EventTarget
   public void onPacket(EventSendPacket event) {
      if (event.getPacket() instanceof CPacketChatMessage) {
         String s = ((CPacketChatMessage)event.getPacket()).getMessage();
         if (s.startsWith("/") && !this.commands.getValue()) {
            return;
         }

         s = s + (this.mode.getValue() ? " | X U L U" : " ⏐ ᙭ ᑌ ᒪ ᑌ");
         if (s.length() >= 256) {
            s = s.substring(0, 256);
         }

         ((CPacketChatMessage)event.getPacket()).message = s;
      }
   }
}
