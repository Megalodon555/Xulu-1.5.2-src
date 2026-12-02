package com.elementars.eclient.gui.exeter.item.properties;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.config.Value;
import com.elementars.eclient.gui.exeter.item.Item;

public class EnumButton extends Item {
   public EnumButton(Value property) {
      super(property.getName(), 15);
      this.setValue(property);
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawSettingBackground(mouseX, mouseY, true);
      this.drawLabel(String.format("%s§7 %s", this.getLabel(), Xulu.getTitle(this.property.getValue().toString())), -1);
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      if (this.isHovering(mouseX, mouseY)) {
         playClickSound();

         String s = this.property.getValue() instanceof String ? (String)this.property.getValue() : this.property.getValue().toString();
         if (mouseButton == 0) {
            try {
               if (!this.property
                  .getCorrectOption(s)
                  .toString()
                  .equalsIgnoreCase(this.property.getOptions().get(this.property.getOptions().size() - 1).toString())) {
                  this.property
                     .setEnumValue(this.property.getOptions().get(this.property.getOptions().indexOf(this.property.getCorrectOption(s)) + 1).toString());
               } else {
                  this.property.setEnumValue(this.property.getOptions().get(0).toString());
               }
            } catch (Exception var7) {
               System.err.println("Error with invalid combo");
               var7.printStackTrace();
               this.property.setEnumValue(this.property.getOptions().get(0).toString());
            }
         } else if (mouseButton == 1) {
            try {
               if (this.property.getOptions().listIterator(this.property.getOptions().indexOf(this.property.getCorrectOption(s))).hasPrevious()) {
                  this.property
                     .setEnumValue(
                        this.property.getOptions().listIterator(this.property.getOptions().indexOf(this.property.getCorrectOption(s))).previous().toString()
                     );
               } else {
                  this.property.setEnumValue(this.property.getOptions().get(this.property.getOptions().size() - 1).toString());
               }
            } catch (Exception var6) {
               System.err.println("Error with invalid combo");
               var6.printStackTrace();
               this.property.setEnumValue(this.property.getOptions().get(0).toString());
            }
         }
      }
   }
}
