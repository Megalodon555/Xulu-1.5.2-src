package com.elementars.eclient.module.render;

import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.MathUtil;
import com.elementars.eclient.util.OutlineUtils;
import com.elementars.eclient.util.OutlineUtils2;
import com.elementars.eclient.util.Wrapper;
import com.elementars.eclient.util.XuluTessellator;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.entity.item.EntityMinecartHopper;
import net.minecraft.item.ItemShulkerBox;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.tileentity.TileEntityShulkerBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

public class StorageESP extends Module {
   private final Value<String> mode = this.register(new Value<>("Mode", this, "Solid", new ArrayList<>(Arrays.asList("Solid", "Full", "Outline", "Shader"))));
   private final Value<Boolean> all = this.register(new Value<>("All Tile Entities", this, false));
   private static Value<Boolean> future;
   private final Value<Float> width = this.register(new Value<>("Line Width", this, 1.0F, 1.0F, 10.0F));
   private final Value<Boolean> save = this.register(new Value<>("Save coords above threshold", this, false));
   private final Value<Integer> threshold = this.register(new Value<>("Threshold", this, 200, 1, 2000));
   Random random = new Random();
   private int delay;
   private int count;

   public StorageESP() {
      super("StorageESP", "Highlights storage blocks", 0, Category.RENDER, true);
      future = this.register(new Value<>("Future Colors", this, false));
      this.count = 1;
   }

   public static int getTileEntityColor(TileEntity tileEntity) {
      if (tileEntity instanceof TileEntityChest || tileEntity instanceof TileEntityDispenser) {
         return ColorUtils.Colors.ORANGE;
      } else if (tileEntity instanceof TileEntityShulkerBox) {
         return ColorUtils.toRGBA(255, 0, 95, 255);
      } else if (tileEntity instanceof TileEntityEnderChest) {
         return ColorUtils.Colors.PURPLE;
      } else if (tileEntity instanceof TileEntityFurnace) {
         return ColorUtils.Colors.GRAY;
      } else {
         return tileEntity instanceof TileEntityHopper ? ColorUtils.Colors.DARK_RED : -1;
      }
   }

   public static int getTileEntityColorF(TileEntity tileEntity) {
      if (tileEntity instanceof TileEntityChest) {
         return ColorUtils.toRGBA(200, 200, 101, 255);
      } else if (tileEntity instanceof TileEntityShulkerBox) {
         return ColorUtils.toRGBA(180, 21, 99, 255);
      } else if (tileEntity instanceof TileEntityEnderChest) {
         return ColorUtils.toRGBA(155, 0, 200, 255);
      } else if (tileEntity instanceof TileEntityFurnace) {
         return ColorUtils.Colors.GRAY;
      } else {
         return tileEntity instanceof TileEntityHopper ? ColorUtils.Colors.GRAY : -1;
      }
   }

   private int getEntityColor(Entity entity) {
      if (entity instanceof EntityMinecartChest) {
         return ColorUtils.Colors.ORANGE;
      } else if (entity instanceof EntityMinecartHopper) {
         return ColorUtils.Colors.DARK_RED;
      } else {
         return entity instanceof EntityItemFrame && ((EntityItemFrame)entity).getDisplayedItem().getItem() instanceof ItemShulkerBox
            ? ColorUtils.Colors.YELLOW
            : -1;
      }
   }

   @Override
   public String getHudInfo() {
      long chests = mc.world.loadedTileEntityList.stream().filter(tileEntity -> tileEntity instanceof TileEntityChest).count();
      if (this.save.getValue() && (int)chests >= this.threshold.getValue() && this.delay == 0) {
         Wrapper.getFileManager()
            .saveStorageESP(
               LocalDate.now().toString() + "-" + this.random.nextInt(9999) + " - " + this.count,
               (int)mc.player.posX + " " + (int)mc.player.posY + " " + (int)mc.player.posZ,
               String.valueOf(chests)
            );
         this.delay = 4000;
         this.count++;
      }

      return "Chests: " + chests;
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      if (this.delay > 0) {
         this.delay--;
      }

      ArrayList<StorageESP.Triplet<TileEntity, Integer, Integer>> a = new ArrayList<>();
      GlStateManager.pushMatrix();
      if (this.mode.getValue().equalsIgnoreCase("Shader")) {
         OutlineUtils.checkSetupFBO();
      }

      for (TileEntity tileEntity : Wrapper.getWorld().loadedTileEntityList) {
         BlockPos pos = tileEntity.getPos();
         int color;
         if (future.getValue()) {
            color = getTileEntityColorF(tileEntity);
         } else {
            color = getTileEntityColor(tileEntity);
         }

         int side = 63;
         if (tileEntity instanceof TileEntityChest) {
            TileEntityChest chest = (TileEntityChest)tileEntity;
            if (chest.adjacentChestZNeg != null) {
               side = ~(side & 4);
            }

            if (chest.adjacentChestXPos != null) {
               side = ~(side & 32);
            }

            if (chest.adjacentChestZPos != null) {
               side = ~(side & 8);
            }

            if (chest.adjacentChestXNeg != null) {
               side = ~(side & 16);
            }
         }

         if (color != -1) {
            a.add(new StorageESP.Triplet<>(tileEntity, color, side));
         }
      }

      for (StorageESP.Triplet<TileEntity, Integer, Integer> pair : a) {
         try {
            if (this.mode.getValue().equalsIgnoreCase("Solid")) {
               XuluTessellator.prepare(7);
               XuluTessellator.drawBox(pair.getFirst().getPos(), this.changeAlpha(pair.getSecond(), 100), pair.getThird());
               XuluTessellator.release();
            } else if (this.mode.getValue().equalsIgnoreCase("Outline")) {
               IBlockState iBlockState2 = mc.world.getBlockState(pair.getFirst().getPos());
               Vec3d interp2 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
               XuluTessellator.prepare(7);
               XuluTessellator.drawBoundingBox(
                  iBlockState2.getSelectedBoundingBox(mc.world, pair.getFirst().getPos()).grow(0.002F).offset(-interp2.x, -interp2.y, -interp2.z),
                  1.5F,
                  pair.getSecond()
               );
               XuluTessellator.release();
            } else if (this.mode.getValue().equalsIgnoreCase("Full")) {
               IBlockState iBlockState3 = mc.world.getBlockState(pair.getFirst().getPos());
               Vec3d interp3 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
               XuluTessellator.drawFullBox2(
                  iBlockState3.getSelectedBoundingBox(mc.world, pair.getFirst().getPos()).grow(0.002F).offset(-interp3.x, -interp3.y, -interp3.z),
                  pair.getFirst().getPos(),
                  1.5F,
                  this.changeAlpha(pair.getSecond(), 100)
               );
            } else if (!this.mode.getValue().equalsIgnoreCase("Shader")) {
               XuluTessellator.prepare(7);
               XuluTessellator.drawBox(pair.getFirst().getPos(), this.changeAlpha(pair.getSecond(), 100), pair.getThird());
               XuluTessellator.release();
            }
         } catch (Exception var9) {
            var9.printStackTrace();
         }
      }

      GlStateManager.popMatrix();
      GlStateManager.enableTexture2D();
   }

   int changeAlpha(int origColor, int userInputedAlpha) {
      origColor &= 16777215;
      return userInputedAlpha << 24 | origColor;
   }

   public static void renderNormal(float n) {
      RenderHelper.enableStandardItemLighting();

      for (TileEntity tileEntity : Wrapper.getMinecraft().world.loadedTileEntityList) {
         if (tileEntity instanceof TileEntityChest || tileEntity instanceof TileEntityEnderChest || tileEntity instanceof TileEntityShulkerBox) {
            GL11.glPushMatrix();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            TileEntityRendererDispatcher.instance
               .render(
                  tileEntity,
                  tileEntity.getPos().getX() - mc.renderManager.renderPosX,
                  tileEntity.getPos().getY() - mc.renderManager.renderPosY,
                  tileEntity.getPos().getZ() - mc.renderManager.renderPosZ,
                  n
               );
            GL11.glPopMatrix();
         }
      }
   }

   public static void renderColor(float n) {
      RenderHelper.enableStandardItemLighting();

      for (TileEntity tileEntity : Wrapper.getMinecraft().world.loadedTileEntityList) {
         if (tileEntity instanceof TileEntityChest
            || tileEntity instanceof TileEntityEnderChest
            || tileEntity instanceof TileEntityShulkerBox
            || tileEntity instanceof TileEntityFurnace
            || tileEntity instanceof TileEntityHopper) {
            if (future.getValue()) {
               OutlineUtils2.setColor(new Color(getTileEntityColorF(tileEntity)));
            } else {
               OutlineUtils2.setColor(new Color(getTileEntityColor(tileEntity)));
            }

            TileEntityRendererDispatcher.instance
               .render(
                  tileEntity,
                  tileEntity.getPos().getX() - mc.renderManager.renderPosX,
                  tileEntity.getPos().getY() - mc.renderManager.renderPosY,
                  tileEntity.getPos().getZ() - mc.renderManager.renderPosZ,
                  n
               );
         }
      }
   }

   public class Triplet<T, U, V> {
      private final T first;
      private final U second;
      private final V third;

      public Triplet(T first, U second, V third) {
         this.first = first;
         this.second = second;
         this.third = third;
      }

      public T getFirst() {
         return this.first;
      }

      public U getSecond() {
         return this.second;
      }

      public V getThird() {
         return this.third;
      }
   }
}
