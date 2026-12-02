package com.elementars.eclient.command.commands;

import com.elementars.eclient.command.Command;
import com.elementars.eclient.friend.Nicknames;

public class NicknameCommand extends Command {
   public NicknameCommand() {
      super("nickname", "adds or deletes friends", new String[]{"set", "remove"});
   }

   @Override
   public void execute(String[] args) {
      if (args.length < 2) {
         sendChatMessage("Usage: .nickname set/remove (name) (nickname)");
      } else {
         if (args[1].equalsIgnoreCase("help")) {
            this.showSyntax(args[0]);
         }

         if (args.length < 3) {
            sendChatMessage("Specify a username");
         } else if (args.length < 4 && !args[1].equalsIgnoreCase("remove")) {
            sendChatMessage("Specify a nickname");
         } else {
            if (args[1].equalsIgnoreCase("set")) {
               Nicknames.addNickname(args[2], args[3]);
               sendChatMessage("Set nickname for &b" + args[2]);
            } else if (args[1].equalsIgnoreCase("remove")) {
               if (Nicknames.hasNickname(args[2])) {
                  Nicknames.removeNickname(args[2]);
                  sendChatMessage("Nickname has been removed for &b" + args[2]);
               } else {
                  sendChatMessage("&b" + args[2] + "&f doesn't have a nickname");
               }
            } else {
               sendChatMessage("Unknown attribute '" + args[1] + "'");
            }
         }
      }
   }
}
