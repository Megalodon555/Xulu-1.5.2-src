package com.elementars.eclient.module.movement;

import com.elementars.eclient.event.Event;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.PlayerMoveEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.MovementUtils;
import com.elementars.eclient.config.Value;

public class Sprint extends Module {
   private final Value<String> mode = this.register(new Value<>("Mode", this, "Legit", new String[]{"Legit", "Rage"}));

   public Sprint() {
      super("Sprint", "Sprints", 0, Category.MOVEMENT, true);
   }

   @Override
   public void onUpdate() {
      try {
         if (this.mode.getValue().equalsIgnoreCase("Legit")
            && mc.gameSettings.keyBindForward.isKeyDown()
            && !mc.player.isSneaking()
            && !mc.player.isHandActive()
            && !mc.player.collidedHorizontally
            && mc.currentScreen == null
            && !(mc.player.getFoodStats().getFoodLevel() <= 6.0F)) {
            mc.player.setSprinting(true);
         }
      } catch (Exception var2) {
      }
   }

   @EventTarget
   public void onMove(PlayerMoveEvent event) {
      if (event.getEventState() == Event.State.PRE) {
         if ((
               mc.gameSettings.keyBindForward.isKeyDown()
                  || mc.gameSettings.keyBindBack.isKeyDown()
                  || mc.gameSettings.keyBindLeft.isKeyDown()
                  || mc.gameSettings.keyBindRight.isKeyDown()
            )
            && !mc.player.isSneaking()
            && !mc.player.collidedHorizontally
            && !(mc.player.getFoodStats().getFoodLevel() <= 6.0F)) {
            mc.player.setSprinting(true);
            double[] dir = MovementUtils.forward2((float) (Math.PI / 180.0));
            event.setX(dir[0] * 0.2F);
            event.setZ(dir[1] * 0.2F);
         }
      }
   }
}
