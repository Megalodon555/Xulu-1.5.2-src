package com.elementars.eclient.module.misc;

import com.elementars.eclient.command.Command;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventMiddleClick;
import com.elementars.eclient.friend.Friends;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceResult.Type;

public class MCF extends Module {
   private final Value<Boolean> message = this.register(new Value<>("Send Message", this, true));

   public MCF() {
      super("MCF", "Middle Click Friends", 0, Category.MISC, true);
   }

   @EventTarget
   public void onMiddleClick(EventMiddleClick event) {
      RayTraceResult ray = mc.objectMouseOver;
      if (ray.typeOfHit == Type.ENTITY) {
         Entity entity = ray.entityHit;
         if (entity instanceof EntityPlayer) {
            String name = ((EntityPlayer)entity).getDisplayNameString();
            if (Friends.isFriend(name)) {
               Friends.delFriend(name);
               if (this.message.getValue()) {
                  Command.sendChatMessage("&b" + name + "&r has been unfriended.");
               }
            } else {
               Friends.addFriend(name);
               if (this.message.getValue()) {
                  Command.sendChatMessage("&b" + name + "&r has been friended.");
               }
            }
         }
      }
   }
}
