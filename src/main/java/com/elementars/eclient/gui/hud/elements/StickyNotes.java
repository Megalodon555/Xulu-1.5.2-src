package com.elementars.eclient.gui.hud.elements;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.module.core.Global;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.ListHelper;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.config.Value;

public class StickyNotes extends Element {
   private final Value<Boolean> rainbow = this.register(new Value<>("Rainbow", this, false));
   public static String saveText;
   public static String[] text = new String[]{"Put text here"};

   public StickyNotes() {
      super("StickyNotes");
   }

   @Override
   public void onRender() {
      this.width = fontRenderer.getStringWidth(ListHelper.longest(text)) + 2;
      this.height = (fontRenderer.FONT_HEIGHT + 1) * text.length + 1;
      int color = ColorUtil.getClickGUIColor().getRGB();
      if (this.rainbow.getValue()) {
         color = Xulu.rgb;
      }

      double yCount = this.y;

      for (String s : text) {
         String test = s.replaceAll("&", String.valueOf('§'));
         if (Xulu.CustomFont) {
            Xulu.cFontRenderer.drawStringWithShadow(test, this.x + 1.0, yCount + 1.0, ColorUtils.changeAlpha(color, Global.hudAlpha.getValue()));
         } else {
            fontRenderer.drawStringWithShadow(test, (float)this.x + 1.0F, (float)yCount + 1.0F, ColorUtils.changeAlpha(color, Global.hudAlpha.getValue()));
         }

         yCount += 10.0;
      }
   }

   public static void processText(String stringIn) {
      text = stringIn.split("@");
      saveText = stringIn;
   }

   @Override
   public void onMiddleClick() {
      TextNotes.initTextBox();
   }
}
