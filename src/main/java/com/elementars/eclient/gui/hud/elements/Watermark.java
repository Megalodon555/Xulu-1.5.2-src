package com.elementars.eclient.gui.hud.elements;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.module.core.Global;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.Wrapper;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.config.Value;

public class Watermark extends Element {
   private final Value<String> text = this.register(new Value<>("Mode", this, "Xulu", new String[]{"Xulu", "PK Client", "WideHack"}))
      .onChanged(onChangedValue -> this.width = fontRenderer.getStringWidth(onChangedValue.getNew() + " " + "v1.5.2") + 2);
   private final Value<Boolean> rainbow = this.register(new Value<>("Rainbow", this, false));

   public Watermark() {
      super("Watermark");
   }

   @Override
   public void onEnable() {
      this.width = fontRenderer.getStringWidth(this.text.getValue() + " " + "v1.5.2") + 2;
      this.height = fontRenderer.FONT_HEIGHT + 2;
      super.onEnable();
   }

   @Override
   public void onRender() {
      int color = ColorUtil.getClickGUIColor().getRGB();
      if (this.rainbow.getValue()) {
         color = Xulu.rgb;
      }

      if (Xulu.CustomFont) {
         Xulu.cFontRenderer
            .drawStringWithShadow(this.text.getValue() + " " + "v1.5.2", this.x + 1.0, this.y + 1.0, ColorUtils.changeAlpha(color, Global.hudAlpha.getValue()));
      } else {
         Wrapper.getMinecraft()
            .fontRenderer
            .drawStringWithShadow(
               this.text.getValue() + " " + "v1.5.2", (float)this.x + 1.0F, (float)this.y + 1.0F, ColorUtils.changeAlpha(color, Global.hudAlpha.getValue())
            );
      }
   }
}
