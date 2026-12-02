package com.elementars.eclient.command.commands;

import com.elementars.eclient.command.Command;

public class CreditsCommand extends Command {
   String[] credits = new String[]{"Sago", "WeWide", "Nemac", "Jumpy/Xdolf", "Naughty", "John", "Mtnl"};

   public CreditsCommand() {
      super("credits", "Shows the people who helped come up with ideas for modules and ect.", new String[0]);
   }

   @Override
   public void execute(String[] args) {
      if (args.length > 1 && args[1].equalsIgnoreCase("help")) {
         this.showSyntax(args[0]);
      } else {
         sendChatMessage("Here's a list of people who helped brainstorm ideas for the client:");
         String out = "";
         boolean start = true;

         for (String s : this.credits) {
            if (start) {
               out = s;
            } else {
               out = out + ", " + s;
            }

            start = false;
         }

         sendChatMessage(out);
      }
   }
}
