package com.elementars.eclient.gui.hud.elements;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.command.Command;
import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.module.core.Global;
import com.elementars.eclient.util.ColorTextUtils;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.LagCompensator;
import com.elementars.eclient.util.PotionUtil;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.config.Value;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.MathHelper;

public class Info extends Element {
   private final Value<Boolean> rainbow = this.register(new Value<>("Rainbow", this, false));
   private final Value<Boolean> t24 = this.register(new Value<>("24hr time", this, false));
   private final Value<String> mode = this.register(new Value<>("Aligned", this, "Right", new String[]{"Right", "Left"}));
   private final Value<String> order = this.register(new Value<>("Ordering", this, "Down", new String[]{"Up", "Down"}));
   private final Value<String> color2 = this.register(new Value<>("2nd Color", this, "LightGray", ColorTextUtils.colors));
   private final Value<Boolean> FPS = this.register(new Value<>("Fps", this, true));
   private final Value<Boolean> PING = this.register(new Value<>("Ping", this, true));
   private final Value<Boolean> TPS = this.register(new Value<>("Tps", this, true));
   private final Value<Boolean> SPEED = this.register(new Value<>("Speed", this, true));
   private final Value<Boolean> TIME = this.register(new Value<>("Time", this, true));
   private final Value<Boolean> DURABILITY = this.register(new Value<>("Durability", this, true));
   private final Value<Boolean> SERVER_IP = this.register(new Value<>("Server IP", this, true));
   private final Value<Boolean> POTIONS = this.register(new Value<>("Potions", this, true));
   private final Value<Boolean> ALPHABETICAL = this.register(new Value<>("ABC Potions", this, false));
   DecimalFormat df = new DecimalFormat("#.#");
   DecimalFormat df2 = new DecimalFormat("#.###");

   public Info() {
      super("Info");
   }

   public static double coordsDiff(char s) {
      switch (s) {
         case 'x':
            return mc.player.posX - mc.player.prevPosX;
         case 'z':
            return mc.player.posZ - mc.player.prevPosZ;
         default:
            return 0.0;
      }
   }

   public boolean isToolArmor(Item i) {
      return i instanceof ItemArmor
         || i == Items.DIAMOND_SWORD
         || i == Items.DIAMOND_PICKAXE
         || i == Items.DIAMOND_AXE
         || i == Items.DIAMOND_SHOVEL
         || i == Items.DIAMOND_HOE
         || i == Items.IRON_SWORD
         || i == Items.IRON_PICKAXE
         || i == Items.IRON_AXE
         || i == Items.IRON_SHOVEL
         || i == Items.IRON_HOE
         || i == Items.GOLDEN_SWORD
         || i == Items.GOLDEN_PICKAXE
         || i == Items.GOLDEN_AXE
         || i == Items.GOLDEN_SHOVEL
         || i == Items.GOLDEN_HOE
         || i == Items.STONE_SWORD
         || i == Items.STONE_PICKAXE
         || i == Items.STONE_AXE
         || i == Items.STONE_SHOVEL
         || i == Items.STONE_HOE
         || i == Items.WOODEN_SWORD
         || i == Items.WOODEN_PICKAXE
         || i == Items.WOODEN_AXE
         || i == Items.WOODEN_SHOVEL
         || i == Items.WOODEN_HOE;
   }

   @Override
   public void onRender() {
      float yCount = (float)this.y;
      int color = ColorUtil.getClickGUIColor().getRGB();
      if (this.rainbow.getValue()) {
         color = Xulu.rgb;
      }

      float currentTps = mc.timer.tickLength / 1000.0F;
      ItemStack itemStack = mc.player.getHeldItemMainhand();
      List<String> infolist = new ArrayList<>();
      Map<String, PotionEffect> potionMap = new HashMap<>();
      List<String> potionList = new ArrayList<>();
      if (this.FPS.getValue()) {
         infolist.add("FPS: " + Command.SECTIONSIGN() + ColorTextUtils.getColor(this.color2.getValue()).substring(1) + Minecraft.getDebugFPS());
      }

      if (this.PING.getValue()) {
         infolist.add(
            "Ping: "
               + Command.SECTIONSIGN()
               + ColorTextUtils.getColor(this.color2.getValue()).substring(1)
               + (
                  mc.getConnection() != null && mc.player != null && mc.getConnection().getPlayerInfo(mc.player.entityUniqueID) != null
                     ? mc.getConnection().getPlayerInfo(mc.player.entityUniqueID).getResponseTime()
                     : "-1"
               )
               + "ms"
         );
      }

      if (this.TPS.getValue()) {
         infolist.add(
            "TPS: "
               + Command.SECTIONSIGN()
               + ColorTextUtils.getColor(this.color2.getValue()).substring(1)
               + this.df2.format(LagCompensator.INSTANCE.getTickRate())
         );
      }

      if (this.SPEED.getValue()) {
         infolist.add(
            "Speed: "
               + Command.SECTIONSIGN()
               + ColorTextUtils.getColor(this.color2.getValue()).substring(1)
               + this.df.format(MathHelper.sqrt(Math.pow(coordsDiff('x'), 2.0) + Math.pow(coordsDiff('z'), 2.0)) / currentTps * 3.6)
               + " hm/h"
         );
      }

      if (this.TIME.getValue()) {
         infolist.add(
            "Time: "
               + Command.SECTIONSIGN()
               + ColorTextUtils.getColor(this.color2.getValue()).substring(1)
               + (this.t24.getValue() ? new SimpleDateFormat("k:mm").format(new Date()) : new SimpleDateFormat("h:mm a").format(new Date()))
         );
      }

      if (this.DURABILITY.getValue() && this.isToolArmor(itemStack.getItem())) {
         infolist.add(
            "Durability: "
               + Command.SECTIONSIGN()
               + ColorTextUtils.getColor(this.color2.getValue()).substring(1)
               + (itemStack.getMaxDamage() - itemStack.getItemDamage())
         );
      }

      if (this.SERVER_IP.getValue()) {
         infolist.add(
            "Server IP: "
               + Command.SECTIONSIGN()
               + ColorTextUtils.getColor(this.color2.getValue()).substring(1)
               + (mc.getCurrentServerData() == null ? "None" : mc.getCurrentServerData().serverIP)
         );
      }

      if (this.POTIONS.getValue()) {
         for (PotionEffect potionEffect : mc.player.getActivePotionEffects()) {
            String text = PotionUtil.getPotionName(potionEffect.getPotion())
               + " "
               + (potionEffect.getAmplifier() + 1 != 1 ? potionEffect.getAmplifier() + 1 + " " : "")
               + Command.SECTIONSIGN()
               + ColorTextUtils.getColor(this.color2.getValue()).substring(1)
               + (this.getTime(potionEffect.getDuration() / 20).length() == 1 ? "0" : "")
               + this.getTime(potionEffect.getDuration() / 20);
            potionMap.put(text, potionEffect);
         }

         if (Xulu.CustomFont) {
            potionList = potionMap.keySet().stream().sorted(Comparator.comparing(sx -> Xulu.cFontRenderer.getStringWidth(sx))).collect(Collectors.toList());
         } else {
            potionList = potionMap.keySet().stream().sorted(Comparator.comparing(fontRenderer::getStringWidth)).collect(Collectors.toList());
         }

         if (this.ALPHABETICAL.getValue()) {
            String[] names = potionList.toArray(new String[0]);
            int count = potionList.size();

            for (int i = 0; i < count; i++) {
               for (int j = i + 1; j < count; j++) {
                  if (names[i].compareTo(names[j]) > 0) {
                     String temp = names[i];
                     names[i] = names[j];
                     names[j] = temp;
                  }
               }
            }

            potionList.clear();

            for (String modname : names) {
               try {
                  potionList.add(modname);
               } catch (Exception var16) {
               }
            }

            if (this.order.getValue().equalsIgnoreCase("Down")) {
               Collections.reverse(potionList);
            }
         }
      }

      this.width = 50.0;
      this.height = 50.0;
      if (Xulu.CustomFont) {
         infolist.sort(Comparator.comparing(sx -> Xulu.cFontRenderer.getStringWidth(sx)));
         Collections.reverse(infolist);
         if (this.order.getValue().equalsIgnoreCase("Down")) {
            yCount += 39.0F;
         }

         for (String s : potionList) {
            Xulu.cFontRenderer
               .drawStringWithShadow(
                  s,
                  this.x
                     - (this.mode.getValue().equalsIgnoreCase("Right") ? 0 : Xulu.cFontRenderer.getStringWidth(s))
                     + (this.mode.getValue().equalsIgnoreCase("Right") ? 1.0 : this.getFrame().width - 2.0),
                  yCount + 1.0F,
                  ColorUtils.changeAlpha(potionMap.get(s).getPotion().getLiquidColor(), Global.hudAlpha.getValue())
               );
            yCount += this.order.getValue().equalsIgnoreCase("Up") ? 10 : -10;
         }

         for (String s : infolist) {
            Xulu.cFontRenderer
               .drawStringWithShadow(
                  s,
                  this.x
                     - (this.mode.getValue().equalsIgnoreCase("Right") ? 0 : Xulu.cFontRenderer.getStringWidth(s))
                     + (this.mode.getValue().equalsIgnoreCase("Right") ? 1.0 : this.getFrame().width - 2.0),
                  yCount + 1.0F,
                  ColorUtils.changeAlpha(color, Global.hudAlpha.getValue())
               );
            yCount += this.order.getValue().equalsIgnoreCase("Up") ? 10 : -10;
         }
      } else {
         infolist.sort(Comparator.comparing(fontRenderer::getStringWidth));
         Collections.reverse(infolist);
         if (this.order.getValue().equalsIgnoreCase("Down")) {
            yCount += 39.0F;
         }

         for (String s : potionList) {
            fontRenderer.drawStringWithShadow(
               s,
               (float)this.x
                  - (this.mode.getValue().equalsIgnoreCase("Right") ? 0 : fontRenderer.getStringWidth(s))
                  + (float)(this.mode.getValue().equalsIgnoreCase("Right") ? 1.0 : this.getFrame().width - 2.0),
               yCount + 1.0F,
               ColorUtils.changeAlpha(potionMap.get(s).getPotion().getLiquidColor(), Global.hudAlpha.getValue())
            );
            yCount += this.order.getValue().equalsIgnoreCase("Up") ? 10 : -10;
         }

         for (String s : infolist) {
            fontRenderer.drawStringWithShadow(
               s,
               (float)this.x
                  - (this.mode.getValue().equalsIgnoreCase("Right") ? 0 : fontRenderer.getStringWidth(s))
                  + (float)(this.mode.getValue().equalsIgnoreCase("Right") ? 1.0 : this.getFrame().width - 2.0),
               yCount + 1.0F,
               ColorUtils.changeAlpha(color, Global.hudAlpha.getValue())
            );
            yCount += this.order.getValue().equalsIgnoreCase("Up") ? 10 : -10;
         }
      }
   }

   public String getTime(int duration) {
      int min;
      for (min = 0; duration > 59; min++) {
         duration -= 60;
      }

      return min + ":" + (this.df.format(duration).length() == 1 ? "0" + this.df.format(duration) : this.df.format(duration));
   }
}
