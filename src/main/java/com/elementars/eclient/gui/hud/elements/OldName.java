package com.elementars.eclient.gui.hud.elements;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.module.core.Global;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.Wrapper;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.config.Value;

public class OldName extends Element {
   private final Value<Boolean> rainbow = this.register(new Value<>("Rainbow", this, false));

   public OldName() {
      super("OldName");
   }

   @Override
   public void onEnable() {
      this.width = fontRenderer.getStringWidth("Elementars.com") + 2;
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
         Xulu.cFontRenderer.drawStringWithShadow("Elementars.com", this.x + 1.0, this.y + 1.0, ColorUtils.changeAlpha(color, Global.hudAlpha.getValue()));
      } else {
         float var10002 = (float)this.x + 1.0F;
         Wrapper.getMinecraft()
            .fontRenderer
            .drawStringWithShadow("Elementars.com", var10002, (float)this.y + 1.0F, ColorUtils.changeAlpha(color, Global.hudAlpha.getValue()));
      }
   }
}
