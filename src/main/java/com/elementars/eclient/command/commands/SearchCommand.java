package com.elementars.eclient.command.commands;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.command.Command;
import com.elementars.eclient.module.render.Search;
import net.minecraft.block.Block;

public class SearchCommand extends Command {
   public SearchCommand() {
      super("search", "Manages Search", new String[]{"add", "remove", "list"});
   }

   @Override
   public void execute(String[] args) {
      if (args.length > 1 && args[1].equalsIgnoreCase("help")) {
         this.showSyntax(args[0]);
      } else if (args.length < 2) {
         sendChatMessage("Specify an option. Try doing .search help to see command options");
      } else {
         if (args[1].equalsIgnoreCase("add")) {
            if (args.length < 3) {
               sendChatMessage("Please specify a block.");
               return;
            }

            if (Search.addBlock(args[2])) {
               sendChatMessage("Added " + args[2] + " to Search!");
               mc.renderGlobal.loadRenderers();
            } else {
               sendChatMessage("Unknown block!");
            }
         } else if (args[1].equalsIgnoreCase("remove")) {
            if (args.length < 3) {
               sendChatMessage("Please specify a block.");
               return;
            }

            if (Search.delBlock(args[2])) {
               sendChatMessage("Removed " + args[2] + " from Search!");
               Xulu.MODULE_MANAGER.getModuleT(Search.class).posList.clear();
               mc.renderGlobal.loadRenderers();
            } else {
               sendChatMessage("Unknown block!");
            }
         } else if (args[1].equalsIgnoreCase("list")) {
            sendChatMessage("Search blocks &7(" + Search.getBLOCKS().size() + ")&r: ");
            String out = "";
            boolean start = true;

            for (Block b : Search.getBLOCKS()) {
               if (start) {
                  out = b.getLocalizedName();
               } else {
                  out = out + ", " + b.getLocalizedName();
               }

               start = false;
            }

            sendChatMessage(out);
         } else {
            sendChatMessage("Unknown arguments!");
         }
      }
   }
}
