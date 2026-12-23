package net.stillborough.item;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.stillborough.Advancements;
import net.stillborough.StillboroughContent;
import net.stillborough.compat.Compat;
import net.stillborough.config.StillboroughConfig;
import org.jetbrains.annotations.Nullable;

/** Fells the rest of a tree after a hatchet cuts one of its logs. */
public final class TreeFeller {
  private TreeFeller() {}

  /** Runs after a player breaks a block; sneaking cuts a single log as usual. */
  public static void afterBreak(
      ServerLevel world,
      ServerPlayer player,
      BlockPos pos,
      BlockState state,
      ItemStack tool,
      boolean sneaking) {
    if (!tool.is(StillboroughContent.HATCHET.get()) || sneaking) {
      return;
    }
    if (fell(world, pos, state, player, tool) > 0) {
      Advancements.grant(player, Advancements.TIMBER);
    }
  }

  /**
   * Breaks the logs of the same kind joined to {@code origin}, which has already been cut, and
   * drops them at its base. Returns how many extra logs fell.
   */
  public static int fell(
      ServerLevel world,
      BlockPos origin,
      BlockState originState,
      @Nullable Player player,
      ItemStack tool) {
    if (!originState.is(BlockTags.LOGS)) {
      return 0;
    }
    Block block = originState.getBlock();
    int maxLogs = StillboroughConfig.get().hatchetMaxLogs();
    // Judged on the whole shape, not just the logs one swing takes: a tall tree's crown and a big
    // wall's bare top both lie beyond the limit.
    List<BlockPos> shape = connectedLogs(world, origin, block, StillboroughConfig.MAX_HATCHET_LOGS);
    // Only a tree has foliage that grew at every end of its trunk and branches. One leaf against
    // a log wall or building leaves its other ends bare, so those are never felled.
    if (shape.stream().noneMatch(log -> touchesNaturalLeaves(world, log))
        || shape.stream()
            .anyMatch(log -> !touchesNaturalLeaves(world, log) && !leadsUp(world, log, block))) {
      return 0;
    }
    List<BlockPos> logs = shape.subList(0, Math.min(maxLogs, shape.size()));
    int felled = 0;
    for (BlockPos log : logs) {
      // Stop one use short of breaking, so the hatchet never shatters mid-tree.
      if (tool.isDamageableItem() && tool.getDamageValue() >= tool.getMaxDamage() - 1) {
        break;
      }
      BlockState state = world.getBlockState(log);
      for (ItemStack drop :
          Block.getDrops(state, world, log, world.getBlockEntity(log), player, tool)) {
        Block.popResource(world, origin, drop);
      }
      world.destroyBlock(log, false, player);
      Compat.hurt(tool, 1, player, EquipmentSlot.MAINHAND);
      felled++;
    }
    return felled;
  }

  private static List<BlockPos> connectedLogs(
      ServerLevel world, BlockPos origin, Block block, int maxLogs) {
    List<BlockPos> found = new ArrayList<>();
    Set<BlockPos> seen = new HashSet<>();
    ArrayDeque<BlockPos> queue = new ArrayDeque<>();
    seen.add(origin);
    queue.add(origin);
    while (!queue.isEmpty() && found.size() < maxLogs) {
      BlockPos current = queue.poll();
      for (BlockPos next :
          BlockPos.betweenClosed(current.offset(-1, 0, -1), current.offset(1, 1, 1))) {
        if (found.size() >= maxLogs) {
          break;
        }
        BlockPos candidate = next.immutable();
        if (candidate.getY() >= origin.getY()
            && seen.add(candidate)
            && world.getBlockState(candidate).is(block)) {
          found.add(candidate);
          queue.add(candidate);
        }
      }
    }
    return found;
  }

  /**
   * True when the trunk or branch carries on upward from this log, either from the log itself or
   * after running level, as a branch does before it turns up.
   */
  private static boolean leadsUp(ServerLevel world, BlockPos log, Block block) {
    Set<BlockPos> seen = new HashSet<>();
    ArrayDeque<BlockPos> queue = new ArrayDeque<>();
    seen.add(log);
    queue.add(log);
    while (!queue.isEmpty() && seen.size() <= StillboroughConfig.MAX_HATCHET_LOGS) {
      BlockPos current = queue.poll();
      for (BlockPos above :
          BlockPos.betweenClosed(current.offset(-1, 1, -1), current.offset(1, 1, 1))) {
        if (world.getBlockState(above).is(block)) {
          return true;
        }
      }
      for (BlockPos next :
          BlockPos.betweenClosed(current.offset(-1, 0, -1), current.offset(1, 0, 1))) {
        BlockPos candidate = next.immutable();
        if (world.getBlockState(candidate).is(block) && seen.add(candidate)) {
          queue.add(candidate);
        }
      }
    }
    return false;
  }

  private static boolean touchesNaturalLeaves(ServerLevel world, BlockPos log) {
    for (BlockPos near : BlockPos.betweenClosed(log.offset(-1, -1, -1), log.offset(1, 1, 1))) {
      BlockState state = world.getBlockState(near);
      if (state.getBlock() instanceof LeavesBlock && !state.getValue(LeavesBlock.PERSISTENT)) {
        return true;
      }
    }
    return false;
  }
}
