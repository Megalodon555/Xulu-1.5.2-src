package com.elementars.eclient.gui.hud.elements;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.module.core.Global;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.PotionUtil;
import com.elementars.eclient.util.Wrapper;
import com.mojang.realmsclient.gui.ChatFormatting;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;

public class Potions extends Element {
   DecimalFormat df = new DecimalFormat("00");
   Value<Boolean> pc = this.register(new Value<>("Use Potion Color", this, true));
   Value<Integer> red = this.register(new Value<>("Red", this, 0, 0, 255));
   Value<Integer> green = this.register(new Value<>("Green", this, 0, 0, 255));
   Value<Integer> blue = this.register(new Value<>("Blue", this, 0, 0, 255));
   Value<Boolean> onlysw = this.register(new Value<>("Only Str & Weak", this, false));
   Value<String> align = this.register(new Value<>("Align", this, "Left", new ArrayList<>(Arrays.asList("Left", "Right"))));
   Value<String> order = this.register(new Value<>("Order", this, "Up", new ArrayList<>(Arrays.asList("Up", "Down"))));

   public Potions() {
      super("Potions");
   }

   @Override
   public void onEnable() {
      this.width = 50.0;
      this.height = 50.0;
   }

   @Override
   public void onRender() {
      float yCount = (float)this.y;
      float right = (float)this.x;
      if (mc.player != null) {
         List<String> potions = new ArrayList<>();
         if (this.order.getValue().equalsIgnoreCase("Down")) {
            yCount = (float)(yCount + (this.height - 10.0));
         }

         for (PotionEffect potionEffect : mc.player.getActivePotionEffects()) {
            if (!this.onlysw.getValue() || potionEffect.getPotion() == MobEffects.STRENGTH || potionEffect.getPotion() == MobEffects.WEAKNESS) {
               String text = PotionUtil.getPotionName(potionEffect.getPotion())
                  + " "
                  + (potionEffect.getAmplifier() + 1 != 1 ? potionEffect.getAmplifier() + 1 + " " : "")
                  + ChatFormatting.GRAY
                  + (this.getTime(potionEffect.getDuration() / 20).length() == 1 ? "0" : "")
                  + this.getTime(potionEffect.getDuration() / 20);
               int color = new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue()).getRGB();
               if (this.pc.getValue()) {
                  color = potionEffect.getPotion().getLiquidColor();
               }

               if (Xulu.CustomFont) {
                  Xulu.cFontRenderer
                     .drawStringWithShadow(
                        text,
                        (this.align.getValue().equalsIgnoreCase("Right") ? right - Xulu.cFontRenderer.getStringWidth(text) + this.getFrame().width : right)
                           + 1.0,
                        yCount + 1.0F,
                        ColorUtils.changeAlpha(color, Global.hudAlpha.getValue())
                     );
               } else {
                  Wrapper.getMinecraft()
                     .fontRenderer
                     .drawStringWithShadow(
                        text,
                        (float)(
                              this.align.getValue().equalsIgnoreCase("Right")
                                 ? right - Wrapper.getMinecraft().fontRenderer.getStringWidth(text) + this.getFrame().width
                                 : right
                           )
                           + 1.0F,
                        yCount + 1.0F,
                        ColorUtils.changeAlpha(color, Global.hudAlpha.getValue())
                     );
               }

               potions.add(text);
               yCount += this.order.getValue().equalsIgnoreCase("Up") ? 10 : -10;
            }
         }
      }
   }

   public String getTime(int duration) {
      int min;
      for (min = 0; duration > 59; min++) {
         duration -= 60;
      }

      return min + ":" + this.df.format(duration);
   }
}
