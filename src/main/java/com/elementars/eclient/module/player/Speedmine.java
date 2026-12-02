package com.elementars.eclient.module.player;

import com.elementars.eclient.event.Event;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventClickBlock;
import com.elementars.eclient.event.events.EventPlayerDamageBlock;
import com.elementars.eclient.event.events.EventSendPacket;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.module.combat.MiddleClickPearl;
import com.elementars.eclient.util.Timer;
import com.elementars.eclient.config.Value;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.client.CPacketAnimation;
import net.minecraft.network.play.client.CPacketPlayerDigging;
import net.minecraft.network.play.client.CPacketPlayerDigging.Action;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

public class Speedmine extends Module {
   public Value<Boolean> tweaks = this.register(new Value<>("Tweaks", this, true));
   public Value<Speedmine.Mode> mode = this.register(new Value<>("Mode", this, Speedmine.Mode.PACKET, Speedmine.Mode.values()))
      .visibleWhen(mode1 -> this.tweaks.getValue());
   public Value<Boolean> reset = this.register(new Value<>("Reset", this, true));
   public Value<Float> damage = this.register(new Value<>("Damage", this, 0.7F, 0.0F, 1.0F))
      .visibleWhen(aFloat -> this.mode.getValue() == Speedmine.Mode.DAMAGE && this.tweaks.getValue());
   public Value<Boolean> noBreakAnim = this.register(new Value<>("NoBreakAnim", this, false));
   public Value<Boolean> noDelay = this.register(new Value<>("NoDelay", this, false));
   public Value<Boolean> noSwing = this.register(new Value<>("NoSwing", this, false));
   public Value<Boolean> noTrace = this.register(new Value<>("NoTrace", this, false));
   public Value<Boolean> allow = this.register(new Value<>("AllowMultiTask", this, false));
   public Value<Boolean> pickaxe = this.register(new Value<>("Pickaxe", this, true)).visibleWhen(aBoolean -> this.noTrace.getValue());
   public Value<Boolean> doubleBreak = this.register(new Value<>("DoubleBreak", this, false));
   public Value<Boolean> webSwitch = this.register(new Value<>("WebSwitch", this, false));
   public Value<Boolean> render = this.register(new Value<>("Render", this, false));
   public Value<Boolean> box = this.register(new Value<>("Box", this, false)).visibleWhen(aBoolean -> this.render.getValue());
   public Value<Boolean> outline = this.register(new Value<>("Outline", this, true)).visibleWhen(aBoolean -> this.render.getValue());
   private final Value<Integer> boxAlpha = this.register(new Value<>("BoxAlpha", this, 85, 0, 255))
      .visibleWhen(integer -> this.box.getValue() && this.render.getValue());
   private final Value<Float> lineWidth = this.register(new Value<>("LineWidth", this, 1.0F, 0.1F, 5.0F))
      .visibleWhen(aFloat -> this.outline.getValue() && this.render.getValue());
   private static Speedmine INSTANCE = new Speedmine();
   public BlockPos currentPos;
   public IBlockState currentBlockState;
   private final Timer timer = new Timer();
   private boolean isMining = false;
   private BlockPos lastPos = null;
   private EnumFacing lastFacing = null;

   public Speedmine() {
      super("Speedmine", "Speeds up mining.", 0, Category.PLAYER, true);
      this.setInstance();
   }

   private void setInstance() {
      INSTANCE = this;
   }

   public static Speedmine getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new Speedmine();
      }

      return INSTANCE;
   }

   @Override
   public void onUpdate() {
      if (mc.world != null && mc.player != null) {
         if (this.currentPos != null) {
            if (!mc.world.getBlockState(this.currentPos).equals(this.currentBlockState) || mc.world.getBlockState(this.currentPos).getBlock() == Blocks.AIR) {
               this.currentPos = null;
               this.currentBlockState = null;
            } else if (this.webSwitch.getValue()
               && this.currentBlockState.getBlock() == Blocks.WEB
               && mc.player.getHeldItemMainhand().getItem() instanceof ItemPickaxe) {
               MiddleClickPearl.switchToHotbarSlot(ItemSword.class, false);
            }
         }

         if (this.noDelay.getValue()) {
            mc.playerController.blockHitDelay = 0;
         }

         if (this.isMining && this.lastPos != null && this.lastFacing != null && this.noBreakAnim.getValue()) {
            mc.player.connection.sendPacket(new CPacketPlayerDigging(Action.ABORT_DESTROY_BLOCK, this.lastPos, this.lastFacing));
         }

         if (this.reset.getValue() && mc.gameSettings.keyBindUseItem.isKeyDown() && !this.allow.getValue()) {
            mc.playerController.isHittingBlock = false;
         }
      }
   }

   @EventTarget
   public void onPacketSend(EventSendPacket event) {
      if (mc.world != null && mc.player != null) {
         if (event.getEventState() == Event.State.PRE) {
            if (this.noSwing.getValue() && event.getPacket() instanceof CPacketAnimation) {
               event.setCancelled(true);
            }

            if (this.noBreakAnim.getValue() && event.getPacket() instanceof CPacketPlayerDigging) {
               CPacketPlayerDigging packet = (CPacketPlayerDigging)event.getPacket();
               if (packet != null && packet.getPosition() != null) {
                  try {
                     for (Entity entity : mc.world.getEntitiesWithinAABBExcludingEntity((Entity)null, new AxisAlignedBB(packet.getPosition()))) {
                        if (entity instanceof EntityEnderCrystal) {
                           this.showAnimation();
                           return;
                        }
                     }
                  } catch (Exception var5) {
                  }

                  if (packet.getAction().equals(Action.START_DESTROY_BLOCK)) {
                     this.showAnimation(true, packet.getPosition(), packet.getFacing());
                  }

                  if (packet.getAction().equals(Action.STOP_DESTROY_BLOCK)) {
                     this.showAnimation();
                  }
               }
            }
         }
      }
   }

   @EventTarget
   public void onClickBlock(EventClickBlock event) {
      if (mc.player != null && mc.world != null) {
         if (this.reset.getValue() && mc.playerController.curBlockDamageMP > 0.1F) {
            mc.playerController.isHittingBlock = true;
         }
      }
   }

   @EventTarget
   public void onBlockEvent(EventPlayerDamageBlock event) {
      if (mc.player != null && mc.world != null) {
         if (this.tweaks.getValue()) {
            if (canBreak(event.getPos())) {
               if (this.reset.getValue()) {
                  mc.playerController.isHittingBlock = false;
               }

               switch ((Speedmine.Mode)this.mode.getValue()) {
                  case PACKET:
                     if (this.currentPos == null) {
                        this.currentPos = event.getPos();
                        this.currentBlockState = mc.world.getBlockState(this.currentPos);
                        this.timer.reset();
                     }

                     mc.player.swingArm(EnumHand.MAIN_HAND);
                     mc.player.connection.sendPacket(new CPacketPlayerDigging(Action.START_DESTROY_BLOCK, event.getPos(), event.getFacing()));
                     mc.player.connection.sendPacket(new CPacketPlayerDigging(Action.STOP_DESTROY_BLOCK, event.getPos(), event.getFacing()));
                     event.setCancelled(true);
                     break;
                  case DAMAGE:
                     if (mc.playerController.curBlockDamageMP >= this.damage.getValue()) {
                        mc.playerController.curBlockDamageMP = 1.0F;
                     }
                     break;
                  case INSTANT:
                     mc.player.swingArm(EnumHand.MAIN_HAND);
                     mc.player.connection.sendPacket(new CPacketPlayerDigging(Action.START_DESTROY_BLOCK, event.getPos(), event.getFacing()));
                     mc.player.connection.sendPacket(new CPacketPlayerDigging(Action.STOP_DESTROY_BLOCK, event.getPos(), event.getFacing()));
                     mc.playerController.onPlayerDestroyBlock(event.getPos());
                     mc.world.setBlockToAir(event.getPos());
               }
            }

            if (this.doubleBreak.getValue()) {
               BlockPos above = event.getPos().add(0, 1, 0);
               if (canBreak(above) && mc.player.getDistance(above.getX(), above.getY(), above.getZ()) <= 5.0) {
                  mc.player.swingArm(EnumHand.MAIN_HAND);
                  mc.player.connection.sendPacket(new CPacketPlayerDigging(Action.START_DESTROY_BLOCK, above, event.getFacing()));
                  mc.player.connection.sendPacket(new CPacketPlayerDigging(Action.STOP_DESTROY_BLOCK, above, event.getFacing()));
                  mc.playerController.onPlayerDestroyBlock(above);
                  mc.world.setBlockToAir(above);
               }
            }
         }
      }
   }

   private void showAnimation(boolean isMining, BlockPos lastPos, EnumFacing lastFacing) {
      this.isMining = isMining;
      this.lastPos = lastPos;
      this.lastFacing = lastFacing;
   }

   public void showAnimation() {
      this.showAnimation(false, null, null);
   }

   @Override
   public String getHudInfo() {
      return this.mode.getValue().name();
   }

   public static boolean canBreak(BlockPos pos) {
      IBlockState blockState = mc.world.getBlockState(pos);
      Block block = blockState.getBlock();
      return block.getBlockHardness(blockState, mc.world, pos) != -1.0F;
   }

   public static enum Mode {
      PACKET,
      DAMAGE,
      INSTANT;
   }
}
