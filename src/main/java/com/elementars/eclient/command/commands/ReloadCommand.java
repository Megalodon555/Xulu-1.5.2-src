package com.elementars.eclient.command.commands;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.command.Command;

public class ReloadCommand extends Command {
   public ReloadCommand() {
      super("reload", "Reloads the config", new String[0]);
   }

   @Override
   public void execute(String[] args) {
      if (args.length > 1 && args[1].equalsIgnoreCase("help")) {
         this.showSyntax(args[0]);
      } else {
         Xulu.load();
         sendChatMessage("Config reloaded!");
      }
   }
}
