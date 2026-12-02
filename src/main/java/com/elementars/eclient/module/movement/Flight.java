package com.elementars.eclient.module.movement;

import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.MotionEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.MathUtil;
import com.elementars.eclient.config.Value;

public class Flight extends Module {
   private Double flyHeight;
   private Value<Float> speed = this.register(new Value<>("Speed", this, 10.0F, 0.0F, 20.0F));
   private Value<Float> vSpeed = this.register(new Value<>("V Speed", this, 3.0F, 0.0F, 20.0F));
   private Value<Boolean> glide = this.register(new Value<>("Glide", this, true));
   private Value<Float> glideSpeed = this.register(new Value<>("GlideSpeed", this, 0.25F, 0.0F, 5.0F));

   public Flight() {
      super("Flight", "Get off the ground!", 0, Category.MOVEMENT, true);
   }

   @EventTarget
   public void onWalkingUpdate(MotionEvent event) {
      double[] dir = MathUtil.directionSpeed(this.speed.getValue().floatValue());
      if (ElytraFly.mc.player.isElytraFlying()) {
         if (this.flyHeight == null) {
            this.flyHeight = ElytraFly.mc.player.posY;
         }

         if (this.glide.getValue()) {
            this.flyHeight = this.flyHeight - this.glideSpeed.getValue().floatValue();
         }

         double posX = 0.0;
         double posZ = 0.0;
         if (ElytraFly.mc.player.movementInput.moveStrafe != 0.0F || ElytraFly.mc.player.movementInput.moveForward != 0.0F) {
            posX = dir[0];
            posZ = dir[1];
         }

         if (ElytraFly.mc.gameSettings.keyBindJump.isKeyDown()) {
            this.flyHeight = ElytraFly.mc.player.posY + this.vSpeed.getValue().floatValue();
         }

         if (ElytraFly.mc.gameSettings.keyBindSneak.isKeyDown()) {
            this.flyHeight = ElytraFly.mc.player.posY - this.vSpeed.getValue().floatValue();
         }

         ElytraFly.mc.player.setPosition(ElytraFly.mc.player.posX + posX, this.flyHeight, ElytraFly.mc.player.posZ + posZ);
         ElytraFly.mc.player.setVelocity(0.0, 0.0, 0.0);
      }

      this.flyHeight = null;
   }
}
