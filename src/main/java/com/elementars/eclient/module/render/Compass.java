package com.elementars.eclient.module.render;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.config.Value;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.math.MathHelper;

public class Compass extends Module {
   public final Value<Boolean> axis = this.register(new Value<>("Axis", this, false));
   public final Value<Integer> scale = this.register(new Value<>("Scale", this, 3, 1, 10));
   public final Value<Float> position = this.register(new Value<>("Y Position", this, 8.0F, 0.0F, 10.0F));
   public final Value<Integer> xposition = this.register(new Value<>("X Position", this, 0, -500, 500));
   private static final double HALF_PI = Math.PI / 2;

   public Compass() {
      super("Compass", "Credit to fr1kin", 0, Category.RENDER, true);
   }

   @Override
   public void onRender() {
      GlStateManager.pushMatrix();
      double centerX = mc.displayWidth / 4 + this.xposition.getValue();
      double centerY = mc.displayHeight / 2 * (this.position.getValue() / 10.0F);

      for (Compass.Direction dir : Compass.Direction.values()) {
         double rad = getPosOnCompass(dir);
         mc.fontRenderer
            .drawStringWithShadow(
               this.axis.getValue() ? dir.getAlternate() : dir.name(),
               (float)(centerX + this.getX(rad)),
               (float)(centerY + this.getY(rad)),
               dir == Compass.Direction.N ? ColorUtils.Colors.RED : ColorUtils.Colors.WHITE
            );
      }

      GlStateManager.popMatrix();
   }

   private double getX(double rad) {
      return Math.sin(rad) * (this.scale.getValue() * 10);
   }

   private double getY(double rad) {
      double epicPitch = MathHelper.clamp(mc.player.rotationPitch + 30.0F, -90.0F, 90.0F);
      double pitchRadians = Math.toRadians(epicPitch);
      return Math.cos(rad) * Math.sin(pitchRadians) * (this.scale.getValue() * 10);
   }

   private static double getPosOnCompass(Compass.Direction dir) {
      double yaw = Math.toRadians(MathHelper.wrapDegrees(mc.player.rotationYaw));
      int index = dir.ordinal();
      return yaw + index * (Math.PI / 2);
   }

   private static enum Direction {
      N("-Z"),
      W("-X"),
      S("+Z"),
      E("+X");

      private String alternate;

      private Direction(String alternate) {
         this.alternate = alternate;
      }

      public String getAlternate() {
         return this.alternate;
      }
   }
}
