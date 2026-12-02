package com.elementars.eclient.module.movement;

import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EntityEvent;
import com.elementars.eclient.event.events.EventReceivePacket;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;
import net.minecraft.network.play.server.SPacketEntityVelocity;
import net.minecraft.network.play.server.SPacketExplosion;

public class Velocity extends Module {
   private final Value<Float> horizontal = this.register(new Value<>("Horizontal", this, 0.0F, 0.0F, 100.0F));
   private final Value<Float> vertical = this.register(new Value<>("Vertical", this, 0.0F, 0.0F, 100.0F));

   public Velocity() {
      super("Velocity", "Modifies knockback", 0, Category.MOVEMENT, true);
   }

   @EventTarget
   public void onPacket(EventReceivePacket event) {
      if (mc.player != null) {
         if (event.getPacket() instanceof SPacketEntityVelocity) {
            SPacketEntityVelocity velocity = (SPacketEntityVelocity)event.getPacket();
            if (velocity.getEntityID() == mc.player.entityId) {
               if (this.horizontal.getValue() == 0.0F && this.vertical.getValue() == 0.0F) {
                  event.setCancelled(true);
               }

               velocity.motionX = (int)(velocity.motionX * this.horizontal.getValue());
               velocity.motionY = (int)(velocity.motionY * this.vertical.getValue());
               velocity.motionZ = (int)(velocity.motionZ * this.horizontal.getValue());
            }
         } else if (event.getPacket() instanceof SPacketExplosion) {
            if (this.horizontal.getValue() == 0.0F && this.vertical.getValue() == 0.0F) {
               event.setCancelled(true);
            }

            SPacketExplosion velocity = (SPacketExplosion)event.getPacket();
            velocity.motionX = velocity.motionX * this.horizontal.getValue();
            velocity.motionY = velocity.motionY * this.vertical.getValue();
            velocity.motionZ = velocity.motionZ * this.horizontal.getValue();
         }
      }
   }

   @EventTarget
   public void onEntityCollision(EntityEvent.EntityCollision event) {
      if (event.getEntity() == mc.player) {
         if (this.horizontal.getValue() == 0.0F && this.vertical.getValue() == 0.0F) {
            event.setCancelled(true);
            return;
         }

         event.setX(-event.getX() * this.horizontal.getValue().floatValue());
         event.setY(0.0);
         event.setZ(-event.getZ() * this.horizontal.getValue().floatValue());
      }
   }
}
