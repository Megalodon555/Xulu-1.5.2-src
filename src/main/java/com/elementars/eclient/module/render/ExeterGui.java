package com.elementars.eclient.module.render;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.gui.exeter.ClickGui;
import com.elementars.eclient.config.Value;

public class ExeterGui extends Module {
   private final Value<Boolean> customFont = this.register(new Value<>("Custom Font", this, false));
   private final Value<Boolean> sound = this.register(new Value<>("Sound", this, true));
   private final Value<Boolean> rainbow = this.register(new Value<>("Rainbow", this, false));
   private final Value<Integer> rainbowspeed = this.register(new Value<>("Rainbow Speed", this, 20, 1, 50));

   public ExeterGui() {
      super("ExeterGui", "Exeter Gui", 0, Category.CORE, true);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      mc.displayGuiScreen(ClickGui.getClickGui());
      this.toggle();
   }

   public static boolean getCF() {
      return Xulu.MODULE_MANAGER.getModuleT(ExeterGui.class).customFont.getValue();
   }

   public static boolean getSound() {
      return Xulu.MODULE_MANAGER.getModuleT(ExeterGui.class).sound.getValue();
   }

   public static boolean getRainbow() {
      return Xulu.MODULE_MANAGER.getModuleT(ExeterGui.class).rainbow.getValue();
   }

   public static int getSpeed() {
      return Xulu.MODULE_MANAGER.getModuleT(ExeterGui.class).rainbowspeed.getValue();
   }
}
