package com.elementars.eclient.gui.hud.elements;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.command.Command;
import com.elementars.eclient.friend.Friends;
import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.module.combat.PopCounter;
import com.elementars.eclient.module.core.Global;
import com.elementars.eclient.module.render.ExtraTab;
import com.elementars.eclient.util.ColorTextUtils;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.Wrapper;
import com.mojang.realmsclient.gui.ChatFormatting;
import com.elementars.eclient.config.Value;
import java.text.DecimalFormat;
import net.minecraft.entity.player.EntityPlayer;

public class TextRadar extends Element {
   private final Value<Boolean> pops = this.register(new Value<>("Pop Count", this, true));
   DecimalFormat decimalFormat = new DecimalFormat("#.#");

   public TextRadar() {
      super("TextRadar");
   }

   @Override
   public void onEnable() {
      this.width = 80.0;
      this.height = 80.0;
      super.onEnable();
   }

   @Override
   public void onRender() {
      float yCount = (float)this.y;

      for (EntityPlayer entityPlayer : mc.world.playerEntities) {
         if (!entityPlayer.getName().equals(mc.player.getName())) {
            if (Xulu.CustomFont) {
               Xulu.cFontRenderer
                  .drawStringWithShadow(
                     ChatFormatting.GRAY
                        + "- "
                        + (
                           Friends.isFriend(entityPlayer.getName())
                              ? Command.SECTIONSIGN() + ColorTextUtils.getColor(ExtraTab.INSTANCE.color.getValue()).substring(1) + entityPlayer.getName()
                              : entityPlayer.getName()
                        )
                        + " "
                        + ChatFormatting.RED
                        + this.decimalFormat.format(entityPlayer.getHealth())
                        + " "
                        + ChatFormatting.DARK_GREEN
                        + (int)mc.player.getDistance(entityPlayer)
                        + (
                           PopCounter.INSTANCE.popMap.containsKey(entityPlayer) && this.pops.getValue()
                              ? " " + ChatFormatting.DARK_RED + "-" + PopCounter.INSTANCE.popMap.get(entityPlayer)
                              : ""
                        ),
                     (float)this.x,
                     yCount,
                     ColorUtils.changeAlpha(ColorUtils.Colors.WHITE, Global.hudAlpha.getValue())
                  );
            } else {
               Wrapper.getMinecraft()
                  .fontRenderer
                  .drawStringWithShadow(
                     ChatFormatting.GRAY
                        + "- "
                        + (
                           Friends.isFriend(entityPlayer.getName())
                              ? Command.SECTIONSIGN() + ColorTextUtils.getColor(ExtraTab.INSTANCE.color.getValue()).substring(1) + entityPlayer.getName()
                              : entityPlayer.getName()
                        )
                        + " "
                        + ChatFormatting.RED
                        + this.decimalFormat.format(entityPlayer.getHealth())
                        + " "
                        + ChatFormatting.DARK_GREEN
                        + (int)mc.player.getDistance(entityPlayer)
                        + (
                           PopCounter.INSTANCE.popMap.containsKey(entityPlayer) && this.pops.getValue()
                              ? " " + ChatFormatting.DARK_RED + "-" + PopCounter.INSTANCE.popMap.get(entityPlayer)
                              : ""
                        ),
                     (float)this.x,
                     yCount,
                     ColorUtils.changeAlpha(ColorUtils.Colors.WHITE, Global.hudAlpha.getValue())
                  );
            }

            yCount += 10.0F;
         }
      }
   }
}
