package com.elementars.eclient.module.render;

import com.elementars.eclient.command.Command;
import com.elementars.eclient.event.events.RenderEvent;
import com.elementars.eclient.module.Category;
import com.elementars.eclient.module.Module;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.pathfinding.WalkNodeProcessor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public class Pathfind extends Module {
   public static ArrayList<PathPoint> points = new ArrayList<>();
   static PathPoint to = null;

   public Pathfind() {
      super("Pathfind", "Finds a path lol", 0, Category.RENDER, true);
   }

   public static boolean createPath(PathPoint end) {
      to = end;
      WalkNodeProcessor walkNodeProcessor = new Pathfind.AnchoredWalkNodeProcessor(new PathPoint((int)mc.player.posX, (int)mc.player.posY, (int)mc.player.posZ));
      EntityZombie zombie = new EntityZombie(mc.world);
      zombie.setPathPriority(PathNodeType.WATER, 16.0F);
      zombie.posX = mc.player.posX;
      zombie.posY = mc.player.posY;
      zombie.posZ = mc.player.posZ;
      PathFinder finder = new PathFinder(walkNodeProcessor);
      Path path = finder.findPath(mc.world, zombie, new BlockPos(end.x, end.y, end.z), Float.MAX_VALUE);
      zombie.setPathPriority(PathNodeType.WATER, 0.0F);
      if (path == null) {
         Command.sendChatMessage("Failed to create path!");
         return false;
      } else {
         points = new ArrayList<>(Arrays.asList(path.points));
         return points.get(points.size() - 1).distanceTo(end) <= 1.0F;
      }
   }

   @Override
   public void onWorldRender(RenderEvent event) {
      if (!points.isEmpty()) {
         GL11.glDisable(3042);
         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glLineWidth(1.5F);
         GL11.glColor3f(1.0F, 1.0F, 1.0F);
         GlStateManager.disableDepth();
         GL11.glBegin(1);
         PathPoint first = points.get(0);
         GL11.glVertex3d(
            first.x - mc.getRenderManager().renderPosX + 0.5, first.y - mc.getRenderManager().renderPosY, first.z - mc.getRenderManager().renderPosZ + 0.5
         );

         for (int i = 0; i < points.size() - 1; i++) {
            PathPoint pathPoint = points.get(i);
            GL11.glVertex3d(
               pathPoint.x - mc.getRenderManager().renderPosX + 0.5,
               pathPoint.y - mc.getRenderManager().renderPosY,
               pathPoint.z - mc.getRenderManager().renderPosZ + 0.5
            );
            if (i != points.size() - 1) {
               GL11.glVertex3d(
                  pathPoint.x - mc.getRenderManager().renderPosX + 0.5,
                  pathPoint.y - mc.getRenderManager().renderPosY,
                  pathPoint.z - mc.getRenderManager().renderPosZ + 0.5
               );
            }
         }

         GL11.glEnd();
         GlStateManager.enableDepth();
      }
   }

   @Override
   public void onUpdate() {
      PathPoint closest = points.stream().min(Comparator.comparing(pathPoint -> mc.player.getDistance(pathPoint.x, pathPoint.y, pathPoint.z))).orElse(null);
      if (closest != null) {
         if (!(mc.player.getDistance(closest.x, closest.y, closest.z) > 0.8)) {
            Iterator<PathPoint> iterator = points.iterator();

            while (iterator.hasNext()) {
               if (iterator.next() == closest) {
                  iterator.remove();
                  break;
               }

               iterator.remove();
            }

            if (points.size() <= 1 && to != null) {
               boolean b = createPath(to);
               boolean flag = points.size() <= 4;
               if (b && flag || flag) {
                  points.clear();
                  to = null;
                  if (b) {
                     Command.sendChatMessage("Arrived!");
                  } else {
                     Command.sendChatMessage("Can't go on: pathfinder has hit dead end");
                  }
               }
            }
         }
      }
   }

   private static class AnchoredWalkNodeProcessor extends WalkNodeProcessor {
      PathPoint from;

      public AnchoredWalkNodeProcessor(PathPoint from) {
         this.from = from;
      }

      public PathPoint getStart() {
         return this.from;
      }

      public boolean getCanEnterDoors() {
         return true;
      }

      public boolean getCanSwim() {
         return true;
      }

      public PathNodeType getPathNodeType(IBlockAccess blockaccessIn, int x, int y, int z) {
         PathNodeType pathnodetype = this.getPathNodeTypeRaw(blockaccessIn, x, y, z);
         if (pathnodetype == PathNodeType.OPEN && y >= 1) {
            Block block = blockaccessIn.getBlockState(new BlockPos(x, y - 1, z)).getBlock();
            PathNodeType pathnodetype1 = this.getPathNodeTypeRaw(blockaccessIn, x, y - 1, z);
            pathnodetype = pathnodetype1 != PathNodeType.WALKABLE && pathnodetype1 != PathNodeType.OPEN && pathnodetype1 != PathNodeType.LAVA
               ? PathNodeType.WALKABLE
               : PathNodeType.OPEN;
            if (pathnodetype1 == PathNodeType.DAMAGE_FIRE || block == Blocks.MAGMA) {
               pathnodetype = PathNodeType.DAMAGE_FIRE;
            }

            if (pathnodetype1 == PathNodeType.DAMAGE_CACTUS) {
               pathnodetype = PathNodeType.DAMAGE_CACTUS;
            }
         }

         return this.checkNeighborBlocks(blockaccessIn, x, y, z, pathnodetype);
      }

       protected PathNodeType getPathNodeTypeRaw(IBlockAccess world, int x, int y, int z) {
          BlockPos blockpos = new BlockPos(x, y, z);
          IBlockState iblockstate = world.getBlockState(blockpos);
         Block block = iblockstate.getBlock();
         Material material = iblockstate.getMaterial();
          PathNodeType type = block.getAiPathNodeType(iblockstate, world, blockpos);
         if (type != null) {
            return type;
         } else if (material == Material.AIR) {
            return PathNodeType.OPEN;
         } else if (block == Blocks.TRAPDOOR || block == Blocks.IRON_TRAPDOOR || block == Blocks.WATERLILY) {
            return PathNodeType.TRAPDOOR;
         } else if (block == Blocks.FIRE) {
            return PathNodeType.DAMAGE_FIRE;
         } else if (block == Blocks.CACTUS) {
            return PathNodeType.DAMAGE_CACTUS;
         } else if (block instanceof BlockDoor && material == Material.WOOD && !(Boolean)iblockstate.getValue(BlockDoor.OPEN)) {
            return PathNodeType.DOOR_WOOD_CLOSED;
         } else if (block instanceof BlockDoor && material == Material.IRON && !(Boolean)iblockstate.getValue(BlockDoor.OPEN)) {
            return PathNodeType.DOOR_IRON_CLOSED;
         } else if (block instanceof BlockDoor && (Boolean)iblockstate.getValue(BlockDoor.OPEN)) {
            return PathNodeType.DOOR_OPEN;
         } else if (block instanceof BlockRailBase) {
            return PathNodeType.RAIL;
         } else if (!(block instanceof BlockFence)
            && !(block instanceof BlockWall)
            && (!(block instanceof BlockFenceGate) || (Boolean)iblockstate.getValue(BlockFenceGate.OPEN))) {
            if (material == Material.WATER) {
               return PathNodeType.WALKABLE;
            } else if (material == Material.LAVA) {
               return PathNodeType.LAVA;
            } else {
                return block.isPassable(world, blockpos) ? PathNodeType.OPEN : PathNodeType.BLOCKED;
            }
         } else {
            return PathNodeType.FENCE;
         }
      }
   }
}
