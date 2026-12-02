package com.elementars.eclient.gui.hud.elements;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.command.Command;
import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.module.core.Global;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.Pair;
import com.elementars.eclient.util.Triplet;
import com.elementars.eclient.util.Wrapper;
import com.elementars.eclient.util.XuluTessellator;
import com.google.common.collect.Maps;
import com.mojang.realmsclient.gui.ChatFormatting;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;

public class FeatureList extends Element {
   private Value<Boolean> corner;
   public static Value<Boolean> animation;
   public static Value<String> type;
   private Value<Boolean> alphab;
   private Value<Boolean> box;
   private Value<String> boxMode;
   private Value<String> mode;
   private Value<String> order;
   private Value<String> rlist;
   private Value<Integer> rainbowspeed;
   private Value<Integer> rspeed;
   private Value<Integer> rsaturation;
   private Value<Integer> rlightness;
   private Value<String> prefix;
   private Value<String> suffix;
   private Value<String> categoryProfile;
   private FeatureList.Rainbow rainbow = new FeatureList.Rainbow();
   String comp;
   private Map<Module, Triplet<Double, Double, Pair<Double, Integer>>> animationMap = Maps.newHashMap();
   private List<Module> removal = new ArrayList<>();

   public FeatureList() {
      super("FeatureList");
      this.corner = this.register(new Value<>("List In Corner", this, false));
      animation = this.register(new Value<>("Animation", this, false));
      type = this.register(new Value<>("Type", this, "Both", new String[]{"Both", "Enable", "Disable"}));
      this.alphab = this.register(new Value<>("Alphabetical", this, false));
      this.box = this.register(new Value<>("Boxes", this, false));
      this.boxMode = this.register(new Value<>("Box Mode", this, "Tag", new String[]{"Black", "Tag", "Outline"}));
      this.prefix = this.register(new Value<>("Prefix", this, "None", new String[]{"None", ">", ")", "]", "}", ">(space)", "->", "-", "=", "<", "(", "[", "{"}));
      this.suffix = this.register(new Value<>("Suffix", this, "None", new String[]{"None", ">", ")", "]", "}", "(space)<", "<-", "-", "=", "<", "(", "[", "{"}));
      this.mode = this.register(new Value<>("Aligned", this, "Left", new ArrayList<>(Arrays.asList("Left", "Right"))));
      this.order = this.register(new Value<>("Ordering", this, "Up", new ArrayList<>(Arrays.asList("Up", "Down"))));
      this.rlist = this.register(new Value<>("Color Mode", this, "ClickGui", new String[]{"ClickGui", "Rainbow", "Category"}));
      this.categoryProfile = this.register(new Value<>("Category Mode", this, "Xulu", new String[]{"Xulu", "Impact", "DotGod"}));
      this.rainbowspeed = this.register(new Value<>("Rainbow Speed", this, 5, 1, 100));
      this.rspeed = this.register(new Value<>("Rainbow Size", this, 2, 0, 20));
      this.rsaturation = this.register(new Value<>("Rainbow Sat.", this, 255, 0, 255));
      this.rlightness = this.register(new Value<>("Rainbow Light.", this, 255, 0, 255));
   }

   @Override
   public void onEnable() {
      this.width = 80.0;
      this.height = 80.0;
   }

   private int betterCompare(Module mod, String stringIn) {
      int returnOut = 0;
      returnOut = mod.getName().compareTo(stringIn);
      this.comp = stringIn;
      return returnOut;
   }

   @Override
   public void onRender() {
      ScaledResolution s = new ScaledResolution(mc);
      double yCount = 3.0;
      double right = s.getScaledWidth() - 3 - this.getFrame().width;
      if (!this.corner.getValue()) {
         yCount = this.y + 1.0;
         right = this.x + 1.0;
      }

      this.rainbow.updateRainbow();
      if (Xulu.CustomFont) {
         List<Module> mods = Xulu.MODULE_MANAGER
            .getModules()
            .stream()
            .filter(Module::isToggledAnim)
            .filter(Module::isDrawn)
            .sorted(
               Comparator.comparing(
                  module -> Xulu.cFontRenderer
                        .getStringWidth(module.getName() + (module.getHudInfo() == null ? "" : Command.SECTIONSIGN() + "7 [" + module.getHudInfo() + "]"))
                     * -1
               )
            )
            .collect(Collectors.toList());
         if (this.alphab.getValue()) {
            String[] names = mods.stream().map(Module::getName).toArray(String[]::new);
            int count = mods.size();

            for (int i = 0; i < count; i++) {
               for (int j = i + 1; j < count; j++) {
                  if (names[i].compareTo(names[j]) > 0) {
                     String temp = names[i];
                     names[i] = names[j];
                     names[j] = temp;
                  }
               }
            }

            mods.clear();

            for (String modname : names) {
               try {
                  mods.add(Xulu.MODULE_MANAGER.getModuleByName(modname));
               } catch (Exception var26) {
               }
            }
         }

         boolean start = true;
         if (this.order.getValue().equalsIgnoreCase("Down")) {
            yCount += 69.0;
         }

         float hue = this.rainbow.hue;

         for (Module module : mods) {
            int rgb2 = Color.HSBtoRGB(hue, this.rsaturation.getValue().intValue() / 255.0F, this.rlightness.getValue().intValue() / 255.0F);
            String pre = this.rlist.getValue();
            switch (pre) {
               case "ClickGui":
                  rgb2 = ColorUtil.getClickGUIColor().getRGB();
                  break;
               case "Category":
                  rgb2 = this.getCategoryColor(module);
            }

            String display = this.prefix.getValue();
            switch (display) {
               case "None":
                  pre = "";
                  break;
               case ">(space)":
                  pre = "> ";
                  break;
               default:
                  pre = this.prefix.getValue();
            }

            display = this.suffix.getValue();
            String suf;
            switch (display) {
               case "None":
                  suf = "";
                  break;
               case "(space)<":
                  suf = " <";
                  break;
               default:
                  suf = this.suffix.getValue();
            }

            display = pre
               + module.getName()
               + (
                  module.getHudInfo() == null
                     ? ""
                     : Command.SECTIONSIGN() + "7 [" + Command.SECTIONSIGN() + "f" + module.getHudInfo() + Command.SECTIONSIGN() + "7]" + ChatFormatting.RESET
               )
               + suf;
            double right3 = this.mode.getValue().equalsIgnoreCase("Right")
               ? right - Xulu.cFontRenderer.getStringWidth(display) + this.getFrame().width - 3.0
               : right;
            double width = Xulu.cFontRenderer.getStringWidth(display);
            if (this.box.getValue()) {
               String speed = this.boxMode.getValue();
               switch (speed) {
                  case "Black":
                     Gui.drawRect((int)right3 - 1, (int)yCount - 1, (int)right3 + (int)width + 3, (int)yCount + (int)Xulu.cFontRenderer.getHeight(), 1427181841);
                     break;
                  case "Tag":
                     Gui.drawRect((int)right3 - 1, (int)yCount - 1, (int)right3 + (int)width + 3, (int)yCount + (int)Xulu.cFontRenderer.getHeight(), 1427181841);
                     Gui.drawRect((int)right3 - 1, (int)yCount - 1, (int)right3 + 1, (int)yCount + (int)Xulu.cFontRenderer.getHeight(), rgb2);
                     break;
                  case "Outline":
                     Gui.drawRect((int)right3 - 1, (int)yCount - 1, (int)right3 + (int)width + 3, (int)yCount + (int)Xulu.cFontRenderer.getHeight(), 1427181841);
                     XuluTessellator.drawRectOutline(
                        (int)right3 - 2,
                        (int)yCount - 1,
                        (int)right3 + (int)width + 4,
                        (int)yCount + (int)Xulu.cFontRenderer.getHeight(),
                        (int)right3 - 1,
                        (int)yCount - 1,
                        (int)right3 + (int)width + 3,
                        (int)yCount + (int)Xulu.cFontRenderer.getHeight(),
                        rgb2
                     );
                     if (mods.indexOf(module) == 0) {
                        XuluTessellator.drawRectOutline(
                           (int)right3 - 2,
                           (int)yCount - 2,
                           (int)right3 + (int)width + 4,
                           (int)yCount + (int)Xulu.cFontRenderer.getHeight(),
                           (int)right3 - 2,
                           (int)yCount - 1,
                           (int)right3 + (int)width + 4,
                           (int)yCount + (int)Xulu.cFontRenderer.getHeight(),
                           rgb2
                        );
                        if (mods.indexOf(module) + 1 < mods.size()) {
                           Module mod = mods.get(mods.indexOf(module) + 1);
                           String next = pre
                              + mod.getName()
                              + (
                                 mod.getHudInfo() == null
                                    ? ""
                                    : Command.SECTIONSIGN()
                                       + "7 ["
                                       + Command.SECTIONSIGN()
                                       + "f"
                                       + mod.getHudInfo()
                                       + Command.SECTIONSIGN()
                                       + "7]"
                                       + ChatFormatting.RESET
                              )
                              + suf;
                           double nextWidth = Xulu.cFontRenderer.getStringWidth(next);
                           XuluTessellator.drawRectOutline(
                              (int)right3 - 2,
                              (int)yCount - 1,
                              (int)right3 + (int)width - nextWidth - 1.0,
                              (int)yCount + (int)Xulu.cFontRenderer.getHeight() + 1,
                              (int)right3 - 2,
                              (int)yCount - 1,
                              (int)right3 + (int)width - nextWidth - 1.0,
                              (int)yCount + (int)Xulu.cFontRenderer.getHeight(),
                              rgb2
                           );
                        }
                     } else if (mods.indexOf(module) + 1 == mods.size()) {
                        XuluTessellator.drawRectOutline(
                           (int)right3 - 2,
                           (int)yCount - 1,
                           (int)right3 + (int)width + 4,
                           (int)yCount + (int)Xulu.cFontRenderer.getHeight() + 1,
                           (int)right3 - 2,
                           (int)yCount - 1,
                           (int)right3 + (int)width + 4,
                           (int)yCount + (int)Xulu.cFontRenderer.getHeight(),
                           rgb2
                        );
                     } else {
                        Module mod = mods.get(mods.indexOf(module) + 1);
                        String next = pre
                           + mod.getName()
                           + (
                              mod.getHudInfo() == null
                                 ? ""
                                 : Command.SECTIONSIGN()
                                    + "7 ["
                                    + Command.SECTIONSIGN()
                                    + "f"
                                    + mod.getHudInfo()
                                    + Command.SECTIONSIGN()
                                    + "7]"
                                    + ChatFormatting.RESET
                           )
                           + suf;
                        double nextWidth = Xulu.cFontRenderer.getStringWidth(next);
                        XuluTessellator.drawRectOutline(
                           (int)right3 - 2,
                           (int)yCount - 1,
                           (int)right3 + (int)width - nextWidth - 1.0,
                           (int)yCount + (int)Xulu.cFontRenderer.getHeight() + 1,
                           (int)right3 - 2,
                           (int)yCount - 1,
                           (int)right3 + (int)width - nextWidth - 1.0,
                           (int)yCount + (int)Xulu.cFontRenderer.getHeight(),
                           rgb2
                        );
                     }
               }

               start = false;
            }

            Xulu.cFontRenderer
               .drawStringWithShadow(
                  module.inAnimation.getValue() != Module.Animation.NONE ? "" : display,
                  right3 + 1.0,
                  yCount,
                  ColorUtils.changeAlpha(rgb2, Global.hudAlpha.getValue()),
                  true
               );
            if (!this.animationMap.containsKey(module)) {
               if (module.inAnimation.getValue() != Module.Animation.NONE) {
                  if (this.mode.getValue().equalsIgnoreCase("Right")) {
                     if (module.inAnimation.getValue() == Module.Animation.ENABLE) {
                        this.animationMap.put(module, new Triplet<>(right3 + width, yCount, new Pair<>(right3, rgb2)));
                     } else {
                        this.animationMap.put(module, new Triplet<>(right3, yCount, new Pair<>(right3 + width, rgb2)));
                     }
                  } else if (this.mode.getValue().equalsIgnoreCase("Left")) {
                     if (module.inAnimation.getValue() == Module.Animation.ENABLE) {
                        this.animationMap.put(module, new Triplet<>(right3 - width, yCount, new Pair<>(right3, rgb2)));
                     } else {
                        this.animationMap.put(module, new Triplet<>(right3, yCount, new Pair<>(right3 - width, rgb2)));
                     }
                  }
               }
            } else {
               this.animationMap.get(module).getThird().setValue(rgb2);
            }

            yCount += this.order.getValue().equalsIgnoreCase("Up") ? 10 : -10;
            double speed = this.rspeed.getValue().intValue();
            hue = (float)(hue + speed / 100.0);
         }

         for (Module m : this.animationMap.keySet()) {
            Triplet<Double, Double, Pair<Double, Integer>> triplet = this.animationMap.get(m);
            String display = this.prefix.getValue();
            String pre;
            switch (display) {
               case "None":
                  pre = "";
                  break;
               case ">(space)":
                  pre = "> ";
                  break;
               default:
                  pre = this.prefix.getValue();
            }

            display = this.suffix.getValue();
            String suf;
            switch (display) {
               case "None":
                  suf = "";
                  break;
               case "(space)<":
                  suf = " <";
                  break;
               default:
                  suf = this.suffix.getValue();
            }

            display = pre
               + m.getName()
               + (
                  m.getHudInfo() == null
                     ? ""
                     : Command.SECTIONSIGN() + "7 [" + Command.SECTIONSIGN() + "f" + m.getHudInfo() + Command.SECTIONSIGN() + "7]" + ChatFormatting.RESET
               )
               + suf;
            Xulu.cFontRenderer
               .drawStringWithShadow(
                  display, triplet.getFirst(), triplet.getSecond(), ColorUtils.changeAlpha(triplet.getThird().getValue(), Global.hudAlpha.getValue()), true
               );
            if (!triplet.getFirst().equals(triplet.getThird().getKey())) {
               if (triplet.getFirst() > triplet.getThird().getKey()) {
                  if (this.mode.getValue().equalsIgnoreCase("Left")) {
                     triplet.setFirst(triplet.getThird().getKey());
                  }

                  triplet.setFirst(triplet.getFirst() - 1.0);
               }

               if (triplet.getFirst() < triplet.getThird().getKey()) {
                  if (this.mode.getValue().equalsIgnoreCase("Right")) {
                     triplet.setFirst(triplet.getThird().getKey());
                  }

                  triplet.setFirst(triplet.getFirst() + 1.0);
               }
            } else {
               m.inAnimation.setEnumValue("NONE");
               this.removal.add(m);
            }
         }

         this.removal.forEach(module -> {
            if (module.inAnimation.getValue() == Module.Animation.NONE) {
               this.animationMap.remove(module);
            }
         });
         this.removal.clear();
      } else {
         List<Module> modsx = Xulu.MODULE_MANAGER
            .getModules()
            .stream()
            .filter(Module::isToggledAnim)
            .filter(Module::isDrawn)
            .sorted(
               Comparator.comparing(
                  module -> Wrapper.getMinecraft()
                        .fontRenderer
                        .getStringWidth(module.getName() + (module.getHudInfo() == null ? "" : Command.SECTIONSIGN() + "7 [" + module.getHudInfo() + "]"))
                     * -1
               )
            )
            .collect(Collectors.toList());
         if (this.alphab.getValue()) {
            String[] names = modsx.stream().map(Module::getName).collect(Collectors.toList()).toArray(new String[0]);
            int count = modsx.size();

            for (int i = 0; i < count; i++) {
               for (int jx = i + 1; jx < count; jx++) {
                  if (names[i].compareTo(names[jx]) > 0) {
                     String temp = names[i];
                     names[i] = names[jx];
                     names[jx] = temp;
                  }
               }
            }

            modsx.clear();

            for (String modname : names) {
               try {
                  modsx.add(Xulu.MODULE_MANAGER.getModuleByName(modname));
               } catch (Exception var25) {
               }
            }
         }

         float hue2 = this.rainbow.hue;
         if (this.order.getValue().equalsIgnoreCase("Down")) {
            yCount += 69.0;
         }

         for (Module module : modsx) {
            int rgb2 = Color.HSBtoRGB(hue2, this.rsaturation.getValue().intValue() / 255.0F, this.rlightness.getValue().intValue() / 255.0F);
            String pre = this.rlist.getValue();
            switch (pre) {
               case "ClickGui":
                  rgb2 = ColorUtil.getClickGUIColor().getRGB();
                  break;
               case "Category":
                  rgb2 = this.getCategoryColor(module);
            }

            String var67 = this.prefix.getValue();
            switch (var67) {
               case "None":
                  pre = "";
                  break;
               case ">(space)":
                  pre = "> ";
                  break;
               default:
                  pre = this.prefix.getValue();
            }

            var67 = this.suffix.getValue();
            String suf;
            switch (var67) {
               case "None":
                  suf = "";
                  break;
               case "(space)<":
                  suf = " <";
                  break;
               default:
                  suf = this.suffix.getValue();
            }

            boolean start = true;
            String display = pre
               + module.getName()
               + (
                  module.getHudInfo() == null
                     ? ""
                     : Command.SECTIONSIGN() + "7 [" + Command.SECTIONSIGN() + "f" + module.getHudInfo() + Command.SECTIONSIGN() + "7]" + ChatFormatting.RESET
               )
               + suf;
            double right3x = (int)(
               this.mode.getValue().equalsIgnoreCase("Right")
                  ? right - Wrapper.getMinecraft().fontRenderer.getStringWidth(display) + this.getFrame().width - 3.0
                  : right
            );
            double widthx = Wrapper.getMinecraft().fontRenderer.getStringWidth(display);
            if (this.box.getValue()) {
               String var91 = this.boxMode.getValue();
               switch (var91) {
                  case "Black":
                     Gui.drawRect(
                        (int)right3x + 2,
                        (int)yCount - 1,
                        (int)right3x + (int)widthx + 3,
                        (int)yCount + Wrapper.getMinecraft().fontRenderer.FONT_HEIGHT,
                        1427181841
                     );
                     break;
                  case "Tag":
                     Gui.drawRect(
                        (int)right3x - 2,
                        (int)yCount - 1,
                        (int)right3x + (int)widthx + 3,
                        (int)yCount + Wrapper.getMinecraft().fontRenderer.FONT_HEIGHT,
                        1427181841
                     );
                     Gui.drawRect((int)right3x - 2, (int)yCount - 1, (int)right3x + 1, (int)yCount + Wrapper.getMinecraft().fontRenderer.FONT_HEIGHT, rgb2);
                     break;
                  case "Outline":
                     Gui.drawRect(
                        (int)right3x + 2,
                        (int)yCount - 1,
                        (int)right3x + (int)widthx + 3,
                        (int)yCount + Wrapper.getMinecraft().fontRenderer.FONT_HEIGHT,
                        1427181841
                     );
                     XuluTessellator.drawRectOutline(
                        (int)right3x + 1,
                        (int)yCount - 1,
                        (int)right3x + (int)widthx + 4,
                        (int)yCount + Wrapper.getMinecraft().fontRenderer.FONT_HEIGHT,
                        (int)right3x + 2,
                        (int)yCount - 1,
                        (int)right3x + (int)widthx + 3,
                        (int)yCount + Wrapper.getMinecraft().fontRenderer.FONT_HEIGHT,
                        rgb2
                     );
                     if (modsx.indexOf(module) == 0) {
                        XuluTessellator.drawRectOutline(
                           (int)right3x + 1,
                           (int)yCount - 2,
                           (int)right3x + (int)widthx + 4,
                           (int)yCount + Wrapper.getMinecraft().fontRenderer.FONT_HEIGHT,
                           (int)right3x + 1,
                           (int)yCount - 1,
                           (int)right3x + (int)widthx + 4,
                           (int)yCount + Wrapper.getMinecraft().fontRenderer.FONT_HEIGHT,
                           rgb2
                        );
                        if (modsx.indexOf(module) + 1 < modsx.size()) {
                           Module mod = modsx.get(modsx.indexOf(module) + 1);
                           String next = pre
                              + mod.getName()
                              + (
                                 mod.getHudInfo() == null
                                    ? ""
                                    : Command.SECTIONSIGN()
                                       + "7 ["
                                       + Command.SECTIONSIGN()
                                       + "f"
                                       + mod.getHudInfo()
                                       + Command.SECTIONSIGN()
                                       + "7]"
                                       + ChatFormatting.RESET
                              )
                              + suf;
                           double nextWidth = Wrapper.getMinecraft().fontRenderer.getStringWidth(next);
                           XuluTessellator.drawRectOutline(
                              (int)right3x + 1,
                              (int)yCount - 1,
                              (int)right3x + (int)widthx - nextWidth + 2.0,
                              (int)yCount + Wrapper.getMinecraft().fontRenderer.FONT_HEIGHT + 1,
                              (int)right3x + 1,
                              (int)yCount - 1,
                              (int)right3x + (int)widthx - nextWidth + 2.0,
                              (int)yCount + Wrapper.getMinecraft().fontRenderer.FONT_HEIGHT,
                              rgb2
                           );
                        }
                     } else if (modsx.indexOf(module) + 1 == modsx.size()) {
                        XuluTessellator.drawRectOutline(
                           (int)right3x + 1,
                           (int)yCount - 1,
                           (int)right3x + (int)widthx + 4,
                           (int)yCount + Wrapper.getMinecraft().fontRenderer.FONT_HEIGHT + 1,
                           (int)right3x + 1,
                           (int)yCount - 1,
                           (int)right3x + (int)widthx + 4,
                           (int)yCount + Wrapper.getMinecraft().fontRenderer.FONT_HEIGHT,
                           rgb2
                        );
                     } else {
                        Module mod = modsx.get(modsx.indexOf(module) + 1);
                        String next = pre
                           + mod.getName()
                           + (
                              mod.getHudInfo() == null
                                 ? ""
                                 : Command.SECTIONSIGN()
                                    + "7 ["
                                    + Command.SECTIONSIGN()
                                    + "f"
                                    + mod.getHudInfo()
                                    + Command.SECTIONSIGN()
                                    + "7]"
                                    + ChatFormatting.RESET
                           )
                           + suf;
                        double nextWidth = Wrapper.getMinecraft().fontRenderer.getStringWidth(next);
                        XuluTessellator.drawRectOutline(
                           (int)right3x + 1,
                           (int)yCount - 1,
                           (int)right3x + (int)widthx - nextWidth + 2.0,
                           (int)yCount + Wrapper.getMinecraft().fontRenderer.FONT_HEIGHT + 1,
                           (int)right3x + 1,
                           (int)yCount - 1,
                           (int)right3x + (int)widthx - nextWidth + 2.0,
                           (int)yCount + Wrapper.getMinecraft().fontRenderer.FONT_HEIGHT,
                           rgb2
                        );
                     }
               }

               boolean var70 = false;
            }

            Wrapper.getMinecraft()
               .fontRenderer
               .drawStringWithShadow(
                  module.inAnimation.getValue() != Module.Animation.NONE ? "" : display,
                  (int)(
                     this.mode.getValue().equalsIgnoreCase("Right")
                        ? right - Wrapper.getMinecraft().fontRenderer.getStringWidth(display) + this.getFrame().width
                        : right
                  ),
                  (int)yCount,
                  ColorUtils.changeAlpha(rgb2, Global.hudAlpha.getValue())
               );
            if (!this.animationMap.containsKey(module)) {
               if (module.inAnimation.getValue() != Module.Animation.NONE) {
                  if (this.mode.getValue().equalsIgnoreCase("Right")) {
                     if (module.inAnimation.getValue() == Module.Animation.ENABLE) {
                        this.animationMap.put(module, new Triplet<>(right3x + widthx, yCount, new Pair<>(right3x, rgb2)));
                     } else {
                        this.animationMap.put(module, new Triplet<>(right3x, yCount, new Pair<>(right3x + widthx, rgb2)));
                     }
                  } else if (this.mode.getValue().equalsIgnoreCase("Left")) {
                     if (module.inAnimation.getValue() == Module.Animation.ENABLE) {
                        this.animationMap.put(module, new Triplet<>(right3x - widthx, yCount, new Pair<>(right3x, rgb2)));
                     } else {
                        this.animationMap.put(module, new Triplet<>(right3x, yCount, new Pair<>(right3x - widthx, rgb2)));
                     }
                  }
               }
            } else {
               this.animationMap.get(module).getThird().setValue(rgb2);
            }

            yCount += this.order.getValue().equalsIgnoreCase("Up") ? 10 : -10;
            double speed = this.rspeed.getValue().intValue();
            hue2 = (float)(hue2 + speed / 100.0);
         }

         for (Module m : this.animationMap.keySet()) {
            Triplet<Double, Double, Pair<Double, Integer>> triplet = this.animationMap.get(m);
            String displayx = this.prefix.getValue();
            String pre;
            switch (displayx) {
               case "None":
                  pre = "";
                  break;
               case ">(space)":
                  pre = "> ";
                  break;
               default:
                  pre = this.prefix.getValue();
            }

            displayx = this.suffix.getValue();
            String suf;
            switch (displayx) {
               case "None":
                  suf = "";
                  break;
               case "(space)<":
                  suf = " <";
                  break;
               default:
                  suf = this.suffix.getValue();
            }

            displayx = pre
               + m.getName()
               + (
                  m.getHudInfo() == null
                     ? ""
                     : Command.SECTIONSIGN() + "7 [" + Command.SECTIONSIGN() + "f" + m.getHudInfo() + Command.SECTIONSIGN() + "7]" + ChatFormatting.RESET
               )
               + suf;
            Wrapper.getMinecraft()
               .fontRenderer
               .drawStringWithShadow(
                  displayx,
                  triplet.getFirst().floatValue(),
                  triplet.getSecond().floatValue(),
                  ColorUtils.changeAlpha(triplet.getThird().getValue(), Global.hudAlpha.getValue())
               );
            if (!triplet.getFirst().equals(triplet.getThird().getKey())) {
               if (triplet.getFirst() > triplet.getThird().getKey()) {
                  if (this.mode.getValue().equalsIgnoreCase("Left")) {
                     triplet.setFirst(triplet.getThird().getKey());
                  }

                  triplet.setFirst(triplet.getFirst() - 1.0);
               }

               if (triplet.getFirst() < triplet.getThird().getKey()) {
                  if (this.mode.getValue().equalsIgnoreCase("Right")) {
                     triplet.setFirst(triplet.getThird().getKey());
                  }

                  triplet.setFirst(triplet.getFirst() + 1.0);
               }
            } else {
               m.inAnimation.setEnumValue("NONE");
               this.removal.add(m);
            }
         }

         this.removal.forEach(module -> {
            if (module.inAnimation.getValue() == Module.Animation.NONE) {
               this.animationMap.remove(module);
            }
         });
         this.removal.clear();
      }
   }

   public String getTitle(String in) {
      return Character.toUpperCase(in.toLowerCase().charAt(0)) + in.toLowerCase().substring(1);
   }

   private int getCategoryColor(Module m) {
      String var2 = this.categoryProfile.getValue();
      switch (var2) {
         case "Xulu":
            switch (m.getCategory()) {
               case CORE:
                  return new Color(0, 218, 242).getRGB();
               case COMBAT:
                  return new Color(222, 57, 11).getRGB();
               case MOVEMENT:
                  return new Color(189, 28, 173).getRGB();
               case PLAYER:
                  return new Color(83, 219, 41).getRGB();
               case RENDER:
                  return new Color(255, 242, 62).getRGB();
               case MISC:
                  return new Color(255, 143, 15).getRGB();
               case DUMMY:
                  return new Color(222, 57, 209).getRGB();
               case HUD:
                  return new Color(255, 0, 123).getRGB();
               case HIDDEN:
                  return -1;
            }
         case "Impact":
            switch (m.getCategory()) {
               case CORE:
                  return new Color(0, 218, 242).getRGB();
               case COMBAT:
                  return new Color(229, 30, 16).getRGB();
               case MOVEMENT:
                  return new Color(8, 116, 227).getRGB();
               case PLAYER:
                  return new Color(43, 203, 55).getRGB();
               case RENDER:
                  return new Color(227, 162, 50).getRGB();
               case MISC:
                  return new Color(97, 30, 212).getRGB();
               case DUMMY:
                  return new Color(241, 243, 90).getRGB();
               case HUD:
                  return new Color(255, 0, 123).getRGB();
               case HIDDEN:
                  return -1;
            }
         case "DotGod":
            switch (m.getCategory()) {
               case CORE:
                  return new Color(0, 218, 242).getRGB();
               case COMBAT:
                  return new Color(39, 181, 171).getRGB();
               case MOVEMENT:
                  return new Color(26, 84, 219).getRGB();
               case PLAYER:
                  return new Color(219, 184, 190).getRGB();
               case RENDER:
                  return new Color(169, 204, 83).getRGB();
               case MISC:
                  return new Color(215, 214, 216).getRGB();
               case DUMMY:
                  return new Color(222, 57, 209).getRGB();
               case HUD:
                  return new Color(255, 0, 123).getRGB();
               case HIDDEN:
                  return -1;
            }
         default:
            return -1;
      }
   }

   public class Rainbow {
      public int rgb;
      public int a;
      public int r;
      public int g;
      public int b;
      float hue = 0.01F;

      public void updateRainbow() {
         this.rgb = Color.HSBtoRGB(
            this.hue,
            Xulu.MODULE_MANAGER.getModuleT(FeatureList.class).rsaturation.getValue().intValue() / 255.0F,
            Xulu.MODULE_MANAGER.getModuleT(FeatureList.class).rlightness.getValue().intValue() / 255.0F
         );
         this.a = this.rgb >>> 24 & 0xFF;
         this.r = this.rgb >>> 16 & 0xFF;
         this.g = this.rgb >>> 8 & 0xFF;
         this.b = this.rgb & 0xFF;
         this.hue = this.hue + Xulu.MODULE_MANAGER.getModuleT(FeatureList.class).rainbowspeed.getValue().intValue() / 10000.0F;
         if (this.hue > 1.0F) {
            this.hue--;
         }
      }
   }
}
