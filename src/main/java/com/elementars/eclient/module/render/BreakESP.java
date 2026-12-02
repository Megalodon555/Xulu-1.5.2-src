package com.elementars.eclient.module.render;

import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.MathUtil;
import com.elementars.eclient.util.XuluTessellator;
import com.elementars.eclient.config.Value;
import io.netty.util.internal.ConcurrentSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class BreakESP extends Module {
   private ArrayList<String> options;
   public ConcurrentSet<BlockPos> breaking = new ConcurrentSet();
   private ConcurrentSet<BlockPos> test = new ConcurrentSet();
   private Map<Integer, Integer> alphaMap = new HashMap<>();
   BlockPos pos;
   private final Value<String> mode = this.register(new Value<>("Mode", this, "Solid", new ArrayList<>(Arrays.asList("Solid", "Outline", "Full"))));
   private final Value<Boolean> ignoreSelf = this.register(new Value<>("Ignore Self", this, true));
   private final Value<Boolean> onlyObby = this.register(new Value<>("Only Obsidian", this, true));
   private final Value<Boolean> fade = this.register(new Value<>("Fade Progress", this, true));
   private final Value<Integer> red = this.register(new Value<>("Red", this, 255, 0, 255));
   private final Value<Integer> green = this.register(new Value<>("Green", this, 0, 0, 255));
   private final Value<Integer> blue = this.register(new Value<>("Blue", this, 0, 0, 255));
   private final Value<Integer> alpha = this.register(new Value<>("Alpha", this, 70, 0, 255));
   private final Value<Integer> alphaF = this.register(new Value<>("Full Alpha", this, 100, 0, 255));
   float inc;
   public static BreakESP INSTANCE;

   public BreakESP() {
      super("BreakESP", "Highlights blocks being broken", 0, Category.RENDER, true);
      this.alphaMap.put(0, 28);
      this.alphaMap.put(1, 56);
      this.alphaMap.put(2, 84);
      this.alphaMap.put(3, 112);
      this.alphaMap.put(4, 140);
      this.alphaMap.put(5, 168);
      this.alphaMap.put(6, 196);
      this.alphaMap.put(7, 224);
      this.alphaMap.put(8, 255);
      this.alphaMap.put(9, 255);
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      mc.renderGlobal
         .damagedBlocks
         .forEach(
            (integer, destroyBlockProgress) -> {
               if (destroyBlockProgress != null) {
                  if (!this.ignoreSelf.getValue() || mc.world.getEntityByID(integer) != mc.player) {
                     if (!this.onlyObby.getValue() || mc.world.getBlockState(destroyBlockProgress.getPosition()).getBlock() == Blocks.OBSIDIAN) {
                        int transparency = this.fade.getValue() ? this.alphaMap.get(destroyBlockProgress.getPartialBlockDamage()) : this.alpha.getValue();
                        if (this.mode.getValue().equalsIgnoreCase("Solid")) {
                           XuluTessellator.prepare(7);
                           XuluTessellator.drawBox(
                              destroyBlockProgress.getPosition(), this.red.getValue(), this.green.getValue(), this.blue.getValue(), transparency, 63
                           );
                           XuluTessellator.release();
                        } else if (this.mode.getValue().equalsIgnoreCase("Full")) {
                           IBlockState iBlockState3 = mc.world.getBlockState(destroyBlockProgress.getPosition());
                           Vec3d interp3 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
                           XuluTessellator.drawFullBox(
                              iBlockState3.getSelectedBoundingBox(mc.world, destroyBlockProgress.getPosition())
                                 .grow(0.002F)
                                 .offset(-interp3.x, -interp3.y, -interp3.z),
                              destroyBlockProgress.getPosition(),
                              1.5F,
                              this.red.getValue(),
                              this.green.getValue(),
                              this.blue.getValue(),
                              transparency,
                              this.alphaF.getValue()
                           );
                        } else if (this.mode.getValue().equalsIgnoreCase("Outline")) {
                           IBlockState iBlockState2 = mc.world.getBlockState(destroyBlockProgress.getPosition());
                           Vec3d interp2 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
                           XuluTessellator.drawBoundingBox(
                              iBlockState2.getSelectedBoundingBox(mc.world, destroyBlockProgress.getPosition())
                                 .grow(0.002F)
                                 .offset(-interp2.x, -interp2.y, -interp2.z),
                              1.5F,
                              this.red.getValue(),
                              this.green.getValue(),
                              this.blue.getValue(),
                              transparency
                           );
                        } else {
                           XuluTessellator.prepare(7);
                           XuluTessellator.drawBox(
                              destroyBlockProgress.getPosition(), this.red.getValue(), this.green.getValue(), this.blue.getValue(), transparency, 63
                           );
                           XuluTessellator.release();
                        }
                     }
                  }
               }
            }
         );
   }
}
