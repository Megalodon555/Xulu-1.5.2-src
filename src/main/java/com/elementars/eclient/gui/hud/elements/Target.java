package com.elementars.eclient.gui.hud.elements;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.command.Command;
import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.module.combat.PopCounter;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.ColourHolder;
import com.elementars.eclient.util.Pair;
import com.mojang.realmsclient.gui.ChatFormatting;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

public class Target extends Element {
   private final Value<Boolean> cf = this.register(new Value<>("Custom Font", this, false));
   private EntityPlayer target;
   private static RenderItem itemRender = Minecraft.getMinecraft().getRenderItem();
   BlockPos NORTH = new BlockPos(0, 0, -1);
   BlockPos EAST = new BlockPos(1, 0, 0);
   BlockPos SOUTH = new BlockPos(0, 0, 1);
   BlockPos WEST = new BlockPos(-1, 0, 0);

   public Target() {
      super("Target");
   }

   @Override
   public void onEnable() {
      this.width = 200.0;
      this.height = 100.0;
      super.onEnable();
   }

   @Override
   public void onUpdate() {
      if (mc.player != null) {
         List<EntityPlayer> players = new ArrayList<>(mc.world.playerEntities);
         players.removeIf(player -> player == mc.player);
         players.sort(Comparator.comparing(entityPlayer -> mc.player.getDistance(entityPlayer)));
         if (!players.isEmpty()) {
            this.target = players.get(0);
         } else {
            this.target = null;
         }

         super.onUpdate();
      }
   }

   public String getPing(float ping) {
      if (ping > 200.0F) {
         return "c";
      } else {
         return ping > 100.0F ? "e" : "a";
      }
   }

   private String getDistance(double distance) {
      return distance < 15.0 ? "c" : "a";
   }

   private boolean isBrockOrObby(BlockPos pos) {
      return mc.world.getBlockState(pos).getBlock() == Blocks.BEDROCK || mc.world.getBlockState(pos).getBlock() == Blocks.OBSIDIAN;
   }

   private List<ItemStack> getNorth(EntityPlayer player) {
      BlockPos playerPos = new BlockPos(player.posX, player.posY, player.posZ);
      List<ItemStack> items = new ArrayList<>(
         Arrays.asList(
            this.isBrockOrObby(playerPos.add(this.NORTH.x, this.NORTH.y, this.NORTH.z))
               ? new ItemStack(mc.world.getBlockState(playerPos.add(this.NORTH.x, this.NORTH.y, this.NORTH.z)).getBlock())
               : new ItemStack(Items.AIR),
            this.isBrockOrObby(playerPos.add(this.EAST.x, this.EAST.y, this.EAST.z))
               ? new ItemStack(mc.world.getBlockState(playerPos.add(this.EAST.x, this.EAST.y, this.EAST.z)).getBlock())
               : new ItemStack(Items.AIR),
            this.isBrockOrObby(playerPos.add(this.SOUTH.x, this.SOUTH.y, this.SOUTH.z))
               ? new ItemStack(mc.world.getBlockState(playerPos.add(this.SOUTH.x, this.SOUTH.y, this.SOUTH.z)).getBlock())
               : new ItemStack(Items.AIR),
            this.isBrockOrObby(playerPos.add(this.WEST.x, this.WEST.y, this.WEST.z))
               ? new ItemStack(mc.world.getBlockState(playerPos.add(this.WEST.x, this.WEST.y, this.WEST.z)).getBlock())
               : new ItemStack(Items.AIR)
         )
      );
      return items;
   }

   private void itemrender(List<ItemStack> items, int x, int y) {
      ArrayList<Pair<Integer, Integer>> coordinates = new ArrayList<>(
         Arrays.asList(new Pair<>(x + 16, y), new Pair<>(x + 32, y + 16), new Pair<>(x + 16, y + 32), new Pair<>(x, y + 16))
      );

      for (int item = 0; item < 4; item++) {
         preitemrender();
         mc.getRenderItem().renderItemAndEffectIntoGUI(items.get(item), coordinates.get(item).getKey(), coordinates.get(item).getValue());
         postitemrender();
      }
   }

   private static void preitemrender() {
      GL11.glPushMatrix();
      GL11.glDepthMask(true);
      GlStateManager.clear(256);
      GlStateManager.disableDepth();
      GlStateManager.enableDepth();
      RenderHelper.enableStandardItemLighting();
      GlStateManager.scale(1.0F, 1.0F, 0.01F);
   }

   private static void postitemrender() {
      GlStateManager.scale(1.0F, 1.0F, 1.0F);
      RenderHelper.disableStandardItemLighting();
      GlStateManager.enableAlpha();
      GlStateManager.disableBlend();
      GlStateManager.disableLighting();
      GlStateManager.scale(0.5, 0.5, 0.5);
      GlStateManager.disableDepth();
      GlStateManager.enableDepth();
      GlStateManager.scale(2.0F, 2.0F, 2.0F);
      GL11.glPopMatrix();
   }

   @Override
   public void onRender() {
      if (mc.player != null && mc.world != null) {
         if (this.target != null) {
            Gui.drawRect(
               (int)this.x, (int)this.y, (int)this.x + (int)this.width, (int)this.y + (int)this.height, ColorUtils.changeAlpha(Color.BLACK.getRGB(), 50)
            );
            GlStateManager.pushMatrix();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

            try {
               GuiInventory.drawEntityOnScreen((int)this.x + 30, (int)this.y + 90, 45, 0.0F, 0.0F, this.target);
            } catch (Exception var13) {
               var13.printStackTrace();
            }

            GlStateManager.popMatrix();
            if (this.cf.getValue()) {
               Xulu.cFontRenderer.drawStringWithShadow(this.target.getName(), this.x + 62.0, this.y + 3.0, -1);
               Xulu.cFontRenderer
                  .drawStringWithShadow(
                     (
                           mc.getConnection() != null && mc.getConnection().getPlayerInfo(this.target.entityUniqueID) != null
                              ? Command.SECTIONSIGN()
                                 + this.getPing(mc.getConnection().getPlayerInfo(this.target.entityUniqueID).getResponseTime())
                                 + mc.getConnection().getPlayerInfo(this.target.entityUniqueID).getResponseTime()
                              : ChatFormatting.RED + "-1"
                        )
                        + "ms",
                     this.x + 62.0,
                     this.y + 18.0,
                     -1
                  );
               Xulu.cFontRenderer
                  .drawStringWithShadow(
                     PopCounter.INSTANCE.popMap.containsKey(this.target)
                        ? ChatFormatting.GREEN + "" + PopCounter.INSTANCE.popMap.get(this.target) + " Pops"
                        : ChatFormatting.RED + "0 Pops",
                     this.x + 62.0,
                     this.y + 33.0,
                     -1
                  );
               Xulu.cFontRenderer
                  .drawStringWithShadow(
                     Command.SECTIONSIGN() + this.getDistance(mc.player.getDistance(this.target)) + (int)mc.player.getDistance(this.target) + " blocks away",
                     this.x + 62.0,
                     this.y + 48.0,
                     -1
                  );
            } else {
               fontRenderer.drawStringWithShadow(this.target.getName(), (float)this.x + 62.0F, (float)this.y + 3.0F, -1);
               fontRenderer.drawStringWithShadow(
                  (
                        mc.getConnection() != null && mc.getConnection().getPlayerInfo(this.target.entityUniqueID) != null
                           ? Command.SECTIONSIGN()
                              + this.getPing(mc.getConnection().getPlayerInfo(this.target.entityUniqueID).getResponseTime())
                              + mc.getConnection().getPlayerInfo(this.target.entityUniqueID).getResponseTime()
                           : ChatFormatting.RED + "-1"
                     )
                     + "ms",
                  (float)this.x + 62.0F,
                  (float)this.y + 18.0F,
                  -1
               );
               fontRenderer.drawStringWithShadow(
                  PopCounter.INSTANCE.popMap.containsKey(this.target)
                     ? ChatFormatting.GREEN + "" + PopCounter.INSTANCE.popMap.get(this.target) + " Pops"
                     : ChatFormatting.RED + "0 Pops",
                  (float)this.x + 62.0F,
                  (float)this.y + 33.0F,
                  -1
               );
               fontRenderer.drawStringWithShadow(
                  Command.SECTIONSIGN() + this.getDistance(mc.player.getDistance(this.target)) + (int)mc.player.getDistance(this.target) + " blocks away",
                  (int)this.x + 62,
                  (int)this.y + 48,
                  -1
               );
            }

            float health = MathHelper.clamp(MathHelper.ceil(this.target.getHealth()), 0, 20);
            float percentBar = (20.0F - health) / 20.0F;
            float red = 1.0F - percentBar;
            Gui.drawRect(
               (int)this.x,
               (int)this.y + (int)this.height - 3,
               (int)(this.x + red * this.width),
               (int)this.y + (int)this.height,
               ColorUtils.changeAlpha(ColourHolder.toHex((int)(percentBar * 255.0F), (int)(red * 255.0F), 0), 200)
            );
            this.itemrender(this.getNorth(this.target), (int)this.x + (int)this.width - 52, (int)this.y + 4);
            GlStateManager.pushMatrix();
            GlStateManager.enableTexture2D();
            int iteration = 0;

            for (ItemStack is : this.target.inventory.armorInventory) {
               iteration++;
               if (!is.isEmpty()) {
                  int x_2 = (int)this.x - 90 + (9 - iteration) * 20 + 2 - 12 + 60;
                  int y_2 = (int)this.y + (int)this.height - 24;
                  GlStateManager.enableDepth();
                  itemRender.zLevel = 200.0F;
                  itemRender.renderItemAndEffectIntoGUI(is, x_2, y_2);
                  itemRender.renderItemOverlayIntoGUI(mc.fontRenderer, is, x_2, y_2, "");
                  itemRender.zLevel = 0.0F;
                  GlStateManager.enableTexture2D();
                  GlStateManager.disableLighting();
                  GlStateManager.disableDepth();
                  String s2 = is.getCount() > 1 ? is.getCount() + "" : "";
                  mc.fontRenderer.drawStringWithShadow(s2, x_2 + 19 - 2 - mc.fontRenderer.getStringWidth(s2), (int)this.y + 9, 16777215);
                  float green = ((float)is.getMaxDamage() - is.getItemDamage()) / is.getMaxDamage();
                  float red2 = 1.0F - green;
                  int dmg = 100 - (int)(red2 * 100.0F);
                  if (this.cf.getValue()) {
                     Xulu.cFontRenderer
                        .drawStringWithShadow(
                           dmg + "",
                           x_2 + 8 - Xulu.cFontRenderer.getStringWidth(dmg + "") / 2,
                           y_2 - 11,
                           ColourHolder.toHex((int)(red2 * 255.0F), (int)(green * 255.0F), 0)
                        );
                  } else {
                     fontRenderer.drawStringWithShadow(
                        dmg + "",
                        x_2 + 9 - fontRenderer.getStringWidth(dmg + "") / 2,
                        y_2 - 11,
                        ColourHolder.toHex((int)(red2 * 255.0F), (int)(green * 255.0F), 0)
                     );
                  }
               }
            }

            GlStateManager.enableDepth();
            GlStateManager.disableLighting();
            GlStateManager.popMatrix();
         }
      }
   }
}
