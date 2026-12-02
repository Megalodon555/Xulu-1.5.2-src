package com.elementars.eclient.module.movement;

import com.elementars.eclient.event.Event;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.PlayerMoveEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.mojang.realmsclient.gui.ChatFormatting;
import com.elementars.eclient.config.Value;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import java.util.Objects;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import me.zero.alpine.listener.EventHandler;
import me.zero.alpine.listener.Listener;
import net.minecraft.init.MobEffects;
import net.minecraft.network.play.client.CPacketEntityAction;
import net.minecraft.network.play.client.CPacketEntityAction.Action;

public class LongJump extends Module {
   private static String[] llIlIIl;
   private static int[] llIllII;
   private double motionSpeed;
   private int currentState;
   @EventHandler
   private Listener<PlayerMoveEvent> packetEventListener;
   private double prevDist;
   Value<Double> multiplier = this.register(new Value<>("Multiplier", this, 4.1, 1.0, 10.0));
   Value<Boolean> autoSprint = this.register(new Value<>("Auto Sprint", this, false));
   Value<Boolean> accelerationTimer = this.register(new Value<>("Acceleration Timer", this, false));
   Value<Integer> timerSpeed = this.register(new Value<>("Timer Speed", this, 1, 0, 10));
   Value<Boolean> speedDetect = this.register(new Value<>("Speed Detect", this, true));
   Value<Boolean> jumpDetect = this.register(new Value<>("Leaping Detect", this, true));
   Value<Double> extraYBoost = this.register(new Value<>("Extra Y Boost", this, 0.0, 0.0, 1.0));
   Value<Boolean> chat = this.register(new Value<>("Toggle msgs", this, false));
   private boolean attempting = false;

   public LongJump() {
      super("LongJump", "hop around", 0, Category.MOVEMENT, true);
   }

   @Override
   public void onEnable() {
      if (this.chat.getValue()) {
         this.sendDebugMessage(ChatFormatting.GREEN + "Enabled!");
      }

      this.attempting = false;
   }

   @Override
   public void onDisable() {
      if (this.chat.getValue()) {
         this.sendDebugMessage(ChatFormatting.RED + "Disabled!");
      }
   }

   @Override
   public String getHudInfo() {
      return "Speed";
   }

   private static void lIIlIIIII() {
      (llIllII = new int[10])[0] = 0;
      llIllII[1] = " ".length();
      llIllII[2] = "  ".length();
      llIllII[3] = "   ".length();
      llIllII[4] = 10;
      llIllII[5] = 4;
      llIllII[6] = 5;
      llIllII[7] = 6;
      llIllII[8] = 7;
      llIllII[9] = 8;
   }

   private static int lIIlIIIIl(float var0, float var1) {
      float var2;
      return (var2 = var0 - var1) == 0.0F ? 0 : (var2 < 0.0F ? -1 : 1);
   }

   private static boolean lIIlIlIII(int lllIIlIIlIIIlll) {
      return lllIIlIIlIIIlll <= 0;
   }

   private static int lIIlIIllI(float var0, float var1) {
      float var2;
      return (var2 = var0 - var1) == 0.0F ? 0 : (var2 < 0.0F ? -1 : 1);
   }

   private static boolean lIIlIlIIl(int lllIIlIIlIIIlIl) {
      return lllIIlIIlIIIlIl > 0;
   }

   @Override
   public void onUpdate() {
      if (!isNull(mc.player)) {
         this.prevDist = Math.sqrt(
            (mc.player.posX - mc.player.prevPosX) * (mc.player.posX - mc.player.prevPosX)
               + (mc.player.posZ - mc.player.prevPosZ) * (mc.player.posZ - mc.player.prevPosZ)
         );
         if (lIIlIIlII(this.accelerationTimer.getValue() ? 1 : 0)) {
            mc.timer.tickLength = 50.0F / this.timerSpeed.getValue().intValue();
         } else if (lIIlIIlII(lIIlIIIIl(mc.timer.tickLength, 50.0F))) {
            mc.timer.tickLength = 50.0F;
         }

         if (lIIlIIlIl(mc.player.isSprinting() ? 1 : 0) && lIIlIIlII(this.autoSprint.getValue() ? 1 : 0)) {
            mc.player.setSprinting(llIllII[1] != 0);
            mc.player.connection.sendPacket(new CPacketEntityAction(mc.player, Action.START_SPRINTING));
         }
      }
   }

   private static int lIIlIIlll(double var0, double var2) {
      double var4;
      return (var4 = var0 - var2) == 0.0 ? 0 : (var4 < 0.0 ? -1 : 1);
   }

   private static boolean isNull(Object lllIIlIIlIIllIl) {
      return lllIIlIIlIIllIl == null;
   }

   private static boolean lIIlIIlII(int lllIIlIIlIIlIll) {
      return lllIIlIIlIIlIll != 0;
   }

   @EventTarget
   public void onMove(PlayerMoveEvent event) {
      if (event.getEventState() == Event.State.PRE) {
         if (!isNull(mc.player)) {
            float currentTps = mc.timer.tickLength / 1000.0F;
            switch (this.currentState) {
               case 0:
                  this.currentState = this.currentState + llIllII[1];
                  this.prevDist = 0.0;
                  break;
               case 1:
               default:
                  if ((
                        !lIIlIlIII(mc.world.getCollisionBoxes(mc.player, mc.player.getEntityBoundingBox().offset(0.0, mc.player.motionY, 0.0)).size())
                           || lIIlIIlII(mc.player.collidedVertically ? 1 : 0)
                     )
                     && lIIlIlIIl(this.currentState)) {
                     if (lIIlIIlIl(lIIlIIllI(mc.player.moveForward, 0.0F)) && lIIlIIlIl(lIIlIIllI(mc.player.moveStrafing, 0.0F))) {
                        this.currentState = llIllII[0];
                     } else {
                        this.currentState = llIllII[1];
                     }
                  }

                  this.motionSpeed = this.prevDist - this.prevDist / 159.0;
                  break;
               case 2:
                  double lllIIlIIlllIlII = 0.40123128 + this.extraYBoost.getValue();
                  if ((!lIIlIIlIl(lIIlIIllI(mc.player.moveForward, 0.0F)) || lIIlIIlII(lIIlIIllI(mc.player.moveStrafing, 0.0F)))
                     && lIIlIIlII(mc.player.onGround ? 1 : 0)) {
                     if (lIIlIIlII(mc.player.isPotionActive(MobEffects.JUMP_BOOST) ? 1 : 0) && lIIlIIlII(this.jumpDetect.getValue() ? 1 : 0)) {
                        lllIIlIIlllIlII += (mc.player.getActivePotionEffect(MobEffects.JUMP_BOOST).getAmplifier() + llIllII[1]) * 0.1F;
                     }

                     event.setY(mc.player.motionY = lllIIlIIlllIlII);
                     this.motionSpeed *= 2.149;
                  }
                  break;
               case 3:
                  this.motionSpeed = this.prevDist - 0.76 * (this.prevDist - this.getBaseMotionSpeed());
            }

            this.motionSpeed = Math.max(this.motionSpeed, this.getBaseMotionSpeed());
            double lllIIlIIlllIIIl = mc.player.movementInput.moveForward;
            double lllIIlIIlllIIII = mc.player.movementInput.moveStrafe;
            double lllIIlIIllIllll = mc.player.rotationYaw;
            if (lIIlIIlIl(lIIlIIlll(lllIIlIIlllIIIl, 0.0)) && lIIlIIlIl(lIIlIIlll(lllIIlIIlllIIII, 0.0))) {
               event.setX(0.0);
               event.setZ(0.0);
            }

            if (lIIlIIlII(lIIlIIlll(lllIIlIIlllIIIl, 0.0)) && lIIlIIlII(lIIlIIlll(lllIIlIIlllIIII, 0.0))) {
               lllIIlIIlllIIIl *= Math.sin(Math.PI / 4);
               lllIIlIIlllIIII *= Math.cos(Math.PI / 4);
            }

            event.setX(
               (
                     lllIIlIIlllIIIl * this.motionSpeed * -Math.sin(Math.toRadians(lllIIlIIllIllll))
                        + lllIIlIIlllIIII * this.motionSpeed * Math.cos(Math.toRadians(lllIIlIIllIllll))
                  )
                  * 0.99
            );
            event.setZ(
               (
                     lllIIlIIlllIIIl * this.motionSpeed * Math.cos(Math.toRadians(lllIIlIIllIllll))
                        - lllIIlIIlllIIII * this.motionSpeed * -Math.sin(Math.toRadians(lllIIlIIllIllll))
                  )
                  * 0.99
            );
            this.attempting = true;
            this.currentState = this.currentState + llIllII[1];
         }

         event.setCancelled(true);
      }
   }

   private static void lIIIllllI() {
      (llIlIIl = new String[llIllII[8]])[llIllII[0]] = lIIIllIII("n9pHF6SFvkOs6iUr+fnXgA==", "GmCTC");
      llIlIIl[llIllII[1]] = lIIIllIII("4noHmwJ5F40+cu8qBPcyzA==", "CVFaT");
      llIlIIl[llIllII[2]] = lIIIllIII("R+hGwU+dCgQQcUdIkD9ZYaUO+QBhMxiN", "RjGgZ");
      llIlIIl[llIllII[3]] = lIIIllIII("Dk9SQuIPQSn5I8lWMj8Z+w==", "dWNML");
      llIlIIl[llIllII[5]] = lIIIllIII("rPWGh7vSeiSJWWJOJQfq5wdZ8fI6Y9G+", "QkkkG");
      llIlIIl[llIllII[6]] = lIIIllIII("6BSD78RsHX6yVgm/4JINjBgTGCxZfgXF", "rXpxu");
      llIlIIl[llIllII[7]] = lIIIlllIl("ENR8rJxJYtA86kRMf8iVlQ==", "RTxXY");
   }

   private double getBaseMotionSpeed() {
      double lllIIlIIllllllI = 0.272 * this.multiplier.getValue();
      if (lIIlIIlII(mc.player.isPotionActive(MobEffects.SPEED) ? 1 : 0) && lIIlIIlII(this.speedDetect.getValue() ? 1 : 0)) {
         int lllIIlIlIIIIIII = Objects.requireNonNull(mc.player.getActivePotionEffect(MobEffects.SPEED)).getAmplifier();
         lllIIlIIllllllI *= 1.0 + 0.2 * lllIIlIlIIIIIII;
      }

      return lllIIlIIllllllI;
   }

   private static boolean lIIlIIlIl(int lllIIlIIlIIlIIl) {
      return lllIIlIIlIIlIIl == 0;
   }

   private static String lIIIllIII(String lllIIlIIlIlllll, String lllIIlIIllIIIII) {
      try {
         SecretKeySpec lllIIlIIllIIlII = new SecretKeySpec(
            MessageDigest.getInstance("MD5").digest(lllIIlIIllIIIII.getBytes(StandardCharsets.UTF_8)), "Blowfish"
         );
         Cipher lllIIlIIllIIIll = Cipher.getInstance("Blowfish");
         lllIIlIIllIIIll.init(llIllII[2], lllIIlIIllIIlII);
         return new String(lllIIlIIllIIIll.doFinal(Base64.getDecoder().decode(lllIIlIIlIlllll.getBytes(StandardCharsets.UTF_8))), StandardCharsets.UTF_8);
      } catch (Exception var4) {
         var4.printStackTrace();
         return null;
      }
   }

   private static String lIIIlllIl(String lllIIlIIlIlIlII, String lllIIlIIlIlIIIl) {
      try {
         SecretKeySpec lllIIlIIlIlIlll = new SecretKeySpec(
            Arrays.copyOf(MessageDigest.getInstance("MD5").digest(lllIIlIIlIlIIIl.getBytes(StandardCharsets.UTF_8)), llIllII[9]), "DES"
         );
         Cipher lllIIlIIlIlIllI = Cipher.getInstance("DES");
         lllIIlIIlIlIllI.init(llIllII[2], lllIIlIIlIlIlll);
         return new String(lllIIlIIlIlIllI.doFinal(Base64.getDecoder().decode(lllIIlIIlIlIlII.getBytes(StandardCharsets.UTF_8))), StandardCharsets.UTF_8);
      } catch (Exception var4) {
         var4.printStackTrace();
         return null;
      }
   }

   static {
      lIIlIIIII();
      lIIIllllI();
   }
}
