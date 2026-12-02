package com.elementars.eclient.module.render;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.XuluTessellator;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraftforge.client.event.RenderTooltipEvent.Pre;
import net.minecraftforge.fml.client.config.GuiUtils;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ToolTips extends Module {
   public static Value<Boolean> cf;
   public static Value<Boolean> cb;
   public static Value<Boolean> outline;
   public static Value<Integer> r;
   public static Value<Integer> g;
   public static Value<Integer> b;
   public static Value<Integer> Or;
   public static Value<Integer> Og;
   public static Value<Integer> Ob;

   public ToolTips() {
      super("ToolTips", "Custom ToolTips", 0, Category.RENDER, true);
      cf = this.register(new Value<>("Custom Font", this, true));
      cb = this.register(new Value<>("Custom Background", this, true));
      outline = this.register(new Value<>("Outline", this, true));
      r = this.register(new Value<>("Red", this, 7, 0, 255));
      g = this.register(new Value<>("Green", this, 12, 0, 255));
      b = this.register(new Value<>("Blue", this, 17, 0, 255));
      Or = this.register(new Value<>("Outline Red", this, 10, 0, 255));
      Og = this.register(new Value<>("Outline Green", this, 12, 0, 255));
      Ob = this.register(new Value<>("Outline Blue", this, 43, 0, 255));
   }

   @Override
   public void onEnable() {
      EVENT_BUS.register(this);
   }

   @Override
   public void onDisable() {
      EVENT_BUS.unregister(this);
   }

   @SubscribeEvent
   public void onToolText(Pre event) {
      int mouseX = event.getX();
      int mouseY = event.getY();
      int screenWidth = event.getScreenWidth();
      int screenHeight = event.getScreenHeight();
      int maxTextWidth = event.getMaxWidth();
      List<String> textLines = event.getLines();
      FontRenderer font = event.getFontRenderer();
      GlStateManager.disableRescaleNormal();
      RenderHelper.disableStandardItemLighting();
      GlStateManager.disableLighting();
      GlStateManager.disableDepth();
      int tooltipTextWidth = 0;

      for (String textLine : textLines) {
         int textLineWidth = font.getStringWidth(textLine);
         if (textLineWidth > tooltipTextWidth) {
            tooltipTextWidth = textLineWidth;
         }
      }

      boolean needsWrap = false;
      int titleLinesCount = 1;
      int tooltipX = mouseX + 12;
      if (tooltipX + tooltipTextWidth + 4 > screenWidth) {
         tooltipX = mouseX - 16 - tooltipTextWidth;
         if (tooltipX < 4) {
            if (mouseX > screenWidth / 2) {
               tooltipTextWidth = mouseX - 12 - 8;
            } else {
               tooltipTextWidth = screenWidth - 16 - mouseX;
            }

            needsWrap = true;
         }
      }

      if (maxTextWidth > 0 && tooltipTextWidth > maxTextWidth) {
         tooltipTextWidth = maxTextWidth;
         needsWrap = true;
      }

      if (needsWrap) {
         int wrappedTooltipWidth = 0;
         List<String> wrappedTextLines = new ArrayList<>();

         for (int i = 0; i < textLines.size(); i++) {
            String textLinex = textLines.get(i);
            List<String> wrappedLine = font.listFormattedStringToWidth(textLinex, tooltipTextWidth);
            if (i == 0) {
               titleLinesCount = wrappedLine.size();
            }

            for (String line : wrappedLine) {
               int lineWidth = font.getStringWidth(line);
               if (lineWidth > wrappedTooltipWidth) {
                  wrappedTooltipWidth = lineWidth;
               }

               wrappedTextLines.add(line);
            }
         }

         tooltipTextWidth = wrappedTooltipWidth;
         textLines = wrappedTextLines;
         if (mouseX > screenWidth / 2) {
            tooltipX = mouseX - 16 - wrappedTooltipWidth;
         } else {
            tooltipX = mouseX + 12;
         }
      }

      int tooltipY = mouseY - 12;
      int tooltipHeight = 8;
      if (textLines.size() > 1) {
         tooltipHeight += (textLines.size() - 1) * 10;
         if (textLines.size() > titleLinesCount) {
            tooltipHeight += 2;
         }
      }

      if (tooltipY < 4) {
         tooltipY = 4;
      } else if (tooltipY + tooltipHeight + 4 > screenHeight) {
         tooltipY = screenHeight - tooltipHeight - 4;
      }

      if (!cb.getValue()) {
         int zLevel = 300;
         int backgroundColor = -267386864;
         int borderColorStart = 1347420415;
         int borderColorEnd = (borderColorStart & 16711422) >> 1 | borderColorStart & 0xFF000000;
         GuiUtils.drawGradientRect(300, tooltipX - 3, tooltipY - 4, tooltipX + tooltipTextWidth + 3, tooltipY - 3, backgroundColor, backgroundColor);
         GuiUtils.drawGradientRect(
            300, tooltipX - 3, tooltipY + tooltipHeight + 3, tooltipX + tooltipTextWidth + 3, tooltipY + tooltipHeight + 4, backgroundColor, backgroundColor
         );
         GuiUtils.drawGradientRect(
            300, tooltipX - 3, tooltipY - 3, tooltipX + tooltipTextWidth + 3, tooltipY + tooltipHeight + 3, backgroundColor, backgroundColor
         );
         GuiUtils.drawGradientRect(300, tooltipX - 4, tooltipY - 3, tooltipX - 3, tooltipY + tooltipHeight + 3, backgroundColor, backgroundColor);
         GuiUtils.drawGradientRect(
            300, tooltipX + tooltipTextWidth + 3, tooltipY - 3, tooltipX + tooltipTextWidth + 4, tooltipY + tooltipHeight + 3, backgroundColor, backgroundColor
         );
         GuiUtils.drawGradientRect(300, tooltipX - 3, tooltipY - 3 + 1, tooltipX - 3 + 1, tooltipY + tooltipHeight + 3 - 1, borderColorStart, borderColorEnd);
         GuiUtils.drawGradientRect(
            300,
            tooltipX + tooltipTextWidth + 2,
            tooltipY - 3 + 1,
            tooltipX + tooltipTextWidth + 3,
            tooltipY + tooltipHeight + 3 - 1,
            borderColorStart,
            borderColorEnd
         );
         GuiUtils.drawGradientRect(300, tooltipX - 3, tooltipY - 3, tooltipX + tooltipTextWidth + 3, tooltipY - 3 + 1, borderColorStart, borderColorStart);
         GuiUtils.drawGradientRect(
            300, tooltipX - 3, tooltipY + tooltipHeight + 2, tooltipX + tooltipTextWidth + 3, tooltipY + tooltipHeight + 3, borderColorEnd, borderColorEnd
         );
      } else {
         Gui.drawRect(
            tooltipX - 3,
            tooltipY - 4,
            tooltipX + tooltipTextWidth + 3,
            tooltipY + tooltipHeight + 4,
            new Color(r.getValue(), g.getValue(), b.getValue()).getRGB()
         );
         if (outline.getValue()) {
            XuluTessellator.drawRectOutline(
               tooltipX - 3,
               tooltipY - 4,
               tooltipX + tooltipTextWidth + 3,
               tooltipY + tooltipHeight + 4,
               1.0,
               new Color(Or.getValue(), Og.getValue(), Ob.getValue()).getRGB()
            );
         }
      }

      for (int lineNumber = 0; lineNumber < textLines.size(); lineNumber++) {
         String line = textLines.get(lineNumber);
         if (cf.getValue()) {
            Xulu.cFontRenderer.drawStringWithShadow(line, tooltipX, tooltipY, -1);
         } else {
            font.drawStringWithShadow(line, tooltipX, tooltipY, -1);
         }

         if (lineNumber + 1 == titleLinesCount) {
            tooltipY += 2;
         }

         tooltipY += 10;
      }

      GlStateManager.enableLighting();
      GlStateManager.enableDepth();
      RenderHelper.enableStandardItemLighting();
      GlStateManager.enableRescaleNormal();
      event.setCanceled(true);
   }
}
