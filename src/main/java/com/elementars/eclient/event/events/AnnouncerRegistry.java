package com.elementars.eclient.event.events;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.module.misc.Announcer;
import com.elementars.eclient.util.AnnouncerUtil;
import java.text.DecimalFormat;
import net.minecraft.block.BlockAir;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAppleGold;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent.KeyInputEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.ItemCraftedEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.ItemSmeltedEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class AnnouncerRegistry {
   static Module announcer;
   Minecraft minecraft = Minecraft.getMinecraft();
   String heldItem = "";
   Item heldBlock;
   static int blocksWalkerCounter;
   static int dropItemDelay = 0;
   static int itemPickUpDelay = 0;
   static int blockPlacedDelay = 0;
   static int blockBrokeDelay = 0;
   static int chatDelay = 0;
   static int commandDelay = 0;
   static int pauseDelay = 0;
   static int inventoryDelay = 0;
   static int playerListDelay = 0;
   static int perspectivesDelay = 0;
   static int crouchedDelay = 0;
   static int jumpDelay = 0;
   static int attackDelay = 0;
   static int eattingDelay = 0;
   int lastWalkedAmount = 0;
   int kek = 0;
   BlockPos blockPos;
   String blockName = "";
   static long lastPositionUpdate;
   static double lastPositionX;
   static double lastPositionY;
   static double lastPositionZ;
   private static double speed;

   public static void initAnnouncer() {
      announcer = Xulu.MODULE_MANAGER.getModuleByName("Announcer");
   }

   private void sendMessage(String string) {
      if (Announcer.delayy == 0) {
         this.minecraft.player.sendChatMessage(string);
         Announcer.delayy = Announcer.delay.getValue() & 20;
      }
   }

   @SubscribeEvent
   public void livingUpdate(PlayerTickEvent event) {
      if (event.player instanceof EntityPlayerSP) {
         if (this.kek >= 1
            && announcer.isToggled()
            && this.minecraft.world.getBlockState(this.blockPos).getBlock() instanceof BlockAir
            && blockBrokeDelay >= 300
            && Announcer.blockBroke.getValue()) {
            this.sendMessage(AnnouncerUtil.getBlockBreak(this.blockName));
            blockBrokeDelay = 0;
            this.kek = 0;
         }

         if (announcer.isToggled()) {
            this.heldItem = this.minecraft.player.inventory.getCurrentItem().getDisplayName();
            this.heldBlock = this.minecraft.player.inventory.getCurrentItem().getItem();
            blocksWalkerCounter++;
            dropItemDelay++;
            itemPickUpDelay++;
            blockPlacedDelay++;
            blockBrokeDelay++;
            chatDelay++;
            commandDelay++;
            pauseDelay++;
            inventoryDelay++;
            playerListDelay++;
            perspectivesDelay++;
            crouchedDelay++;
            jumpDelay++;
            attackDelay++;
            eattingDelay++;
            if (lastPositionUpdate + 30000L < System.currentTimeMillis() && Announcer.walk.getValue()) {
               double d0 = lastPositionX - this.minecraft.player.lastTickPosX;
               double d2 = lastPositionY - this.minecraft.player.lastTickPosY;
               double d3 = lastPositionZ - this.minecraft.player.lastTickPosZ;
               speed = Math.sqrt(d0 * d0 + d2 * d2 + d3 * d3);
               if (speed > 0.0 && speed <= 5000.0) {
                  this.sendMessage(AnnouncerUtil.getMove(new DecimalFormat("#").format(speed)));
                  lastPositionUpdate = System.currentTimeMillis();
                  lastPositionX = this.minecraft.player.lastTickPosX;
                  lastPositionY = this.minecraft.player.lastTickPosY;
                  lastPositionZ = this.minecraft.player.lastTickPosZ;
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void itemCrafted(ItemCraftedEvent event) {
      if (event.player instanceof EntityPlayerSP && announcer.isToggled() && Announcer.craftedItem.getValue()) {
         this.sendMessage(AnnouncerUtil.getCraft(event.crafting.getCount() + " " + event.crafting.getDisplayName()));
      }
   }

   @SubscribeEvent
   public void itemPickedUp(EntityItemPickupEvent event) {
      if (announcer.isToggled() && itemPickUpDelay >= 150 && Announcer.pickUpItem.getValue()) {
         ItemStack entityStack = event.getItem().getItem();
         this.sendMessage(AnnouncerUtil.getPickedUp(entityStack.getDisplayName()));
         itemPickUpDelay = 0;
      }
   }

   @SubscribeEvent
   public void itemSmelted(ItemSmeltedEvent event) {
      if (event.player instanceof EntityPlayerSP && announcer.isToggled() && Announcer.smeltedItem.getValue()) {
         this.sendMessage(AnnouncerUtil.getSmelted(event.smelting.getCount() + " " + event.smelting.getDisplayName()));
      }
   }

   @SubscribeEvent
   public void playerRespawn(PlayerRespawnEvent event) {
      if (announcer.isToggled() && Announcer.respawn.getValue()) {
         this.sendMessage(AnnouncerUtil.getRespawn());
      }
   }

   @SubscribeEvent
   public void playerBlockPlaced(RightClickBlock event) {
      if (announcer.isToggled() && blockPlacedDelay >= 150 && Announcer.blockPlaced.getValue() && event.getItemStack().getItem() instanceof ItemBlock) {
         this.sendMessage(AnnouncerUtil.getPlaced(event.getItemStack().getDisplayName()));
         blockPlacedDelay = 0;
      }
   }

   @SubscribeEvent
   public void playerBlockBroke(LeftClickBlock event) {
      this.blockPos = event.getPos();
      this.blockName = this.minecraft.world.getBlockState(event.getPos()).getBlock().getLocalizedName();
      this.kek = 1;
   }

   @SubscribeEvent
   public void onKeyInput(KeyInputEvent event) {
      if (announcer.isToggled()) {
         if (Keyboard.getEventKeyState()
            && Keyboard.getEventKey() == this.minecraft.gameSettings.keyBindDrop.getKeyCode()
            && !this.heldItem.equals("Air")
            && dropItemDelay >= 150
            && Announcer.itemDroped.getValue()) {
            this.sendMessage(AnnouncerUtil.getDropped(this.heldItem));
            dropItemDelay = 0;
         }

         if (Keyboard.getEventKeyState()
            && Keyboard.getEventKey() == this.minecraft.gameSettings.keyBindChat.getKeyCode()
            && chatDelay >= 150
            && Announcer.openChat.getValue()) {
            this.sendMessage(AnnouncerUtil.getChat());
            chatDelay = 0;
         }

         if (Keyboard.getEventKeyState()
            && Keyboard.getEventKey() == this.minecraft.gameSettings.keyBindPickBlock.getKeyCode()
            && Announcer.pickBlock.getValue()) {
            this.sendMessage(AnnouncerUtil.getPickBlock());
         }

         if (Keyboard.getEventKeyState()
            && Keyboard.getEventKey() == this.minecraft.gameSettings.keyBindCommand.getKeyCode()
            && commandDelay >= 150
            && Announcer.command.getValue()) {
            this.sendMessage(AnnouncerUtil.getConsole());
            commandDelay = 0;
         }

         if (Keyboard.getEventKeyState()
            && Keyboard.getEventKey() == this.minecraft.gameSettings.keyBindFullscreen.getKeyCode()
            && Announcer.fullScreen.getValue()) {
            this.sendMessage(AnnouncerUtil.getFullScreen());
         }

         if (Keyboard.getEventKeyState() && Keyboard.getEventKey() == 1 && pauseDelay >= 150 && Announcer.pauseGame.getValue()) {
            this.sendMessage(AnnouncerUtil.getPause());
            pauseDelay = 0;
         }

         if (Keyboard.getEventKeyState()
            && Keyboard.getEventKey() == this.minecraft.gameSettings.keyBindInventory.getKeyCode()
            && inventoryDelay >= 150
            && Announcer.openInv.getValue()) {
            this.sendMessage(AnnouncerUtil.getInventory());
            inventoryDelay = 0;
         }

         if (Keyboard.getEventKeyState()
            && Keyboard.getEventKey() == this.minecraft.gameSettings.keyBindPlayerList.getKeyCode()
            && playerListDelay >= 150
            && Announcer.playerList.getValue()) {
            this.sendMessage(AnnouncerUtil.getPlayerList());
            playerListDelay = 0;
         }

         if (Keyboard.getEventKeyState()
            && Keyboard.getEventKey() == this.minecraft.gameSettings.keyBindScreenshot.getKeyCode()
            && Announcer.screenShot.getValue()) {
            this.sendMessage(AnnouncerUtil.getScreenShot());
         }

         if (Keyboard.getEventKeyState()
            && Keyboard.getEventKey() == this.minecraft.gameSettings.keyBindSwapHands.getKeyCode()
            && Announcer.swapHand.getValue()) {
            this.sendMessage(AnnouncerUtil.getSwappedHands());
         }

         if (Keyboard.getEventKeyState()
            && Keyboard.getEventKey() == this.minecraft.gameSettings.keyBindSneak.getKeyCode()
            && crouchedDelay >= 150
            && Announcer.sneak.getValue()) {
            this.sendMessage(AnnouncerUtil.getCrouched());
            crouchedDelay = 0;
         }

         if (Keyboard.getEventKeyState()
            && Keyboard.getEventKey() == this.minecraft.gameSettings.keyBindTogglePerspective.getKeyCode()
            && perspectivesDelay >= 150
            && Announcer.Perspective.getValue()) {
            this.sendMessage(AnnouncerUtil.getPerspectives());
            perspectivesDelay = 0;
         }

         if (Keyboard.getEventKeyState()
            && Keyboard.getEventKey() == this.minecraft.gameSettings.keyBindJump.getKeyCode()
            && jumpDelay >= 300
            && Announcer.jump.getValue()) {
            this.sendMessage(AnnouncerUtil.getJumped());
            jumpDelay = 0;
         }

         if (this.minecraft.player.isHandActive()
            && eattingDelay >= 300
            && Announcer.eatting.getValue()
            && (
               this.minecraft.player.getHeldItemMainhand().getItem() instanceof ItemFood
                  || this.minecraft.player.getHeldItemMainhand().getItem() instanceof ItemAppleGold
            )) {
            this.sendMessage(AnnouncerUtil.getAte(this.minecraft.player.getHeldItemMainhand().getDisplayName()));
            eattingDelay = 0;
         }
      }
   }

   @SubscribeEvent
   public void onMouseClicked(MouseEvent event) {
      if (announcer.isToggled()
         && Mouse.getEventButtonState()
         && Mouse.getEventButton() == 0
         && this.minecraft.objectMouseOver.entityHit != null
         && attackDelay >= 300
         && Announcer.attack.getValue()) {
         this.sendMessage(
            AnnouncerUtil.getAttacked(
               TextFormatting.getTextWithoutFormattingCodes(this.minecraft.objectMouseOver.entityHit.getName()),
               this.minecraft.player.getHeldItemMainhand().getDisplayName()
            )
         );
         attackDelay = 0;
      }
   }
}
