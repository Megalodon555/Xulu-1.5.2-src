package com.elementars.eclient.gui.exeter.item.properties;

import com.elementars.eclient.config.Value;
import com.elementars.eclient.gui.exeter.item.Item;

public class BooleanButton extends Item {
   public BooleanButton(Value property) {
      super(property.getName(), 15);
      this.setValue(property);
      this.width = 15;
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      boolean enabled = (Boolean)this.property.getValue();
      this.drawSettingBackground(mouseX, mouseY, enabled);
      this.drawLabel(this.getLabel(), enabled ? -1 : -5592406);
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      if (this.isHovering(mouseX, mouseY)) {
         playClickSound();
      }
   }

   @Override
   protected void onLeftClick() {
      this.property.setValue(!(Boolean)this.property.getValue());
   }
}
