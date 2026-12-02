package com.elementars.eclient.gui.hud.elements;

import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.util.Pair;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.opengl.GL11;

public class HoleHud extends Element {
   BlockPos NORTH = new BlockPos(0, 0, -1);
   BlockPos EAST = new BlockPos(1, 0, 0);
   BlockPos SOUTH = new BlockPos(0, 0, 1);
   BlockPos WEST = new BlockPos(-1, 0, 0);

   public HoleHud() {
      super("HoleHud");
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
   public void onEnable() {
      this.width = 48.0;
      this.height = 48.0;
      super.onEnable();
   }

   @Override
   public void onRender() {
      if (mc.player != null && mc.world != null) {
         switch (mc.getRenderViewEntity().getHorizontalFacing()) {
            case NORTH:
               this.itemrender(this.getNorth(), (int)this.x, (int)this.y);
               break;
            case EAST:
               this.itemrender(this.getEast(), (int)this.x, (int)this.y);
               break;
            case SOUTH:
               this.itemrender(this.getSouth(), (int)this.x, (int)this.y);
               break;
            case WEST:
               this.itemrender(this.getWest(), (int)this.x, (int)this.y);
         }
      }
   }

   private boolean isBrockOrObby(BlockPos pos) {
      return mc.world.getBlockState(pos).getBlock() == Blocks.BEDROCK || mc.world.getBlockState(pos).getBlock() == Blocks.OBSIDIAN;
   }

   private List<ItemStack> getEast() {
      BlockPos playerPos = new BlockPos(mc.player.posX, mc.player.posY, mc.player.posZ);
      List<ItemStack> items = new ArrayList<>(
         Arrays.asList(
            this.isBrockOrObby(playerPos.add(this.EAST.x, this.EAST.y, this.EAST.z))
               ? new ItemStack(mc.world.getBlockState(playerPos.add(this.EAST.x, this.EAST.y, this.EAST.z)).getBlock())
               : new ItemStack(Items.AIR),
            this.isBrockOrObby(playerPos.add(this.SOUTH.x, this.SOUTH.y, this.SOUTH.z))
               ? new ItemStack(mc.world.getBlockState(playerPos.add(this.SOUTH.x, this.SOUTH.y, this.SOUTH.z)).getBlock())
               : new ItemStack(Items.AIR),
            this.isBrockOrObby(playerPos.add(this.WEST.x, this.WEST.y, this.WEST.z))
               ? new ItemStack(mc.world.getBlockState(playerPos.add(this.WEST.x, this.WEST.y, this.WEST.z)).getBlock())
               : new ItemStack(Items.AIR),
            this.isBrockOrObby(playerPos.add(this.NORTH.x, this.NORTH.y, this.NORTH.z))
               ? new ItemStack(mc.world.getBlockState(playerPos.add(this.NORTH.x, this.NORTH.y, this.NORTH.z)).getBlock())
               : new ItemStack(Items.AIR)
         )
      );
      return items;
   }

   private List<ItemStack> getSouth() {
      BlockPos playerPos = new BlockPos(mc.player.posX, mc.player.posY, mc.player.posZ);
      List<ItemStack> items = new ArrayList<>(
         Arrays.asList(
            this.isBrockOrObby(playerPos.add(this.SOUTH.x, this.SOUTH.y, this.SOUTH.z))
               ? new ItemStack(mc.world.getBlockState(playerPos.add(this.SOUTH.x, this.SOUTH.y, this.SOUTH.z)).getBlock())
               : new ItemStack(Items.AIR),
            this.isBrockOrObby(playerPos.add(this.WEST.x, this.WEST.y, this.WEST.z))
               ? new ItemStack(mc.world.getBlockState(playerPos.add(this.WEST.x, this.WEST.y, this.WEST.z)).getBlock())
               : new ItemStack(Items.AIR),
            this.isBrockOrObby(playerPos.add(this.NORTH.x, this.NORTH.y, this.NORTH.z))
               ? new ItemStack(mc.world.getBlockState(playerPos.add(this.NORTH.x, this.NORTH.y, this.NORTH.z)).getBlock())
               : new ItemStack(Items.AIR),
            this.isBrockOrObby(playerPos.add(this.EAST.x, this.EAST.y, this.EAST.z))
               ? new ItemStack(mc.world.getBlockState(playerPos.add(this.EAST.x, this.EAST.y, this.EAST.z)).getBlock())
               : new ItemStack(Items.AIR)
         )
      );
      return items;
   }

   private List<ItemStack> getWest() {
      BlockPos playerPos = new BlockPos(mc.player.posX, mc.player.posY, mc.player.posZ);
      List<ItemStack> items = new ArrayList<>(
         Arrays.asList(
            this.isBrockOrObby(playerPos.add(this.WEST.x, this.WEST.y, this.WEST.z))
               ? new ItemStack(mc.world.getBlockState(playerPos.add(this.WEST.x, this.WEST.y, this.WEST.z)).getBlock())
               : new ItemStack(Items.AIR),
            this.isBrockOrObby(playerPos.add(this.NORTH.x, this.NORTH.y, this.NORTH.z))
               ? new ItemStack(mc.world.getBlockState(playerPos.add(this.NORTH.x, this.NORTH.y, this.NORTH.z)).getBlock())
               : new ItemStack(Items.AIR),
            this.isBrockOrObby(playerPos.add(this.EAST.x, this.EAST.y, this.EAST.z))
               ? new ItemStack(mc.world.getBlockState(playerPos.add(this.EAST.x, this.EAST.y, this.EAST.z)).getBlock())
               : new ItemStack(Items.AIR),
            this.isBrockOrObby(playerPos.add(this.SOUTH.x, this.SOUTH.y, this.SOUTH.z))
               ? new ItemStack(mc.world.getBlockState(playerPos.add(this.SOUTH.x, this.SOUTH.y, this.SOUTH.z)).getBlock())
               : new ItemStack(Items.AIR)
         )
      );
      return items;
   }

   private List<ItemStack> getNorth() {
      BlockPos playerPos = new BlockPos(mc.player.posX, mc.player.posY, mc.player.posZ);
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
         InvPreview.mc.getRenderItem().renderItemAndEffectIntoGUI(items.get(item), coordinates.get(item).getKey(), coordinates.get(item).getValue());
         postitemrender();
      }
   }
}
