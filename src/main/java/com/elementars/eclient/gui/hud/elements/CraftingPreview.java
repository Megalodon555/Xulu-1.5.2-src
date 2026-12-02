package com.elementars.eclient.gui.hud.elements;

import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.config.Value;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class CraftingPreview extends Element {
   private static final ResourceLocation box = new ResourceLocation("textures/gui/container/generic_54.png");
   private Value<String> background = this.register(new Value<>("Background", this, "Texture", new String[]{"Texture", "Transparent", "None"}));

   public CraftingPreview() {
      super("CraftingPreview");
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
      this.width = 36.0;
      this.height = 36.0;
      super.onEnable();
   }

   @Override
   public void onRender() {
      if (this.background.getValue().equalsIgnoreCase("Texture")) {
         this.boxrender((int)this.x, (int)this.y);
      } else if (this.background.getValue().equalsIgnoreCase("Transparent")) {
         Gui.drawRect((int)this.x, (int)this.y, (int)this.x + (int)this.width, (int)this.y + (int)this.height, ColorUtils.changeAlpha(-15592942, 100));
      }

      for (int i = 1; i < 5; i++) {
         ItemStack itemStack = (ItemStack)mc.player.inventoryContainer.getInventory().get(i);
         int slotx = (int)this.x + 1 + (i - 1) * 18 - (i > 2 ? 36 : 0);
         int sloty = (int)this.y + 1 + (i > 2 ? 18 : 0);
         this.itemrender(itemStack, slotx, sloty);
      }
   }

   private void boxrender(int x, int y) {
      preboxrender();
      InvPreview.mc.renderEngine.bindTexture(box);
      InvPreview.mc.ingameGUI.drawTexturedModalRect(x, y, 7, 17, 36, 36);
      postboxrender();
   }

   private void itemrender(ItemStack itemStack, int x, int y) {
      preitemrender();
      InvPreview.mc.getRenderItem().renderItemAndEffectIntoGUI(itemStack, x, y);
      InvPreview.mc.getRenderItem().renderItemOverlays(InvPreview.mc.fontRenderer, itemStack, x, y);
      postitemrender();
   }
}
