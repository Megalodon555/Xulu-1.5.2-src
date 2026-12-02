package com.elementars.eclient.gui.hud.elements;

import com.elementars.eclient.gui.hud.Element;
import com.elementars.eclient.module.render.ImageESP;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

public class Logo extends Element {
   private ResourceLocation logo;

   public Logo() {
      super("Logo");
      this.onLoad();
   }

   @Override
   public void onEnable() {
      this.width = 32.0;
      this.height = 32.0;
   }

   @Override
   public void onRender() {
      mc.renderEngine.bindTexture(this.logo);
      GlStateManager.color(255.0F, 255.0F, 255.0F);
      Gui.drawScaledCustomSizeModalRect(
         (int)this.x + 4,
         (int)this.y + 4,
         7.0F,
         7.0F,
         (int)this.width - 7,
         (int)this.height - 7,
         (int)this.width,
         (int)this.height,
         (float)this.width,
         (float)this.height
      );
   }

   private void onLoad() {
      BufferedImage image = null;

      try {
         if (this.getFile("/images/xulutransparent.png") != null) {
            image = this.getImage(this.getFile("/images/xulutransparent.png"), ImageIO::read);
         }

         if (image == null) {
            this.LOGGER.warn("Failed to load image");
         } else {
            DynamicTexture dynamicTexture = new DynamicTexture(image);
            dynamicTexture.loadTexture(mc.getResourceManager());
            this.logo = mc.getTextureManager().getDynamicTextureLocation("XULU_LOGO_TRANSPARENT", dynamicTexture);
         }
      } catch (Exception var4) {
         var4.printStackTrace();
      }
   }

   private InputStream getFile(String string) {
      return ImageESP.class.getResourceAsStream(string);
   }

   private <T> BufferedImage getImage(T source, Logo.ThrowingFunction<T, BufferedImage> readFunction) {
      try {
         return readFunction.apply(source);
      } catch (IOException var4) {
         var4.printStackTrace();
         return null;
      }
   }

   @FunctionalInterface
   private interface ThrowingFunction<T, R> {
      R apply(T var1) throws IOException;
   }
}
