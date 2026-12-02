package com.elementars.eclient.gui.exeter.item;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.module.render.ExeterGui;
import com.elementars.eclient.gui.click.util.ColorUtil;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.XuluTessellator;
import com.elementars.eclient.gui.exeter.Panel;
import com.elementars.eclient.gui.exeter.item.properties.BindButton;
import com.elementars.eclient.gui.exeter.item.properties.BooleanButton;
import com.elementars.eclient.gui.exeter.item.properties.EnumButton;
import com.elementars.eclient.gui.exeter.item.properties.ModeButton;
import com.elementars.eclient.gui.exeter.item.properties.NumberSlider;
import com.elementars.eclient.gui.exeter.item.properties.TextButton;
import com.elementars.eclient.config.Value;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ModuleButton extends Item {
   private final Module module;
   private final Panel panel;
   private final List<Item> items = new ArrayList<>();
   private boolean subOpen;

   public ModuleButton(Module module, Panel parent) {
      super(module.getName(), 15);
      this.module = module;
      this.panel = parent;
      if (Xulu.VALUE_MANAGER.getSettingsByMod(module) != null) {
         for (Value s : Xulu.VALUE_MANAGER.getSettingsByMod(module)) {
            if (s.isToggle()) {
               this.items.add(new BooleanButton(s));
            } else if (s.isNumber()) {
               this.items.add(new NumberSlider(s));
            } else if (s.isMode()) {
               this.items.add(new ModeButton(s));
            } else if (s.isEnum()) {
               this.items.add(new EnumButton(s));
            } else if (s.isBind() && !(s.getParentMod() instanceof Element)) {
               this.items.add(new BindButton(s));
            } else if (s.isText()) {
               this.items.add(new TextButton(s));
            }
         }
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      boolean enabled = this.module.isToggled();
      int background = enabled
         ? ColorUtils.changeAlpha(ExeterGui.getRainbow() ? this.panel.rgb : ColorUtil.getClickGUIColor().getRGB(), 225)
         : 861230421;
      XuluTessellator.drawRectGradient(this.x, this.y, this.x + this.width, this.y + this.height, background, -1);
      if (this.isHovering(mouseX, mouseY)) {
         int overlay = ColorUtils.changeAlpha(enabled ? ColorUtils.Colors.BLACK : ColorUtils.Colors.WHITE, 30);
         XuluTessellator.drawRectGradient(this.x, this.y, this.x + this.width, this.y + this.height, overlay, -1);
      }
      this.drawLabel(this.getLabel(), enabled ? -1 : -5592406);

      if (!this.items.isEmpty()) {
         if (Xulu.VALUE_MANAGER.getValuesByMod(this.module) != null) {
            if (ExeterGui.getCF()) {
               Xulu.cFontRenderer.drawStringWithShadow("...", this.x + this.width - Xulu.cFontRenderer.getStringWidth("...") - 3.0F, this.y + 3.0F, -1);
            } else {
               fontRenderer.drawStringWithShadow("...", this.x + this.width - fontRenderer.getStringWidth("...") - 2.0F, this.y + 4.0F, -1);
            }
         }

         if (this.subOpen) {
            float height = 1.0F;

            for (Item item : this.items) {
               if (item.property.isVisible()) {
                  height += 15.0F;
                  item.setLocation(this.x + 1.0F, this.y + height);
                  item.setHeight(15);
                  item.setWidth(this.width - 9);
                  item.drawScreen(mouseX, mouseY, partialTicks);
               }
            }
         }
      }
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      if (!this.items.isEmpty()) {
         if (mouseButton == 1 && this.isHovering(mouseX, mouseY)) {
            this.subOpen = !this.subOpen;
            playClickSound();
         }

         if (this.subOpen) {
            for (Item item : this.items) {
               if (item.property.isVisible()) {
                  item.mouseClicked(mouseX, mouseY, mouseButton);
               }
            }
         }
      }
   }

   @Override
   public void mouseReleased(int mouseX, int mouseY, int releaseButton) {
      this.items.forEach(item -> {
         if (item.property.isVisible()) {
            item.mouseReleased(mouseX, mouseY, releaseButton);
         }
      });
      super.mouseReleased(mouseX, mouseY, releaseButton);
   }

   @Override
   public boolean keyTyped(char typedChar, int keyCode) throws IOException {
      for (Item i : this.items) {
         if (i.property.isVisible()) {
            try {
               if (i.keyTyped(typedChar, keyCode)) {
                  return true;
               }
            } catch (IOException var6) {
               var6.printStackTrace();
            }
         }
      }

      return super.keyTyped(typedChar, keyCode);
   }

   @Override
   public int getHeight() {
      if (this.subOpen) {
         int height = 14;

         for (Item item : this.items) {
            if (item.property.isVisible()) {
               height += item.getHeight() + 1;
            }
         }

         return height + 2;
      } else {
         return 14;
      }
   }

   @Override
   protected void onLeftClick() {
      if (this.module.getName().equalsIgnoreCase("HudEditor") || !this.module.getCategory().equals(Category.HUD)) {
         this.module.toggle();
      }
   }
}
