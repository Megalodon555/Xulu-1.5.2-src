package com.elementars.eclient.module;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.command.Command;
import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.gui.hud.elements.FeatureList;
import com.elementars.eclient.util.Helper;
import com.elementars.eclient.config.Bind;
import com.elementars.eclient.config.Value;
import net.minecraft.client.settings.KeyBinding;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Module implements Helper {
   protected final Logger LOGGER = LogManager.getLogger("Xulu");
   private String name;
   private String desc;
   private String displayName;
   private Category category;
   private boolean toggled;
   private boolean drawn;
   public final Value<Bind> bind = this.register(new Value<>("Bind", this, new Bind(0)));
   public final Value<Module.Animation> inAnimation = new Value<>("In Animation", this, Module.Animation.NONE, Module.Animation.values());
   public KeyBinding keybind;
   public static Module instance;

   public Module(String name, String desc, int key, Category category, boolean drawn) {
      this.name = name;
      this.desc = desc;
      this.bind.getValue().setNum(key);
      this.category = category;
      this.toggled = false;
      this.drawn = drawn;
      this.setup();
      instance = this;
   }

   public void destroy() {
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void onEnableR() {
      Xulu.EVENT_MANAGER.register(this);
      this.onEnable();
   }

   public void onDisableR() {
      Xulu.EVENT_MANAGER.unregister(this);
      this.onDisable();
   }

   public void onToggle() {
   }

   public void toggle() {
      this.toggled = !this.toggled;
      this.onToggle();
      if (this.toggled) {
         if (FeatureList.animation.getValue()
            && (FeatureList.type.getValue().equalsIgnoreCase("Enable") || FeatureList.type.getValue().equalsIgnoreCase("Both"))) {
            this.inAnimation.setEnumValue("ENABLE");
         }

         this.onEnableR();
      } else {
         if (FeatureList.animation.getValue()
            && (FeatureList.type.getValue().equalsIgnoreCase("Disable") || FeatureList.type.getValue().equalsIgnoreCase("Both"))) {
            this.inAnimation.setEnumValue("DISABLE");
         }

         this.onDisableR();
      }
   }

   public void initToggle(boolean enabled) {
      this.toggled = enabled;
      this.onToggle();
      if (this.toggled) {
         this.onEnableR();
      } else {
         this.onDisableR();
      }
   }

   public void disable() {
      if (this.toggled) {
         this.toggle();
      }
   }

   public void setDrawn(boolean in) {
      this.drawn = in;
   }

   public boolean isDrawn() {
      return this.drawn;
   }

   public String getName() {
      return this.name;
   }

   public void setName(String name) {
      this.name = name;
   }

   public String getDesc() {
      return this.desc;
   }

   public int getKey() {
      return this.bind.getValue().getNum();
   }

   public void setKey(int key) {
      this.bind.getValue().setNum(key);
   }

   public Category getCategory() {
      return this.category;
   }

   public void setCategory(Category category) {
      this.category = category;
   }

   public boolean isToggled() {
      return this.toggled;
   }

   public boolean isToggledAnim() {
      return this.toggled || this.inAnimation.getValue() == Module.Animation.DISABLE;
   }

   public String getDisplayName() {
      return this.displayName == null ? this.name : this.displayName;
   }

   public void setDisplayName(String displayName) {
      this.displayName = displayName;
   }

   public void setup() {
   }

   public void onUpdate() {
   }

   public void onRender() {
   }

   public void onWorldRender(RenderEvent event) {
   }

   public String getHudInfo() {
      return null;
   }

   public <T> Value<T> register(Value<T> s) {
      Xulu.VALUE_MANAGER.register(s);
      return s;
   }

   public static Module getModule(Class<? extends Module> clazz) {
      return Xulu.MODULE_MANAGER.getModule(clazz);
   }

   public static <T extends Module> T getModuleT(Class<T> clazz) {
      return Xulu.MODULE_MANAGER.getModuleT(clazz);
   }

   protected void sendDebugMessage(String text) {
      Command.sendChatMessage("&b[" + this.name + "]:&r " + text);
   }

   protected void sendRawDebugMessage(String text) {
      Command.sendRawChatMessage("&b[" + this.name + "]:&r " + text);
   }

   public static enum Animation {
      NONE,
      ENABLE,
      DISABLE;
   }
}
