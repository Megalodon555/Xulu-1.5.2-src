package com.elementars.eclient.module.render;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.util.ArrayList;
import net.minecraftforge.client.event.EntityViewRenderEvent.FogColors;
import net.minecraftforge.client.event.EntityViewRenderEvent.FogDensity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class AntiFog extends Module {
   private ArrayList<String> options;
   private final Value<Boolean> rainbow = this.register(new Value<>("Rainbow", this, false));
   private final Value<Float> r = this.register(new Value<>("Red", this, 1.0F, 0.0F, 1.0F));
   private final Value<Float> g = this.register(new Value<>("Green", this, 1.0F, 0.0F, 1.0F));
   private final Value<Float> b = this.register(new Value<>("Blue", this, 1.0F, 0.0F, 1.0F));
   private final Value<Float> r1 = this.register(new Value<>("Nether Red", this, 1.0F, 0.0F, 1.0F));
   private final Value<Float> g1 = this.register(new Value<>("Nether Green", this, 1.0F, 0.0F, 1.0F));
   private final Value<Float> b1 = this.register(new Value<>("Nether Blue", this, 1.0F, 0.0F, 1.0F));
   private final Value<Float> r2 = this.register(new Value<>("End Red", this, 1.0F, 0.0F, 1.0F));
   private final Value<Float> g2 = this.register(new Value<>("End Green", this, 1.0F, 0.0F, 1.0F));
   private final Value<Float> b2 = this.register(new Value<>("End Blue", this, 1.0F, 0.0F, 1.0F));
   private final Value<Boolean> clear = this.register(new Value<>("Remove fog", this, true));
   private final Value<Boolean> color = this.register(new Value<>("Color fog", this, true));

   public AntiFog() {
      super("AntiFog", "Prevents fog", 0, Category.RENDER, true);
   }

   @Override
   public void onEnable() {
      MinecraftForge.EVENT_BUS.register(this);
   }

   @Override
   public void onDisable() {
      MinecraftForge.EVENT_BUS.unregister(this);
   }

   @SubscribeEvent
   public void onFogDensity(FogDensity event) {
      if (this.clear.getValue()) {
         event.setDensity(0.0F);
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onFogColor(FogColors event) {
      if (this.color.getValue()) {
         if (this.rainbow.getValue()) {
            event.setRed(new Color(Xulu.rgb).getRed() / 255.0F);
            event.setGreen(new Color(Xulu.rgb).getGreen() / 255.0F);
            event.setBlue(new Color(Xulu.rgb).getBlue() / 255.0F);
         } else if (mc.player.dimension == 0) {
            event.setRed(this.r.getValue());
            event.setGreen(this.g.getValue());
            event.setBlue(this.b.getValue());
         } else if (mc.player.dimension == -1) {
            event.setRed(this.r1.getValue());
            event.setGreen(this.g1.getValue());
            event.setBlue(this.b1.getValue());
         } else if (mc.player.dimension == 1) {
            event.setRed(this.r2.getValue());
            event.setGreen(this.g2.getValue());
            event.setBlue(this.b2.getValue());
         }
      }
   }
}
