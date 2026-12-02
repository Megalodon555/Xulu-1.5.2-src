package com.elementars.eclient.module.render;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.command.Command;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventPlayerConnect;
import com.elementars.eclient.event.events.LocalPlayerUpdateEvent;
import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.ColorTextUtils;
import com.elementars.eclient.util.ColorUtils;
import com.elementars.eclient.util.Pair;
import com.elementars.eclient.util.RenderUtils;
import com.elementars.eclient.util.SpotSet;
import com.elementars.eclient.util.Wrapper;
import com.elementars.eclient.util.XuluTessellator;
import com.mojang.realmsclient.gui.ChatFormatting;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.util.UUID;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Unload;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class LogoutSpots extends Module {
   private final RenderUtils renderUtils = new RenderUtils();
   private final Value<Boolean> cf = this.register(new Value<>("Custom Font", this, false));
   private final Value<Boolean> render = this.register(new Value<>("Render", this, true));
   private final Value<Boolean> box = this.register(new Value<>("Box", this, false));
   private final Value<Boolean> coords = this.register(new Value<>("Coordinates", this, true));
   private final Value<Integer> max_distance = this.register(new Value<>("Max Distance", this, 320, 0, 1000));
   private final Value<Boolean> print_message = this.register(new Value<>("Print Message", this, true));
   private final Value<Boolean> watermark = this.register(new Value<>("Watermark", this, true));
   private final Value<String> color = this.register(new Value<>("Color", this, "White", ColorTextUtils.colors));
   private final Value<Integer> red = this.register(new Value<>("Red", this, 255, 0, 255));
   private final Value<Integer> green = this.register(new Value<>("Green", this, 0, 0, 255));
   private final Value<Integer> blue = this.register(new Value<>("Blue", this, 0, 0, 255));
   private final SpotSet spots = new SpotSet();

   public LogoutSpots() {
      super("LogoutSpot", "show where a player logs out", 0, Category.RENDER, true);
   }

   private void reset() {
      synchronized (this.spots) {
         this.spots.clear();
      }
   }

   @Override
   public void onEnable() {
      EVENT_BUS.register(this);
   }

   @Override
   public void onDisable() {
      EVENT_BUS.unregister(this);
      this.reset();
   }

   @EventTarget
   public void onPlayerConnect(EventPlayerConnect.Join event) {
      synchronized (this.spots) {
         Pair<Boolean, LogoutSpots.LogoutPos> check = this.spots.removeIfReturn(spot -> spot.getId().equals(event.getUuid()));
         if (check.getKey() && this.print_message.getValue()) {
            double x = check.getValue().player.lastTickPosX;
            double y = check.getValue().player.lastTickPosY;
            double z = check.getValue().player.lastTickPosZ;
            if (this.watermark.getValue()) {
               Command.sendChatMessage(
                  ColorTextUtils.getColor(this.color.getValue()) + String.format("%s has joined (%s, %s, %s)!", event.getName(), (int)x, (int)y, (int)z)
               );
            } else {
               Command.sendRawChatMessage(
                  ColorTextUtils.getColor(this.color.getValue()) + String.format("%s has joined (%s, %s, %s)!", event.getName(), (int)x, (int)y, (int)z)
               );
            }
         }
      }
   }

   @EventTarget
   public void onPlayerDisconnect(EventPlayerConnect.Leave event) {
      if (mc.world != null) {
         EntityPlayer player = mc.world.getPlayerEntityByUUID(event.getUuid());
         if (player != null && mc.player != null && !mc.player.equals(player)) {
            AxisAlignedBB bb = player.getEntityBoundingBox();
            synchronized (this.spots) {
               if (this.spots
                     .add(
                        new LogoutSpots.LogoutPos(
                           event.getUuid(), player.getName(), new Vec3d(bb.maxX, bb.maxY, bb.maxZ), new Vec3d(bb.minX, bb.minY, bb.minZ), bb, player
                        )
                     )
                  && this.print_message.getValue()) {
                  if (this.watermark.getValue()) {
                     Command.sendChatMessage(ColorTextUtils.getColor(this.color.getValue()) + String.format("%s has disconnected!", player.getName()));
                  } else {
                     Command.sendRawChatMessage(ColorTextUtils.getColor(this.color.getValue()) + String.format("%s has disconnected!", player.getName()));
                  }
               }
            }
         }
      }
   }

   public void renderNametag(EntityPlayer player, double x, double y, double z) {
      GlStateManager.pushMatrix();
      FontRenderer var13 = Wrapper.getMinecraft().fontRenderer;
      String name = player.getName()
         + " "
         + (
            this.coords.getValue()
               ? ChatFormatting.GRAY + "(" + (int)player.posX + ", " + (int)player.posY + ", " + (int)player.posZ + ")"
               : ChatFormatting.GRAY + "" + Math.round(mc.player.getDistance(player))
         );
      name = name.replace(".0", "");
      float distance = mc.player.getDistance(player);
      float var15 = (distance / 5.0F <= 2.0F ? 2.0F : distance / 5.0F * 1.5075471F) * 2.5F * 0.005075472F;
      GL11.glTranslated((float)x, (float)y + 2.5 + (distance / 5.0F > 2.0F ? distance / 12.0F - 0.7 : 0.0), (float)z);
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

      if (this.box.getValue()) {
         Gui.drawRect(-width - 2, 10, width + 1, 20, ColorUtils.changeAlpha(ColorUtils.Colors.BLACK, 120));
      }

      if (this.cf.getValue()) {
         Xulu.cFontRenderer.drawStringWithShadow(name, -width, 10.0, new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue()).getRGB());
      } else {
         mc.fontRenderer.drawStringWithShadow(name, -width, 11.0F, new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue()).getRGB());
      }

      this.renderUtils.resetCaps();
      GlStateManager.resetColor();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPopMatrix();
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      if (this.render.getValue()) {
         GlStateManager.pushMatrix();
         synchronized (this.spots) {
            this.spots
               .forEach(
                  logoutPos -> {
                     double x = logoutPos.lastTickPosX + (logoutPos.posX - logoutPos.lastTickPosX) * mc.timer.renderPartialTicks - mc.renderManager.renderPosX;
                     double y = logoutPos.lastTickPosY + (logoutPos.posY - logoutPos.lastTickPosY) * mc.timer.renderPartialTicks - mc.renderManager.renderPosY;
                     double z = logoutPos.lastTickPosZ + (logoutPos.posZ - logoutPos.lastTickPosZ) * mc.timer.renderPartialTicks - mc.renderManager.renderPosZ;
                     AxisAlignedBB entityBox = logoutPos.bb;
                     AxisAlignedBB axisAlignedBB = new AxisAlignedBB(
                        entityBox.minX - logoutPos.posX + x - 0.05,
                        entityBox.minY - logoutPos.posY + y,
                        entityBox.minZ - logoutPos.posZ + z - 0.05,
                        entityBox.maxX - logoutPos.posX + x + 0.05,
                        entityBox.maxY - logoutPos.posY + y + 0.15,
                        entityBox.maxZ - logoutPos.posZ + z + 0.05
                     );
                     XuluTessellator.drawBoundingBox(axisAlignedBB, 1.5F, new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue()).getRGB());
                     this.renderNametag(logoutPos.player, x, y, z);
                  }
               );
         }

         GlStateManager.popMatrix();
      }
   }

   @EventTarget
   public void onPlayerUpdate(LocalPlayerUpdateEvent event) {
      if (this.max_distance.getValue() > 0) {
         synchronized (this.spots) {
            this.spots.removeIf(pos -> mc.player.getPositionVector().distanceTo(pos.getTopVec()) > this.max_distance.getValue().intValue());
         }
      }
   }

   @SubscribeEvent
   public void onWorldUnload(Unload event) {
      this.reset();
   }

   @SubscribeEvent
   public void onWorldLoad(Load event) {
      this.reset();
   }

   public class LogoutPos {
      final UUID id;
      final String name;
      final Vec3d maxs;
      final Vec3d mins;
      final AxisAlignedBB bb;
      final EntityPlayer player;
      final double posX;
      final double posY;
      final double posZ;
      final double lastTickPosX;
      final double lastTickPosY;
      final double lastTickPosZ;

      private LogoutPos(UUID uuid, String name, Vec3d maxs, Vec3d mins, AxisAlignedBB bb, EntityPlayer player) {
         this.id = uuid;
         this.name = name;
         this.maxs = maxs;
         this.mins = mins;
         this.bb = bb;
         this.player = player;
         this.posX = player.posX;
         this.posY = player.posY;
         this.posZ = player.posZ;
         this.lastTickPosX = player.lastTickPosX;
         this.lastTickPosY = player.lastTickPosY;
         this.lastTickPosZ = player.lastTickPosZ;
      }

      public EntityPlayer getPlayer() {
         return this.player;
      }

      public AxisAlignedBB getBb() {
         return this.bb;
      }

      public UUID getId() {
         return this.id;
      }

      public String getName() {
         return this.name;
      }

      public Vec3d getMaxs() {
         return this.maxs;
      }

      public Vec3d getMins() {
         return this.mins;
      }

      public Vec3d getTopVec() {
         return new Vec3d((this.getMins().x + this.getMaxs().x) / 2.0, this.getMaxs().y, (this.getMins().z + this.getMaxs().z) / 2.0);
      }

      @Override
      public boolean equals(Object other) {
         return this == other || other instanceof LogoutSpots.LogoutPos && this.getId().equals(((LogoutSpots.LogoutPos)other).getId());
      }

      @Override
      public int hashCode() {
         return this.getId().hashCode();
      }
   }
}
