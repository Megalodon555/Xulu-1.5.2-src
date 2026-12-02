package com.elementars.eclient.gui.hud.elements;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.friend.Friends;
import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.module.core.Global;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.ListHelper;
import com.elementars.eclient.util.Wrapper;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.entity.player.EntityPlayer;

public class TheGoons extends Element {
   private final Value<Boolean> rainbow = this.register(new Value<>("Rainbow", this, false));
   private final Value<Integer> red = this.register(new Value<>("Friend Red", this, 255, 0, 255));
   private final Value<Integer> green = this.register(new Value<>("Friend Green", this, 255, 0, 255));
   private final Value<Integer> blue = this.register(new Value<>("Friend Blue", this, 255, 0, 255));

   public TheGoons() {
      super("TheGoons");
   }

   @Override
   public void onRender() {
      int color = ColorUtil.getClickGUIColor().getRGB();
      if (this.rainbow.getValue()) {
         color = Xulu.rgb;
      }

      List<String> friends = mc.world
         .playerEntities
         .stream()
         .filter(player -> Friends.isFriend(player.getName()))
         .<String>map(EntityPlayer::getName)
         .collect(Collectors.toList());
      friends.add("The Goons");
      this.width = fontRenderer.getStringWidth(ListHelper.longest(friends)) + 2;
      this.height = (fontRenderer.FONT_HEIGHT + 1) * friends.size() + 1;
      float yCount = (float)this.y;
      if (Xulu.CustomFont) {
         Xulu.cFontRenderer.drawStringWithShadow("The Goons", (float)this.x + 1.0F, yCount + 1.0F, ColorUtils.changeAlpha(color, Global.hudAlpha.getValue()));
      } else {
         float var10002 = (float)this.x + 1.0F;
         Wrapper.getMinecraft()
            .fontRenderer
            .drawStringWithShadow("The Goons", var10002, yCount + 1.0F, ColorUtils.changeAlpha(color, Global.hudAlpha.getValue()));
      }

      yCount += 10.0F;

      for (EntityPlayer entityPlayer : mc.world.playerEntities) {
         if (!entityPlayer.getName().equals(mc.player.getName()) && Friends.isFriend(entityPlayer.getName())) {
            if (Xulu.CustomFont) {
               Xulu.cFontRenderer
                  .drawStringWithShadow(
                     entityPlayer.getName(),
                     (float)this.x + 1.0F,
                     yCount + 1.0F,
                     new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), Global.hudAlpha.getValue()).getRGB()
                  );
            } else {
               Wrapper.getMinecraft()
                  .fontRenderer
                  .drawStringWithShadow(
                     entityPlayer.getName(),
                     (float)this.x + 1.0F,
                     yCount + 1.0F,
                     new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), Global.hudAlpha.getValue()).getRGB()
                  );
            }

            yCount += 10.0F;
         }
      }
   }
}
