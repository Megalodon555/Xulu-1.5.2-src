package com.elementars.eclient.module.combat;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventSendPacket;
import com.elementars.eclient.friend.Friends;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.EntityUtil;
import com.elementars.eclient.util.LagCompensator;
import com.elementars.eclient.config.Value;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.Vec3d;

public class Aura extends Module {
   final Value<Boolean> players = this.register(new Value<>("Players", this, true));
   final Value<Boolean> animals = this.register(new Value<>("Animals", this, false));
   final Value<Boolean> mobs = this.register(new Value<>("Mobs", this, false));
   final Value<Double> range = this.register(new Value<>("Range", this, 5.5, 1.0, 10.0));
   final Value<Boolean> wait = this.register(new Value<>("Wait", this, true));
   final Value<Boolean> walls = this.register(new Value<>("Walls", this, false));
   final Value<Boolean> rotate = this.register(new Value<>("Rotate", this, true));
   final Value<Boolean> sharpness = this.register(new Value<>("32k Switch", this, false));
   boolean isSpoofingAngles = false;
   double yaw;
   double pitch;

   public Aura() {
      super("Aura", "Hits people", 0, Category.COMBAT, true);
   }

   @Override
   public void onUpdate() {
      if (!mc.player.isDead) {
         if (this.shouldPause()) {
            this.resetRotation();
         } else {
            boolean shield = mc.player.getHeldItemOffhand().getItem().equals(Items.SHIELD) && mc.player.getActiveHand() == EnumHand.OFF_HAND;
            boolean gap = mc.player.getHeldItemOffhand().getItem().equals(Items.GOLDEN_APPLE) && mc.player.getActiveHand() == EnumHand.OFF_HAND;
            if (!mc.player.isHandActive() || shield || gap) {
               if (this.wait.getValue()) {
                  if (mc.player.getCooledAttackStrength(this.getLagComp()) < 1.0F) {
                     return;
                  }

                  if (mc.player.ticksExisted % 2 != 0) {
                     return;
                  }
               }

               for (Entity target : Minecraft.getMinecraft().world.loadedEntityList) {
                  if (EntityUtil.isLiving(target)
                     && target != mc.player
                     && !(mc.player.getDistance(target) > this.range.getValue())
                     && !(((EntityLivingBase)target).getHealth() <= 0.0F)
                     && (((EntityLivingBase)target).hurtTime == 0 || !this.wait.getValue())
                     && (this.walls.getValue() || mc.player.canEntityBeSeen(target) || this.canEntityFeetBeSeen(target))) {
                     if (this.players.getValue() && target instanceof EntityPlayer && !Friends.isFriend(target.getName())) {
                        this.attack(target);
                        return;
                     }

                     if (EntityUtil.isPassive(target) ? this.animals.getValue() : EntityUtil.isMobAggressive(target) && this.mobs.getValue()) {
                        this.attack(target);
                        return;
                     }
                  }
               }

               this.resetRotation();
            }
         }
      }
   }

   private boolean checkSharpness(ItemStack stack) {
      if (stack.getTagCompound() == null) {
         return false;
      } else {
         NBTTagList enchants = (NBTTagList)stack.getTagCompound().getTag("ench");
         if (enchants == null) {
            return false;
         } else {
            for (int i = 0; i < enchants.tagCount(); i++) {
               NBTTagCompound enchant = enchants.getCompoundTagAt(i);
               if (enchant.getInteger("id") == 16) {
                  int lvl = enchant.getInteger("lvl");
                  if (lvl >= 16) {
                     return true;
                  }
                  break;
               }
            }

            return false;
         }
      }
   }

   private void attack(Entity e) {
      if (this.sharpness.getValue() && !this.checkSharpness(mc.player.getHeldItemMainhand())) {
         int newSlot = -1;

         for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.inventory.getStackInSlot(i);
            if (stack != ItemStack.EMPTY && this.checkSharpness(stack)) {
               newSlot = i;
               break;
            }
         }

         if (newSlot != -1) {
            mc.player.inventory.currentItem = newSlot;
         }
      }

      if (this.rotate.getValue()) {
         this.lookAtPacket(e.posX, e.posY, e.posZ, mc.player);
      }

      mc.playerController.attackEntity(mc.player, e);
      mc.player.swingArm(EnumHand.MAIN_HAND);
   }

   private float getLagComp() {
      return this.wait.getValue() ? -(20.0F - LagCompensator.INSTANCE.getTickRate()) : 0.0F;
   }

   private boolean canEntityFeetBeSeen(Entity entityIn) {
      return mc.world
            .rayTraceBlocks(
               new Vec3d(mc.player.posX, mc.player.posX + mc.player.getEyeHeight(), mc.player.posZ),
               new Vec3d(entityIn.posX, entityIn.posY, entityIn.posZ),
               false,
               true,
               false
            )
         == null;
   }

   private void lookAtPacket(double px, double py, double pz, EntityPlayer me) {
      double[] v = AutoCrystal.calculateLookAt(px, py, pz, me);
      this.setYawAndPitch((float)v[0], (float)v[1]);
   }

   private void setYawAndPitch(float yaw1, float pitch1) {
      this.yaw = yaw1;
      this.pitch = pitch1;
      this.isSpoofingAngles = true;
   }

   private void resetRotation() {
      if (this.isSpoofingAngles) {
         this.yaw = mc.player.rotationYaw;
         this.pitch = mc.player.rotationPitch;
         this.isSpoofingAngles = false;
      }
   }

   @Override
   public void onDisable() {
      this.resetRotation();
   }

   @EventTarget
   public void onSend(EventSendPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof CPacketPlayer && this.rotate.getValue() && this.isSpoofingAngles) {
         ((CPacketPlayer)packet).yaw = (float)this.yaw;
         ((CPacketPlayer)packet).pitch = (float)this.pitch;
      }
   }

   private boolean shouldPause() {
      if (Xulu.MODULE_MANAGER.getModule(Surround.class).isToggled()
         && Surround.isExposed()
         && Xulu.MODULE_MANAGER.getModuleT(Surround.class).findObiInHotbar() != -1) {
         return true;
      } else if (Xulu.MODULE_MANAGER.getModule(AutoTrap.class).isToggled()) {
         return true;
      } else {
         return Xulu.MODULE_MANAGER.getModule(HoleFill.class).isToggled()
            ? true
            : Xulu.MODULE_MANAGER.getModule(HoleBlocker.class).isToggled()
               && HoleBlocker.isExposed()
               && Xulu.MODULE_MANAGER.getModuleT(Surround.class).findObiInHotbar() != -1;
      }
   }
}
