package com.elementars.eclient.module.movement;

import com.elementars.eclient.event.Event;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventSendPacket;
import com.elementars.eclient.event.events.LocalPlayerUpdateEvent;
import com.elementars.eclient.event.events.MotionEvent;
import com.elementars.eclient.event.events.PlayerMoveEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.MathUtil;
import com.elementars.eclient.util.Timer;
import com.elementars.eclient.config.Value;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemElytra;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.CPacketEntityAction;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraft.network.play.client.CPacketEntityAction.Action;
import net.minecraft.util.math.MathHelper;

public class ElytraFly extends Module {
   public Value<ElytraFly.Mode> mode = this.register(new Value<>("Mode", this, ElytraFly.Mode.FLY, ElytraFly.Mode.values()));
   public Value<Integer> devMode = this.register(new Value<>("Type", this, 2, 1, 3))
      .visibleWhen(t -> this.mode.getValue() == ElytraFly.Mode.BYPASS || this.mode.getValue() == ElytraFly.Mode.BETTER);
   public Value<Float> speed = this.register(new Value<>("Speed", this, 1.0F, 0.0F, 10.0F))
      .visibleWhen(
         t -> this.mode.getValue() != ElytraFly.Mode.FLY
            && this.mode.getValue() != ElytraFly.Mode.BOOST
            && this.mode.getValue() != ElytraFly.Mode.BETTER
            && this.mode.getValue() != ElytraFly.Mode.OHARE
      );
   public Value<Float> vSpeed = this.register(new Value<>("VSpeed", this, 0.3F, 0.0F, 10.0F))
      .visibleWhen(t -> this.mode.getValue() == ElytraFly.Mode.BETTER || this.mode.getValue() == ElytraFly.Mode.OHARE);
   public Value<Float> hSpeed = this.register(new Value<>("HSpeed", this, 1.0F, 0.0F, 10.0F))
      .visibleWhen(t -> this.mode.getValue() == ElytraFly.Mode.BETTER || this.mode.getValue() == ElytraFly.Mode.OHARE);
   public Value<Float> glide = this.register(new Value<>("Glide", this, 1.0E-4F, 0.0F, 0.2F)).visibleWhen(t -> this.mode.getValue() == ElytraFly.Mode.BETTER);
   public Value<Float> tooBeeSpeed = this.register(new Value<>("TooBeeSpeed", this, 1.8000001F, 1.0F, 2.0F))
      .visibleWhen(t -> this.mode.getValue() == ElytraFly.Mode.TOOBEE);
   public Value<Boolean> autoStart = this.register(new Value<>("AutoStart", this, true));
   public Value<Boolean> disableInLiquid = this.register(new Value<>("NoLiquid", this, true));
   public Value<Boolean> infiniteDura = this.register(new Value<>("InfiniteDura", this, false));
   public Value<Boolean> noKick = this.register(new Value<>("NoKick", this, false))
      .visibleWhen(t -> this.mode.getValue() == ElytraFly.Mode.PACKET || this.mode.getValue() == ElytraFly.Mode.BETTER);
   public Value<Boolean> keepMotion = this.register(new Value<>("KeepMotion", this, true))
      .visibleWhen(aBoolean -> this.mode.getValue() == ElytraFly.Mode.BETTER);
   public Value<Boolean> instaFly = this.register(new Value<>("InstaFly", this, true)).visibleWhen(aBoolean -> this.mode.getValue() == ElytraFly.Mode.BETTER);
   public Value<String> instaMode = this.register(new Value<>("Takeoff Mode", this, "Static", new String[]{"None", "Static"}))
      .visibleWhen(aBoolean -> this.mode.getValue() == ElytraFly.Mode.BETTER);
   public Value<Boolean> allowUp = this.register(new Value<>("AllowUp", this, true)).visibleWhen(t -> this.mode.getValue() == ElytraFly.Mode.BETTER);
   private static ElytraFly INSTANCE = new ElytraFly();
   private final Timer timer = new Timer();
   private final Timer instaTimer = new Timer();
   private Double posX;
   private Double flyHeight;
   private Double posZ;

   public ElytraFly() {
      super("ElytraFly", "Makes Elytra Flight better.", 0, Category.MOVEMENT, true);
      this.setInstance();
   }

   private void setInstance() {
      INSTANCE = this;
   }

   public static ElytraFly getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new ElytraFly();
      }

      return INSTANCE;
   }

   @Override
   public void onEnable() {
      if (this.mode.getValue() == ElytraFly.Mode.BETTER && !this.autoStart.getValue() && this.devMode.getValue() == 1) {
         mc.player.connection.sendPacket(new CPacketEntityAction(mc.player, Action.START_FALL_FLYING));
      }

      this.flyHeight = null;
      this.posX = null;
      this.posZ = null;
   }

   @Override
   public String getHudInfo() {
      return this.mode.getValue().name();
   }

   @Override
   public void onUpdate() {
      if (this.mode.getValue() == ElytraFly.Mode.BYPASS && this.devMode.getValue() == 1 && mc.player.isElytraFlying()) {
         mc.player.motionX = 0.0;
         mc.player.motionY = -1.0E-4;
         mc.player.motionZ = 0.0;
         double forwardInput = mc.player.movementInput.moveForward;
         double strafeInput = mc.player.movementInput.moveStrafe;
         double[] result = this.forwardStrafeYaw(forwardInput, strafeInput, mc.player.rotationYaw);
         double forward = result[0];
         double strafe = result[1];
         double yaw = result[2];
         if (forwardInput != 0.0 || strafeInput != 0.0) {
            mc.player.motionX = forward * this.speed.getValue().floatValue() * Math.cos(Math.toRadians(yaw + 90.0))
               + strafe * this.speed.getValue().floatValue() * Math.sin(Math.toRadians(yaw + 90.0));
            mc.player.motionZ = forward * this.speed.getValue().floatValue() * Math.sin(Math.toRadians(yaw + 90.0))
               - strafe * this.speed.getValue().floatValue() * Math.cos(Math.toRadians(yaw + 90.0));
         }

         if (mc.gameSettings.keyBindSneak.isKeyDown()) {
            mc.player.motionY = -1.0;
         }
      }
   }

   @EventTarget
   public void onSendPacket(EventSendPacket event) {
      if (event.getPacket() instanceof CPacketPlayer && this.mode.getValue() == ElytraFly.Mode.TOOBEE) {
         CPacketPlayer packet = (CPacketPlayer)event.getPacket();
         if (mc.player.isElytraFlying() && !mc.player.movementInput.jump && packet.pitch < 1.0F) {
            packet.pitch = 1.0F;
         }
      }

      if (event.getPacket() instanceof CPacketPlayer && this.mode.getValue() == ElytraFly.Mode.BETTER) {
         CPacketPlayer packet = (CPacketPlayer)event.getPacket();
         if (mc.player.isElytraFlying() && !mc.player.movementInput.jump && packet.pitch < 1.0F) {
            packet.pitch = 1.0F;
         }
      }
   }

   @EventTarget
   public void onMove(PlayerMoveEvent event) {
      if (this.mode.getValue() == ElytraFly.Mode.OHARE) {
         ItemStack itemstack = mc.player.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
         if (itemstack.getItem() == Items.ELYTRA && ItemElytra.isUsable(itemstack) && mc.player.isElytraFlying()) {
            event.setY(
               mc.gameSettings.keyBindJump.isKeyDown()
                  ? this.vSpeed.getValue().floatValue()
                  : (mc.gameSettings.keyBindSneak.isKeyDown() ? -this.vSpeed.getValue() : 0.0)
            );
            mc.player
               .addVelocity(
                  0.0,
                  mc.gameSettings.keyBindJump.isKeyDown()
                     ? this.vSpeed.getValue().floatValue()
                     : (mc.gameSettings.keyBindSneak.isKeyDown() ? -this.vSpeed.getValue() : 0.0),
                  0.0
               );
            mc.player.rotateElytraX = 0.0F;
            mc.player.rotateElytraY = 0.0F;
            mc.player.rotateElytraZ = 0.0F;
            mc.player.moveVertical = mc.gameSettings.keyBindJump.isKeyDown()
               ? this.vSpeed.getValue()
               : (mc.gameSettings.keyBindSneak.isKeyDown() ? -this.vSpeed.getValue() : 0.0F);
            double forward = mc.player.movementInput.moveForward;
            double strafe = mc.player.movementInput.moveStrafe;
            float yaw = mc.player.rotationYaw;
            if (forward == 0.0 && strafe == 0.0) {
               event.setX(0.0);
               event.setZ(0.0);
            } else {
               if (forward != 0.0) {
                  if (strafe > 0.0) {
                     yaw += forward > 0.0 ? -45 : 45;
                  } else if (strafe < 0.0) {
                     yaw += forward > 0.0 ? 45 : -45;
                  }

                  strafe = 0.0;
                  if (forward > 0.0) {
                     forward = 1.0;
                  } else if (forward < 0.0) {
                     forward = -1.0;
                  }
               }

               double cos = Math.cos(Math.toRadians(yaw + 90.0F));
               double sin = Math.sin(Math.toRadians(yaw + 90.0F));
               event.setX(forward * this.hSpeed.getValue().floatValue() * cos + strafe * this.hSpeed.getValue().floatValue() * sin);
               event.setZ(forward * this.hSpeed.getValue().floatValue() * sin - strafe * this.hSpeed.getValue().floatValue() * cos);
            }
         }
      } else if (event.getEventState() == Event.State.PRE && this.mode.getValue() == ElytraFly.Mode.BYPASS && this.devMode.getValue() == 3) {
         if (mc.player.isElytraFlying()) {
            event.setX(0.0);
            event.setY(-1.0E-4);
            event.setZ(0.0);
            double forwardInput = mc.player.movementInput.moveForward;
            double strafeInput = mc.player.movementInput.moveStrafe;
            double[] result = this.forwardStrafeYaw(forwardInput, strafeInput, mc.player.rotationYaw);
            double forward2 = result[0];
            double strafe2 = result[1];
            double yaw2 = result[2];
            if (forwardInput != 0.0 || strafeInput != 0.0) {
               event.setX(
                  forward2 * this.speed.getValue().floatValue() * Math.cos(Math.toRadians(yaw2 + 90.0))
                     + strafe2 * this.speed.getValue().floatValue() * Math.sin(Math.toRadians(yaw2 + 90.0))
               );
               event.setY(
                  forward2 * this.speed.getValue().floatValue() * Math.sin(Math.toRadians(yaw2 + 90.0))
                     - strafe2 * this.speed.getValue().floatValue() * Math.cos(Math.toRadians(yaw2 + 90.0))
               );
            }

            if (mc.gameSettings.keyBindSneak.isKeyDown()) {
               event.setY(-1.0);
            }
         }
      } else if (this.mode.getValue() == ElytraFly.Mode.TOOBEE) {
         if (!mc.player.isElytraFlying()) {
            return;
         }

         if (mc.player.movementInput.jump) {
            return;
         }

         if (mc.player.movementInput.sneak) {
            mc.player.motionY = -(this.tooBeeSpeed.getValue() / 2.0F);
            event.setY(-(this.speed.getValue() / 2.0F));
         } else if (event.getY() != -1.01E-4) {
            event.setY(-1.01E-4);
            mc.player.motionY = -1.01E-4;
         }
      }

      this.setMoveSpeed(event, this.tooBeeSpeed.getValue().floatValue());
   }

   private void setMoveSpeed(PlayerMoveEvent event, double speed) {
      double forward = mc.player.movementInput.moveForward;
      double strafe = mc.player.movementInput.moveStrafe;
      float yaw = mc.player.rotationYaw;
      if (forward == 0.0 && strafe == 0.0) {
         event.setX(0.0);
         event.setZ(0.0);
         mc.player.motionX = 0.0;
         mc.player.motionZ = 0.0;
      } else {
         if (forward != 0.0) {
            if (strafe > 0.0) {
               yaw += forward > 0.0 ? -45 : 45;
            } else if (strafe < 0.0) {
               yaw += forward > 0.0 ? 45 : -45;
            }

            strafe = 0.0;
            if (forward > 0.0) {
               forward = 1.0;
            } else if (forward < 0.0) {
               forward = -1.0;
            }
         }

         double x = forward * speed * -Math.sin(Math.toRadians(yaw)) + strafe * speed * Math.cos(Math.toRadians(yaw));
         double z = forward * speed * Math.cos(Math.toRadians(yaw)) - strafe * speed * -Math.sin(Math.toRadians(yaw));
         event.setX(x);
         event.setZ(z);
         mc.player.motionX = x;
         mc.player.motionZ = z;
      }
   }

   @EventTarget
   public void onLivingUpdate(LocalPlayerUpdateEvent event) {
      if (mc.player.isElytraFlying()) {
         switch ((ElytraFly.Mode)this.mode.getValue()) {
            case BOOST:
               if (mc.player.isInWater()) {
                  mc.getConnection().sendPacket(new CPacketEntityAction(mc.player, Action.START_FALL_FLYING));
                  return;
               }

               if (mc.gameSettings.keyBindJump.isKeyDown()) {
                  EntityPlayerSP player = mc.player;
                  player.motionY += 0.08;
               } else if (mc.gameSettings.keyBindSneak.isKeyDown()) {
                  EntityPlayerSP player2 = mc.player;
                  player2.motionY -= 0.04;
               }

               if (mc.gameSettings.keyBindForward.isKeyDown()) {
                  float yaw = (float)Math.toRadians(mc.player.rotationYaw);
                  EntityPlayerSP player3 = mc.player;
                  player3.motionX = player3.motionX - MathHelper.sin(yaw) * 0.05F;
                  EntityPlayerSP player4 = mc.player;
                  player4.motionZ = player4.motionZ + MathHelper.cos(yaw) * 0.05F;
               } else if (mc.gameSettings.keyBindBack.isKeyDown()) {
                  float yaw = (float)Math.toRadians(mc.player.rotationYaw);
                  EntityPlayerSP player5 = mc.player;
                  player5.motionX = player5.motionX + MathHelper.sin(yaw) * 0.05F;
                  EntityPlayerSP player6 = mc.player;
                  player6.motionZ = player6.motionZ - MathHelper.cos(yaw) * 0.05F;
               }
               break;
            case FLY:
               mc.player.capabilities.isFlying = true;
         }
      }
   }

   @EventTarget
   public void onUpdateWalkingPlayer(MotionEvent event) {
      if (mc.player.getItemStackFromSlot(EntityEquipmentSlot.CHEST).getItem() == Items.ELYTRA) {
         if (!mc.player.isElytraFlying()) {
            if (!mc.player.onGround && this.instaFly.getValue()) {
               double height = mc.player.posY;
               if (this.noKick.getValue()) {
                  height -= this.glide.getValue().floatValue();
               }

               if ("Static".equals(this.instaMode.getValue())) {
                  mc.player.setPosition(mc.player.posX, height, mc.player.posZ);
                  mc.player.setVelocity(0.0, 0.0, 0.0);
               }

               if (!this.instaTimer.hasReached(1000L)) {
                  return;
               }

               this.instaTimer.reset();
               mc.player.connection.sendPacket(new CPacketEntityAction(mc.player, Action.START_FALL_FLYING));
            }
         } else {
            switch (event.getEventState()) {
               case PRE:
                  if (this.disableInLiquid.getValue() && (mc.player.isInWater() || mc.player.isInLava())) {
                     if (mc.player.isElytraFlying()) {
                        mc.getConnection().sendPacket(new CPacketEntityAction(mc.player, Action.START_FALL_FLYING));
                     }

                     return;
                  }

                  if (this.autoStart.getValue()
                     && mc.gameSettings.keyBindJump.isKeyDown()
                     && !mc.player.isElytraFlying()
                     && mc.player.motionY < 0.0
                     && this.timer.hasReached(250L)) {
                     mc.getConnection().sendPacket(new CPacketEntityAction(mc.player, Action.START_FALL_FLYING));
                     this.timer.reset();
                  }

                  if (this.mode.getValue() == ElytraFly.Mode.BETTER) {
                     double[] dir = MathUtil.directionSpeed(
                        this.devMode.getValue() == 1 ? this.speed.getValue().floatValue() : this.hSpeed.getValue().floatValue()
                     );
                     switch (this.devMode.getValue()) {
                        case 1:
                           mc.player.setVelocity(0.0, 0.0, 0.0);
                           mc.player.jumpMovementFactor = this.speed.getValue();
                           if (mc.gameSettings.keyBindJump.isKeyDown()) {
                              EntityPlayerSP player = mc.player;
                              player.motionY = player.motionY + this.speed.getValue().floatValue();
                           }

                           if (mc.gameSettings.keyBindSneak.isKeyDown()) {
                              EntityPlayerSP player2 = mc.player;
                              player2.motionY = player2.motionY - this.speed.getValue().floatValue();
                           }

                           if (mc.player.movementInput.moveStrafe == 0.0F && mc.player.movementInput.moveForward == 0.0F) {
                              mc.player.motionX = 0.0;
                              mc.player.motionZ = 0.0;
                              break;
                           }

                           mc.player.motionX = dir[0];
                           mc.player.motionZ = dir[1];
                           break;
                        case 2:
                           if (!mc.player.isElytraFlying()) {
                              this.flyHeight = null;
                              return;
                           }

                           if (this.flyHeight == null) {
                              this.flyHeight = mc.player.posY;
                           }

                           if (this.noKick.getValue()) {
                              this.flyHeight = this.flyHeight - this.glide.getValue().floatValue();
                           }

                           this.posX = 0.0;
                           this.posZ = 0.0;
                           if (mc.player.movementInput.moveStrafe != 0.0F || mc.player.movementInput.moveForward != 0.0F) {
                              this.posX = dir[0];
                              this.posZ = dir[1];
                           }

                           if (mc.gameSettings.keyBindSneak.isKeyDown()) {
                              this.flyHeight = mc.player.posY - this.vSpeed.getValue().floatValue();
                           }

                           mc.player.setPosition(mc.player.posX + this.posX, this.flyHeight, mc.player.posZ + this.posZ);
                           mc.player.setVelocity(0.0, 0.0, 0.0);
                           break;
                        case 3:
                           if (!mc.player.isElytraFlying()) {
                              this.flyHeight = null;
                              this.posX = null;
                              this.posZ = null;
                              return;
                           }

                           if (this.flyHeight == null || this.posX == null || this.posX == 0.0 || this.posZ == null || this.posZ == 0.0) {
                              this.flyHeight = mc.player.posY;
                              this.posX = mc.player.posX;
                              this.posZ = mc.player.posZ;
                           }

                           if (this.noKick.getValue()) {
                              this.flyHeight = this.flyHeight - this.glide.getValue().floatValue();
                           }

                           if (mc.player.movementInput.moveStrafe != 0.0F || mc.player.movementInput.moveForward != 0.0F) {
                              this.posX = this.posX + dir[0];
                              this.posZ = this.posZ + dir[1];
                           }

                           if (this.allowUp.getValue() && mc.gameSettings.keyBindJump.isKeyDown()) {
                              this.flyHeight = mc.player.posY + this.vSpeed.getValue() / 10.0F;
                           }

                           if (mc.gameSettings.keyBindSneak.isKeyDown()) {
                              this.flyHeight = mc.player.posY - this.vSpeed.getValue() / 10.0F;
                           }

                           mc.player.setPosition(this.posX, this.flyHeight, this.posZ);
                           mc.player.setVelocity(0.0, 0.0, 0.0);
                     }
                  }

                  double rotationYaw = Math.toRadians(mc.player.rotationYaw);
                  if (mc.player.isElytraFlying()) {
                     switch ((ElytraFly.Mode)this.mode.getValue()) {
                        case VANILLA:
                           float speedScaled = this.speed.getValue() * 0.05F;
                           if (mc.gameSettings.keyBindJump.isKeyDown()) {
                              EntityPlayerSP player3 = mc.player;
                              player3.motionY += speedScaled;
                           }

                           if (mc.gameSettings.keyBindSneak.isKeyDown()) {
                              EntityPlayerSP player4 = mc.player;
                              player4.motionY -= speedScaled;
                           }

                           if (mc.gameSettings.keyBindForward.isKeyDown()) {
                              EntityPlayerSP player5 = mc.player;
                              player5.motionX = player5.motionX - Math.sin(rotationYaw) * speedScaled;
                              EntityPlayerSP player6 = mc.player;
                              player6.motionZ = player6.motionZ + Math.cos(rotationYaw) * speedScaled;
                           }

                           if (mc.gameSettings.keyBindBack.isKeyDown()) {
                              EntityPlayerSP player7 = mc.player;
                              player7.motionX = player7.motionX + Math.sin(rotationYaw) * speedScaled;
                              EntityPlayerSP player8 = mc.player;
                              player8.motionZ = player8.motionZ - Math.cos(rotationYaw) * speedScaled;
                           }
                           break;
                        case PACKET:
                           this.freezePlayer(mc.player);
                           this.runNoKick(mc.player);
                           double[] directionSpeedPacket = MathUtil.directionSpeed(this.speed.getValue().floatValue());
                           if (mc.player.movementInput.jump) {
                              mc.player.motionY = this.speed.getValue().floatValue();
                           }

                           if (mc.player.movementInput.sneak) {
                              mc.player.motionY = -this.speed.getValue();
                           }

                           if (mc.player.movementInput.moveStrafe != 0.0F || mc.player.movementInput.moveForward != 0.0F) {
                              mc.player.motionX = directionSpeedPacket[0];
                              mc.player.motionZ = directionSpeedPacket[1];
                           }

                           mc.getConnection().sendPacket(new CPacketEntityAction(mc.player, Action.START_FALL_FLYING));
                           mc.getConnection().sendPacket(new CPacketEntityAction(mc.player, Action.START_FALL_FLYING));
                           break;
                        case BYPASS:
                           if (this.devMode.getValue() == 3) {
                              if (mc.gameSettings.keyBindJump.isKeyDown()) {
                                 mc.player.motionY = 0.02F;
                              }

                              if (mc.gameSettings.keyBindSneak.isKeyDown()) {
                                 mc.player.motionY = -0.2F;
                              }

                              if (mc.player.ticksExisted % 8 == 0 && mc.player.posY <= 240.0) {
                                 mc.player.motionY = 0.02F;
                              }

                              mc.player.capabilities.isFlying = true;
                              mc.player.capabilities.setFlySpeed(0.025F);
                              double[] directionSpeedBypass = MathUtil.directionSpeed(0.52F);
                              if (mc.player.movementInput.moveStrafe == 0.0F && mc.player.movementInput.moveForward == 0.0F) {
                                 mc.player.motionX = 0.0;
                                 mc.player.motionZ = 0.0;
                              } else {
                                 mc.player.motionX = directionSpeedBypass[0];
                                 mc.player.motionZ = directionSpeedBypass[1];
                              }
                           }
                     }
                  }

                  if (this.infiniteDura.getValue()) {
                     mc.player.connection.sendPacket(new CPacketEntityAction(mc.player, Action.START_FALL_FLYING));
                  }
                  break;
               case POST:
                  if (this.infiniteDura.getValue()) {
                     mc.player.connection.sendPacket(new CPacketEntityAction(mc.player, Action.START_FALL_FLYING));
                  }
            }
         }
      }
   }

   private double[] forwardStrafeYaw(double forward, double strafe, double yaw) {
      double[] result = new double[]{forward, strafe, yaw};
      if ((forward != 0.0 || strafe != 0.0) && forward != 0.0) {
         if (strafe > 0.0) {
            int n = 2;
            result[2] += forward > 0.0 ? -45 : 45;
         } else if (strafe < 0.0) {
            int n2 = 2;
            result[2] += forward > 0.0 ? 45 : -45;
         }

         result[1] = 0.0;
         if (forward > 0.0) {
            result[0] = 1.0;
         } else if (forward < 0.0) {
            result[0] = -1.0;
         }
      }

      return result;
   }

   private void freezePlayer(EntityPlayer player) {
      player.motionX = 0.0;
      player.motionY = 0.0;
      player.motionZ = 0.0;
   }

   private void runNoKick(EntityPlayer player) {
      if (this.noKick.getValue() && !player.isElytraFlying() && player.ticksExisted % 4 == 0) {
         player.motionY = -0.04F;
      }
   }

   @Override
   public void onDisable() {
      if (mc.player != null && mc.world != null) {
         if (this.mode.getValue() == ElytraFly.Mode.BETTER && this.devMode.getValue() == 2 && this.keepMotion.getValue()) {
            mc.player.motionX = this.posX;
            mc.player.motionZ = this.posZ;
         }

         mc.timer.tickLength = 50.0F;
         if (!mc.player.capabilities.isCreativeMode) {
            mc.player.capabilities.isFlying = false;
         }
      }
   }

   public static enum Mode {
      VANILLA,
      PACKET,
      BOOST,
      FLY,
      BYPASS,
      BETTER,
      OHARE,
      TOOBEE;
   }
}
