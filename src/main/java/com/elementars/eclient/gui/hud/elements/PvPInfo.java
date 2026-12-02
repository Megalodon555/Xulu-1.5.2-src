package com.elementars.eclient.gui.hud.elements;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.module.core.Global;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.ListHelper;
import com.mojang.realmsclient.gui.ChatFormatting;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.config.Value;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class PvPInfo extends Element {
   private final Value<Boolean> rainbow = this.register(new Value<>("Rainbow", this, false));
   public static boolean attack = false;
   public static boolean place = false;
   public static boolean surround = false;
   private Vec3d[] offset = new Vec3d[]{
      new Vec3d(1.0, 0.0, 0.0), new Vec3d(0.0, 0.0, 1.0), new Vec3d(-1.0, 0.0, 0.0), new Vec3d(0.0, 0.0, -1.0), new Vec3d(0.0, -1.0, 0.0)
   };

   public PvPInfo() {
      super("PvPInfo");
   }

   public void checkSurround() {
      if (mc.player != null && mc.world != null) {
         boolean isSafe = true;

         for (Vec3d pos : this.offset) {
            if (mc.world.getBlockState(new BlockPos(mc.player.getPositionVector()).add(pos.x, pos.y, pos.z)).getBlock() != Blocks.OBSIDIAN
               && mc.world.getBlockState(new BlockPos(mc.player.getPositionVector()).add(pos.x, pos.y, pos.z)).getBlock() != Blocks.BEDROCK) {
               isSafe = false;
            }
         }

         surround = isSafe;
      }
   }

   @Override
   public void onRender() {
      this.checkSurround();
      float yCount = (float)this.y;
      int color = ColorUtil.getClickGUIColor().getRGB();
      int totems = mc.player
         .inventory
         .mainInventory
         .stream()
         .filter(itemStack -> itemStack.getItem() == Items.TOTEM_OF_UNDYING)
         .mapToInt(ItemStack::getCount)
         .sum();
      if (mc.player.getHeldItemOffhand().getItem() == Items.TOTEM_OF_UNDYING) {
         totems++;
      }

      String[] pvpinfo = new String[]{
         "ATT: " + this.getFromBoolean(attack),
         "PLC: " + this.getFromBoolean(place),
         "FOB: " + this.getFromBoolean(surround),
         "PING: "
            + this.getPing(
               mc.getConnection() != null && mc.player != null && mc.getConnection().getPlayerInfo(mc.player.entityUniqueID) != null
                  ? mc.getConnection().getPlayerInfo(mc.player.entityUniqueID).getResponseTime()
                  : -1
            ),
         "TOTEMS: " + this.getTotems(totems),
         "AT: " + this.getAutoTrap(),
         "SU: " + this.getSurround(),
         "CA: " + this.getCaura()
      };
      this.width = fontRenderer.getStringWidth(ListHelper.longest(pvpinfo)) + 2;
      this.height = (fontRenderer.FONT_HEIGHT + 1) * pvpinfo.length + 1;
      if (this.rainbow.getValue()) {
         color = Xulu.rgb;
      }

      if (Xulu.CustomFont) {
         for (String s : pvpinfo) {
            Xulu.cFontRenderer.drawStringWithShadow(s, this.x + 1.0, yCount + 1.0F, ColorUtils.changeAlpha(color, Global.hudAlpha.getValue()));
            yCount += 10.0F;
         }
      } else {
         for (String s : pvpinfo) {
            fontRenderer.drawStringWithShadow(s, (float)this.x + 1.0F, yCount + 1.0F, ColorUtils.changeAlpha(color, Global.hudAlpha.getValue()));
            yCount += 10.0F;
         }
      }
   }

   private String getTotems(int totems) {
      return totems > 0 ? "" + ChatFormatting.GREEN + totems : "" + ChatFormatting.RED + totems;
   }

   private String getPing(long ping) {
      return ping > 100L ? "" + ChatFormatting.RED + ping : "" + ChatFormatting.GREEN + ping;
   }

   private String getAutoTrap() {
      if (Xulu.MODULE_MANAGER.getModuleByName("AutoTrap") != null) {
         return Xulu.MODULE_MANAGER.getModuleByName("AutoTrap").isToggled() ? ChatFormatting.GREEN + "ON" : ChatFormatting.RED + "OFF";
      } else {
         return "NULL";
      }
   }

   private String getSurround() {
      if (Xulu.MODULE_MANAGER.getModuleByName("Surround") != null) {
         return Xulu.MODULE_MANAGER.getModuleByName("Surround").isToggled() ? ChatFormatting.GREEN + "ON" : ChatFormatting.RED + "OFF";
      } else {
         return "NULL";
      }
   }

   private String getCaura() {
      boolean caura = false;
      if (Xulu.MODULE_MANAGER.getModuleByName("AutoCrystal") != null) {
         caura = Xulu.MODULE_MANAGER.getModuleByName("AutoCrystal").isToggled();
         if (caura) {
            return ChatFormatting.GREEN + "ON";
         }
      }

      if (Xulu.MODULE_MANAGER.getModuleByName("AutoCrystalO") != null) {
         caura = Xulu.MODULE_MANAGER.getModuleByName("AutoCrystalO").isToggled();
         if (caura) {
            return ChatFormatting.GREEN + "ON";
         }
      }

      if (Xulu.MODULE_MANAGER.getModuleByName("AutoCrystalX") != null) {
         caura = Xulu.MODULE_MANAGER.getModuleByName("AutoCrystalX").isToggled();
         if (caura) {
            return ChatFormatting.GREEN + "ON";
         }
      }

      return ChatFormatting.RED + "OFF";
   }

   public String getFromBoolean(boolean b) {
      return b ? ChatFormatting.GREEN + "TRUE" : ChatFormatting.RED + "FALSE";
   }
}
