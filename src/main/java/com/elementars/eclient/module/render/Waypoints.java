package com.elementars.eclient.module.render;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.Plane;
import com.elementars.eclient.util.RenderUtils;
import com.elementars.eclient.util.VectorUtils;
import com.elementars.eclient.util.XuluTessellator;
import com.mojang.realmsclient.gui.ChatFormatting;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

public class Waypoints extends Module {
   private final RenderUtils renderUtils = new RenderUtils();
   private final Value<Boolean> cf = this.register(new Value<>("Custom Font", this, false));
   private final Value<Boolean> render = this.register(new Value<>("Render", this, true));
   private final Value<String> mode = this.register(new Value<>("Mode", this, "Coordinates", new String[]{"Coordinates", "Distance", "Safe"}));
   private final Value<Integer> red = this.register(new Value<>("Red", this, 255, 0, 255));
   private final Value<Integer> green = this.register(new Value<>("Green", this, 0, 0, 255));
   private final Value<Integer> blue = this.register(new Value<>("Blue", this, 0, 0, 255));
   private final Value<Integer> alpha = this.register(new Value<>("Alpha", this, 150, 0, 255));
   public static final Set<Waypoints.Waypoint> WAYPOINTS = new HashSet<>();

   public Waypoints() {
      super("Waypoints", "Shows locations of waypoints", 0, Category.RENDER, true);
   }

   @Override
   public void onEnable() {
      EVENT_BUS.register(this);
   }

   @Override
   public void onDisable() {
      EVENT_BUS.unregister(this);
   }

   private void renderNametag2(Waypoints.Waypoint waypoint) {
      String name = waypoint.getName()
         + (
            this.mode.getValue().equalsIgnoreCase("Safe")
               ? ""
               : " "
                  + (
                     this.mode.getValue().equalsIgnoreCase("Coordinates")
                        ? ChatFormatting.GRAY + "(" + waypoint.getPos().x + ", " + waypoint.getPos().y + ", " + waypoint.getPos().z + ")"
                        : ChatFormatting.GRAY + "" + Math.round(mc.player.getDistance(waypoint.getPos().x, waypoint.getPos().y, waypoint.getPos().z))
                  )
         );
      Plane pos = VectorUtils.toScreen(waypoint.getPos().getX() + 0.5, waypoint.getPos().getY() + 1.5, waypoint.getPos().getZ() + 0.5);
      if (this.cf.getValue()) {
         Xulu.cFontRenderer
            .drawStringWithShadow(
               name,
               (float)pos.getX() - Xulu.cFontRenderer.getStringWidth(name) / 2,
               (float)pos.getY() - Xulu.cFontRenderer.getHeight() / 2.0F,
               new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue()).getRGB()
            );
      } else {
         fontRenderer.drawStringWithShadow(
            name,
            (float)pos.getX() - fontRenderer.getStringWidth(name) / 2,
            (float)pos.getY() - fontRenderer.FONT_HEIGHT / 2,
            new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue()).getRGB()
         );
      }
   }

   @Override
   public void onRender() {
      synchronized (WAYPOINTS) {
         WAYPOINTS.forEach(waypoint -> {
            if (mc.player.dimension == waypoint.dimension) {
               this.renderNametag2(waypoint);
            }
         });
      }
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      if (this.render.getValue()) {
         GlStateManager.pushMatrix();
         synchronized (WAYPOINTS) {
            WAYPOINTS.forEach(
               waypoint -> {
                  if (mc.player.dimension == waypoint.dimension) {
                     XuluTessellator.prepare(7);
                     XuluTessellator.drawBox(
                        waypoint.getPos(), new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.alpha.getValue()).getRGB(), 63
                     );
                     XuluTessellator.release();
                  }
               }
            );
         }

         GlStateManager.popMatrix();
      }
   }

   public static class Waypoint {
      final UUID id;
      final String name;
      final BlockPos pos;
      final AxisAlignedBB bb;
      final int dimension;

      public Waypoint(UUID id, String name, BlockPos pos, AxisAlignedBB bb, int dimension) {
         this.id = id;
         this.name = name;
         this.pos = pos;
         this.bb = bb;
         this.dimension = dimension;
      }

      public AxisAlignedBB getBb() {
         return this.bb;
      }

      public UUID getId() {
         return this.id;
      }

      public BlockPos getPos() {
         return this.pos;
      }

      public String getName() {
         return this.name;
      }

      public int getDimension() {
         return this.dimension;
      }

      @Override
      public boolean equals(Object other) {
         return this == other || other instanceof Waypoints.Waypoint && this.getId().equals(((Waypoints.Waypoint)other).getId());
      }

      @Override
      public int hashCode() {
         return this.getId().hashCode();
      }
   }
}
