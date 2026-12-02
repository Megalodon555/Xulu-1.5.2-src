package com.elementars.eclient.module.render;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;

public class ViewmodelChanger extends Module {
   public final Value<ViewmodelChanger.HandMode> mode = this.register(
      new Value<>("Mode", this, ViewmodelChanger.HandMode.MAINHAND, ViewmodelChanger.HandMode.values())
   );
   public final Value<Boolean> pause = this.register(new Value<>("Pause On Eat", this, false));
   public final Value<Boolean> hand = this.register(new Value<>("Hand", this, true));
   public final Value<Boolean> item = this.register(new Value<>("Item", this, true));
   public final Value<Float> sizex = this.register(new Value<>("Size X", this, 1.0F, 0.0F, 2.0F));
   public final Value<Float> sizey = this.register(new Value<>("Size Y", this, 1.0F, 0.0F, 2.0F));
   public final Value<Float> sizez = this.register(new Value<>("Size Z", this, 1.0F, 0.0F, 2.0F));
   public final Value<Float> x = this.register(new Value<>("x", this, 1.0F, 0.0F, 1.0F));
   public final Value<Float> y = this.register(new Value<>("y", this, 1.0F, 0.0F, 1.0F));
   public final Value<Float> z = this.register(new Value<>("z", this, 1.0F, 0.0F, 1.0F));
   public final Value<Float> posX = this.register(new Value<>("X offset", this, 0.0F, -2.0F, 2.0F));
   public final Value<Float> posY = this.register(new Value<>("Y offset", this, 0.0F, -2.0F, 2.0F));
   public final Value<Float> posZ = this.register(new Value<>("Z offset", this, 0.0F, -2.0F, 2.0F));
   public final Value<Float> alpha = this.register(new Value<>("Alpha", this, 1.0F, 0.0F, 1.0F));

   public ViewmodelChanger() {
      super("ViewmodelChanger", "Tweaks the players hand", 0, Category.RENDER, true);
   }

   @Override
   public void onEnable() {
      EVENT_BUS.register(this);
   }

   @Override
   public void onDisable() {
      EVENT_BUS.unregister(this);
   }

   public static enum HandMode {
      MAINHAND,
      OFFHAND,
      BOTH;

      public boolean isOK(boolean isOffhand) {
         switch (this) {
            case MAINHAND:
               return !isOffhand;
            case OFFHAND:
               return isOffhand;
            case BOTH:
               return true;
            default:
               return false;
         }
      }
   }
}
