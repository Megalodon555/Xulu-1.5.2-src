package com.elementars.eclient.module.combat;

import com.elementars.eclient.core.Xulu;
import com.elementars.eclient.command.Command;
import com.elementars.eclient.enemy.Enemies;
import com.elementars.eclient.event.EventTarget;
import com.elementars.eclient.event.events.EventReceivePacket;
import com.elementars.eclient.event.events.EventSendPacket;
import com.elementars.eclient.event.events.MotionEvent;
import com.elementars.eclient.event.events.MotionEventPost;
import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.friend.Friends;
import com.elementars.eclient.gui.hud.elements.PvPInfo;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.ColorTextUtils;
import com.elementars.eclient.util.MathUtil;
import com.elementars.eclient.util.Plane;
import com.elementars.eclient.util.RainbowUtils;
import com.elementars.eclient.util.TargetPlayers;
import com.elementars.eclient.util.VectorUtils;
import com.elementars.eclient.util.XuluTessellator;
import com.mojang.realmsclient.gui.ChatFormatting;
import com.elementars.eclient.config.Value;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemAppleGold;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock;
import net.minecraft.network.play.client.CPacketUseEntity;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.potion.Potion;
import net.minecraft.util.CombatRules;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Explosion;

public class AutoCrystal extends Module {
   private final List<BlockPos> placedCrystals = new ArrayList<>();
   private BlockPos render;
   private BlockPos renderOld;
   private Entity renderEnt;
   private boolean switchCooldown = false;
   private boolean isAttacking = false;
   private int oldSlot = -1;
   private int newSlot;
   private int waitCounter;
   private int placeCounter;
   EnumFacing f;
   public static boolean isRand;
   private final Value<Boolean> explode = this.register(new Value<>("Hit", this, true));
   private final Value<String> explodeMode = this.register(new Value<>("Hit Mode", this, "All", new String[]{"All", "OnlyOwn"}));
   private final Value<Boolean> sync = this.register(new Value<>("Sync Break", this, true));
   private final Value<Boolean> spam = this.register(new Value<>("Spam", this, true));
   private final Value<Integer> hitAttempts = this.register(new Value<>("Hit Attempts", this, 5, 0, 20));
   private final Value<Integer> hitRetryDelay = this.register(new Value<>("Retry Delay", this, 2, 0, 20));
   private final Value<Integer> waitTick = this.register(new Value<>("Tick Delay", this, 1, 0, 20));
   private final Value<Integer> placeTick = this.register(new Value<>("Place Delay", this, 1, 0, 20));
   private final Value<Float> range = this.register(new Value<>("Hit Range", this, 5.0F, 0.0F, 10.0F));
   private final Value<Float> walls = this.register(new Value<>("Walls Range", this, 3.5F, 0.0F, 10.0F));
   private final Value<Float> ER = this.register(new Value<>("Enemy Range", this, 5.0F, 0.0F, 10.0F));
   private final Value<Boolean> pre = this.register(new Value<>("Prioritize Enemies", this, false));
   private final Value<Boolean> antiWeakness = this.register(new Value<>("Anti Weakness", this, true));
   private final Value<Boolean> nodesync = this.register(new Value<>("No Desync", this, true));
   private final Value<Boolean> place = this.register(new Value<>("Place", this, true));
   private final Value<Boolean> oneHole = this.register(new Value<>("1.13 Mode", this, false));
   private final Value<Boolean> noSuicide = this.register(new Value<>("No Suicide", this, true));
   private final Value<Boolean> autoSwitch = this.register(new Value<>("Auto Switch", this, true));
   private final Value<Float> placeRange = this.register(new Value<>("Place Range", this, 5.0F, 0.0F, 10.0F));
   private final Value<Integer> minDmg = this.register(new Value<>("Min Damage", this, 5, 0, 40));
   private final Value<Integer> facePlace = this.register(new Value<>("Faceplace HP", this, 6, 0, 40));
   private final Value<Boolean> armor = this.register(new Value<>("Armor Place", this, true));
   private final Value<Integer> armorDmg = this.register(new Value<>("Armor %", this, 15, 0, 100));
   private final Value<Boolean> raytrace = this.register(new Value<>("Raytrace", this, false));
   private final Value<Boolean> rotate = this.register(new Value<>("Rotate", this, true));
   private final Value<String> rotateMode = this.register(new Value<>("Rot. Mode", this, "New", new String[]{"Old", "New"}))
      .visibleWhen(string -> this.rotate.getValue());
   private final Value<Boolean> randRotations = this.register(new Value<>("Random Rotations", this, true));
   private final Value<Boolean> fast = this.register(new Value<>("Fast Mode", this, false));
   private final Value<String> fastType = this.register(new Value<>("Fast Type", this, "Instant", new String[]{"Instant", "Ignore"}));
   private final Value<Boolean> toggleOff = this.register(new Value<>("Toggle Off", this, false));
   private final Value<Integer> toggleHealth = this.register(new Value<>("Toggle Off Health", this, 10, 0, 20));
   private final Value<Boolean> chat = this.register(new Value<>("Toggle Msgs", this, true));
   private final Value<Boolean> watermark = this.register(new Value<>("Watermark", this, true));
   private final Value<String> echatcolor = this.register(new Value<>("Enable Color", this, "White", ColorTextUtils.colors));
   private final Value<String> dchatcolor = this.register(new Value<>("Disable Color", this, "White", ColorTextUtils.colors));
   private final Value<Boolean> renderDamage = this.register(new Value<>("Render Damage", this, false));
   private final Value<Boolean> damageWhite = this.register(new Value<>("Damage Color White", this, false));
   private final Value<Boolean> renderBoolean = this.register(new Value<>("Render", this, true));
   private final Value<String> rendermode = this.register(new Value<>("RenderMode", this, "Solid", new ArrayList<>(Arrays.asList("Solid", "Outline", "Full"))));
   private final Value<Boolean> rainbow = this.register(new Value<>("Esp Rainbow", this, false));
   private final Value<Integer> espR = this.register(new Value<>("Esp Red", this, 200, 0, 255));
   private final Value<Integer> espG = this.register(new Value<>("Esp Green", this, 50, 0, 255));
   private final Value<Integer> espB = this.register(new Value<>("Esp Blue", this, 200, 0, 255));
   private final Value<Integer> espA = this.register(new Value<>("Esp Alpha", this, 50, 0, 255));
   private final Value<Integer> espF = this.register(new Value<>("Full Alpha", this, 80, 0, 255));
   private final Value<Integer> maxSelfDmg = this.register(new Value<>("Max Self Dmg", this, 10, 0, 36));
   private final Value<Boolean> noGappleSwitch = this.register(new Value<>("No Gap Switch", this, false));
   private final Value<Boolean> smoothEsp = this.register(new Value<>("Smooth ESP", this, false));
   private final Value<Integer> smoothSpeed = this.register(new Value<>("Smooth Speed", this, 5, 1, 20));
   public boolean isActive = false;
   ConcurrentHashMap<BlockPos, Integer> fadeList = new ConcurrentHashMap<>();
   private Map<EntityEnderCrystal, Integer> attemptMap = new WeakHashMap<>();
   private Map<EntityEnderCrystal, Integer> retryMap = new WeakHashMap<>();
   private final List<Entity> ignoreList = new ArrayList<>();
   private static float newYaw;
   private static float newPitch;
   private static boolean isSpoofingAngles;
   private static double yaw;
   private static double pitch;

   public AutoCrystal() {
      super("AutoCrystal", "Xulu AutoCrystal", 0, Category.COMBAT, true);
   }

   @Override
   public void onUpdate() {
      if (this.rotateMode.getValue().equalsIgnoreCase("Old")) {
         this.doAutoCrystal();
      }
   }

   private void doAutoCrystal() {
      isRand = this.randRotations.getValue();
      this.isActive = false;
      if (mc.player != null && !mc.player.isDead) {
         if (this.shouldPause()) {
            resetRotation();
         } else {
            if (mc.player.getHealth() <= this.toggleHealth.getValue().intValue() && this.toggleOff.getValue()) {
               this.toggle();
            }

            if (this.fast.getValue() && this.waitTick.getValue() > 0) {
               if (this.waitCounter < this.waitTick.getValue()) {
                  this.waitCounter++;
               } else {
                  this.waitCounter = 0;
               }
            }

            this.fadeList.forEach((pos, alpha) -> {
               if (alpha <= 0) {
                  this.fadeList.remove(pos);
               } else {
                  this.fadeList.put(pos, alpha - this.smoothSpeed.getValue());
               }
            });
            int crystalSlot = mc.player.getHeldItemMainhand().getItem() == Items.END_CRYSTAL ? mc.player.inventory.currentItem : -1;
            if (crystalSlot == -1) {
               for (int l = 0; l < 9; l++) {
                  if (mc.player.inventory.getStackInSlot(l).getItem() == Items.END_CRYSTAL) {
                     crystalSlot = l;
                     break;
                  }
               }
            }

            this.retryMap.forEach((entityEnderCrystal, integer) -> {
               if (entityEnderCrystal.isDead) {
                  this.retryMap.remove(entityEnderCrystal);
               } else if (this.retryMap.get(entityEnderCrystal) != 0) {
                  this.retryMap.put(entityEnderCrystal, integer - 1);
               }
            });
            EntityEnderCrystal crystal = null;
            List<EntityEnderCrystal> crystals = new ArrayList<>();

            for (Entity e : mc.world.loadedEntityList) {
               if (e instanceof EntityEnderCrystal) {
                  EntityEnderCrystal ec = (EntityEnderCrystal)e;
                  if (mc.player.getDistance(ec) <= this.range.getValue() && this.checkCrystal(ec)) {
                     if (this.attemptMap.containsKey(ec) && this.attemptMap.get(ec).equals(this.hitAttempts.getValue())) {
                        if (!this.retryMap.containsKey(ec) || this.retryMap.get(ec) != 0) {
                           if (!this.retryMap.containsKey(ec)) {
                              this.retryMap.put(ec, this.hitRetryDelay.getValue());
                           }
                           continue;
                        }

                        this.attemptMap.put(ec, 0);
                        this.retryMap.remove(ec);
                     }

                     crystals.add(ec);
                  }
               }
            }

            if (!crystals.isEmpty()) {
               crystals.sort(Comparator.comparing(c -> mc.player.getDistance(c)));
               crystal = crystals.get(0);
            }

            if (!this.explode.getValue() || crystal == null || this.fast.getValue() && this.waitCounter != 0) {
               resetRotation();
               if (this.oldSlot != -1) {
                  mc.player.inventory.currentItem = this.oldSlot;
                  this.oldSlot = -1;
               }

               this.isAttacking = false;
               this.isActive = false;
               if (this.placeTick.getValue() > 0) {
                  if (this.placeCounter < this.placeTick.getValue()) {
                     this.placeCounter++;
                     PvPInfo.place = false;
                     return;
                  }

                  this.placeCounter = 0;
               }

               boolean offhand = false;
               if (mc.player.getHeldItemOffhand().getItem() == Items.END_CRYSTAL) {
                  offhand = true;
               } else if (crystalSlot == -1) {
                  return;
               }

               List<BlockPos> blocks = this.findCrystalBlocks();
               List<Entity> entities = new ArrayList<>();
               List<Entity> enemies = new ArrayList<>();

               for (EntityPlayer player : mc.world.playerEntities) {
                  if (!Friends.isFriend(player.getName())) {
                     entities.add(player);
                  }
               }

               entities.sort(Comparator.comparing(ex -> mc.player.getDistance(ex)));
               entities.removeIf(entityx -> mc.player.getDistance(entityx) > this.ER.getValue());
               if (this.pre.getValue()) {
                  for (EntityPlayer playerx : mc.world.playerEntities) {
                     if (!Friends.isFriend(playerx.getName()) && Enemies.isEnemy(playerx.getName())) {
                        enemies.add(playerx);
                     }
                  }

                  enemies.sort(Comparator.comparing(ex -> mc.player.getDistance(ex)));
                  enemies.removeIf(entityx -> mc.player.getDistance(entityx) > this.ER.getValue());
                  if (!enemies.isEmpty()) {
                     entities.clear();
                     entities.addAll(enemies);
                  }
               }

               BlockPos q = null;
               double damage = 0.5;
               double dist = 6.9696969E7;

               for (Entity entity : entities) {
                  if (entity != mc.player && !(((EntityLivingBase)entity).getHealth() <= 0.0F) && !entity.isDead && mc.player != null) {
                     for (BlockPos blockPos : blocks) {
                        double b = entity.getDistanceSq(blockPos);
                        if (!entity.isDead && !(((EntityLivingBase)entity).getHealth() <= 0.0F) && !(b >= 169.0)) {
                           double d = calculateDamage(blockPos.getX() + 0.5, blockPos.getY() + 1, blockPos.getZ() + 0.5, entity);
                           if ((
                                 !(d < this.minDmg.getValue().intValue())
                                    || !(
                                       ((EntityLivingBase)entity).getHealth() + ((EntityLivingBase)entity).getAbsorptionAmount()
                                          > (
                                             AutoTotem.isFullArmor((EntityPlayer)entity) && !this.isArmorLow((EntityPlayer)entity)
                                                ? this.facePlace.getValue()
                                                : 36
                                          )
                                    )
                              )
                              && d > damage) {
                              double self = calculateDamage(blockPos.getX() + 0.5, blockPos.getY() + 1, blockPos.getZ() + 0.5, mc.player);
                              if ((!(self > d) || d < ((EntityLivingBase)entity).getHealth())
                                 && !(self - 0.5 > mc.player.getHealth())
                                 && !(self > this.maxSelfDmg.getValue().intValue())) {
                                 damage = d;
                                 q = blockPos;
                                 this.renderEnt = entity;
                              }
                           }
                        }
                     }
                  }
               }

               if (damage == 0.5) {
                  this.render = null;
                  this.renderEnt = null;
                  resetRotation();
               } else {
                  this.render = q;
                  if (this.place.getValue()) {
                     if (mc.player == null) {
                        PvPInfo.place = false;
                        return;
                     }

                     this.isActive = true;
                     if (this.rotate.getValue()) {
                        this.lookAtPacket(q.getX() + 0.5, q.getY() - 0.5, q.getZ() + 0.5, mc.player);
                     }

                     RayTraceResult result = mc.world
                        .rayTraceBlocks(
                           new Vec3d(mc.player.posX, mc.player.posY + mc.player.getEyeHeight(), mc.player.posZ),
                           new Vec3d(q.getX() + 0.5, q.getY() - 0.5, q.getZ() + 0.5)
                        );
                     if (this.raytrace.getValue()) {
                        if (result == null || result.sideHit == null) {
                           q = null;
                           this.f = null;
                           this.render = null;
                           resetRotation();
                           this.isActive = false;
                           PvPInfo.place = false;
                           return;
                        }

                        this.f = result.sideHit;
                     }

                     if (!offhand && mc.player.inventory.currentItem != crystalSlot) {
                        if (this.autoSwitch.getValue()) {
                           if (this.noGappleSwitch.getValue() && this.isEatingGap()) {
                              this.isActive = false;
                              resetRotation();
                              PvPInfo.place = false;
                              return;
                           }

                           this.isActive = true;
                           mc.player.inventory.currentItem = crystalSlot;
                           resetRotation();
                           this.switchCooldown = true;
                        }

                        PvPInfo.place = false;
                        return;
                     }

                     if (this.switchCooldown) {
                        this.switchCooldown = false;
                        PvPInfo.place = false;
                        return;
                     }

                     if (q != null && mc.player != null) {
                        PvPInfo.place = true;
                        this.isActive = true;
                        if (this.raytrace.getValue() && this.f != null) {
                           mc.player
                              .connection
                              .sendPacket(new CPacketPlayerTryUseItemOnBlock(q, this.f, offhand ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND, 0.0F, 0.0F, 0.0F));
                        } else {
                           mc.player
                              .connection
                              .sendPacket(
                                 new CPacketPlayerTryUseItemOnBlock(q, EnumFacing.UP, offhand ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND, 0.0F, 0.0F, 0.0F)
                              );
                        }

                        TargetPlayers.addTargetedPlayer(this.renderEnt.getName());
                     }

                     this.isActive = false;
                  }
               }
            } else if (!mc.player.canEntityBeSeen(crystal) && mc.player.getDistance(crystal) > this.walls.getValue()) {
               PvPInfo.attack = false;
            } else {
               if (!this.fast.getValue() && this.waitTick.getValue() > 0) {
                  if (this.waitCounter < this.waitTick.getValue()) {
                     this.waitCounter++;
                     PvPInfo.attack = false;
                     return;
                  }

                  this.waitCounter = 0;
               }

               if (this.antiWeakness.getValue() && mc.player.isPotionActive(MobEffects.WEAKNESS)) {
                  if (!this.isAttacking) {
                     this.oldSlot = mc.player.inventory.currentItem;
                     PvPInfo.attack = true;
                     this.isAttacking = true;
                  }

                  this.newSlot = -1;

                  for (int i = 0; i < 9; i++) {
                     ItemStack stack = mc.player.inventory.getStackInSlot(i);
                     if (stack != ItemStack.EMPTY) {
                        if (stack.getItem() instanceof ItemSword) {
                           this.newSlot = i;
                           break;
                        }

                        if (stack.getItem() instanceof ItemTool) {
                           this.newSlot = i;
                           break;
                        }
                     }
                  }

                  if (this.newSlot != -1) {
                     mc.player.inventory.currentItem = this.newSlot;
                     this.switchCooldown = true;
                  }
               }

               PvPInfo.attack = true;
               this.isActive = true;
               if (this.rotate.getValue()) {
                  this.lookAtPacket(crystal.posX, crystal.posY, crystal.posZ, mc.player);
               }

               if (this.spam.getValue()) {
                  for (int ix = 0; ix < 50; ix++) {
                     if (this.sync.getValue()) {
                        mc.player.connection.sendPacket(new CPacketUseEntity(crystal));
                     } else {
                        mc.playerController.attackEntity(mc.player, crystal);
                     }
                  }
               } else if (this.sync.getValue()) {
                  mc.player.connection.sendPacket(new CPacketUseEntity(crystal));
               } else {
                  mc.playerController.attackEntity(mc.player, crystal);
               }

               mc.player.swingArm(EnumHand.MAIN_HAND);
               this.isActive = false;
               if (this.fast.getValue()) {
                  String var26 = this.fastType.getValue();
                  switch (var26) {
                     case "Instant":
                        crystal.setDead();
                        break;
                     case "Ignore":
                        this.ignoreList.add(crystal);
                  }
               }

               if (this.attemptMap.containsKey(crystal)) {
                  this.attemptMap.put(crystal, this.attemptMap.get(crystal) + 1);
               } else {
                  this.attemptMap.put(crystal, 1);
               }
            }
         }
      }
   }

   @Override
   public void onRender() {
      if (this.render != null && mc.player != null) {
         if (this.renderBoolean.getValue()) {
            if (this.renderDamage.getValue()) {
               int color1 = this.espR.getValue();
               int color2 = this.espG.getValue();
               int color3 = this.espB.getValue();
               if (this.rainbow.getValue()) {
                  color1 = RainbowUtils.r;
                  color2 = RainbowUtils.g;
                  color3 = RainbowUtils.b;
               }

               Plane pos = VectorUtils.toScreen(this.render.getX() + 0.5, this.render.getY() + 0.5, this.render.getZ() + 0.5);
               float damage = calculateDamage(this.render.getX() + 0.5, this.render.getY() + 1, this.render.getZ() + 0.5, this.renderEnt);
               String text = String.valueOf(MathUtil.round(damage, 1));
               fontRenderer.drawStringWithShadow(
                  text,
                  (float)pos.getX() - fontRenderer.getStringWidth(text) / 2,
                  (float)pos.getY() - fontRenderer.FONT_HEIGHT / 2,
                  this.damageWhite.getValue() ? -1 : new Color(color1, color2, color3).getRGB()
               );
            }
         }
      }
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      if (this.render != null && mc.player != null) {
         if (this.renderBoolean.getValue()) {
            if (this.renderOld != null && this.renderOld != this.render) {
               this.fadeList.put(this.renderOld, this.espA.getValue());
            }

            int color1 = this.espR.getValue();
            int color2 = this.espG.getValue();
            int color3 = this.espB.getValue();
            if (this.rainbow.getValue()) {
               color1 = RainbowUtils.r;
               color2 = RainbowUtils.g;
               color3 = RainbowUtils.b;
            }

            if (this.rendermode.getValue().equalsIgnoreCase("Solid")) {
               XuluTessellator.prepare(7);
               XuluTessellator.drawBox(this.render, color1, color2, color3, this.espA.getValue(), 63);
               XuluTessellator.release();
            } else if (this.rendermode.getValue().equalsIgnoreCase("Outline")) {
               IBlockState iBlockState2 = mc.world.getBlockState(this.render);
               Vec3d interp2 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
               XuluTessellator.drawBoundingBox(
                  iBlockState2.getSelectedBoundingBox(mc.world, this.render).grow(0.002F).offset(-interp2.x, -interp2.y, -interp2.z),
                  1.5F,
                  color1,
                  color2,
                  color3,
                  this.espA.getValue()
               );
            } else if (this.rendermode.getValue().equalsIgnoreCase("Full")) {
               IBlockState iBlockState3 = mc.world.getBlockState(this.render);
               Vec3d interp3 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
               XuluTessellator.drawFullBox(
                  iBlockState3.getSelectedBoundingBox(mc.world, this.render).grow(0.002F).offset(-interp3.x, -interp3.y, -interp3.z),
                  this.render,
                  1.5F,
                  color1,
                  color2,
                  color3,
                  this.espA.getValue(),
                  this.espF.getValue()
               );
            }

            if (this.smoothEsp.getValue()) {
               for (BlockPos pos : this.fadeList.keySet()) {
                  if (this.fadeList.get(pos) < 0) {
                     this.fadeList.remove(pos);
                  } else if (this.rendermode.getValue().equalsIgnoreCase("Solid")) {
                     XuluTessellator.prepare(7);
                     XuluTessellator.drawBox(pos, color1, color2, color3, this.fadeList.get(pos), 63);
                     XuluTessellator.release();
                  } else if (this.rendermode.getValue().equalsIgnoreCase("Outline")) {
                     IBlockState iBlockState2 = mc.world.getBlockState(pos);
                     Vec3d interp2 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
                     XuluTessellator.drawBoundingBox(
                        iBlockState2.getSelectedBoundingBox(mc.world, pos).grow(0.002F).offset(-interp2.x, -interp2.y, -interp2.z),
                        1.5F,
                        color1,
                        color2,
                        color3,
                        this.fadeList.get(pos)
                     );
                  } else if (this.rendermode.getValue().equalsIgnoreCase("Full")) {
                     IBlockState iBlockState3 = mc.world.getBlockState(pos);
                     Vec3d interp3 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
                     XuluTessellator.drawFullBox(
                        iBlockState3.getSelectedBoundingBox(mc.world, pos).grow(0.002F).offset(-interp3.x, -interp3.y, -interp3.z),
                        this.render,
                        1.5F,
                        color1,
                        color2,
                        color3,
                        this.fadeList.get(pos),
                        this.espF.getValue()
                     );
                  }
               }
            }

            this.renderOld = this.render;
         }
      }
   }

   @Override
   public String getHudInfo() {
      if (this.renderEnt != null) {
         return mc.player.getDistance(this.renderEnt) <= this.range.getValue()
            ? ChatFormatting.GREEN + this.renderEnt.getName()
            : ChatFormatting.RED + this.renderEnt.getName();
      } else {
         return null;
      }
   }

   private boolean checkCrystal(Entity e) {
      if (e == null) {
         return false;
      } else {
         if (this.noSuicide.getValue()) {
            double self = calculateDamage(e.posX, e.posY, e.posZ, mc.player);
            if (self - 0.5 > mc.player.getHealth()) {
               return false;
            }
         }

         String var10 = this.explodeMode.getValue();
         switch (var10) {
            case "OnlyOwn":
               if (this.render != null && this.render.getDistance((int)e.posX, (int)e.posY, (int)e.posZ) <= 3.0) {
                  return true;
               }

               if (this.placedCrystals.isEmpty()) {
                  break;
               }

               synchronized (this.placedCrystals) {
                  try {
                     for (BlockPos pos : this.placedCrystals) {
                        if (pos.getDistance((int)e.posX, (int)e.posY, (int)e.posZ) <= 3.0) {
                           return true;
                        }
                     }
                  } catch (Exception var8) {
                     var8.printStackTrace();
                  }
                  break;
               }
            case "All":
               return true;
         }

         return false;
      }
   }

   private boolean isArmorLow(EntityPlayer player) {
      if (!this.armor.getValue()) {
         return false;
      } else {
         for (ItemStack stack : player.getArmorInventoryList()) {
            float green = ((float)stack.getMaxDamage() - stack.getItemDamage()) / stack.getMaxDamage();
            float red = 1.0F - green;
            int dmg = 100 - (int)(red * 100.0F);
            if (dmg <= this.armorDmg.getValue()) {
               return true;
            }
         }

         return false;
      }
   }

   private boolean isEatingGap() {
      return mc.player.getHeldItemMainhand().getItem() instanceof ItemAppleGold && mc.player.isHandActive();
   }

   private void lookAtPacket(double px, double py, double pz, EntityPlayer me) {
      double[] v = calculateLookAt(px, py, pz, me);
      setYawAndPitch((float)v[0], (float)v[1]);
   }

   private boolean canPlaceCrystal(BlockPos blockPos) {
      BlockPos boost = blockPos.add(0, 1, 0);
      BlockPos boost2 = blockPos.add(0, 2, 0);
      return (mc.world.getBlockState(blockPos).getBlock() == Blocks.BEDROCK || mc.world.getBlockState(blockPos).getBlock() == Blocks.OBSIDIAN)
         && mc.world.getBlockState(boost).getBlock() == Blocks.AIR
         && (this.oneHole.getValue() || mc.world.getBlockState(boost2).getBlock() == Blocks.AIR)
         && this.isTrulyEmpty(mc.world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(boost)))
         && this.isTrulyEmpty(mc.world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(boost2)));
   }

   private boolean isTrulyEmpty(List<Entity> list) {
      if (list.isEmpty()) {
         return true;
      } else {
         boolean isEmpty = true;

         for (Entity e : list) {
            if (!this.ignoreList.contains(e)) {
               isEmpty = false;
               break;
            }
         }

         return isEmpty;
      }
   }

   public static BlockPos getPlayerPos() {
      return new BlockPos(Math.floor(mc.player.posX), Math.floor(mc.player.posY), Math.floor(mc.player.posZ));
   }

   private List<BlockPos> findCrystalBlocks() {
      NonNullList<BlockPos> positions = NonNullList.create();
      positions.addAll(
         this.getSphere(getPlayerPos(), this.placeRange.getValue(), this.placeRange.getValue().intValue(), false, true, 0)
            .stream()
            .filter(this::canPlaceCrystal)
            .collect(Collectors.toList())
      );
      return positions;
   }

   public List<BlockPos> getSphere(BlockPos loc, float r, int h, boolean hollow, boolean sphere, int plus_y) {
      List<BlockPos> circleblocks = new ArrayList<>();
      int cx = loc.getX();
      int cy = loc.getY();
      int cz = loc.getZ();

      for (int x = cx - (int)r; x <= cx + r; x++) {
         for (int z = cz - (int)r; z <= cz + r; z++) {
            for (int y = sphere ? cy - (int)r : cy; y < (sphere ? cy + r : cy + h); y++) {
               double dist = (cx - x) * (cx - x) + (cz - z) * (cz - z) + (sphere ? (cy - y) * (cy - y) : 0);
               if (dist < r * r && (!hollow || !(dist < (r - 1.0F) * (r - 1.0F)))) {
                  BlockPos l = new BlockPos(x, y + plus_y, z);
                  circleblocks.add(l);
               }
            }
         }
      }

      return circleblocks;
   }

   public static float calculateDamage(double posX, double posY, double posZ, Entity entity) {
      float doubleExplosionSize = 12.0F;
      double distancedsize = entity.getDistance(posX, posY, posZ) / doubleExplosionSize;
      Vec3d vec3d = new Vec3d(posX, posY, posZ);
      double blockDensity = entity.world.getBlockDensity(vec3d, entity.getEntityBoundingBox());
      double v = (1.0 - distancedsize) * blockDensity;
      float damage = (int)((v * v + v) / 2.0 * 7.0 * doubleExplosionSize + 1.0);
      double finald = 1.0;
      if (entity instanceof EntityLivingBase) {
         finald = getBlastReduction((EntityLivingBase)entity, getDamageMultiplied(damage), new Explosion(mc.world, null, posX, posY, posZ, 6.0F, false, true));
      }

      return (float)finald;
   }

   public static float getBlastReduction(EntityLivingBase entity, float damage, Explosion explosion) {
      if (entity instanceof EntityPlayer) {
         EntityPlayer ep = (EntityPlayer)entity;
         DamageSource ds = DamageSource.causeExplosionDamage(explosion);
         damage = CombatRules.getDamageAfterAbsorb(
            damage, ep.getTotalArmorValue(), (float)ep.getEntityAttribute(SharedMonsterAttributes.ARMOR_TOUGHNESS).getAttributeValue()
         );
         int k = EnchantmentHelper.getEnchantmentModifierDamage(ep.getArmorInventoryList(), ds);
         float f = MathHelper.clamp(k, 0.0F, 20.0F);
         damage *= 1.0F - f / 25.0F;
         if (entity.isPotionActive(Potion.getPotionById(11))) {
            damage -= damage / 4.0F;
         }

         return damage;
      } else {
         return CombatRules.getDamageAfterAbsorb(
            damage, entity.getTotalArmorValue(), (float)entity.getEntityAttribute(SharedMonsterAttributes.ARMOR_TOUGHNESS).getAttributeValue()
         );
      }
   }

   private static float getDamageMultiplied(float damage) {
      int diff = mc.world.getDifficulty().getId();
      return damage * (diff == 0 ? 0.0F : (diff == 2 ? 1.0F : (diff == 1 ? 0.5F : 1.5F)));
   }

   public static float calculateDamage(EntityEnderCrystal crystal, Entity entity) {
      return calculateDamage(crystal.posX, crystal.posY, crystal.posZ, entity);
   }

   public static void updateRotations() {
      newYaw = mc.player.rotationYaw;
      newPitch = mc.player.rotationPitch;
   }

   public static void restoreRotations() {
      mc.player.rotationYaw = newYaw;
      mc.player.rotationYawHead = newYaw;
      mc.player.rotationPitch = newPitch;
      resetRotation();
   }

   public static void setPlayerRotations(float yaw, float pitch) {
      mc.player.rotationYaw = yaw;
      mc.player.rotationYawHead = yaw;
      mc.player.rotationPitch = pitch;
   }

   @EventTarget
   public void onMotionPre(MotionEvent event) {
      if (this.rotate.getValue() && this.rotateMode.getValue().equalsIgnoreCase("New")) {
         updateRotations();
         this.doAutoCrystal();
      }
   }

   @EventTarget
   public void onMotionPost(MotionEventPost event) {
      if (this.rotate.getValue() && this.rotateMode.getValue().equalsIgnoreCase("New")) {
         restoreRotations();
      }
   }

   private static void setYawAndPitch(float yaw1, float pitch1) {
      Random rand = new Random(2L);
      yaw = yaw1 + (isRand ? rand.nextFloat() / 100.0F : 0.0F);
      pitch = pitch1 + (isRand ? rand.nextFloat() / 100.0F : 0.0F);
      isSpoofingAngles = true;
   }

   private static void resetRotation() {
      if (isSpoofingAngles) {
         yaw = mc.player.rotationYaw;
         pitch = mc.player.rotationPitch;
         isSpoofingAngles = false;
      }
   }

   public static double[] calculateLookAt(double px, double py, double pz, EntityPlayer me) {
      double dirx = me.posX - px;
      double diry = me.posY - py;
      double dirz = me.posZ - pz;
      double len = Math.sqrt(dirx * dirx + diry * diry + dirz * dirz);
      dirx /= len;
      diry /= len;
      dirz /= len;
      double pitch = Math.asin(diry);
      double yaw = Math.atan2(dirz, dirx);
      pitch = pitch * 180.0 / Math.PI;
      yaw = yaw * 180.0 / Math.PI;
      yaw += 90.0;
      return new double[]{yaw, pitch};
   }

   @EventTarget
   public void onSend(EventSendPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof CPacketPlayer && this.rotate.getValue() && isSpoofingAngles) {
         ((CPacketPlayer)packet).yaw = (float)yaw;
         ((CPacketPlayer)packet).pitch = (float)pitch;
      }

      if (event.getPacket() instanceof CPacketPlayerTryUseItemOnBlock) {
         CPacketPlayerTryUseItemOnBlock cpacket = (CPacketPlayerTryUseItemOnBlock)event.getPacket();
         if (mc.player.getHeldItemMainhand().getItem() == Items.END_CRYSTAL || mc.player.getHeldItemOffhand().getItem() == Items.END_CRYSTAL) {
            synchronized (this.placedCrystals) {
               this.placedCrystals.add(cpacket.getPos());
            }
         }
      }
   }

   @EventTarget
   public void onRecieve(EventReceivePacket event) {
      if (event.getPacket() instanceof SPacketSoundEffect && this.nodesync.getValue()) {
         SPacketSoundEffect packet = (SPacketSoundEffect)event.getPacket();
         if (packet.getCategory() == SoundCategory.BLOCKS && packet.getSound() == SoundEvents.ENTITY_GENERIC_EXPLODE) {
            for (Entity e : Minecraft.getMinecraft().world.loadedEntityList) {
               if (e instanceof EntityEnderCrystal) {
                  if (e.getDistance(packet.getX(), packet.getY(), packet.getZ()) <= 6.0) {
                     e.setDead();
                  }

                  this.placedCrystals.removeIf(p_Pos -> p_Pos.getDistance((int)packet.getX(), (int)packet.getY(), (int)packet.getZ()) <= 6.0);
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      Xulu.EVENT_MANAGER.register(this);
      this.isActive = false;
      if (this.chat.getValue() && mc.player != null) {
         if (this.watermark.getValue()) {
            Command.sendChatMessage(ColorTextUtils.getColor(this.echatcolor.getValue()) + "AutoCrystal ON");
         } else {
            Command.sendRawChatMessage(ColorTextUtils.getColor(this.echatcolor.getValue()) + "AutoCrystal ON");
         }
      }
   }

   @Override
   public void onDisable() {
      Xulu.EVENT_MANAGER.unregister(this);
      PvPInfo.place = false;
      PvPInfo.attack = false;
      this.render = null;
      this.renderEnt = null;
      resetRotation();
      this.isActive = false;
      this.ignoreList.clear();
      this.attemptMap.clear();
      this.retryMap.clear();
      if (this.chat.getValue()) {
         if (this.watermark.getValue()) {
            Command.sendChatMessage(ColorTextUtils.getColor(this.dchatcolor.getValue()) + "AutoCrystal OFF");
         } else {
            Command.sendRawChatMessage(ColorTextUtils.getColor(this.dchatcolor.getValue()) + "AutoCrystal OFF");
         }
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
