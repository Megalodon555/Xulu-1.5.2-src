package com.elementars.eclient.gui.hud.elements;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.ColourHolder;
import com.elementars.eclient.config.Value;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.item.ItemStack;

public class Armor extends Element {
   private final Value<String> aligned = this.register(new Value<>("Aligned", this, "X-axis", new String[]{"X-axis", "Y-axis"})).onChanged(onChangedValue -> {
      String var2 = onChangedValue.getNew();
      switch (var2) {
         case "X-axis":
            this.height = 16.0;
            this.width = 79.0;
            break;
         case "Y-axis":
            this.height = 72.0;
            this.width = 16.0;
      }
   });
   private final Value<Boolean> progress = this.register(new Value<>("Durab. Bar", this, false));
   private final Value<Integer> w = this.register(new Value<>("Width", this, 0, 0, 100));
   private final Value<Integer> h = this.register(new Value<>("Height", this, 0, 0, 100));
   private final Value<Boolean> cf = this.register(new Value<>("Custom Font", this, false));
   private final Value<Boolean> damage = this.register(new Value<>("Damage", this, false));
   private final Value<Boolean> fixed = this.register(new Value<>("Fixed", this, false));
   private static RenderItem itemRender = Minecraft.getMinecraft().getRenderItem();

   public Armor() {
      super("Armor");
   }

   @Override
   public void onEnable() {
      String var1 = this.aligned.getValue();
      switch (var1) {
         case "X-axis":
            this.height = 16.0;
            this.width = 79.0;
            break;
         case "Y-axis":
            this.height = 72.0;
            this.width = 16.0;
      }
   }

   @Override
   public void onRender() {
      GlStateManager.enableTexture2D();
      ScaledResolution resolution = new ScaledResolution(mc);
      int i = resolution.getScaledWidth() / 2;
      int iteration = 0;
      int l = resolution.getScaledHeight() - 55 - (mc.player.isInWater() ? 10 : 0);

      for (ItemStack is : mc.player.inventory.armorInventory) {
         iteration++;
         int x_2 = 0;
         int y_2 = 0;
         String s = this.aligned.getValue();
         switch (s) {
            case "X-axis":
               x_2 = (int)this.x - 90 + (9 - iteration) * 20 + 2 - 12;
               y_2 = (int)this.y;
               if (this.fixed.getValue()) {
                  x_2 = i - 90 + (9 - iteration) * 20 + 2;
                  y_2 = l;
               }
               break;
            case "Y-axis":
               x_2 = (int)this.x;
               y_2 = (int)this.y - (iteration - 1) * 18 + 54;
               if (this.fixed.getValue()) {
                  x_2 = i;
                  y_2 = l - (iteration - 1) * 18 + 54;
               }
         }

         if (this.progress.getValue()) {
            s = this.aligned.getValue();
            switch (s) {
               case "X-axis":
                  Gui.drawRect(x_2 - 1, y_2 + 16, x_2 + 19, y_2 - 51 + 16, ColorUtils.changeAlpha(ColorUtils.Colors.BLACK, 60));
                  break;
               case "Y-axis":
                  Gui.drawRect(x_2, y_2, x_2 + 69, y_2 + 18, ColorUtils.changeAlpha(ColorUtils.Colors.BLACK, 60));
            }

            if (is.isEmpty()) {
               continue;
            }

            float percentBar = ((float)is.getMaxDamage() - is.getItemDamage()) / is.getMaxDamage();
            float red = 1.0F - percentBar;
            String redx = this.aligned.getValue();
            switch (redx) {
               case "X-axis":
                  Gui.drawRect(
                     x_2 - 1,
                     y_2 + 16,
                     x_2 + 19,
                     (int)(y_2 - percentBar * 51.0F) + 16,
                     ColorUtils.changeAlpha(ColourHolder.toHex((int)(red * 255.0F), (int)(percentBar * 255.0F), 0), 150)
                  );
                  break;
               case "Y-axis":
                  Gui.drawRect(
                     x_2,
                     y_2,
                     (int)(x_2 + percentBar * 69.0F),
                     y_2 + 18,
                     ColorUtils.changeAlpha(ColourHolder.toHex((int)(red * 255.0F), (int)(percentBar * 255.0F), 0), 150)
                  );
            }
         } else if (is.isEmpty()) {
            continue;
         }

         GlStateManager.enableDepth();
         itemRender.zLevel = 200.0F;
         itemRender.renderItemAndEffectIntoGUI(is, x_2, y_2);
         itemRender.renderItemOverlayIntoGUI(mc.fontRenderer, is, x_2, y_2, "");
         itemRender.zLevel = 0.0F;
         GlStateManager.enableTexture2D();
         GlStateManager.disableLighting();
         GlStateManager.disableDepth();
         s = is.getCount() > 1 ? is.getCount() + "" : "";
         mc.fontRenderer.drawStringWithShadow(s, x_2 + 19 - 2 - mc.fontRenderer.getStringWidth(s), (int)this.y + 9, 16777215);
         if (this.damage.getValue()) {
            float green = ((float)is.getMaxDamage() - is.getItemDamage()) / is.getMaxDamage();
            float red = 1.0F - green;
            int dmg = 100 - (int)(red * 100.0F);
            String var13 = this.aligned.getValue();
            switch (var13) {
               case "X-axis":
                  if (this.cf.getValue()) {
                     Xulu.cFontRenderer
                        .drawStringWithShadow(
                           dmg + "",
                           x_2 + 8 - Xulu.cFontRenderer.getStringWidth(dmg + "") / 2,
                           y_2 - 11,
                           ColourHolder.toHex((int)(red * 255.0F), (int)(green * 255.0F), 0)
                        );
                  } else {
                     fontRenderer.drawStringWithShadow(
                        dmg + "",
                        x_2 + 9 - fontRenderer.getStringWidth(dmg + "") / 2,
                        y_2 - 11,
                        ColourHolder.toHex((int)(red * 255.0F), (int)(green * 255.0F), 0)
                     );
                  }
                  break;
               case "Y-axis":
                  if (this.cf.getValue()) {
                     Xulu.cFontRenderer.drawStringWithShadow(dmg + "", x_2 + 18, y_2 + 5, ColourHolder.toHex((int)(red * 255.0F), (int)(green * 255.0F), 0));
                  } else {
                     fontRenderer.drawStringWithShadow(dmg + "", x_2 + 18, y_2 + 5, ColourHolder.toHex((int)(red * 255.0F), (int)(green * 255.0F), 0));
                  }
            }
         }
      }

      GlStateManager.enableDepth();
      GlStateManager.disableLighting();
   }
}
