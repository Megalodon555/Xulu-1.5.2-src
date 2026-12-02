package com.elementars.eclient.module.render;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.EntityUtil;
import com.elementars.eclient.util.VectorUtils;
import com.elementars.eclient.config.Value;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.imageio.ImageIO;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Text;
import net.minecraftforge.client.event.RenderPlayerEvent.Pre;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ImageESP extends Module {
   private final Value<Boolean> noRenderPlayers = this.register(new Value<>("No Render Players", this, false));
   private final Value<ImageESP.CachedImage> imageUrl = this.register(new Value<>("Image", this, ImageESP.CachedImage.LAUREN, ImageESP.CachedImage.values()))
      .onChanged(imagesOnChangedValue -> {
         this.waifu = null;
         this.onLoad();
      });
   private ResourceLocation waifu;
   private ICamera camera = new Frustum();

   public ImageESP() {
      super("ImageESP", "overlay cute images over players", 0, Category.RENDER, true);
      this.onLoad();
   }

   @Override
   public void onEnable() {
      EVENT_BUS.register(this);
   }

   @Override
   public void onDisable() {
      EVENT_BUS.unregister(this);
   }

   private <T> BufferedImage getImage(T source, ImageESP.ThrowingFunction<T, BufferedImage> readFunction) {
      try {
         return readFunction.apply(source);
      } catch (IOException var4) {
         var4.printStackTrace();
         return null;
      }
   }

   private boolean shouldDraw(EntityLivingBase entity) {
      return !entity.equals(mc.player) && entity.getHealth() > 0.0F && EntityUtil.isPlayer(entity);
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public void onRenderGameOverlayEvent(Text event) {
      if (this.waifu != null) {
         double d3 = mc.player.lastTickPosX + (mc.player.posX - mc.player.lastTickPosX) * event.getPartialTicks();
         double d4 = mc.player.lastTickPosY + (mc.player.posY - mc.player.lastTickPosY) * event.getPartialTicks();
         double d5 = mc.player.lastTickPosZ + (mc.player.posZ - mc.player.lastTickPosZ) * event.getPartialTicks();
         this.camera.setPosition(d3, d4, d5);
         List<EntityPlayer> players = new ArrayList<>(mc.world.playerEntities);
         players.sort(Comparator.<EntityPlayer, Float>comparing(entityPlayer -> mc.player.getDistance((EntityPlayer)entityPlayer)).reversed());

         for (EntityPlayer player : players) {
            if (player != mc.getRenderViewEntity() && player.isEntityAlive() && this.camera.isBoundingBoxInFrustum(player.getEntityBoundingBox())) {
               Vec3d bottomVec = EntityUtil.getInterpolatedPos(player, event.getPartialTicks());
               Vec3d topVec = bottomVec.add(new Vec3d(0.0, player.getRenderBoundingBox().maxY - player.posY, 0.0));
               VectorUtils.ScreenPos top = VectorUtils._toScreen(topVec.x, topVec.y, topVec.z);
               VectorUtils.ScreenPos bot = VectorUtils._toScreen(bottomVec.x, bottomVec.y, bottomVec.z);
               if (top.isVisible || bot.isVisible) {
                  int width;
                  int height = width = bot.y - top.y;
                  int x = (int)(top.x - width / 1.8);
                  int y = top.y;
                  mc.renderEngine.bindTexture(this.waifu);
                  GlStateManager.color(255.0F, 255.0F, 255.0F);
                  Gui.drawScaledCustomSizeModalRect(x, y, 0.0F, 0.0F, width, height, width, height, width, height);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onRenderPlayer(Pre event) {
      if (this.noRenderPlayers.getValue() && !event.getEntity().equals(mc.player)) {
         event.setCanceled(true);
      }
   }

   public void onLoad() {
      BufferedImage image = null;

      try {
         if (this.getFile(this.imageUrl.getValue().getName()) != null) {
            image = this.getImage(this.getFile(this.imageUrl.getValue().getName()), ImageIO::read);
         }

         if (image == null) {
            this.LOGGER.warn("Failed to load image");
         } else {
            DynamicTexture dynamicTexture = new DynamicTexture(image);
            dynamicTexture.loadTexture(mc.getResourceManager());
            this.waifu = mc.getTextureManager().getDynamicTextureLocation("XULU_" + this.imageUrl.getValue().name(), dynamicTexture);
         }
      } catch (Exception var4) {
         var4.printStackTrace();
      }
   }

   private InputStream getFile(String string) {
      return ImageESP.class.getResourceAsStream(string);
   }

   private static enum CachedImage {
      LAUREN("/images/lauren.png"),
      DELTA("/images/delta.png"),
      OMEGA("/images/omega.png"),
      TRIANGLE("/images/triangle.png"),
      WAIFU("/images/waifu.png"),
      WAIFU2("/images/waifu2.png"),
      XULU("/images/xulutransparent.png"),
      PETER("/images/peter.png"),
      LOTUS("/images/lotus.png"),
      LOGAN("/images/logan.png"),
      ZHN("/images/zhn.png"),
      BIGOUNCE("/images/bigounce.png"),
      JOINT("/images/joint.png");

      String name;

      private CachedImage(String name) {
         this.name = name;
      }

      public String getName() {
         return this.name;
      }
   }

   @FunctionalInterface
   private interface ThrowingFunction<T, R> {
      R apply(T var1) throws IOException;
   }
}
