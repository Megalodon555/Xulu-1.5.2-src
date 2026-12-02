package com.elementars.eclient.module.render;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.event.Event;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventModelPlayerRender;
import com.elementars.eclient.event.events.EventModelRender;
import com.elementars.eclient.event.events.EventPostRenderLayers;
import com.elementars.eclient.friend.Friends;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.EntityUtil;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;

public class Chams extends Module {
   public static Value<String> mode;
   public final Value<Boolean> hand;
   public final Value<Boolean> lines;
   public final Value<Float> width;
   public final Value<Boolean> friendColor;
   public final Value<Boolean> rainbow;
   public final Value<Integer> r;
   public final Value<Integer> g;
   public final Value<Integer> b;
   public final Value<Integer> a;
   private static Value<Boolean> players;
   private static Value<Boolean> animals;
   private static Value<Boolean> mobs;
   public static Value<Boolean> crystals;
   public final Value<Integer> Vr;
   public final Value<Integer> Vg;
   public final Value<Integer> Vb;
   public final Value<Integer> Wr;
   public final Value<Integer> Wg;
   public final Value<Integer> Wb;

   public Chams() {
      super("Chams", "See entities through walls", 0, Category.RENDER, true);
      mode = this.register(new Value<>("Mode", this, "ESP", new String[]{"ESP", "Normal", "Walls"}));
      this.Vr = this.register(new Value<>("Visible Red", this, 255, 0, 255)).visibleWhen(value -> mode.getValue().equalsIgnoreCase("Walls"));
      this.Vg = this.register(new Value<>("Visible Green", this, 0, 0, 255)).visibleWhen(value -> mode.getValue().equalsIgnoreCase("Walls"));
      this.Vb = this.register(new Value<>("Visible Blue", this, 0, 0, 255)).visibleWhen(value -> mode.getValue().equalsIgnoreCase("Walls"));
      this.Wr = this.register(new Value<>("Wall Red", this, 0, 0, 255)).visibleWhen(value -> mode.getValue().equalsIgnoreCase("Walls"));
      this.Wg = this.register(new Value<>("Wall Green", this, 255, 0, 255)).visibleWhen(value -> mode.getValue().equalsIgnoreCase("Walls"));
      this.Wb = this.register(new Value<>("Wall Blue", this, 0, 0, 255)).visibleWhen(value -> mode.getValue().equalsIgnoreCase("Walls"));
      this.hand = this.register(new Value<>("Hand", this, true)).visibleWhen(value -> mode.getValue().equalsIgnoreCase("ESP"));
      this.lines = this.register(new Value<>("Lines", this, false)).visibleWhen(value -> mode.getValue().equalsIgnoreCase("ESP"));
      this.width = this.register(new Value<>("Width", this, 1.0F, 0.0F, 10.0F)).visibleWhen(value -> mode.getValue().equalsIgnoreCase("ESP"));
      this.friendColor = this.register(new Value<>("Friends", this, true)).visibleWhen(value -> mode.getValue().equalsIgnoreCase("ESP"));
      this.rainbow = this.register(new Value<>("Rainbow", this, false)).visibleWhen(value -> mode.getValue().equalsIgnoreCase("ESP"));
      this.r = this.register(new Value<>("Red", this, 0, 0, 255)).visibleWhen(value -> mode.getValue().equalsIgnoreCase("ESP"));
      this.g = this.register(new Value<>("Green", this, 255, 0, 255)).visibleWhen(value -> mode.getValue().equalsIgnoreCase("ESP"));
      this.b = this.register(new Value<>("Blue", this, 255, 0, 255)).visibleWhen(value -> mode.getValue().equalsIgnoreCase("ESP"));
      this.a = this.register(new Value<>("Alpha", this, 63, 0, 255)).visibleWhen(value -> mode.getValue().equalsIgnoreCase("ESP"));
      players = this.register(new Value<>("Players", this, true));
      animals = this.register(new Value<>("Animals", this, false));
      mobs = this.register(new Value<>("Mobs", this, false));
      crystals = this.register(new Value<>("Crystals", this, true))
         .visibleWhen(value -> mode.getValue().equalsIgnoreCase("ESP") || mode.getValue().equalsIgnoreCase("Walls"));
   }

   public static boolean renderChams(Entity entity) {
      return mode.getValue().equalsIgnoreCase("ESP")
         ? false
         : (entity instanceof EntityPlayer ? players.getValue() : (EntityUtil.isPassive(entity) ? animals.getValue() : mobs.getValue()));
   }

   @EventTarget
   public void renderPre(EventModelRender event) {
      if (mode.getValue().equalsIgnoreCase("Walls")) {
         if (event.entity instanceof EntityOtherPlayerMP && !players.getValue()) {
            return;
         }

         if (EntityUtil.isPassive(event.entity) && !animals.getValue()) {
            return;
         }

         if (!EntityUtil.isPassive(event.entity) && !mobs.getValue()) {
            return;
         }

         GlStateManager.pushMatrix();
         GL11.glDisable(2929);
         GL11.glColor4f(this.Wr.getValue().intValue() / 255.0F, this.Wg.getValue().intValue() / 255.0F, this.Wb.getValue().intValue() / 255.0F, 1.0F);
         GL11.glDisable(3553);
         event.modelBase.render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
         GL11.glEnable(2929);
         GL11.glColor4f(this.Vr.getValue().intValue() / 255.0F, this.Vg.getValue().intValue() / 255.0F, this.Vb.getValue().intValue() / 255.0F, 1.0F);
         event.modelBase.render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
         GL11.glEnable(3553);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.popMatrix();
         event.setCancelled(true);
      } else if (mode.getValue().equalsIgnoreCase("ESP")) {
         Color c = this.friendColor.getValue() && Friends.isFriend(event.entity.getName())
            ? new Color(0.27F, 0.7F, 0.92F)
            : (this.rainbow.getValue() ? new Color(Xulu.rgb) : new Color(this.r.getValue(), this.g.getValue(), this.b.getValue()));
         if (event.getEventState() == Event.State.PRE && !(event.entity instanceof EntityOtherPlayerMP)) {
            if (EntityUtil.isPassive(event.entity) && animals.getValue()) {
               GL11.glPushMatrix();
               GL11.glEnable(32823);
               GL11.glPolygonOffset(1.0F, -100000.0F);
               GL11.glPushAttrib(1048575);
               if (!this.lines.getValue()) {
                  GL11.glPolygonMode(1028, 6914);
               } else {
                  GL11.glPolygonMode(1028, 6913);
               }

               GL11.glDisable(3553);
               GL11.glDisable(2896);
               GL11.glDisable(2929);
               GL11.glEnable(2848);
               GL11.glEnable(3042);
               GL11.glBlendFunc(770, 771);
               GL11.glColor4f(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, this.a.getValue().intValue() / 255.0F);
               if (this.lines.getValue()) {
                  GL11.glLineWidth(this.width.getValue());
               }

               event.modelBase
                  .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
               GL11.glPopAttrib();
               GL11.glPolygonOffset(1.0F, 100000.0F);
               GL11.glDisable(32823);
               GL11.glPopMatrix();
               event.setCancelled(true);
            } else if (!EntityUtil.isPassive(event.entity) && mobs.getValue()) {
               GL11.glPushMatrix();
               GL11.glEnable(32823);
               GL11.glPolygonOffset(1.0F, -100000.0F);
               GL11.glPushAttrib(1048575);
               if (!this.lines.getValue()) {
                  GL11.glPolygonMode(1028, 6914);
               } else {
                  GL11.glPolygonMode(1028, 6913);
               }

               GL11.glDisable(3553);
               GL11.glDisable(2896);
               GL11.glDisable(2929);
               GL11.glEnable(2848);
               GL11.glEnable(3042);
               GL11.glBlendFunc(770, 771);
               GL11.glColor4f(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, this.a.getValue().intValue() / 255.0F);
               if (this.lines.getValue()) {
                  GL11.glLineWidth(this.width.getValue());
               }

               event.modelBase
                  .render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleFactor);
               GL11.glPopAttrib();
               GL11.glPolygonOffset(1.0F, 100000.0F);
               GL11.glDisable(32823);
               GL11.glPopMatrix();
               event.setCancelled(true);
            }
         }
      }
   }

   @EventTarget
   public void renderPost(EventPostRenderLayers event) {
      if (mode.getValue().equalsIgnoreCase("ESP")) {
         if (!event.renderer.bindEntityTexture(event.entity)) {
            return;
         }

         Color c = this.friendColor.getValue() && Friends.isFriend(event.entity.getName())
            ? new Color(0.27F, 0.7F, 0.92F)
            : (this.rainbow.getValue() ? new Color(Xulu.rgb) : new Color(this.r.getValue(), this.g.getValue(), this.b.getValue()));
         if (event.getEventState() == Event.State.PRE && event.entity instanceof EntityOtherPlayerMP && players.getValue()) {
            GL11.glPushMatrix();
            GL11.glEnable(32823);
            GL11.glPolygonOffset(1.0F, -100000.0F);
            GL11.glPushAttrib(1048575);
            if (!this.lines.getValue()) {
               GL11.glPolygonMode(1028, 6914);
            } else {
               GL11.glPolygonMode(1028, 6913);
            }

            GL11.glDisable(3553);
            GL11.glDisable(2896);
            GL11.glDisable(2929);
            GL11.glEnable(2848);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL11.glColor4f(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, this.a.getValue().intValue() / 255.0F / 2.0F);
            if (this.lines.getValue()) {
               GL11.glLineWidth(this.width.getValue());
            }

            event.modelBase.render(event.entity, event.limbSwing, event.limbSwingAmount, event.ageInTicks, event.netHeadYaw, event.headPitch, event.scaleIn);
            GL11.glPopAttrib();
            GL11.glPolygonOffset(1.0F, 100000.0F);
            GL11.glDisable(32823);
            GL11.glPopMatrix();
         }
      }
   }

   @EventTarget
   public void onPlayerModel(EventModelPlayerRender event) {
      if (mode.getValue().equalsIgnoreCase("ESP") && players.getValue()) {
         Color c = this.friendColor.getValue() && Friends.isFriend(event.entity.getName())
            ? new Color(0.27F, 0.7F, 0.92F)
            : (this.rainbow.getValue() ? new Color(Xulu.rgb) : new Color(this.r.getValue(), this.g.getValue(), this.b.getValue()));
         switch (event.getEventState()) {
            case PRE:
               GL11.glPushMatrix();
               GL11.glEnable(32823);
               GL11.glPolygonOffset(1.0F, -1.0E7F);
               GL11.glPushAttrib(1048575);
               if (!this.lines.getValue()) {
                  GL11.glPolygonMode(1028, 6914);
               } else {
                  GL11.glPolygonMode(1028, 6913);
               }

               GL11.glDisable(3553);
               GL11.glDisable(2896);
               GL11.glDisable(2929);
               GL11.glEnable(2848);
               GL11.glEnable(3042);
               GL11.glBlendFunc(770, 771);
               GL11.glColor4f(c.getRed() / 255.0F, c.getGreen() / 255.0F, c.getBlue() / 255.0F, this.a.getValue().intValue() / 255.0F / 2.0F);
               if (this.lines.getValue()) {
                  GL11.glLineWidth(this.width.getValue());
               }
               break;
            case POST:
               GL11.glPopAttrib();
               GL11.glPolygonOffset(1.0F, 1.0E7F);
               GL11.glDisable(32823);
               GL11.glPopMatrix();
         }
      }
   }
}
