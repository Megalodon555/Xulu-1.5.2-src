package com.elementars.eclient.module.render;

import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.MathUtil;
import com.elementars.eclient.util.RainbowUtils;
import com.elementars.eclient.util.XuluTessellator;
import com.elementars.eclient.config.Value;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.RayTraceResult.Type;
import net.minecraft.world.GameType;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class BlockHighlight extends Module {
   private static BlockPos position;
   private final Value<String> mode = this.register(new Value<>("Mode", this, "Outline", new String[]{"Solid", "Outline", "Full"}));
   private final Value<Boolean> rainbow = this.register(new Value<>("Rainbow", this, false));
   private final Value<Integer> red = this.register(new Value<>("Red", this, 255, 0, 255));
   private final Value<Integer> green = this.register(new Value<>("Green", this, 255, 0, 255));
   private final Value<Integer> blue = this.register(new Value<>("Blue", this, 255, 0, 255));
   private final Value<Integer> alpha = this.register(new Value<>("Alpha", this, 255, 0, 255));
   private final Value<Integer> alphaF = this.register(new Value<>("Alpha Full", this, 255, 0, 255));
   private final Value<Float> width = this.register(new Value<>("Width", this, 1.0F, 1.0F, 10.0F));

   public BlockHighlight() {
      super("BlockHighlight", "Highlights block you're looking at", 0, Category.RENDER, true);
   }

   @Override
   public void onEnable() {
      MinecraftForge.EVENT_BUS.register(this);
   }

   @Override
   public void onDisable() {
      MinecraftForge.EVENT_BUS.unregister(this);
      position = null;
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      Minecraft mc = Minecraft.getMinecraft();
      RayTraceResult ray = mc.objectMouseOver;
      if (ray != null && ray.typeOfHit == Type.BLOCK) {
         BlockPos blockpos = ray.getBlockPos();
         IBlockState iblockstate = mc.world.getBlockState(blockpos);
         if (iblockstate.getMaterial() != Material.AIR && mc.world.getWorldBorder().contains(blockpos)) {
            Vec3d interp = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
            int r = this.red.getValue();
            int g = this.green.getValue();
            int b = this.blue.getValue();
            if (this.rainbow.getValue()) {
               r = RainbowUtils.r;
               g = RainbowUtils.g;
               b = RainbowUtils.b;
            }

            if (this.mode.getValue().equalsIgnoreCase("Solid")) {
               XuluTessellator.prepare(7);
               XuluTessellator.drawBox(blockpos, r, g, b, this.alpha.getValue(), 63);
               XuluTessellator.release();
            } else if (this.mode.getValue().equalsIgnoreCase("Outline")) {
               XuluTessellator.drawBoundingBox(
                  iblockstate.getSelectedBoundingBox(mc.world, blockpos).grow(0.002F).offset(-interp.x, -interp.y, -interp.z),
                  this.width.getValue(),
                  r,
                  g,
                  b,
                  this.alpha.getValue()
               );
            } else if (this.mode.getValue().equalsIgnoreCase("Full")) {
               XuluTessellator.drawFullBox(
                  iblockstate.getSelectedBoundingBox(mc.world, blockpos).grow(0.002F).offset(-interp.x, -interp.y, -interp.z),
                  blockpos,
                  this.width.getValue(),
                  r,
                  g,
                  b,
                  this.alpha.getValue(),
                  this.alphaF.getValue()
               );
            }
         }
      }
   }

   @SubscribeEvent
   public void onDrawBlockHighlight(DrawBlockHighlightEvent event) {
      if (mc.player != null
         && mc.world != null
         && (mc.playerController.getCurrentGameType().equals(GameType.SURVIVAL) || mc.playerController.getCurrentGameType().equals(GameType.CREATIVE))) {
         event.setCanceled(true);
      }
   }
}
