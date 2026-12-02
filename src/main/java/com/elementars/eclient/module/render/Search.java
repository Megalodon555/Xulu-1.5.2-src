package com.elementars.eclient.module.render;

import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventRenderBlock;
import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.MathUtil;
import com.elementars.eclient.util.RainbowUtils;
import com.elementars.eclient.util.Triplet;
import com.elementars.eclient.util.XuluTessellator;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

public class Search extends Module {
   private static final List<Block> BLOCKS = new ArrayList<>(Arrays.asList(Blocks.PORTAL, Blocks.DIAMOND_ORE));
   public final Map<BlockPos, Triplet<Integer, Integer, Integer>> posList = new HashMap<>();
   private final Value<String> mode = this.register(new Value<>("Mode", this, "Solid", new ArrayList<>(Arrays.asList("Solid", "Outline", "Full"))));
   private final Value<Float> renderDistance = this.register(new Value<>("RenderDistance", this, 50.0F, 1.0F, 100.0F));
   private final Value<Boolean> render = this.register(new Value<>("Render", this, true));
   private final Value<Boolean> tracers = this.register(new Value<>("Tracers", this, false));
   private final Value<Boolean> rainbow = this.register(new Value<>("Rainbow", this, false));
   private final Value<Integer> red = this.register(new Value<>("Default Red", this, 255, 0, 255));
   private final Value<Integer> green = this.register(new Value<>("Default Green", this, 130, 0, 255));
   private final Value<Integer> blue = this.register(new Value<>("Default Blue", this, 170, 0, 255));
   private final Value<Integer> alpha = this.register(new Value<>("Alpha", this, 70, 0, 255));
   private final Value<Integer> alphaF = this.register(new Value<>("Full Alpha", this, 100, 0, 255));
   ICamera camera = new Frustum();

   public Search() {
      super("Search", "ESP for a certain block id", 0, Category.RENDER, true);
   }

   @Override
   public void onEnable() {
      mc.renderGlobal.loadRenderers();
   }

   @Override
   public void onDisable() {
      this.posList.clear();
      mc.renderGlobal.loadRenderers();
   }

   public static List<Block> getBLOCKS() {
      return BLOCKS;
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
   public void onWorldRender(RenderEvent event) {
      double d3 = mc.player.lastTickPosX + (mc.player.posX - mc.player.lastTickPosX) * event.getPartialTicks();
      double d4 = mc.player.lastTickPosY + (mc.player.posY - mc.player.lastTickPosY) * event.getPartialTicks();
      double d5 = mc.player.lastTickPosZ + (mc.player.posZ - mc.player.lastTickPosZ) * event.getPartialTicks();
      this.camera.setPosition(d3, d4, d5);
      if (mc.player != null) {
         if (this.render.getValue()) {
            if (this.mode.getValue().equalsIgnoreCase("Solid")) {
               XuluTessellator.prepare(7);
               synchronized (this.posList) {
                  this.posList
                     .forEach(
                        (blockPos, triplet) -> {
                           if (blockPos.getDistance((int)mc.player.posX, (int)mc.player.posY, (int)mc.player.posZ)
                                 <= this.renderDistance.getValue().floatValue()
                              && this.camera.isBoundingBoxInFrustum(mc.world.getBlockState(blockPos).getSelectedBoundingBox(mc.world, blockPos))) {
                              this.drawBlock(
                                 blockPos,
                                 this.rainbow.getValue() ? RainbowUtils.r : triplet.getFirst(),
                                 this.rainbow.getValue() ? RainbowUtils.g : triplet.getSecond(),
                                 this.rainbow.getValue() ? RainbowUtils.b : triplet.getThird()
                              );
                           }
                        }
                     );
               }

               XuluTessellator.release();
            } else if (this.mode.getValue().equalsIgnoreCase("Outline")) {
               synchronized (this.posList) {
                  this.posList
                     .forEach(
                        (blockPos, triplet) -> {
                           if (blockPos.getDistance((int)mc.player.posX, (int)mc.player.posY, (int)mc.player.posZ)
                              <= this.renderDistance.getValue().floatValue()) {
                              this.drawBlockO(
                                 blockPos,
                                 this.rainbow.getValue() ? RainbowUtils.r : triplet.getFirst(),
                                 this.rainbow.getValue() ? RainbowUtils.g : triplet.getSecond(),
                                 this.rainbow.getValue() ? RainbowUtils.b : triplet.getThird()
                              );
                           }
                        }
                     );
               }
            } else if (this.mode.getValue().equalsIgnoreCase("Full")) {
               synchronized (this.posList) {
                  this.posList
                     .forEach(
                        (blockPos, triplet) -> {
                           XuluTessellator.prepare(7);
                           if (blockPos.getDistance((int)mc.player.posX, (int)mc.player.posY, (int)mc.player.posZ)
                              <= this.renderDistance.getValue().floatValue()) {
                              this.drawBlock(
                                 blockPos,
                                 this.rainbow.getValue() ? RainbowUtils.r : triplet.getFirst(),
                                 this.rainbow.getValue() ? RainbowUtils.g : triplet.getSecond(),
                                 this.rainbow.getValue() ? RainbowUtils.b : triplet.getThird()
                              );
                              this.drawBlockO(
                                 blockPos,
                                 this.rainbow.getValue() ? RainbowUtils.r : triplet.getFirst(),
                                 this.rainbow.getValue() ? RainbowUtils.g : triplet.getSecond(),
                                 this.rainbow.getValue() ? RainbowUtils.b : triplet.getThird()
                              );
                           }

                           XuluTessellator.release();
                        }
                     );
               }
            }
         }

         if (this.tracers.getValue()) {
            synchronized (this.posList) {
               this.posList
                  .forEach(
                     (blockPos, triplet) -> {
                        if (blockPos.getDistance((int)mc.player.posX, (int)mc.player.posY, (int)mc.player.posZ) <= this.renderDistance.getValue().floatValue()) {
                           drawLineToBlock(
                              blockPos,
                              this.rainbow.getValue() ? RainbowUtils.r : triplet.getFirst().intValue(),
                              this.rainbow.getValue() ? RainbowUtils.g : triplet.getSecond().intValue(),
                              this.rainbow.getValue() ? RainbowUtils.b : triplet.getThird().intValue(),
                              this.alpha.getValue().intValue()
                           );
                        }
                     }
                  );
            }
         }
      }
   }

   @EventTarget
   public void onRender(EventRenderBlock event) {
      if (BLOCKS.contains(event.getBlockState().getBlock())) {
         Vec3d vec3d = event.getBlockState().getOffset(event.getBlockAccess(), event.getBlockPos());
         double d0 = event.getBlockPos().getX() + vec3d.x;
         double d1 = event.getBlockPos().getY() + vec3d.y;
         double d2 = event.getBlockPos().getZ() + vec3d.z;
         BlockPos pos = new BlockPos(d0, d1, d2);
         synchronized (this.posList) {
            this.posList.put(pos, this.getColor(event.getBlockState().getBlock()));
         }
      }
   }

   private void drawBlock(BlockPos blockPos, int r, int g, int b) {
      Color color = new Color(r, g, b, this.alpha.getValue());
      IBlockState iBLOCKState3 = mc.world.getBlockState(blockPos);
      Vec3d interp3 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
      XuluTessellator.drawBox2(iBLOCKState3.getSelectedBoundingBox(mc.world, blockPos).offset(-interp3.x, -interp3.y, -interp3.z), color.getRGB(), 63);
   }

   private void drawBlockO(BlockPos blockPos, int r, int g, int b) {
      IBlockState iBLOCKState2 = mc.world.getBlockState(blockPos);
      Vec3d interp2 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
      XuluTessellator.drawBoundingBox(
         iBLOCKState2.getSelectedBoundingBox(mc.world, blockPos).offset(-interp2.x, -interp2.y, -interp2.z), 1.5F, r, g, b, this.alphaF.getValue()
      );
   }

   private Triplet<Integer, Integer, Integer> getColor(Block block) {
      if (block == Blocks.DIAMOND_ORE) {
         return new Triplet<>(0, 255, 255);
      } else if (block == Blocks.IRON_ORE) {
         return new Triplet<>(255, 226, 191);
      } else if (block == Blocks.GOLD_ORE) {
         return new Triplet<>(255, 216, 0);
      } else if (block == Blocks.COAL_ORE) {
         return new Triplet<>(35, 35, 35);
      } else if (block == Blocks.LAPIS_ORE) {
         return new Triplet<>(0, 50, 255);
      } else if (block == Blocks.PORTAL) {
         return new Triplet<>(170, 0, 255);
      } else if (block == Blocks.EMERALD_ORE) {
         return new Triplet<>(0, 255, 0);
      } else if (block == Blocks.REDSTONE_ORE) {
         return new Triplet<>(186, 0, 0);
      } else {
         return block == Blocks.END_PORTAL_FRAME
            ? new Triplet<>(255, 255, 150)
            : new Triplet<>(this.red.getValue(), this.green.getValue(), this.blue.getValue());
      }
   }

   public static void drawLineToBlock(BlockPos pos, float red, float green, float blue, float opacity) {
      Vec3d interp3 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
      drawLine(pos.x - interp3.x + 0.5, pos.y - interp3.y + 0.5, pos.z - interp3.z + 0.5, 0.0, red, green, blue, opacity);
   }

   public static void drawLine(double posx, double posy, double posz, double up, float red, float green, float blue, float opacity) {
      Vec3d eyes = new Vec3d(0.0, 0.0, 1.0)
         .rotatePitch(-((float)Math.toRadians(Minecraft.getMinecraft().player.rotationPitch)))
         .rotateYaw(-((float)Math.toRadians(Minecraft.getMinecraft().player.rotationYaw)));
      drawLineFromPosToPos(eyes.x, eyes.y + mc.player.getEyeHeight(), eyes.z, posx, posy, posz, up, red, green, blue, opacity);
   }

   public static void drawLineFromPosToPos(
      double posx, double posy, double posz, double posx2, double posy2, double posz2, double up, float red, float green, float blue, float opacity
   ) {
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(3042);
      GL11.glLineWidth(1.5F);
      GL11.glDisable(3553);
      GL11.glDisable(2929);
      GL11.glDepthMask(false);
      GL11.glColor4f(red, green, blue, opacity);
      GL11.glEnable(2848);
      GL11.glHint(3154, 4354);
      GlStateManager.disableLighting();
      GL11.glLoadIdentity();
      boolean bobbing = mc.gameSettings.viewBobbing;
      mc.gameSettings.viewBobbing = false;
      mc.entityRenderer.orientCamera(mc.getRenderPartialTicks());
      GL11.glBegin(1);
      GL11.glVertex3d(posx, posy, posz);
      GL11.glVertex3d(posx2, posy2, posz2);
      GL11.glEnd();
      GL11.glEnable(3553);
      GL11.glEnable(2929);
      GL11.glDepthMask(true);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
      GL11.glColor3d(1.0, 1.0, 1.0);
      GlStateManager.enableLighting();
      mc.gameSettings.viewBobbing = bobbing;
   }
}
