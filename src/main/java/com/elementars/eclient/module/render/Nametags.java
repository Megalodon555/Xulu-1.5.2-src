package com.elementars.eclient.module.render;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.command.Command;
import com.elementars.eclient.enemy.Enemies;
import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.friend.Friends;
import com.elementars.eclient.friend.Nicknames;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.module.combat.PopCounter;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.ColourHolder;
import com.elementars.eclient.util.RenderUtils;
import com.elementars.eclient.util.Wrapper;
import com.elementars.eclient.util.XuluTessellator;
import com.mojang.realmsclient.gui.ChatFormatting;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

public class Nametags extends Module {
   private final RenderUtils renderUtils = new RenderUtils();
   private final Value<Boolean> outline = this.register(new Value<>("Outline", this, true));
   private final Value<Boolean> Orainbow = this.register(new Value<>("Outline Rainbow", this, false));
   private final Value<Integer> Ored = this.register(new Value<>("Outline Red", this, 0, 0, 255));
   private final Value<Integer> Ogreen = this.register(new Value<>("Outline Green", this, 0, 0, 255));
   private final Value<Integer> Oblue = this.register(new Value<>("Outline Blue", this, 0, 0, 255));
   private final Value<Integer> Oalpha = this.register(new Value<>("Outline Alpha", this, 150, 0, 255));
   private final Value<Float> Owidth = this.register(new Value<>("Outline Width", this, 1.5F, 0.0F, 3.0F));
   private final Value<Boolean> reversed = this.register(new Value<>("Reversed", this, false));
   private final Value<Boolean> reversedHand = this.register(new Value<>("Reversed Hand", this, false));
   private final Value<Boolean> cf = this.register(new Value<>("Custom Font", this, false));
   private final Value<Boolean> max = this.register(new Value<>("Show Max Enchants", this, true));
   private final Value<Boolean> maxText = this.register(new Value<>("Show Max Text", this, true));
   private final Value<Boolean> health = this.register(new Value<>("Health", this, true));
   private final Value<Boolean> gameMode = this.register(new Value<>("GameMode", this, true));
   private final Value<Boolean> ping = this.register(new Value<>("Ping", this, true));
   private final Value<Boolean> pingColor = this.register(new Value<>("Ping Color", this, true));
   private final Value<Boolean> armor = this.register(new Value<>("Armor", this, true));
   private final Value<Boolean> durability = this.register(new Value<>("Durability", this, true));
   private final Value<Boolean> item = this.register(new Value<>("Item Name", this, true));
   private final Value<Boolean> invisibles = this.register(new Value<>("Invisibles", this, false));
   private final Value<Boolean> pops = this.register(new Value<>("Pop Count", this, true));
   private final Value<Float> scale = this.register(new Value<>("Scale", this, 0.05F, 0.01F, 0.09F));
   private final Value<Float> height = this.register(new Value<>("Height", this, 2.5F, 0.5F, 5.0F));
   private final Value<String> friendMode = this.register(new Value<>("Friend Mode", this, "Text", new ArrayList<>(Arrays.asList("Text", "Box"))));
   private final Value<Boolean> friends = this.register(new Value<>("Friends", this, true));
   private final Value<Boolean> enemies = this.register(new Value<>("Enemies", this, true));
   private final Value<Integer> red = this.register(new Value<>("Friend Red", this, 0, 0, 255));
   private final Value<Integer> green = this.register(new Value<>("Friend Green", this, 130, 0, 255));
   private final Value<Integer> blue = this.register(new Value<>("Friend Blue", this, 130, 0, 255));
   private final Value<Integer> Ered = this.register(new Value<>("Enemy Red", this, 200, 0, 255));
   private final Value<Integer> Egreen = this.register(new Value<>("Enemy Green", this, 0, 0, 255));
   private final Value<Integer> Eblue = this.register(new Value<>("Enemy Blue", this, 0, 0, 255));
   public static Nametags INSTANCE;
   private ICamera camera = new Frustum();
   boolean shownItem;

   public Nametags() {
      super("NameTags", "Enhances nametags", 0, Category.RENDER, true);
      INSTANCE = this;
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      if (mc.player != null) {
         double d3 = mc.player.lastTickPosX + (mc.player.posX - mc.player.lastTickPosX) * event.getPartialTicks();
         double d4 = mc.player.lastTickPosY + (mc.player.posY - mc.player.lastTickPosY) * event.getPartialTicks();
         double d5 = mc.player.lastTickPosZ + (mc.player.posZ - mc.player.lastTickPosZ) * event.getPartialTicks();
         this.camera.setPosition(d3, d4, d5);
         List<EntityPlayer> players = new ArrayList<>(mc.world.playerEntities);
         players.sort(Comparator.<EntityPlayer, Float>comparing(entityPlayer -> mc.player.getDistance((EntityPlayer)entityPlayer)).reversed());

         for (EntityPlayer p : players) {
            NetworkPlayerInfo npi = mc.player.connection.getPlayerInfo(p.getGameProfile().getId());
            if (this.camera.isBoundingBoxInFrustum(p.getEntityBoundingBox()) && p != mc.getRenderViewEntity() && p.isEntityAlive()) {
               double pX = p.lastTickPosX + (p.posX - p.lastTickPosX) * mc.timer.renderPartialTicks - mc.renderManager.renderPosX;
               double pY = p.lastTickPosY + (p.posY - p.lastTickPosY) * mc.timer.renderPartialTicks - mc.renderManager.renderPosY;
               double pZ = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * mc.timer.renderPartialTicks - mc.renderManager.renderPosZ;
               if ((npi == null || !this.getShortName(npi.getGameType().getName()).equalsIgnoreCase("SP") || this.invisibles.getValue())
                  && !p.getName().startsWith("Body #")) {
                  this.renderNametag(p, pX, pY, pZ);
               }
            }
         }
      }
   }

   public String getShortName(String gameType) {
      if (gameType.equalsIgnoreCase("survival")) {
         return "S";
      } else if (gameType.equalsIgnoreCase("creative")) {
         return "C";
      } else if (gameType.equalsIgnoreCase("adventure")) {
         return "A";
      } else {
         return gameType.equalsIgnoreCase("spectator") ? "SP" : "NONE";
      }
   }

   public String getHealth(float health) {
      if (health > 18.0F) {
         return "a";
      } else if (health > 16.0F) {
         return "2";
      } else if (health > 12.0F) {
         return "e";
      } else if (health > 8.0F) {
         return "6";
      } else {
         return health > 5.0F ? "c" : "4";
      }
   }

   public String getPing(float ping) {
      if (ping > 200.0F) {
         return "c";
      } else {
         return ping > 100.0F ? "e" : "a";
      }
   }

   private String getName(EntityPlayer player) {
      return Nicknames.hasNickname(player.getName()) ? Nicknames.getNickname(player.getName()) : player.getName();
   }

   public void renderNametag(EntityPlayer player, double x, double y, double z) {
      int l4 = 0;
      this.shownItem = false;
      GlStateManager.pushMatrix();
      FontRenderer var13 = Wrapper.getMinecraft().fontRenderer;
      NetworkPlayerInfo npi = mc.player.connection.getPlayerInfo(player.getGameProfile().getId());
      boolean isFriend = Friends.isFriend(player.getName()) && this.friends.getValue();
      boolean isEnemy = Enemies.isEnemy(player.getName()) && this.enemies.getValue();
      String name = (
            (isFriend || isEnemy) && this.friendMode.getValue().equalsIgnoreCase("Text")
               ? Command.SECTIONSIGN() + (isFriend ? "b" : "c")
               : (player.isSneaking() ? Command.SECTIONSIGN() + "9" : Command.SECTIONSIGN() + "r")
         )
         + this.getName(player)
         + (this.gameMode.getValue() && npi != null ? " [" + this.getShortName(npi.getGameType().getName()) + "]" : "")
         + (
            this.ping.getValue() && npi != null
               ? " " + (this.pingColor.getValue() ? Command.SECTIONSIGN() + this.getPing(npi.getResponseTime()) : "") + npi.getResponseTime() + "ms"
               : ""
         )
         + (
            this.health.getValue()
               ? " "
                  + Command.SECTIONSIGN()
                  + this.getHealth(player.getHealth() + player.getAbsorptionAmount())
                  + MathHelper.ceil(player.getHealth() + player.getAbsorptionAmount())
               : ""
         )
         + (
            PopCounter.INSTANCE.popMap.containsKey(player) && this.pops.getValue()
               ? " " + ChatFormatting.DARK_RED + "-" + PopCounter.INSTANCE.popMap.get(player)
               : ""
         );
      name = name.replace(".0", "");
      float distance = mc.player.getDistance(player);
      float var15 = (distance / 5.0F <= 2.0F ? 2.0F : distance / 5.0F * (this.scale.getValue() * 10.0F + 1.0F)) * 2.5F * (this.scale.getValue() / 10.0F);
      float var14 = this.scale.getValue() * this.getNametagSize(player);
      GL11.glTranslated(
         (float)x, (float)y + this.height.getValue() - (player.isSneaking() ? 0.4 : 0.0) + (distance / 5.0F > 2.0F ? distance / 12.0F - 0.7 : 0.0), (float)z
      );
      GL11.glNormal3f(0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-mc.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(mc.renderManager.playerViewX, mc.gameSettings.thirdPersonView == 2 ? -1.0F : 1.0F, 0.0F, 0.0F);
      GL11.glScalef(-var15, -var15, var15);
      this.renderUtils.disableGlCap(2896, 2929);
      this.renderUtils.enableGlCap(3042);
      GL11.glBlendFunc(770, 771);
      int width;
      if (this.cf.getValue()) {
         width = Xulu.cFontRenderer.getStringWidth(name) / 2 + 1;
      } else {
         width = var13.getStringWidth(name) / 2;
      }

      int color = (isFriend || isEnemy) && this.friendMode.getValue().equalsIgnoreCase("Box")
         ? (
            isFriend
               ? new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue()).getRGB()
               : new Color(this.Ered.getValue(), this.Egreen.getValue(), this.Eblue.getValue()).getRGB()
         )
         : ColorUtils.Colors.BLACK;
      int outlineColor = new Color(this.Ored.getValue(), this.Ogreen.getValue(), this.Oblue.getValue(), this.Oalpha.getValue()).getRGB();
      if (this.Orainbow.getValue()) {
         outlineColor = ColorUtils.changeAlpha(Xulu.rgb, this.Oalpha.getValue());
      }

      Gui.drawRect(-width - 2, 10, width + 1, 20, ColorUtils.changeAlpha(color, 120));
      if (this.outline.getValue()) {
         XuluTessellator.drawOutlineLine(-width - 2, 10.0, width + 1, 20.0, this.Owidth.getValue(), outlineColor);
      }

      if (this.cf.getValue()) {
         Xulu.cFontRenderer.drawStringWithShadow(name, -width, 10.0, -1);
      } else {
         mc.fontRenderer.drawStringWithShadow(name, -width, 11.0F, -1);
      }

      if (this.armor.getValue()) {
         int xOffset = -6;
         int count = 0;

         for (ItemStack armourStack : player.inventory.armorInventory) {
            if (armourStack != null) {
               xOffset -= 8;
               if (armourStack.getItem() != Items.AIR) {
                  count++;
               }
            }
         }

         if (player.getHeldItemOffhand().getItem() != Items.AIR) {
            count++;
         }

         int cacheX = xOffset - 8;
         xOffset += 8 * (5 - count) - (count == 0 ? 4 : 0);
         if (this.reversedHand.getValue() ? player.getHeldItemOffhand().getItem() != Items.AIR : player.getHeldItemMainhand().getItem() != Items.AIR) {
            xOffset -= 8;
            if (this.reversedHand.getValue()) {
               ItemStack renderStack = player.getHeldItemOffhand().copy();
               this.renderItem(player, renderStack, xOffset, -10, cacheX, false);
            } else {
               ItemStack renderStack = player.getHeldItemMainhand().copy();
               this.renderItem(player, renderStack, xOffset, -10, cacheX, true);
            }

            xOffset += 16;
         } else if (!this.reversedHand.getValue()) {
            this.shownItem = true;
         }

         if (this.reversed.getValue()) {
            for (int index = 0; index <= 3; index++) {
               ItemStack armourStackx = (ItemStack)player.inventory.armorInventory.get(index);
               if (armourStackx != null && armourStackx.getItem() != Items.AIR) {
                  ItemStack renderStack1 = armourStackx.copy();
                  this.renderItem(player, renderStack1, xOffset, -10, cacheX, false);
                  xOffset += 16;
               }
            }
         } else {
            for (int indexx = 3; indexx >= 0; indexx--) {
               ItemStack armourStackx = (ItemStack)player.inventory.armorInventory.get(indexx);
               if (armourStackx != null && armourStackx.getItem() != Items.AIR) {
                  ItemStack renderStack1 = armourStackx.copy();
                  this.renderItem(player, renderStack1, xOffset, -10, cacheX, false);
                  xOffset += 16;
               }
            }
         }

         if (this.reversedHand.getValue() ? player.getHeldItemMainhand().getItem() != Items.AIR : player.getHeldItemOffhand().getItem() != Items.AIR) {
            xOffset += 0;
            if (this.reversedHand.getValue()) {
               ItemStack renderOffhand = player.getHeldItemMainhand().copy();
               this.renderItem(player, renderOffhand, xOffset, -10, cacheX, true);
            } else {
               ItemStack renderOffhand = player.getHeldItemOffhand().copy();
               this.renderItem(player, renderOffhand, xOffset, -10, cacheX, false);
            }

            xOffset += 8;
         }

         GlStateManager.enableAlpha();
         GlStateManager.disableBlend();
         GlStateManager.enableTexture2D();
      } else if (this.durability.getValue()) {
         int xOffset = -6;
         int count = 0;

         for (ItemStack armourStackx : player.inventory.armorInventory) {
            if (armourStackx != null) {
               xOffset -= 8;
               if (armourStackx.getItem() != Items.AIR) {
                  count++;
               }
            }
         }

         if (player.getHeldItemOffhand().getItem() != Items.AIR) {
            count++;
         }

         int cacheXx = xOffset - 8;
         xOffset += 8 * (5 - count) - (count == 0 ? 4 : 0);
         if (this.reversed.getValue()) {
            for (int indexxx = 0; indexxx <= 3; indexxx++) {
               ItemStack armourStackxx = (ItemStack)player.inventory.armorInventory.get(indexxx);
               if (armourStackxx != null && armourStackxx.getItem() != Items.AIR) {
                  ItemStack renderStack1 = armourStackxx.copy();
                  this.renderDurabilityText(player, renderStack1, xOffset, -10);
                  xOffset += 16;
               }
            }
         } else {
            for (int indexxxx = 3; indexxxx >= 0; indexxxx--) {
               ItemStack armourStackxx = (ItemStack)player.inventory.armorInventory.get(indexxxx);
               if (armourStackxx != null && armourStackxx.getItem() != Items.AIR) {
                  ItemStack renderStack1 = armourStackxx.copy();
                  this.renderDurabilityText(player, renderStack1, xOffset, -10);
                  xOffset += 16;
               }
            }
         }

         GlStateManager.enableAlpha();
         GlStateManager.disableBlend();
         GlStateManager.enableTexture2D();
      }

      this.renderUtils.resetCaps();
      GlStateManager.resetColor();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPopMatrix();
   }

   public float getNametagSize(EntityLivingBase player) {
      ScaledResolution scaledRes = new ScaledResolution(mc);
      double twoDscale = scaledRes.getScaleFactor() / Math.pow(scaledRes.getScaleFactor(), 2.0);
      return (float)twoDscale + mc.player.getDistance(player) / 7.0F;
   }

   public void drawBorderRect(float left, float top, float right, float bottom, int bcolor, int icolor, float f) {
      drawGuiRect(left + f, top + f, right - f, bottom - f, icolor);
      drawGuiRect(left, top, left + f, bottom, bcolor);
      drawGuiRect(left + f, top, right, top + f, bcolor);
      drawGuiRect(left + f, bottom - f, right, bottom, bcolor);
      drawGuiRect(right - f, top + f, right, bottom - f, bcolor);
   }

   public static void drawGuiRect(double x1, double y1, double x2, double y2, int color) {
      float red = (color >> 24 & 0xFF) / 255.0F;
      float green = (color >> 16 & 0xFF) / 255.0F;
      float blue = (color >> 8 & 0xFF) / 255.0F;
      float alpha = (color & 0xFF) / 255.0F;
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(2848);
      GL11.glPushMatrix();
      GL11.glColor4f(green, blue, alpha, red);
      GL11.glBegin(7);
      GL11.glVertex2d(x2, y1);
      GL11.glVertex2d(x1, y1);
      GL11.glVertex2d(x1, y2);
      GL11.glVertex2d(x2, y2);
      GL11.glEnd();
      GL11.glPopMatrix();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
   }

   public static void fakeGuiRect(double left, double top, double right, double bottom, int color) {
      if (left < right) {
         double i = left;
         left = right;
         right = i;
      }

      if (top < bottom) {
         double j = top;
         top = bottom;
         bottom = j;
      }

      float f3 = (color >> 24 & 0xFF) / 255.0F;
      float f = (color >> 16 & 0xFF) / 255.0F;
      float f1 = (color >> 8 & 0xFF) / 255.0F;
      float f2 = (color & 0xFF) / 255.0F;
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferbuilder = tessellator.getBuffer();
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
      GlStateManager.color(f, f1, f2, f3);
      bufferbuilder.begin(7, DefaultVertexFormats.POSITION);
      bufferbuilder.pos(left, bottom, 0.0).endVertex();
      bufferbuilder.pos(right, bottom, 0.0).endVertex();
      bufferbuilder.pos(right, top, 0.0).endVertex();
      bufferbuilder.pos(left, top, 0.0).endVertex();
      tessellator.draw();
      GlStateManager.enableTexture2D();
      GlStateManager.disableBlend();
   }

   public static void drawBorderedRect(double x, double y, double x1, double y1, double width, int internalColor, int borderColor) {
      GlStateManager.pushMatrix();
      enableGL2D();
      fakeGuiRect(x + width, y + width, x1 - width, y1 - width, internalColor);
      fakeGuiRect(x + width, y, x1 - width, y + width, borderColor);
      fakeGuiRect(x, y, x + width, y1, borderColor);
      fakeGuiRect(x1 - width, y, x1, y1, borderColor);
      fakeGuiRect(x + width, y1 - width, x1 - width, y1, borderColor);
      disableGL2D();
      GlStateManager.popMatrix();
   }

   public void renderItem(EntityPlayer player, ItemStack stack, int x, int y, int nameX, boolean showHeldItemText) {
      GL11.glPushMatrix();
      GL11.glDepthMask(true);
      GlStateManager.clear(256);
      GlStateManager.disableDepth();
      GlStateManager.enableDepth();
      RenderHelper.enableStandardItemLighting();
      mc.getRenderItem().zLevel = -100.0F;
      GlStateManager.scale(1.0F, 1.0F, 0.01F);
      mc.getRenderItem().renderItemAndEffectIntoGUI(stack, x, y / 2 - 12);
      if (this.durability.getValue()) {
         mc.getRenderItem().renderItemOverlays(mc.fontRenderer, stack, x, y / 2 - 12);
      }

      mc.getRenderItem().zLevel = 0.0F;
      GlStateManager.scale(1.0F, 1.0F, 1.0F);
      RenderHelper.disableStandardItemLighting();
      GlStateManager.enableAlpha();
      GlStateManager.disableBlend();
      GlStateManager.disableLighting();
      GlStateManager.scale(0.5, 0.5, 0.5);
      GlStateManager.disableDepth();
      this.renderEnchantText(player, stack, x, y - 18);
      if (!this.shownItem && this.item.getValue() && showHeldItemText) {
         if (this.cf.getValue()) {
            Xulu.cFontRenderer
               .drawStringWithShadow(
                  stack.getDisplayName().equalsIgnoreCase("Air") ? "" : stack.getDisplayName(),
                  nameX * 2 + 95 - Xulu.cFontRenderer.getStringWidth(stack.getDisplayName()) / 2,
                  y - 37,
                  -1
               );
         } else {
            mc.fontRenderer
               .drawStringWithShadow(
                  stack.getDisplayName().equalsIgnoreCase("Air") ? "" : stack.getDisplayName(),
                  nameX * 2 + 95 - mc.fontRenderer.getStringWidth(stack.getDisplayName()) / 2,
                  y - 37,
                  -1
               );
         }

         this.shownItem = true;
      }

      GlStateManager.enableDepth();
      GlStateManager.scale(2.0F, 2.0F, 2.0F);
      GL11.glPopMatrix();
   }

   public boolean isMaxEnchants(ItemStack stack) {
      NBTTagList enchants = stack.getEnchantmentTagList();
      List<String> enchantments = new ArrayList<>();
      int count = 0;
      if (enchants != null) {
         for (int index = 0; index < enchants.tagCount(); index++) {
            short id = enchants.getCompoundTagAt(index).getShort("id");
            short level = enchants.getCompoundTagAt(index).getShort("lvl");
            Enchantment enc = Enchantment.getEnchantmentByID(id);
            if (enc != null) {
               enchantments.add(enc.getTranslatedName(level));
            }
         }

         if (stack.getItem() == Items.DIAMOND_HELMET) {
            int maxnum = 5;

            for (String s : enchantments) {
               if (s.equalsIgnoreCase("Protection IV")) {
                  count++;
               }

               if (s.equalsIgnoreCase("Respiration III")) {
                  count++;
               }

               if (s.equalsIgnoreCase("Aqua Affinity")) {
                  count++;
               }

               if (s.equalsIgnoreCase("Unbreaking III")) {
                  count++;
               }

               if (s.equalsIgnoreCase("Mending")) {
                  count++;
               }
            }

            return count >= maxnum;
         } else if (stack.getItem() == Items.DIAMOND_CHESTPLATE) {
            int maxnum = 3;

            for (String s : enchantments) {
               if (s.equalsIgnoreCase("Protection IV")) {
                  count++;
               }

               if (s.equalsIgnoreCase("Unbreaking III")) {
                  count++;
               }

               if (s.equalsIgnoreCase("Mending")) {
                  count++;
               }
            }

            return count >= maxnum;
         } else if (stack.getItem() == Items.DIAMOND_LEGGINGS) {
            int maxnum = 3;

            for (String s : enchantments) {
               if (s.equalsIgnoreCase("Blast Protection IV")) {
                  count++;
               }

               if (s.equalsIgnoreCase("Unbreaking III")) {
                  count++;
               }

               if (s.equalsIgnoreCase("Mending")) {
                  count++;
               }
            }

            return count >= maxnum;
         } else if (stack.getItem() == Items.DIAMOND_BOOTS) {
            int maxnum = 5;

            for (String s : enchantments) {
               if (s.equalsIgnoreCase("Protection IV")) {
                  count++;
               }

               if (s.equalsIgnoreCase("Feather Falling IV")) {
                  count++;
               }

               if (s.equalsIgnoreCase("Depth Strider III")) {
                  count++;
               }

               if (s.equalsIgnoreCase("Unbreaking III")) {
                  count++;
               }

               if (s.equalsIgnoreCase("Mending")) {
                  count++;
               }
            }

            return count >= maxnum;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void renderDurabilityText(EntityPlayer player, ItemStack stack, int x, int y) {
      GL11.glPushMatrix();
      GL11.glDepthMask(true);
      GlStateManager.clear(256);
      GlStateManager.disableDepth();
      GlStateManager.enableDepth();
      RenderHelper.enableStandardItemLighting();
      GlStateManager.scale(1.0F, 1.0F, 0.01F);
      GlStateManager.scale(1.0F, 1.0F, 1.0F);
      RenderHelper.disableStandardItemLighting();
      GlStateManager.enableAlpha();
      GlStateManager.disableBlend();
      GlStateManager.disableLighting();
      GlStateManager.scale(0.5, 0.5, 0.5);
      GlStateManager.disableDepth();
      if (stack.getItem() instanceof ItemArmor || stack.getItem() instanceof ItemSword || stack.getItem() instanceof ItemTool) {
         float green = ((float)stack.getMaxDamage() - stack.getItemDamage()) / stack.getMaxDamage();
         float red = 1.0F - green;
         int dmg = 100 - (int)(red * 100.0F);
         if (this.cf.getValue()) {
            Xulu.cFontRenderer.drawStringWithShadow(dmg + "%", x * 2 + 4, y - 10, ColourHolder.toHex((int)(red * 255.0F), (int)(green * 255.0F), 0));
         } else {
            mc.fontRenderer.drawStringWithShadow(dmg + "%", x * 2 + 4, y - 10, ColourHolder.toHex((int)(red * 255.0F), (int)(green * 255.0F), 0));
         }
      }

      GlStateManager.enableDepth();
      GlStateManager.scale(2.0F, 2.0F, 2.0F);
      GL11.glPopMatrix();
   }

   public void renderEnchantText(EntityPlayer player, ItemStack stack, int x, int y) {
      int encY = y;
      int yCount = y;
      if ((stack.getItem() instanceof ItemArmor || stack.getItem() instanceof ItemSword || stack.getItem() instanceof ItemTool) && this.durability.getValue()) {
         float green = ((float)stack.getMaxDamage() - stack.getItemDamage()) / stack.getMaxDamage();
         float red = 1.0F - green;
         int dmg = 100 - (int)(red * 100.0F);
         if (this.cf.getValue()) {
            Xulu.cFontRenderer.drawStringWithShadow(dmg + "%", x * 2 + 4, y - 10, ColourHolder.toHex((int)(red * 255.0F), (int)(green * 255.0F), 0));
         } else {
            mc.fontRenderer.drawStringWithShadow(dmg + "%", x * 2 + 4, y - 10, ColourHolder.toHex((int)(red * 255.0F), (int)(green * 255.0F), 0));
         }
      }

      if (this.max.getValue() && this.isMaxEnchants(stack)) {
         GL11.glPushMatrix();
         GL11.glScalef(1.0F, 1.0F, 0.0F);
         if (this.maxText.getValue()) {
            if (this.cf.getValue()) {
               Xulu.cFontRenderer.drawStringWithShadow("Max", x * 2 + 7, y + 24, ColorUtils.Colors.RED);
            } else {
               mc.fontRenderer.drawStringWithShadow("Max", x * 2 + 7, y + 24, ColorUtils.Colors.RED);
            }
         }

         GL11.glScalef(1.0F, 1.0F, 1.0F);
         GL11.glPopMatrix();
      } else {
         NBTTagList enchants = stack.getEnchantmentTagList();
         if (enchants != null) {
            for (int index = 0; index < enchants.tagCount(); index++) {
               short id = enchants.getCompoundTagAt(index).getShort("id");
               short level = enchants.getCompoundTagAt(index).getShort("lvl");
               Enchantment enc = Enchantment.getEnchantmentByID(id);
               if (enc != null && !enc.isCurse()) {
                  String encName = level == 1
                     ? enc.getTranslatedName(level).substring(0, 3).toLowerCase()
                     : enc.getTranslatedName(level).substring(0, 2).toLowerCase() + level;
                  encName = encName.substring(0, 1).toUpperCase() + encName.substring(1);
                  GL11.glPushMatrix();
                  GL11.glScalef(1.0F, 1.0F, 0.0F);
                  if (this.cf.getValue()) {
                     Xulu.cFontRenderer.drawStringWithShadow(encName, x * 2 + 3, yCount, -1);
                  } else {
                     mc.fontRenderer.drawStringWithShadow(encName, x * 2 + 3, yCount, -1);
                  }

                  GL11.glScalef(1.0F, 1.0F, 1.0F);
                  GL11.glPopMatrix();
                  encY += 8;
                  yCount += 8;
               }
            }
         }
      }
   }

   public static void enableGL2D() {
      GL11.glDisable(2929);
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 771);
      GL11.glDepthMask(true);
      GL11.glEnable(2848);
      GL11.glHint(3154, 4354);
      GL11.glHint(3155, 4354);
   }

   public static void disableGL2D() {
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glDisable(2848);
      GL11.glHint(3154, 4352);
      GL11.glHint(3155, 4352);
   }
}
