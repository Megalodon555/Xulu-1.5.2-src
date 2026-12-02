package com.elementars.eclient.gui.hud.elements;

import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.config.Value;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.input.Mouse;

public class Player extends Element {
   private final Value<String> noLook = this.register(new Value<>("Look Mode", this, "Mouse", new String[]{"Mouse", "Free", "None"}));
   private final Value<Integer> scale = this.register(new Value<>("Scale", this, 30, 1, 100));

   public Player() {
      super("Player");
   }

   @Override
   public void onEnable() {
      this.width = 34.0;
      this.height = 63.0;
      super.onEnable();
   }

   @Override
   public void onRender() {
      ScaledResolution s = new ScaledResolution(mc);
      if (mc.player != null) {
         if (mc.gameSettings.thirdPersonView == 0) {
            GlStateManager.pushMatrix();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            if (this.noLook.getValue().equalsIgnoreCase("Free")) {
               this.drawPlayer(mc.player, (int)this.x, (int)this.y);
            } else {
               GuiInventory.drawEntityOnScreen(
                  (int)this.x + 17,
                  (int)this.y + 60,
                  30,
                  this.noLook.getValue().equalsIgnoreCase("None") ? 0.0F : (float)this.x - Mouse.getX(),
                  this.noLook.getValue().equalsIgnoreCase("None") ? 0.0F : (float)(-s.getScaledHeight()) + Mouse.getY(),
                  mc.player
               );
            }

            GlStateManager.popMatrix();
         }
      }
   }

   public void drawPlayer(EntityPlayer player, int x, int y) {
      EntityPlayer ent = player;
      GlStateManager.pushMatrix();
      GlStateManager.color(1.0F, 1.0F, 1.0F);
      RenderHelper.enableStandardItemLighting();
      GlStateManager.enableAlpha();
      GlStateManager.shadeModel(7424);
      GlStateManager.enableAlpha();
      GlStateManager.enableDepth();
      GlStateManager.rotate(0.0F, 0.0F, 5.0F, 0.0F);
      GlStateManager.enableColorMaterial();
      GlStateManager.pushMatrix();
      GlStateManager.translate(x + 16, y + 55, 50.0F);
      GlStateManager.scale(-1.0F * this.scale.getValue().intValue(), 1.0F * this.scale.getValue().intValue(), 1.0F * this.scale.getValue().intValue());
      GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotate(135.0F, 0.0F, 1.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GlStateManager.rotate(-135.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(-((float)Math.atan(y / 40.0F)) * 20.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.translate(0.0F, 0.0F, 0.0F);
      RenderManager rendermanager = mc.getRenderManager();
      rendermanager.setPlayerViewY(180.0F);
      rendermanager.setRenderShadow(false);

      try {
         rendermanager.renderEntity(ent, 0.0, 0.0, 0.0, 0.0F, 1.0F, false);
      } catch (Exception var7) {
      }

      rendermanager.setRenderShadow(true);
      GlStateManager.popMatrix();
      RenderHelper.disableStandardItemLighting();
      GlStateManager.disableRescaleNormal();
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GlStateManager.disableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      GlStateManager.depthFunc(515);
      GlStateManager.resetColor();
      GlStateManager.disableDepth();
      GlStateManager.popMatrix();
   }
}
