package com.elementars.eclient.module.misc;

import com.elementars.eclient.command.Command;
import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.friend.Friends;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.ColorTextUtils;
import com.elementars.eclient.util.EntityUtil;
import com.elementars.eclient.config.Value;
import java.util.ArrayList;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

public class VisualRange extends Module {
   private final Value<Boolean> mode = this.register(new Value<>("Send Message", this, false));
   private final Value<Boolean> sf = this.register(new Value<>("No Friend Send", this, false));
   private final Value<String> message = this.register(new Value<>("Message", this, "hello uwu", new ArrayList<>(Arrays.asList("Change this in the settings"))));
   private final Value<Integer> delayN = this.register(new Value<>("Delay", this, 15, 1, 30));
   private final Value<Boolean> ignoreFriends = this.register(new Value<>("Ignore Friends", this, false));
   private final Value<Boolean> vr = this.register(new Value<>("VisualRange", this, true));
   private final Value<Boolean> watermark = this.register(new Value<>("Watermark", this, true));
   private final Value<Boolean> color = this.register(new Value<>("Color", this, false));
   private final Value<String> selectcolor = this.register(new Value<>("Color Pick", this, "LightGreen", ColorTextUtils.colors));
   public ArrayList<String> names = new ArrayList<>();
   public ArrayList<String> names2 = new ArrayList<>();
   public ArrayList<String> removal = new ArrayList<>();
   private int delay;

   public VisualRange() {
      super("VisualRange", "Alerts people appearing in your visual range", 0, Category.MISC, true);
   }

   @Override
   public void onUpdate() {
      if (this.delay > 0) {
         this.delay--;
      }
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      this.names2.clear();
      Minecraft.getMinecraft()
         .world
         .loadedEntityList
         .stream()
         .filter(EntityUtil::isLiving)
         .filter(entity -> !EntityUtil.isFakeLocalPlayer(entity))
         .filter(entity -> entity instanceof EntityPlayer)
         .filter(entity -> !(entity instanceof EntityPlayerSP))
         .forEach(this::testName);
      this.testLeave();
   }

   private void testName(Entity entityIn) {
      this.names2.add(entityIn.getName());
      if (!this.names.contains(entityIn.getName())) {
         this.sendMessage(entityIn);
         this.names.add(entityIn.getName());
      }
   }

   private void testLeave() {
      this.names.forEach(name -> {
         if (!this.names2.contains(name)) {
            this.removal.add(name);
         }
      });
      this.removal.forEach(name -> this.names.remove(name));
      this.removal.clear();
   }

   private void sendMessage(Entity entityIn) {
      if (this.mode.getValue() && this.delay == 0) {
         if (this.sf.getValue() && Friends.isFriend(entityIn.getName())) {
            return;
         }

         mc.player.sendChatMessage("/msg " + entityIn.getName() + " " + this.message.getValue());
         this.delay = this.delayN.getValue() * 20;
      }

      if (this.vr.getValue()) {
         if (this.ignoreFriends.getValue() && Friends.isFriend(entityIn.getName())) {
            return;
         }

         if (this.watermark.getValue()) {
            if (this.color.getValue()) {
               Command.sendChatMessage(ColorTextUtils.getColor(this.selectcolor.getValue()) + entityIn.getName() + " entered visual range");
            } else {
               Command.sendChatMessage(entityIn.getName() + " entered visual range");
            }
         } else if (this.color.getValue()) {
            Command.sendRawChatMessage(ColorTextUtils.getColor(this.selectcolor.getValue()) + entityIn.getName() + " entered visual range");
         } else {
            Command.sendRawChatMessage(entityIn.getName() + " entered visual range");
         }
      }
   }
}
