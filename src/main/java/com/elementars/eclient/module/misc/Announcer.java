package com.elementars.eclient.module.misc;

import com.elementars.eclient.command.Command;
import com.elementars.eclient.event.events.AnnouncerRegistry;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;
import java.util.ArrayList;
import java.util.Arrays;
import net.minecraftforge.common.MinecraftForge;

public class Announcer extends Module {
   private AnnouncerRegistry announcerRegistry = new AnnouncerRegistry();
   public static int delayy;
   public static Value<String> mode;
   public static Value<Integer> delay;
   public static Value<Boolean> walk;
   public static Value<Boolean> craftedItem;
   public static Value<Boolean> pickUpItem;
   public static Value<Boolean> smeltedItem;
   public static Value<Boolean> respawn;
   public static Value<Boolean> blockPlaced;
   public static Value<Boolean> blockBroke;
   public static Value<Boolean> itemDroped;
   public static Value<Boolean> openChat;
   public static Value<Boolean> pickBlock;
   public static Value<Boolean> command;
   public static Value<Boolean> fullScreen;
   public static Value<Boolean> pauseGame;
   public static Value<Boolean> openInv;
   public static Value<Boolean> playerList;
   public static Value<Boolean> screenShot;
   public static Value<Boolean> swapHand;
   public static Value<Boolean> sneak;
   public static Value<Boolean> Perspective;
   public static Value<Boolean> jump;
   public static Value<Boolean> attack;
   public static Value<Boolean> eatting;

   public Announcer() {
      super("Announcer", "Announce EVERYTHING in chat", 0, Category.MISC, true);
      mode = this.register(new Value<>("Mode", this, "English", new ArrayList<>(Arrays.asList("English", "Hebrew"))));
      delay = this.register(new Value<>("Delay", this, 10, 0, 60));
      walk = this.register(new Value<>("Walk", this, true));
      craftedItem = this.register(new Value<>("CraftedItem", this, true));
      pickUpItem = this.register(new Value<>("PickUpItem", this, true));
      smeltedItem = this.register(new Value<>("SmeltedItem", this, true));
      respawn = this.register(new Value<>("Respawn", this, true));
      blockPlaced = this.register(new Value<>("BlockPlaced", this, true));
      blockBroke = this.register(new Value<>("BlockBroke", this, true));
      itemDroped = this.register(new Value<>("ItemDropped", this, true));
      openChat = this.register(new Value<>("OpenChat", this, true));
      pickBlock = this.register(new Value<>("PickBlock", this, true));
      command = this.register(new Value<>("Command", this, true));
      fullScreen = this.register(new Value<>("FullScreen", this, true));
      pauseGame = this.register(new Value<>("PauseGame", this, true));
      openInv = this.register(new Value<>("OpenInv", this, true));
      playerList = this.register(new Value<>("PlayerList", this, true));
      screenShot = this.register(new Value<>("ScreenShot", this, true));
      swapHand = this.register(new Value<>("SwapHand", this, true));
      sneak = this.register(new Value<>("Sneak", this, true));
      Perspective = this.register(new Value<>("Perspective", this, true));
      jump = this.register(new Value<>("Jump", this, true));
      attack = this.register(new Value<>("Attack", this, true));
      eatting = this.register(new Value<>("Eating", this, true));
   }

   @Override
   public void onUpdate() {
      if (delayy > 0) {
         delayy--;
      }
   }

   @Override
   public void onEnable() {
      MinecraftForge.EVENT_BUS.register(this.announcerRegistry);
      Command.sendChatMessage("Announcer ON");
   }

   @Override
   public void onDisable() {
      MinecraftForge.EVENT_BUS.unregister(this.announcerRegistry);
      Command.sendChatMessage("Announcer OFF");
   }
}
