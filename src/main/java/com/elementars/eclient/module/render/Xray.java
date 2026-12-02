package com.elementars.eclient.module.render;

import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventRenderBlock;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import java.util.ArrayList;
import net.minecraft.block.Block;

public class Xray extends Module {
   private static final ArrayList<Block> BLOCKS = new ArrayList<>();
   public static Xray INSTANCE;

   public Xray() {
      super("Xray", "See through blocks!", 0, Category.RENDER, true);
      initblocks();
      INSTANCE = this;
   }

   public static void initblocks() {
      BLOCKS.add(Block.getBlockFromName("coal_ore"));
      BLOCKS.add(Block.getBlockFromName("iron_ore"));
      BLOCKS.add(Block.getBlockFromName("gold_ore"));
      BLOCKS.add(Block.getBlockFromName("redstone_ore"));
      BLOCKS.add(Block.getBlockById(74));
      BLOCKS.add(Block.getBlockFromName("lapis_ore"));
      BLOCKS.add(Block.getBlockFromName("diamond_ore"));
      BLOCKS.add(Block.getBlockFromName("emerald_ore"));
      BLOCKS.add(Block.getBlockFromName("quartz_ore"));
      BLOCKS.add(Block.getBlockFromName("clay"));
      BLOCKS.add(Block.getBlockFromName("glowstone"));
      BLOCKS.add(Block.getBlockById(8));
      BLOCKS.add(Block.getBlockById(9));
      BLOCKS.add(Block.getBlockById(10));
      BLOCKS.add(Block.getBlockById(11));
      BLOCKS.add(Block.getBlockFromName("crafting_table"));
      BLOCKS.add(Block.getBlockById(61));
      BLOCKS.add(Block.getBlockById(62));
      BLOCKS.add(Block.getBlockFromName("torch"));
      BLOCKS.add(Block.getBlockFromName("ladder"));
      BLOCKS.add(Block.getBlockFromName("tnt"));
      BLOCKS.add(Block.getBlockFromName("coal_block"));
      BLOCKS.add(Block.getBlockFromName("iron_block"));
      BLOCKS.add(Block.getBlockFromName("gold_block"));
      BLOCKS.add(Block.getBlockFromName("diamond_block"));
      BLOCKS.add(Block.getBlockFromName("emerald_block"));
      BLOCKS.add(Block.getBlockFromName("redstone_block"));
      BLOCKS.add(Block.getBlockFromName("lapis_block"));
      BLOCKS.add(Block.getBlockFromName("fire"));
      BLOCKS.add(Block.getBlockFromName("mossy_cobblestone"));
      BLOCKS.add(Block.getBlockFromName("mob_spawner"));
      BLOCKS.add(Block.getBlockFromName("end_portal_frame"));
      BLOCKS.add(Block.getBlockFromName("enchanting_table"));
      BLOCKS.add(Block.getBlockFromName("bookshelf"));
      BLOCKS.add(Block.getBlockFromName("command_block"));
   }

   @EventTarget
   public void onRender(EventRenderBlock event) {
      Block block = event.getBlockState().getBlock();
      if (shouldXray(block)
         && mc.getBlockRendererDispatcher()
            .getBlockModelRenderer()
            .renderModelFlat(
               event.getBlockAccess(),
               event.getBakedModel(),
               event.getBlockState(),
               event.getBlockPos(),
               event.getBufferBuilder(),
               event.isCheckSides(),
               event.getRand()
            )) {
         event.setRenderable(true);
      }

      event.setCancelled(true);
   }

   public static ArrayList<Block> getBLOCKS() {
      return BLOCKS;
   }

   public static boolean shouldXray(Block block) {
      return BLOCKS.contains(block);
   }

   public static boolean addBlock(String string) {
      if (Block.getBlockFromName(string) != null) {
         BLOCKS.add(Block.getBlockFromName(string));
         return true;
      } else {
         return false;
      }
   }

   public static boolean delBlock(String string) {
      if (Block.getBlockFromName(string) != null) {
         BLOCKS.remove(Block.getBlockFromName(string));
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void onEnable() {
      mc.renderGlobal.loadRenderers();
   }

   @Override
   public void onDisable() {
      mc.renderGlobal.loadRenderers();
   }
}
