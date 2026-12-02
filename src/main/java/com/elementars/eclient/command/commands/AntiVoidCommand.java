package com.elementars.eclient.command.commands;

import com.elementars.eclient.command.Command;
import com.elementars.eclient.module.player.AntiVoid;

public class AntiVoidCommand extends Command {
   public AntiVoidCommand() {
      super("antivoid", "Shows if you have logged from antivoid on a server", new String[0]);
   }

   @Override
   public void execute(String[] args) {
      if (args.length == 1) {
         sendChatMessage("Please specify a server IP");
      } else {
         if (!AntiVoid.INSTANCE.ipList.isEmpty() && AntiVoid.INSTANCE.ipList.contains(args[1])) {
            sendChatMessage("You did fall below the Y level in AntiVoid! Be careful!");
         } else {
            sendChatMessage("You did not trigger AntiVoid on this server!");
         }
      }
   }
}
