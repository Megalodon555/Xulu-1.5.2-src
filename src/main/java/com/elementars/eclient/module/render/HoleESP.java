package com.elementars.eclient.module.render;

import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.module.combat.AutoCrystal;
import com.elementars.eclient.util.BlockInteractionHelper;
import com.elementars.eclient.util.EnumUtil;
import com.elementars.eclient.util.MathUtil;
import com.elementars.eclient.util.Pair;
import com.elementars.eclient.util.RainbowUtils;
import com.elementars.eclient.util.XuluTessellator;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class HoleESP extends Module {
   private final BlockPos[] surroundOffset;
   private final Value<Boolean> frustum = this.register(new Value<>("Frustum", this, true));
   private final Value<Boolean> hideOwn = this.register(new Value<>("HideOwn", this, false));
   private final Value<Boolean> offset = this.register(new Value<>("Offset Lower", this, false));
   private final Value<Boolean> future = this.register(new Value<>("Future Mode", this, false));
   private final Value<Float> renderDistance = this.register(new Value<>("RenderDistance", this, 8.0F, 1.0F, 32.0F));
   private final Value<Boolean> max = this.register(new Value<>("Maximum Holes", this, false));
   private final Value<Integer> maxHoles = this.register(new Value<>("Maximum Num", this, 8, 1, 100));
   private final Value<String> holeMode = this.register(new Value<>("Hole Mode", this, "Both", new String[]{"Bedrock", "Obsidian", "Both"}));
   private final Value<String> renderMode = this.register(new Value<>("RenderMode", this, "Solid", new ArrayList<>(Arrays.asList("Solid", "Flat"))));
   private final Value<String> drawMode = this.register(new Value<>("DrawMode", this, "Solid", EnumUtil.enumConverter(HoleESP.Modes.class)));
   private final Value<Float> cuboid = this.register(new Value<>("Cuboid Height", this, 0.9F, 0.0F, 1.0F));
   private final Value<Boolean> rainbow = this.register(new Value<>("Rainbow", this, false));
   private final Value<Integer> obiRed = this.register(new Value<>("ObiRed", this, 104, 0, 255));
   private final Value<Integer> obiGreen = this.register(new Value<>("ObiGreen", this, 12, 0, 255));
   private final Value<Integer> obiBlue = this.register(new Value<>("ObiBlue", this, 35, 0, 255));
   private final Value<Integer> brockRed = this.register(new Value<>("BrockRed", this, 81, 0, 255));
   private final Value<Integer> brockGreen = this.register(new Value<>("BrockGreen", this, 12, 0, 255));
   private final Value<Integer> brockBlue = this.register(new Value<>("BrockBlue", this, 104, 0, 255));
   private final Value<Integer> alpha = this.register(new Value<>("Alpha", this, 169, 0, 255));
   private final Value<Integer> alpha2 = this.register(new Value<>("Outline Alpha", this, 255, 0, 255));
   private ConcurrentHashMap<BlockPos, Pair<Boolean, Boolean>> safeHoles;
   int holes;
   ICamera camera = new Frustum();

   public HoleESP() {
      super("HoleESP", "Highlights holes for pvp", 0, Category.RENDER, true);
      this.surroundOffset = new BlockPos[]{
         new BlockPos(0, -1, 0), new BlockPos(0, 0, -1), new BlockPos(1, 0, 0), new BlockPos(0, 0, 1), new BlockPos(-1, 0, 0)
      };
   }

   @Override
   public void onUpdate() {
      double d3 = mc.player.lastTickPosX + (mc.player.posX - mc.player.lastTickPosX) * mc.getRenderPartialTicks();
      double d4 = mc.player.lastTickPosY + (mc.player.posY - mc.player.lastTickPosY) * mc.getRenderPartialTicks();
      double d5 = mc.player.lastTickPosZ + (mc.player.posZ - mc.player.lastTickPosZ) * mc.getRenderPartialTicks();
      this.camera.setPosition(d3, d4, d5);
      if (this.safeHoles == null) {
         this.safeHoles = new ConcurrentHashMap<>();
      } else {
         this.safeHoles.clear();
      }

      int range = (int)Math.ceil(this.renderDistance.getValue().floatValue());
      List<BlockPos> blockPosList = BlockInteractionHelper.getSphere(AutoCrystal.getPlayerPos(), range, range, false, true, 0);
      this.holes = 0;

      for (BlockPos pos : blockPosList) {
         if (mc.world.getBlockState(pos).getBlock().equals(Blocks.AIR)
            && mc.world.getBlockState(pos.add(0, 1, 0)).getBlock().equals(Blocks.AIR)
            && mc.world.getBlockState(pos.add(0, 2, 0)).getBlock().equals(Blocks.AIR)
            && (!this.hideOwn.getValue() || !pos.equals(new BlockPos(mc.player.posX, mc.player.posY, mc.player.posZ)))
            && (!this.frustum.getValue() || this.camera.isBoundingBoxInFrustum(mc.world.getBlockState(pos).getSelectedBoundingBox(mc.world, pos)))) {
            boolean isSafe = true;
            boolean isBedrock = true;
            boolean hasBedrock = false;

            for (BlockPos offset : this.surroundOffset) {
               Block block = mc.world.getBlockState(pos.add(offset)).getBlock();
               if (block != Blocks.BEDROCK) {
                  isBedrock = false;
               }

               if (block == Blocks.BEDROCK) {
                  hasBedrock = true;
               }

               if (block != Blocks.BEDROCK && block != Blocks.OBSIDIAN && block != Blocks.ENDER_CHEST && block != Blocks.ANVIL) {
                  isSafe = false;
                  break;
               }
            }

            if (isSafe
               && (!isBedrock || !this.holeMode.getValue().equalsIgnoreCase("Obsidian"))
               && (isBedrock || !this.holeMode.getValue().equalsIgnoreCase("Bedrock"))) {
               this.safeHoles.put(pos, new Pair<>(isBedrock, hasBedrock));
               if (this.max.getValue()) {
                  this.holes++;
                  if (this.holes == this.maxHoles.getValue()) {
                     return;
                  }
               }
            }
         }
      }
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      if (mc.player != null && this.safeHoles != null) {
         if (!this.safeHoles.isEmpty()) {
            if (this.drawMode.getValue().equalsIgnoreCase("Solid")) {
               XuluTessellator.prepare(7);
               this.safeHoles
                  .forEach(
                     (blockPos, pair) -> {
                        if (this.offset.getValue()) {
                           blockPos = blockPos.add(0, -1, 0);
                        }

                        if (pair.getKey()) {
                           this.drawBlock(
                              blockPos,
                              this.rainbow.getValue() ? RainbowUtils.r : this.brockRed.getValue(),
                              this.rainbow.getValue() ? RainbowUtils.g : this.brockGreen.getValue(),
                              this.rainbow.getValue() ? RainbowUtils.b : this.brockBlue.getValue(),
                              (Pair<Boolean, Boolean>)pair
                           );
                        } else {
                           this.drawBlock(
                              blockPos,
                              this.rainbow.getValue() ? RainbowUtils.r : this.obiRed.getValue(),
                              this.rainbow.getValue() ? RainbowUtils.g : this.obiGreen.getValue(),
                              this.rainbow.getValue() ? RainbowUtils.b : this.obiBlue.getValue(),
                              (Pair<Boolean, Boolean>)pair
                           );
                        }
                     }
                  );
               XuluTessellator.release();
            } else if (this.drawMode.getValue().equalsIgnoreCase("Outline")) {
               this.safeHoles
                  .forEach(
                     (blockPos, pair) -> {
                        if (this.offset.getValue()) {
                           blockPos = blockPos.add(0, -1, 0);
                        }

                        if (this.renderMode.getValue().equalsIgnoreCase("Solid")) {
                           if (pair.getKey()) {
                              this.drawBlockO(
                                 blockPos,
                                 this.rainbow.getValue() ? RainbowUtils.r : this.brockRed.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.g : this.brockGreen.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.b : this.brockBlue.getValue(),
                                 (Pair<Boolean, Boolean>)pair
                              );
                           } else {
                              this.drawBlockO(
                                 blockPos,
                                 this.rainbow.getValue() ? RainbowUtils.r : this.obiRed.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.g : this.obiGreen.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.b : this.obiBlue.getValue(),
                                 (Pair<Boolean, Boolean>)pair
                              );
                           }
                        } else if (this.renderMode.getValue().equalsIgnoreCase("Flat")) {
                           if (pair.getKey()) {
                              this.drawBlockOF(
                                 blockPos,
                                 this.rainbow.getValue() ? RainbowUtils.r : this.brockRed.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.g : this.brockGreen.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.b : this.brockBlue.getValue(),
                                 (Pair<Boolean, Boolean>)pair
                              );
                           } else {
                              this.drawBlockOF(
                                 blockPos,
                                 this.rainbow.getValue() ? RainbowUtils.r : this.obiRed.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.g : this.obiGreen.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.b : this.obiBlue.getValue(),
                                 (Pair<Boolean, Boolean>)pair
                              );
                           }
                        }
                     }
                  );
            } else if (this.drawMode.getValue().equalsIgnoreCase("Full")) {
               this.safeHoles
                  .forEach(
                     (blockPos, pair) -> {
                        if (this.offset.getValue()) {
                           blockPos = blockPos.add(0, -1, 0);
                        }

                        if (this.renderMode.getValue().equalsIgnoreCase("Solid")) {
                           if (pair.getKey()) {
                              XuluTessellator.prepare(7);
                              this.drawBlock(
                                 blockPos,
                                 this.rainbow.getValue() ? RainbowUtils.r : this.brockRed.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.g : this.brockGreen.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.b : this.brockBlue.getValue(),
                                 (Pair<Boolean, Boolean>)pair
                              );
                              XuluTessellator.release();
                              this.drawBlockO(
                                 blockPos,
                                 this.rainbow.getValue() ? RainbowUtils.r : this.brockRed.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.g : this.brockGreen.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.b : this.brockBlue.getValue(),
                                 (Pair<Boolean, Boolean>)pair
                              );
                           } else {
                              XuluTessellator.prepare(7);
                              this.drawBlock(
                                 blockPos,
                                 this.rainbow.getValue() ? RainbowUtils.r : this.obiRed.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.g : this.obiGreen.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.b : this.obiBlue.getValue(),
                                 (Pair<Boolean, Boolean>)pair
                              );
                              XuluTessellator.release();
                              this.drawBlockO(
                                 blockPos,
                                 this.rainbow.getValue() ? RainbowUtils.r : this.obiRed.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.g : this.obiGreen.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.b : this.obiBlue.getValue(),
                                 (Pair<Boolean, Boolean>)pair
                              );
                           }
                        } else if (this.renderMode.getValue().equalsIgnoreCase("Flat")) {
                           if (pair.getKey()) {
                              XuluTessellator.prepare(7);
                              this.drawBlock(
                                 blockPos,
                                 this.rainbow.getValue() ? RainbowUtils.r : this.brockRed.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.g : this.brockGreen.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.b : this.brockBlue.getValue(),
                                 (Pair<Boolean, Boolean>)pair
                              );
                              XuluTessellator.release();
                              this.drawBlockOF(
                                 blockPos,
                                 this.rainbow.getValue() ? RainbowUtils.r : this.brockRed.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.g : this.brockGreen.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.b : this.brockBlue.getValue(),
                                 (Pair<Boolean, Boolean>)pair
                              );
                           } else {
                              XuluTessellator.prepare(7);
                              this.drawBlock(
                                 blockPos,
                                 this.rainbow.getValue() ? RainbowUtils.r : this.obiRed.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.g : this.obiGreen.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.b : this.obiBlue.getValue(),
                                 (Pair<Boolean, Boolean>)pair
                              );
                              XuluTessellator.release();
                              this.drawBlockOF(
                                 blockPos,
                                 this.rainbow.getValue() ? RainbowUtils.r : this.obiRed.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.g : this.obiGreen.getValue(),
                                 this.rainbow.getValue() ? RainbowUtils.b : this.obiBlue.getValue(),
                                 (Pair<Boolean, Boolean>)pair
                              );
                           }
                        }
                     }
                  );
            } else if (this.drawMode.getValue().equalsIgnoreCase("Cuboid")) {
               this.safeHoles
                  .forEach(
                     (blockPos, pair) -> {
                        if (this.offset.getValue()) {
                           blockPos = blockPos.add(0, -1, 0);
                        }

                        if (pair.getKey()) {
                           this.drawBlockCUB(
                              blockPos,
                              this.rainbow.getValue() ? RainbowUtils.r : this.brockRed.getValue(),
                              this.rainbow.getValue() ? RainbowUtils.g : this.brockGreen.getValue(),
                              this.rainbow.getValue() ? RainbowUtils.b : this.brockBlue.getValue(),
                              (Pair<Boolean, Boolean>)pair
                           );
                        } else {
                           this.drawBlockCUB(
                              blockPos,
                              this.rainbow.getValue() ? RainbowUtils.r : this.obiRed.getValue(),
                              this.rainbow.getValue() ? RainbowUtils.g : this.obiGreen.getValue(),
                              this.rainbow.getValue() ? RainbowUtils.b : this.obiBlue.getValue(),
                              (Pair<Boolean, Boolean>)pair
                           );
                        }
                     }
                  );
            } else if (this.drawMode.getValue().equalsIgnoreCase("Indicator")) {
               this.safeHoles
                  .forEach(
                     (blockPos, pair) -> {
                        if (this.offset.getValue()) {
                           blockPos = blockPos.add(0, -1, 0);
                        }

                        if (pair.getKey()) {
                           this.drawBlockIndicator(
                              blockPos,
                              this.rainbow.getValue() ? RainbowUtils.r : this.brockRed.getValue(),
                              this.rainbow.getValue() ? RainbowUtils.g : this.brockGreen.getValue(),
                              this.rainbow.getValue() ? RainbowUtils.b : this.brockBlue.getValue(),
                              (Pair<Boolean, Boolean>)pair
                           );
                        } else {
                           this.drawBlockIndicator(
                              blockPos,
                              this.rainbow.getValue() ? RainbowUtils.r : this.obiRed.getValue(),
                              this.rainbow.getValue() ? RainbowUtils.g : this.obiGreen.getValue(),
                              this.rainbow.getValue() ? RainbowUtils.b : this.obiBlue.getValue(),
                              (Pair<Boolean, Boolean>)pair
                           );
                        }
                     }
                  );
            }
         }
      }
   }

   private boolean isIntermediate(BlockPos pos) {
      boolean flag = false;
      boolean oflag = false;

      for (BlockPos offset : this.surroundOffset) {
         Block block = mc.world.getBlockState(pos.add(offset)).getBlock();
         if (block == Blocks.BEDROCK) {
            flag = true;
         } else if (block == Blocks.OBSIDIAN && block == Blocks.ENDER_CHEST && block == Blocks.ANVIL) {
            oflag = true;
         }
      }

      return flag && oflag;
   }

   private void drawBlock(BlockPos blockPos, int r, int g, int b, Pair<Boolean, Boolean> pair) {
      Color color = new Color(r, g, b, this.alpha.getValue());
      if (this.future.getValue() && !pair.getKey() && pair.getValue()) {
         color = new Color(255, 255, 0, this.alpha.getValue());
      }

      int mask = 1;
      if (this.renderMode.getValue().equalsIgnoreCase("Solid")) {
         mask = 63;
      }

      XuluTessellator.drawBox(blockPos, color.getRGB(), mask);
   }

   private void drawBlockO(BlockPos blockPos, int r, int g, int b, Pair<Boolean, Boolean> pair) {
      int red = this.future.getValue() && !pair.getKey() && pair.getValue() ? 255 : r;
      int green = this.future.getValue() && !pair.getKey() && pair.getValue() ? 255 : g;
      int blue = this.future.getValue() && !pair.getKey() && pair.getValue() ? 0 : b;
      IBlockState iBlockState2 = mc.world.getBlockState(blockPos);
      Vec3d interp2 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
      XuluTessellator.drawBoundingBox(
         iBlockState2.getSelectedBoundingBox(mc.world, blockPos).grow(0.002F).offset(-interp2.x, -interp2.y, -interp2.z),
         1.5F,
         red,
         green,
         blue,
         this.alpha2.getValue()
      );
   }

   private void drawBlockCUB(BlockPos blockPos, int r, int g, int b, Pair<Boolean, Boolean> pair) {
      int red = this.future.getValue() && !pair.getKey() && pair.getValue() ? 255 : r;
      int green = this.future.getValue() && !pair.getKey() && pair.getValue() ? 255 : g;
      int blue = this.future.getValue() && !pair.getKey() && pair.getValue() ? 0 : b;
      IBlockState iBlockState2 = mc.world.getBlockState(blockPos);
      Vec3d interp2 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
      AxisAlignedBB aabb = iBlockState2.getSelectedBoundingBox(mc.world, blockPos);
      aabb = aabb.setMaxY(aabb.maxY - 1.0F * this.cuboid.getValue()).grow(0.002F).offset(-interp2.x, -interp2.y, -interp2.z);
      XuluTessellator.drawFullBox2(aabb, blockPos, 1.5F, new Color(red, green, blue, this.alpha.getValue()).getRGB(), this.alpha2.getValue());
   }

   private void drawBlockIndicator(BlockPos blockPos, int r, int g, int b, Pair<Boolean, Boolean> pair) {
      int red = this.future.getValue() && !pair.getKey() && pair.getValue() ? 255 : r;
      int green = this.future.getValue() && !pair.getKey() && pair.getValue() ? 255 : g;
      int blue = this.future.getValue() && !pair.getKey() && pair.getValue() ? 0 : b;
      IBlockState iBlockState2 = mc.world.getBlockState(blockPos);
      Vec3d interp2 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
      AxisAlignedBB aabb = iBlockState2.getSelectedBoundingBox(mc.world, blockPos);
      aabb = aabb.setMaxY(aabb.maxY + (mc.player.getDistanceSq(blockPos) < 10.0 ? 0 : 3)).grow(0.002F).offset(-interp2.x, -interp2.y, -interp2.z);
      GlStateManager.enableCull();
      XuluTessellator.drawIndicator(aabb, new Color(red, green, blue, this.alpha.getValue()).getRGB(), 63);
   }

   private void drawBlockOCUB(BlockPos blockPos, int r, int g, int b, Pair<Boolean, Boolean> pair) {
      int red = this.future.getValue() && !pair.getKey() && pair.getValue() ? 255 : r;
      int green = this.future.getValue() && !pair.getKey() && pair.getValue() ? 255 : g;
      int blue = this.future.getValue() && !pair.getKey() && pair.getValue() ? 0 : b;
      IBlockState iBlockState2 = mc.world.getBlockState(blockPos);
      Vec3d interp2 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
      AxisAlignedBB aabb = iBlockState2.getSelectedBoundingBox(mc.world, blockPos);
      aabb = aabb.setMaxY(aabb.maxY - 1.0F * this.cuboid.getValue()).grow(0.002F).offset(-interp2.x, -interp2.y, -interp2.z);
      XuluTessellator.drawBoundingBox(aabb, 1.5F, red, green, blue, this.alpha2.getValue());
   }

   private void drawBlockOF(BlockPos blockPos, int r, int g, int b, Pair<Boolean, Boolean> pair) {
      int red = this.future.getValue() && !pair.getKey() && pair.getValue() ? 255 : r;
      int green = this.future.getValue() && !pair.getKey() && pair.getValue() ? 255 : g;
      int blue = this.future.getValue() && !pair.getKey() && pair.getValue() ? 0 : b;
      IBlockState iBlockState = mc.world.getBlockState(blockPos);
      Vec3d interp = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
      XuluTessellator.drawBoundingBoxFace(
         iBlockState.getSelectedBoundingBox(mc.world, blockPos).grow(0.002F).offset(-interp.x, -interp.y, -interp.z),
         1.5F,
         red,
         green,
         blue,
         this.alpha2.getValue()
      );
   }

   @Override
   public String getHudInfo() {
      return this.renderMode.getValue() + ", " + this.drawMode.getValue();
   }

   public static enum Modes {
      SOLID,
      OUTLINE,
      FULL,
      CUBOID,
      INDICATOR;
   }
}
