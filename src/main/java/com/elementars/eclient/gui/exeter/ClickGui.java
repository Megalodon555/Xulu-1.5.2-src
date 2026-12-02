package com.elementars.eclient.gui.exeter;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.gui.exeter.item.Item;
import com.elementars.eclient.gui.exeter.item.ModuleButton;
import java.io.IOException;
import java.util.ArrayList;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;

public final class ClickGui extends GuiScreen {
   private static ClickGui clickGui;
   private final ArrayList<Panel> panels = new ArrayList<>();

   public ClickGui() {
      if (this.getPanels().isEmpty()) {
         this.load();
      }
   }

   public static ClickGui getClickGui() {
      return clickGui == null ? (clickGui = new ClickGui()) : clickGui;
   }

   private void load() {
      int x = -84;

      for (final Category c : Category.values()) {
         if (c != Category.HIDDEN && c != Category.HUD) {
            ArrayList<Panel> panels = this.panels;
            String label = Character.toUpperCase(c.name().toLowerCase().charAt(0)) + c.name().toLowerCase().substring(1);
            x += 90;
            panels.add(new Panel(label, x, 4, true) {
               @Override
               public void setupItems() {
                  for (Module m : Xulu.MODULE_MANAGER.getModules()) {
                     if (m.getCategory().equals(c)) {
                         this.addItem(new ModuleButton(m, this));
                     }
                  }
               }
            });
         }
      }

      this.panels.forEach(panel -> panel.getItems().sort((item1, item2) -> item1.getLabel().compareTo(item2.getLabel())));
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      this.panels.forEach(panel -> panel.drawScreen(mouseX, mouseY, partialTicks));
   }

   public void mouseClicked(int mouseX, int mouseY, int clickedButton) {
      this.panels.forEach(panel -> panel.mouseClicked(mouseX, mouseY, clickedButton));
   }

   public void mouseReleased(int mouseX, int mouseY, int releaseButton) {
      this.panels.forEach(panel -> panel.mouseReleased(mouseX, mouseY, releaseButton));
   }

   protected void keyTyped(char typedChar, int keyCode) {
      for (Panel p : this.panels) {
         if (p != null && p.getOpen()) {
            for (Item e : p.getItems()) {
               try {
                  if (e.keyTyped(typedChar, keyCode)) {
                     return;
                  }
               } catch (IOException var9) {
                  var9.printStackTrace();
               }
            }
         }
      }

      try {
         super.keyTyped(typedChar, keyCode);
      } catch (IOException var8) {
         var8.printStackTrace();
      }
   }

   public void handleMouseInput() throws IOException {
      int scrollAmount = 5;
      if (Mouse.getEventDWheel() > 0) {
         for (Panel p : this.panels) {
            p.setY(p.getY() + scrollAmount);
         }
      }

      if (Mouse.getEventDWheel() < 0) {
         for (Panel p : this.panels) {
            p.setY(p.getY() - scrollAmount);
         }
      }

      super.handleMouseInput();
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public final ArrayList<Panel> getPanels() {
      return this.panels;
   }
}
