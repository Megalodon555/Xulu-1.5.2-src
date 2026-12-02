package com.elementars.eclient.command.commands;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.command.Command;
import com.elementars.eclient.module.Module;

public class DrawnCommand extends Command {
   public DrawnCommand() {
      super("drawn", "toggles if a module is drawn on array list", new String[0]);
   }

   @Override
   public void execute(String[] args) {
      if (args.length < 2) {
         sendChatMessage("Please specify which module you want drawn/undrawn");
      } else if (args[1].equalsIgnoreCase("help")) {
         this.showSyntax(args[0]);
      } else {
         Module m = Xulu.MODULE_MANAGER.getModuleByName(args[1]);
         if (m == null) {
            sendChatMessage("Module not found.");
         } else {
            m.setDrawn(!m.isDrawn());
            sendChatMessage(m.getDisplayName() + (m.isDrawn() ? " drawn" : " undrawn"));
         }
      }
   }
}
