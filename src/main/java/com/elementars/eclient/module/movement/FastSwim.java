package com.elementars.eclient.module.movement;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;

public class FastSwim extends Module {
   private Value<Boolean> up;
   private Value<Boolean> forward;
   private Value<Boolean> sprint;
   private Value<Boolean> only2b;
   private Value<Boolean> down;
   int divider = 5;

   public FastSwim() {
      super("FastSwim", "Allows The Player To Swim Faster Horizontally and Vertically", 0, Category.MOVEMENT, true);
   }

   @Override
   public void setup() {
      this.up = this.register(new Value<>("FastSwimUp", this, true));
      this.down = this.register(new Value<>("FastSwimDown", this, true));
      this.forward = this.register(new Value<>("FastSwimForward", this, true));
      this.sprint = this.register(new Value<>("AutoSprintInLiquid", this, true));
      this.only2b = this.register(new Value<>("Only2b", this, true));
   }

   @Override
   public void onUpdate() {
      if (this.only2b.getValue()
         && !mc.isSingleplayer()
         && mc.getCurrentServerData() != null
         && mc.getCurrentServerData().serverIP.equalsIgnoreCase("2b2t.org")) {
         if (this.sprint.getValue() && (mc.player.isInLava() || mc.player.isInWater())) {
            mc.player.setSprinting(true);
         }

         if ((mc.player.isInWater() || mc.player.isInLava()) && mc.gameSettings.keyBindJump.isKeyDown() && this.up.getValue()) {
            mc.player.motionY = 0.725 / this.divider;
         }

         if (mc.player.isInWater() || mc.player.isInLava()) {
            if ((!this.forward.getValue() || !mc.gameSettings.keyBindForward.isKeyDown())
               && !mc.gameSettings.keyBindLeft.isKeyDown()
               && !mc.gameSettings.keyBindRight.isKeyDown()
               && !mc.gameSettings.keyBindBack.isKeyDown()) {
               mc.player.jumpMovementFactor = 0.0F;
            } else {
               mc.player.jumpMovementFactor = 0.34F / this.divider;
            }
         }

         if (mc.player.isInWater() && this.down.getValue() && mc.gameSettings.keyBindSneak.isKeyDown()) {
            int divider2 = this.divider * -1;
            mc.player.motionY = 2.2 / divider2;
         }

         if (mc.player.isInLava() && this.down.getValue() && mc.gameSettings.keyBindSneak.isKeyDown()) {
            int divider2 = this.divider * -1;
            mc.player.motionY = 0.91 / divider2;
         }
      }

      if (!this.only2b.getValue()) {
         if (this.sprint.getValue() && (mc.player.isInLava() || mc.player.isInWater())) {
            mc.player.setSprinting(true);
         }

         if ((mc.player.isInWater() || mc.player.isInLava()) && mc.gameSettings.keyBindJump.isKeyDown() && this.up.getValue()) {
            mc.player.motionY = 0.725 / this.divider;
         }

         if (mc.player.isInWater() || mc.player.isInLava()) {
            if ((!this.forward.getValue() || !mc.gameSettings.keyBindForward.isKeyDown())
               && !mc.gameSettings.keyBindLeft.isKeyDown()
               && !mc.gameSettings.keyBindRight.isKeyDown()
               && !mc.gameSettings.keyBindBack.isKeyDown()) {
               mc.player.jumpMovementFactor = 0.0F;
            } else {
               mc.player.jumpMovementFactor = 0.34F / this.divider;
            }
         }

         if (mc.player.isInWater() && this.down.getValue() && mc.gameSettings.keyBindSneak.isKeyDown()) {
            int divider2 = this.divider * -1;
            mc.player.motionY = 2.2 / divider2;
         }

         if (mc.player.isInLava() && this.down.getValue() && mc.gameSettings.keyBindSneak.isKeyDown()) {
            int divider2 = this.divider * -1;
            mc.player.motionY = 0.91 / divider2;
         }
      }
   }
}
