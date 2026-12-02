package com.elementars.eclient.module.combat;

import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.friend.Friends;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import com.elementars.eclient.util.EntityUtil;
import com.elementars.eclient.util.MathUtil;
import com.elementars.eclient.util.XuluTessellator;
import com.elementars.eclient.config.Value;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class FuckedDetect extends Module {
   private final Value<Integer> red = this.register(new Value<>("Red", this, 255, 0, 255));
   private final Value<Integer> green = this.register(new Value<>("Green", this, 255, 0, 255));
   private final Value<Integer> blue = this.register(new Value<>("Blue", this, 255, 0, 255));
   private final Value<Integer> alpha = this.register(new Value<>("Alpha", this, 70, 0, 255));
   private final Value<Integer> distance = this.register(new Value<>("Draw Distance", this, 20, 0, 30));
   private final Value<Boolean> drawFriends = this.register(new Value<>("Draw Friends", this, false));
   private final Value<Boolean> drawOwn = this.register(new Value<>("Draw Own", this, false));
   private final Value<String> renderMode = this.register(
      new Value<>("RenderMode", this, "Solid", new ArrayList<>(Arrays.asList("Solid", "Flat", "Outline", "Full")))
   );
   public Set<EntityPlayer> fuckedPlayers;

   public FuckedDetect() {
      super("FuckedDetector", "Detects when people are fucked", 0, Category.COMBAT, true);
   }

   @Override
   public void onEnable() {
      this.fuckedPlayers = new HashSet<>();
   }

   @Override
   public void onUpdate() {
      if (!mc.player.isDead && mc.player != null && this.isToggled()) {
         this.getList();
      }
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      for (EntityPlayer e : this.fuckedPlayers) {
         this.drawBlock(new BlockPos(e.posX, e.posY, e.posZ), this.red.getValue(), this.green.getValue(), this.blue.getValue());
      }
   }

   private void drawBlock(BlockPos renderBlock, int r, int g, int b) {
      if (this.renderMode.getValue().equalsIgnoreCase("Solid")) {
         XuluTessellator.prepare(7);
         XuluTessellator.drawBox(renderBlock, r, g, b, this.alpha.getValue(), 63);
         XuluTessellator.release();
      } else if (this.renderMode.getValue().equalsIgnoreCase("Flat")) {
         XuluTessellator.prepare(7);
         XuluTessellator.drawBox(renderBlock, r, g, b, this.alpha.getValue(), 1);
         XuluTessellator.release();
      } else if (this.renderMode.getValue().equalsIgnoreCase("Outline")) {
         IBlockState iBlockState2 = mc.world.getBlockState(renderBlock);
         Vec3d interp2 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
         XuluTessellator.drawBoundingBox(
            iBlockState2.getSelectedBoundingBox(mc.world, renderBlock).grow(0.002F).offset(-interp2.x, -interp2.y, -interp2.z),
            1.5F,
            r,
            g,
            b,
            this.alpha.getValue()
         );
      } else if (this.renderMode.getValue().equalsIgnoreCase("Full")) {
         IBlockState iBlockState3 = mc.world.getBlockState(renderBlock);
         Vec3d interp3 = MathUtil.interpolateEntity(mc.player, mc.getRenderPartialTicks());
         XuluTessellator.drawFullBox(
            iBlockState3.getSelectedBoundingBox(mc.world, renderBlock).grow(0.002F).offset(-interp3.x, -interp3.y, -interp3.z),
            renderBlock,
            1.5F,
            r,
            g,
            b,
            this.alpha.getValue(),
            255
         );
      }
   }

   public static Vec3d interpolateEntity(Entity entity, float time) {
      return new Vec3d(
         entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * time,
         entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * time,
         entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * time
      );
   }

   private boolean canPlaceCrystal(BlockPos blockPos) {
      BlockPos boost = blockPos.add(0, 1, 0);
      BlockPos boost2 = blockPos.add(0, 2, 0);
      return (mc.world.getBlockState(blockPos).getBlock() == Blocks.BEDROCK || mc.world.getBlockState(blockPos).getBlock() == Blocks.OBSIDIAN)
         && mc.world.getBlockState(boost).getBlock() == Blocks.AIR
         && mc.world.getBlockState(boost2).getBlock() == Blocks.AIR
         && mc.world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(boost)).isEmpty()
         && mc.world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(boost2)).isEmpty();
   }

   public Boolean checkHole(EntityPlayer ent) {
      BlockPos pos = new BlockPos(ent.posX, ent.posY - 1.0, ent.posZ);
      if (mc.world.getBlockState(pos).getBlock() == Blocks.AIR) {
         return false;
      } else if (!this.canPlaceCrystal(pos.south())
         && (!this.canPlaceCrystal(pos.south().south()) || mc.world.getBlockState(pos.add(0, 1, 1)).getBlock() != Blocks.AIR)) {
         if (!this.canPlaceCrystal(pos.east())
            && (!this.canPlaceCrystal(pos.east().east()) || mc.world.getBlockState(pos.add(1, 1, 0)).getBlock() != Blocks.AIR)) {
            return !this.canPlaceCrystal(pos.west())
                  && (!this.canPlaceCrystal(pos.west().west()) || mc.world.getBlockState(pos.add(-1, 1, 0)).getBlock() != Blocks.AIR)
               ? this.canPlaceCrystal(pos.north())
                  || this.canPlaceCrystal(pos.north().north()) && mc.world.getBlockState(pos.add(0, 1, -1)).getBlock() == Blocks.AIR
               : true;
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   public Set<EntityPlayer> getList() {
      this.fuckedPlayers.clear();

      for (EntityPlayer ent : mc.world.playerEntities) {
         if (EntityUtil.isLiving(ent)
            && !(ent.getHealth() <= 0.0F)
            && this.checkHole(ent)
            && (this.drawOwn.getValue() || ent.getName() != mc.player.getName())
            && (this.drawFriends.getValue() || !Friends.isFriend(ent.getName()))
            && !(mc.player.getDistance(ent) > this.distance.getValue().intValue())) {
            this.fuckedPlayers.add(ent);
         }
      }

      return this.fuckedPlayers;
   }
}
