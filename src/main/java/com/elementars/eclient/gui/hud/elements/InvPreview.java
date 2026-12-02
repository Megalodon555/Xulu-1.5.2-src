package com.elementars.eclient.gui.hud.elements;

import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.config.Value;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class InvPreview extends Element {
   private static final ResourceLocation box = new ResourceLocation("textures/gui/container/generic_54.png");
   private Value<String> background = this.register(new Value<>("Background", this, "Texture", new String[]{"Texture", "Transparent", "None"}));

   public InvPreview() {
      super("InvPreview");
   }

   private static void preboxrender() {
      GL11.glPushMatrix();
      GlStateManager.pushMatrix();
      GlStateManager.disableAlpha();
      GlStateManager.clear(256);
      GlStateManager.enableBlend();
   }

   private static void postboxrender() {
      GlStateManager.disableBlend();
      GlStateManager.disableDepth();
      GlStateManager.disableLighting();
      GlStateManager.enableDepth();
      GlStateManager.enableAlpha();
      GlStateManager.popMatrix();
      GL11.glPopMatrix();
   }

   private static void preitemrender() {
      GL11.glPushMatrix();
      GL11.glDepthMask(true);
      GlStateManager.clear(256);
      GlStateManager.disableDepth();
      GlStateManager.enableDepth();
      RenderHelper.enableStandardItemLighting();
      GlStateManager.scale(1.0F, 1.0F, 0.01F);
   }

   private static void postitemrender() {
      GlStateManager.scale(1.0F, 1.0F, 1.0F);
      RenderHelper.disableStandardItemLighting();
      GlStateManager.enableAlpha();
      GlStateManager.disableBlend();
      GlStateManager.disableLighting();
      GlStateManager.scale(0.5, 0.5, 0.5);
      GlStateManager.disableDepth();
      GlStateManager.enableDepth();
      GlStateManager.scale(2.0F, 2.0F, 2.0F);
      GL11.glPopMatrix();
   }

   @Override
   public void onEnable() {
      this.width = 162.0;
      this.height = 54.0;
      super.onEnable();
   }

   @Override
   public void onRender() {
      NonNullList<ItemStack> items = mc.player.inventory.mainInventory;
      if (this.background.getValue().equalsIgnoreCase("Texture")) {
         this.boxrender((int)this.x, (int)this.y);
      } else if (this.background.getValue().equalsIgnoreCase("Transparent")) {
         Gui.drawRect((int)this.x, (int)this.y, (int)this.x + (int)this.width, (int)this.y + (int)this.height, ColorUtils.changeAlpha(-15592942, 100));
      }

      this.itemrender(items, (int)this.x, (int)this.y);
   }

   private void boxrender(int x, int y) {
      preboxrender();
      mc.renderEngine.bindTexture(box);
      mc.ingameGUI.drawTexturedModalRect(x, y, 7, 17, 162, 54);
      postboxrender();
   }

   private void itemrender(NonNullList<ItemStack> items, int x, int y) {
      int size = items.size();

      for (int item = 9; item < size; item++) {
         int slotx = x + 1 + item % 9 * 18;
         int sloty = y + 1 + (item / 9 - 1) * 18;
         preitemrender();
         mc.getRenderItem().renderItemAndEffectIntoGUI((ItemStack)items.get(item), slotx, sloty);
         mc.getRenderItem().renderItemOverlays(mc.fontRenderer, (ItemStack)items.get(item), slotx, sloty);
         postitemrender();
      }
   }
}
