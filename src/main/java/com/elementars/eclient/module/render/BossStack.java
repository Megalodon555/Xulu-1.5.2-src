package com.elementars.eclient.module.render;

import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.Pair;
import com.elementars.eclient.config.Value;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.BossInfoClient;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class BossStack extends Module {
   public static Value<String> mode;
   private static Value<Float> scale;
   private static final ResourceLocation GUI_BARS_TEXTURES = new ResourceLocation("textures/gui/bars.png");

   public BossStack() {
      super("BossStack", "Stacks boss bars", 0, Category.RENDER, true);
      mode = this.register(new Value<>("Mode", this, "Stack", new ArrayList<>(Arrays.asList("Remove", "Stack", "Minimize"))));
      scale = this.register(new Value<>("Scale", this, 0.5F, 0.0F, 1.0F));
   }

   @Override
   public void onEnable() {
      MinecraftForge.EVENT_BUS.register(this);
   }

   @Override
   public void onDisable() {
      MinecraftForge.EVENT_BUS.unregister(this);
   }

   @SubscribeEvent
   public void render(Pre event) {
      if (mode.getValue().equalsIgnoreCase("Minimize")) {
         Map<UUID, BossInfoClient> map = Minecraft.getMinecraft().ingameGUI.getBossOverlay().mapBossInfos;
         if (map == null) {
            return;
         }

         ScaledResolution scaledresolution = new ScaledResolution(Minecraft.getMinecraft());
         int i = scaledresolution.getScaledWidth();
         int j = 12;

         for (Entry<UUID, BossInfoClient> entry : map.entrySet()) {
            BossInfoClient info = entry.getValue();
            String text = info.getName().getFormattedText();
            int k = (int)(i / scale.getValue() / 2.0F - 91.0F);
            GL11.glScaled(scale.getValue().floatValue(), scale.getValue().floatValue(), 1.0);
            if (!event.isCanceled()) {
               GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               Minecraft.getMinecraft().getTextureManager().bindTexture(GUI_BARS_TEXTURES);
               Minecraft.getMinecraft().ingameGUI.getBossOverlay().render(k, j, info);
               Minecraft.getMinecraft()
                  .fontRenderer
                  .drawStringWithShadow(text, i / scale.getValue() / 2.0F - Minecraft.getMinecraft().fontRenderer.getStringWidth(text) / 2, j - 9, 16777215);
            }

            GL11.glScaled(1.0 / scale.getValue().floatValue(), 1.0 / scale.getValue().floatValue(), 1.0);
            j += 10 + Minecraft.getMinecraft().fontRenderer.FONT_HEIGHT;
         }
      } else if (mode.getValue().equalsIgnoreCase("Stack")) {
         Map<UUID, BossInfoClient> map = Minecraft.getMinecraft().ingameGUI.getBossOverlay().mapBossInfos;
         HashMap<String, Pair<BossInfoClient, Integer>> to = new HashMap<>();

         for (Entry<UUID, BossInfoClient> entry : map.entrySet()) {
            String s = entry.getValue().getName().getFormattedText();
            if (to.containsKey(s)) {
               Pair<BossInfoClient, Integer> p = to.get(s);
               p = new Pair<>(p.getKey(), p.getValue() + 1);
               to.put(s, p);
            } else {
               Pair<BossInfoClient, Integer> p = new Pair<>(entry.getValue(), 1);
               to.put(s, p);
            }
         }

         ScaledResolution scaledresolution = new ScaledResolution(Minecraft.getMinecraft());
         int i = scaledresolution.getScaledWidth();
         int j = 12;

         for (Entry<String, Pair<BossInfoClient, Integer>> entryx : to.entrySet()) {
            String text = entryx.getKey();
            BossInfoClient info = entryx.getValue().getKey();
            int a = entryx.getValue().getValue();
            text = text + " x" + a;
            int k = (int)(i / scale.getValue() / 2.0F - 91.0F);
            GL11.glScaled(scale.getValue().floatValue(), scale.getValue().floatValue(), 1.0);
            if (!event.isCanceled()) {
               GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               Minecraft.getMinecraft().getTextureManager().bindTexture(GUI_BARS_TEXTURES);
               Minecraft.getMinecraft().ingameGUI.getBossOverlay().render(k, j, info);
               Minecraft.getMinecraft()
                  .fontRenderer
                  .drawStringWithShadow(text, i / scale.getValue() / 2.0F - Minecraft.getMinecraft().fontRenderer.getStringWidth(text) / 2, j - 9, 16777215);
            }

            GL11.glScaled(1.0 / scale.getValue().floatValue(), 1.0 / scale.getValue().floatValue(), 1.0);
            j += 10 + Minecraft.getMinecraft().fontRenderer.FONT_HEIGHT;
         }
      }
   }
}
