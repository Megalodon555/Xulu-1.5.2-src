package com.elementars.eclient.module.render;

import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.module.combat.AutoCrystal;
import com.elementars.eclient.util.BlockInteractionHelper;
import com.elementars.eclient.util.XuluTessellator;
import com.elementars.eclient.config.Value;
import io.netty.util.internal.ConcurrentSet;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;

public class VoidESP extends Module {
   private final Value<Integer> range = this.register(new Value<>("Range", this, 8, 1, 32));
   private final Value<Integer> activateAtY = this.register(new Value<>("ActivateAtY", this, 32, 1, 512));
   private final Value<String> holeMode = this.register(new Value<>("HoleMode", this, "Sides", new ArrayList<>(Arrays.asList("Sides", "Above"))));
   private final Value<String> renderMode = this.register(new Value<>("RenderMode", this, "Down", new ArrayList<>(Arrays.asList("Down", "Block"))));
   private final Value<Integer> red = this.register(new Value<>("Red", this, 255, 0, 255));
   private final Value<Integer> green = this.register(new Value<>("Green", this, 0, 0, 255));
   private final Value<Integer> blue = this.register(new Value<>("Blue", this, 0, 0, 255));
   private final Value<Integer> alpha = this.register(new Value<>("Alpha", this, 128, 0, 255));
   private ConcurrentSet<BlockPos> voidHoles;

   public VoidESP() {
      super("VoidESP", "Highlights possible void holes", 0, Category.RENDER, true);
   }

   @Override
   public void onUpdate() {
      if (mc.player.getPosition().y <= this.activateAtY.getValue()) {
         if (this.voidHoles == null) {
            this.voidHoles = new ConcurrentSet();
         } else {
            this.voidHoles.clear();
         }

         for (BlockPos pos : BlockInteractionHelper.getCircle(AutoCrystal.getPlayerPos(), 0, this.range.getValue().intValue(), false)) {
            if (!mc.world.getBlockState(pos).getBlock().equals(Blocks.BEDROCK) && !this.isAnyBedrock(pos, VoidESP.Offsets.center)) {
               boolean aboveFree = false;
               if (!this.isAnyBedrock(pos, VoidESP.Offsets.above)) {
                  aboveFree = true;
               }

               if (this.holeMode.getValue().equalsIgnoreCase("Above")) {
                  if (aboveFree) {
                     this.voidHoles.add(pos);
                  }
               } else {
                  boolean sidesFree = false;
                  if (!this.isAnyBedrock(pos, VoidESP.Offsets.north)) {
                     sidesFree = true;
                  }

                  if (!this.isAnyBedrock(pos, VoidESP.Offsets.east)) {
                     sidesFree = true;
                  }

                  if (!this.isAnyBedrock(pos, VoidESP.Offsets.south)) {
                     sidesFree = true;
                  }

                  if (!this.isAnyBedrock(pos, VoidESP.Offsets.west)) {
                     sidesFree = true;
                  }

                  if (this.holeMode.getValue().equalsIgnoreCase("Sides") && (aboveFree || sidesFree)) {
                     this.voidHoles.add(pos);
                  }
               }
            }
         }
      }
   }

   private boolean isAnyBedrock(BlockPos origin, BlockPos[] offset) {
      for (BlockPos pos : offset) {
         if (mc.world.getBlockState(origin.add(pos)).getBlock().equals(Blocks.BEDROCK)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      if (mc.player != null && this.voidHoles != null && !this.voidHoles.isEmpty()) {
         XuluTessellator.prepare(7);
         this.voidHoles.forEach(blockPos -> this.drawBlock(blockPos, this.red.getValue(), this.green.getValue(), this.blue.getValue()));
         XuluTessellator.release();
      }
   }

   private void drawBlock(BlockPos blockPos, int r, int g, int b) {
      Color color = new Color(r, g, b, this.alpha.getValue());
      int mask = 0;
      if (this.renderMode.getValue().equalsIgnoreCase("Block")) {
         mask = 63;
      }

      if (this.renderMode.getValue().equalsIgnoreCase("Down")) {
         mask = 1;
      }

      XuluTessellator.drawBox(blockPos, color.getRGB(), mask);
   }

   @Override
   public String getHudInfo() {
      return this.holeMode.getValue();
   }

   private static enum HoleMode {
      SIDES,
      ABOVE;
   }

   private static class Offsets {
      static final BlockPos[] center = new BlockPos[]{new BlockPos(0, 1, 0), new BlockPos(0, 2, 0)};
      static final BlockPos[] above = new BlockPos[]{new BlockPos(0, 3, 0), new BlockPos(0, 4, 0)};
      static final BlockPos[] aboveStep1 = new BlockPos[]{new BlockPos(0, 3, 0)};
      static final BlockPos[] aboveStep2 = new BlockPos[]{new BlockPos(0, 4, 0)};
      static final BlockPos[] north = new BlockPos[]{new BlockPos(0, 1, -1), new BlockPos(0, 2, -1)};
      static final BlockPos[] east = new BlockPos[]{new BlockPos(1, 1, 0), new BlockPos(1, 2, 0)};
      static final BlockPos[] south = new BlockPos[]{new BlockPos(0, 1, 1), new BlockPos(0, 2, 1)};
      static final BlockPos[] west = new BlockPos[]{new BlockPos(-1, 1, 0), new BlockPos(-1, 2, 0)};
   }

   private static enum RenderMode {
      DOWN,
      BLOCK;
   }
}
