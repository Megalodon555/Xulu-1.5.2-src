package com.elementars.eclient.gui.exeter;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.core.Global;
import com.elementars.eclient.module.render.ExeterGui;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.Helper;
import com.elementars.eclient.util.XuluTessellator;
import com.elementars.eclient.gui.exeter.item.Item;
import com.elementars.eclient.gui.click.util.ColorUtil;
import java.awt.Color;
import java.util.ArrayList;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.init.SoundEvents;

public abstract class Panel implements Helper {
   private final String label;
   private int x;
   private int y;
   private int x2;
   private int y2;
   private int width;
   private int height;
   private boolean open;
   public boolean drag;
   private final ArrayList<Item> items = new ArrayList<>();
   public int rgb;

   public Panel(String label, int x, int y, boolean open) {
      this.label = label;
      this.x = x;
      this.y = y;
      this.width = 88;
      this.height = 18;
      this.open = open;
      this.setupItems();
   }

   public abstract void setupItems();

   public int updateRainbow(int IN) {
      float hue2 = Color.RGBtoHSB(new Color(IN).getRed(), new Color(IN).getGreen(), new Color(IN).getBlue(), null)[0];
      hue2 += ExeterGui.getSpeed() / 1000.0F;
      if (hue2 > 1.0F) {
         hue2--;
      }

      return Color.HSBtoRGB(hue2, Global.rainbowSaturation.getValue().intValue() / 255.0F, Global.rainbowLightness.getValue().intValue() / 255.0F);
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.rgb = Xulu.rgb;
      this.drag(mouseX, mouseY);
      float totalItemHeight = this.open ? this.getTotalItemHeight() - 2.0F : 0.0F;
      XuluTessellator.drawRectGradient(
         this.x,
         this.y - 1.5F,
         this.x + this.width,
         this.y + this.height - 6,
         ColorUtils.changeAlpha(ExeterGui.getRainbow() ? this.rgb : ColorUtil.getClickGUIColor().getRGB(), 225),
         -6710887
      );
      if (this.open) {
         RenderMethods.drawRect(
            this.x, this.y + 12.5F, this.x + this.width, this.open ? this.y + this.height + totalItemHeight : this.y + this.height - 1, 1996488704
         );
      }

      if (ExeterGui.getCF()) {
         Xulu.cFontRenderer.drawStringWithShadow(this.getLabel(), this.x + 3.0F, this.y + 1.0F, -1);
      } else {
         fontRenderer.drawStringWithShadow(this.getLabel(), this.x + 3.0F, this.y + 2.0F, -1);
      }

      if (this.open) {
         float y = this.getY() + this.getHeight() - 3.0F;

         for (Item item : this.getItems()) {
            this.rgb = this.updateRainbow(this.rgb);
            item.setLocation(this.x + 2.0F, y);
            item.setWidth(this.getWidth() - 4);
            item.drawScreen(mouseX, mouseY, partialTicks);
            y += item.getHeight() + 1.5F;
         }
      }
   }

   private void drag(int mouseX, int mouseY) {
      if (this.drag) {
         this.x = this.x2 + mouseX;
         this.y = this.y2 + mouseY;
      }
   }

   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      if (mouseButton == 0 && this.isHovering(mouseX, mouseY)) {
         this.x2 = this.x - mouseX;
         this.y2 = this.y - mouseY;
         ClickGui.getClickGui().getPanels().forEach(panel -> {
            if (panel.drag) {
               panel.drag = false;
            }
         });
         this.drag = true;
      } else if (mouseButton == 1 && this.isHovering(mouseX, mouseY)) {
         this.open = !this.open;
         if (ExeterGui.getSound()) {
            mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
         }
      } else if (this.open) {
         this.getItems().forEach(item -> item.mouseClicked(mouseX, mouseY, mouseButton));
      }
   }

   void addItem(Item item) {
      this.items.add(item);
   }

   public void mouseReleased(int mouseX, int mouseY, int releaseButton) {
      if (releaseButton == 0) {
         this.drag = false;
      }

      if (this.open) {
         this.getItems().forEach(item -> item.mouseReleased(mouseX, mouseY, releaseButton));
      }
   }

   public final String getLabel() {
      return this.label;
   }

   public int getX() {
      return this.x;
   }

   public int getY() {
      return this.y;
   }

   public void setOpen(boolean open) {
      this.open = open;
   }

   public int getWidth() {
      return this.width;
   }

   public int getHeight() {
      return this.height;
   }

   public boolean getOpen() {
      return this.open;
   }

   public final ArrayList<Item> getItems() {
      return this.items;
   }

   private boolean isHovering(int mouseX, int mouseY) {
      return mouseX >= this.getX()
         && mouseX <= this.getX() + this.getWidth()
         && mouseY >= this.getY()
         && mouseY <= this.getY() + this.getHeight() - (this.open ? 2 : 0);
   }

   private float getTotalItemHeight() {
      float height = 0.0F;

      for (Item item : this.getItems()) {
         height += item.getHeight() + 1.5F;
      }

      return height;
   }

   public void setX(int dragX) {
      this.x = dragX;
   }

   public void setY(int dragY) {
      this.y = dragY;
   }
}
