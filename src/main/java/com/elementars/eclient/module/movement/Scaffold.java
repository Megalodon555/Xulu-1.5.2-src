package com.elementars.eclient.module.movement;

import com.elementars.eclient.event.Event;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventSendPacket;
import com.elementars.eclient.event.events.PlayerMoveEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.BlockInteractionHelper;
import com.elementars.eclient.config.Value;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class Scaffold extends Module {
   private BlockPos block;
   private EnumFacing side;
   private boolean rotated;
   private boolean isSpoofingAngles;
   private double yaw;
   private double pitch;
   private final Value<Integer> delay = this.register(new Value<>("Delay", this, 0, 0, 20));
   int delayT;

   public Scaffold() {
      super("Scaffold", "Automatically places blocks below you", 0, Category.MOVEMENT, true);
   }

   @Override
   public void onUpdate() {
      if (this.delayT > 0) {
         this.delayT--;
      }
   }

   @EventTarget
   public void onMove(PlayerMoveEvent event) {
      if (event.getEventState() == Event.State.PRE) {
         this.rotated = false;
         this.block = null;
         this.side = null;
         BlockPos pos = new BlockPos(mc.player.getPositionVector()).add(0, -1, 0);
         if (mc.world.getBlockState(pos).getBlock() == Blocks.AIR) {
            this.setBlockAndFacing(pos);
            if (this.block != null) {
               float[] facing = BlockInteractionHelper.getDirectionToBlock(this.block.getX(), this.block.getY(), this.block.getZ(), this.side);
               float yaw = facing[0];
               float pitch = Math.min(90.0F, facing[1] + 9.0F);
               this.rotated = true;
               this.yaw = yaw;
               this.pitch = pitch;
               this.isSpoofingAngles = true;
            }
         }
      }

      if (event.getEventState() == Event.State.POST
         && this.block != null
         && this.delayT == 0
         && mc.player.getHeldItemMainhand() != null
         && mc.player.getHeldItemMainhand().getItem() instanceof ItemBlock
         && mc.playerController
               .processRightClickBlock(
                  mc.player, mc.world, this.block, this.side, new Vec3d(this.block.getX(), this.block.getY(), this.block.getZ()), EnumHand.MAIN_HAND
               )
            == EnumActionResult.SUCCESS) {
         this.delayT = this.delay.getValue();
         mc.player.swingArm(EnumHand.MAIN_HAND);
         mc.player.motionX = 0.0;
         mc.player.motionZ = 0.0;
      }
   }

   @EventTarget
   public void onSend(EventSendPacket event) {
      if (event.getPacket() instanceof CPacketPlayer && this.isSpoofingAngles) {
         ((CPacketPlayer)event.getPacket()).yaw = (float)this.yaw;
         ((CPacketPlayer)event.getPacket()).pitch = (float)this.pitch;
      }
   }

   private void setBlockAndFacing(BlockPos pos) {
      if (mc.world.getBlockState(pos.add(0, -1, 0)).getBlock() != Blocks.AIR) {
         this.block = pos.add(0, -1, 0);
         this.side = EnumFacing.UP;
      } else if (mc.world.getBlockState(pos.add(-1, 0, 0)).getBlock() != Blocks.AIR) {
         this.block = pos.add(-1, 0, 0);
         this.side = EnumFacing.EAST;
      } else if (mc.world.getBlockState(pos.add(1, 0, 0)).getBlock() != Blocks.AIR) {
         this.block = pos.add(1, 0, 0);
         this.side = EnumFacing.WEST;
      } else if (mc.world.getBlockState(pos.add(0, 0, -1)).getBlock() != Blocks.AIR) {
         this.block = pos.add(0, 0, -1);
         this.side = EnumFacing.SOUTH;
      } else if (mc.world.getBlockState(pos.add(0, 0, 1)).getBlock() != Blocks.AIR) {
         this.block = pos.add(0, 0, 1);
         this.side = EnumFacing.NORTH;
      } else {
         this.block = null;
         this.side = null;
      }
   }
}
