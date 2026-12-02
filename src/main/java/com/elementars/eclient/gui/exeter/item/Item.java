package com.elementars.eclient.gui.exeter.item;

import com.elementars.eclient.config.Value;
import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.gui.exeter.ClickGui;
import com.elementars.eclient.gui.exeter.Panel;
import com.elementars.eclient.module.render.ExeterGui;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.Helper;
import com.elementars.eclient.util.XuluTessellator;
import java.io.IOException;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.init.SoundEvents;

public abstract class Item implements Helper {
   private final String label;
   protected float x;
   protected float y;
   protected int width;
   protected int height;
   protected Value property;

   protected Item(String label, int drawingHeight) {
      this.label = label;
      this.height = drawingHeight;
   }

   public void setLocation(float x, float y) {
      this.x = x;
      this.y = y;
   }

   public abstract void drawScreen(int mouseX, int mouseY, float partialTicks);

   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      if (mouseButton == 0 && this.isHovering(mouseX, mouseY)) {
         this.onLeftClick();
         playClickSound();
      }
   }

   protected void onLeftClick() {
   }

   protected static void playClickSound() {
      if (ExeterGui.getSound()) {
         mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      }
   }

   protected final boolean isHovering(int mouseX, int mouseY) {
      for (Panel panel : ClickGui.getClickGui().getPanels()) {
         if (panel.drag) {
            return false;
         }
      }

      return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y && mouseY <= this.y + this.height;
   }

   protected final void drawSettingBackground(int mouseX, int mouseY, boolean active) {
      int background = active ? ColorUtils.changeAlpha(ColorUtil.getClickGUIColor().getRGB(), 200) : 290805077;
      XuluTessellator.drawRectGradient(this.x, this.y, this.x + this.width + 7.4F, this.y + this.height, background, -1);
      if (this.isHovering(mouseX, mouseY)) {
         int overlay = ColorUtils.changeAlpha(active ? ColorUtils.Colors.BLACK : ColorUtils.Colors.WHITE, 25);
         XuluTessellator.drawRectGradient(this.x, this.y, this.x + this.width, this.y + this.height, overlay, -1);
      }
   }

   protected final void drawLabel(String text, int color) {
      if (ExeterGui.getCF()) {
         Xulu.cFontRenderer.drawStringWithShadow(text, this.x + 2.3F, this.y + 3.0F, color);
      } else {
         fontRenderer.drawStringWithShadow(text, this.x + 2.3F, this.y + 4.0F, color);
      }
   }

   public void mouseReleased(int mouseX, int mouseY, int releaseButton) {
   }

   public boolean keyTyped(char typedChar, int keyCode) throws IOException {
      return false;
   }

   public final String getLabel() {
      return this.label;
   }

   public float getX() {
      return this.x;
   }

   public float getY() {
      return this.y;
   }

   public int getWidth() {
      return this.width;
   }

   public int getHeight() {
      return 14;
   }

   public void setWidth(int width) {
      this.width = width;
   }

   public void setHeight(int height) {
      this.height = height;
   }

   public void setValue(Value value) {
      this.property = value;
   }
}
