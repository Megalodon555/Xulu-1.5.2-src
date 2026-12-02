package com.elementars.eclient.gui.hud.elements;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.module.core.Global;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.Wrapper;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.config.Value;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;
import net.minecraft.client.gui.ScaledResolution;

public class Welcome extends Element {
   private final Value<Boolean> rainbow = this.register(new Value<>("Rainbow", this, false));
   private final Value<Boolean> dynamic = this.register(new Value<>("Dynamic", this, false));
   private final Value<Boolean> holiday = this.register(new Value<>("Holiday", this, true));
   private final Value<Boolean> center = this.register(new Value<>("Center", this, false));
   public static String text = "Welcome NAME";

   public Welcome() {
      super("Welcome");
   }

   @Override
   public void onRender() {
      if (mc.player != null) {
         int color = ColorUtil.getClickGUIColor().getRGB();
         if (this.rainbow.getValue()) {
            color = Xulu.rgb;
         }

         String display = text.replaceAll("NAME", mc.player.getName());
         if (this.dynamic.getValue()) {
            display = this.getTimeMessage().replaceAll("NAME", mc.player.getName());
         }

         if (this.holiday.getValue() && this.getHoliday() != null) {
            display = this.getHoliday().replaceAll("NAME", mc.player.getName());
         }

         this.width = fontRenderer.getStringWidth(display) + 2;
         this.height = fontRenderer.FONT_HEIGHT + 2;
         String test = display.replaceAll("&", String.valueOf('§'));
         if (this.center.getValue()) {
            ScaledResolution sr = new ScaledResolution(mc);
            if (Xulu.CustomFont) {
               Xulu.cFontRenderer
                  .drawStringWithShadow(
                     test,
                     sr.getScaledWidth() / 2.0F - Xulu.cFontRenderer.getStringWidth(test) / 2.0F + 1.0F,
                     this.y + 1.0,
                     ColorUtils.changeAlpha(color, Global.hudAlpha.getValue())
                  );
            } else {
               Wrapper.getMinecraft()
                  .fontRenderer
                  .drawStringWithShadow(
                     test,
                     sr.getScaledWidth() / 2.0F - Xulu.cFontRenderer.getStringWidth(test) / 2.0F + 1.0F,
                     (float)this.y + 1.0F,
                     ColorUtils.changeAlpha(color, Global.hudAlpha.getValue())
                  );
            }
         } else if (Xulu.CustomFont) {
            Xulu.cFontRenderer.drawStringWithShadow(test, this.x + 1.0, this.y + 1.0, ColorUtils.changeAlpha(color, Global.hudAlpha.getValue()));
         } else {
            float var10002 = (float)this.x + 1.0F;
            Wrapper.getMinecraft()
               .fontRenderer
               .drawStringWithShadow(test, var10002, (float)this.y + 1.0F, ColorUtils.changeAlpha(color, Global.hudAlpha.getValue()));
         }
      }
   }

   public static void handleWelcome(String stringIn) {
      text = stringIn;
   }

   @Override
   public void onMiddleClick() {
      WelcomeNotes.initTextBox();
   }

   private String getTimeMessage() {
      String date = new SimpleDateFormat("k").format(new Date());
      int hour = Integer.valueOf(date);
      if (hour < 6) {
         return "Good Night NAME";
      } else if (hour < 12) {
         return "Good Morning NAME";
      } else if (hour < 17) {
         return "Good Afternoon NAME";
      } else {
         return hour < 20 ? "Good Evening NAME" : "Good Night NAME";
      }
   }

   private String getHoliday() {
      int month = Integer.valueOf(new SimpleDateFormat("MM").format(new Date()));
      int day = Integer.valueOf(new SimpleDateFormat("dd").format(new Date()));
      switch (month) {
         case 1:
            if (day == 1) {
               return "Happy New Years NAME!";
            }
            break;
         case 2:
            if (day == 14) {
               return "Happy Valentines Day NAME!";
            }
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         case 8:
         case 9:
         default:
            break;
         case 10:
            if (day == 31) {
               return "Happy Halloween NAME! (spooky)";
            }
            break;
         case 11:
            LocalDate thanksGiving = Year.of(Integer.valueOf(new SimpleDateFormat("yyyy").format(new Date())))
               .atMonth(Month.NOVEMBER)
               .atDay(1)
               .with(TemporalAdjusters.lastInMonth(DayOfWeek.WEDNESDAY));
            if (thanksGiving.getDayOfMonth() == day) {
               return "Happy Thanksgiving NAME!";
            }
         case 12:
            if (day == 25) {
               return "Happy X-mas NAME!";
            }
      }

      return null;
   }
}
