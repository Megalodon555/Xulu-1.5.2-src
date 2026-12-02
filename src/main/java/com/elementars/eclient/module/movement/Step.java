package com.elementars.eclient.module.movement;

import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.MotionEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.config.Value;
import net.minecraft.network.play.client.CPacketPlayer.Position;
import net.minecraft.util.math.AxisAlignedBB;

public class Step extends Module {
   private final Value<String> mode = this.register(new Value<>("Mode", this, "Normal", new String[]{"Normal"}));
   private final double[] oneblockPositions = new double[]{0.41999998688698, 0.7531999805212};
   private final double[] onehalfblockPositions = new double[]{
      0.41999998688698, 0.7531999805212, 1.00133597911214, 1.16610926093821, 1.24918707874468, 1.1707870772188
   };
   private final double[] twoblockPositions = new double[]{0.42, 0.78, 0.63, 0.51, 0.9, 1.21, 1.45, 1.43};
   private int packets;

   public Step() {
      super("Step", "Step up blocks", 0, Category.MOVEMENT, true);
   }

   @EventTarget
   public void onWalkingUpdate(MotionEvent event) {
      if (mc.player.collidedHorizontally || !this.mode.getValue().equalsIgnoreCase("Normal")) {
         if (mc.player.onGround
            && !mc.player.isOnLadder()
            && !mc.player.isInWater()
            && !mc.player.isInLava()
            && !mc.player.movementInput.jump
            && !mc.player.noClip) {
            if (mc.player.moveForward != 0.0F || mc.player.moveStrafing != 0.0F) {
               if (mc.player.collidedHorizontally && mc.player.onGround) {
                  this.packets++;
               }

               double n = this.get_n_normal();
               if (this.mode.getValue().equalsIgnoreCase("Normal")) {
                  if (n < 0.0 || n > 2.0) {
                     return;
                  }

                  if (n == 2.0 && this.packets > this.twoblockPositions.length - 2) {
                     for (double pos : this.twoblockPositions) {
                        mc.player.connection.sendPacket(new Position(mc.player.posX, mc.player.posY + pos, mc.player.posZ, true));
                     }

                     mc.player.setPosition(mc.player.posX, mc.player.posY + 2.0, mc.player.posZ);
                     this.packets = 0;
                  }

                  if (n == 1.5 && this.packets > this.onehalfblockPositions.length - 2) {
                     for (double pos : this.onehalfblockPositions) {
                        mc.player.connection.sendPacket(new Position(mc.player.posX, mc.player.posY + pos, mc.player.posZ, true));
                     }

                     mc.player.setPosition(mc.player.posX, mc.player.posY + this.onehalfblockPositions[this.onehalfblockPositions.length - 1], mc.player.posZ);
                     this.packets = 0;
                  }

                  if (n == 1.0 && this.packets > this.oneblockPositions.length - 2) {
                     for (double pos : this.oneblockPositions) {
                        mc.player.connection.sendPacket(new Position(mc.player.posX, mc.player.posY + pos, mc.player.posZ, true));
                     }

                     mc.player.setPosition(mc.player.posX, mc.player.posY + this.oneblockPositions[this.oneblockPositions.length - 1], mc.player.posZ);
                     this.packets = 0;
                  }
               }
            }
         }
      }
   }

   public double get_n_normal() {
      mc.player.stepHeight = 0.5F;
      double max_y = -1.0;
      AxisAlignedBB grow = mc.player.getEntityBoundingBox().offset(0.0, 0.05, 0.0).grow(0.05);
      if (!mc.world.getCollisionBoxes(mc.player, grow.offset(0.0, 2.0, 0.0)).isEmpty()) {
         return 100.0;
      } else {
         for (AxisAlignedBB aabb : mc.world.getCollisionBoxes(mc.player, grow)) {
            if (aabb.maxY > max_y) {
               max_y = aabb.maxY;
            }
         }

         return max_y - mc.player.posY;
      }
   }
}
