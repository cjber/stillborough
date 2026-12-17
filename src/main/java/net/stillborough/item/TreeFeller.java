package net.stillborough.item;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.stillborough.Advancements;
import net.stillborough.StillboroughContent;
import net.stillborough.config.StillboroughConfig;
import org.jetbrains.annotations.Nullable;

/** Fells the rest of a tree after a hatchet cuts one of its logs. */
public final class TreeFeller {
    private TreeFeller() {
    }

    /** Runs after a player breaks a block; sneaking cuts a single log as usual. */
    public static void afterBreak(ServerWorld world, ServerPlayerEntity player, BlockPos pos, BlockState state) {
        ItemStack tool = player.getMainHandStack();
        if (!tool.isOf(StillboroughContent.HATCHET) || player.isSneaking()) {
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
    public static int fell(ServerWorld world, BlockPos origin, BlockState originState, @Nullable PlayerEntity player,
            ItemStack tool) {
        if (!originState.isIn(BlockTags.LOGS)) {
            return 0;
        }
        List<BlockPos> logs = connectedLogs(world, origin, originState.getBlock(), StillboroughConfig.get().hatchetMaxLogs());
        // Only a tree has leaves that grew there: log cabins, barns and fences of logs carry
        // none, or only player-placed (persistent) ones, so they are never felled.
        if (logs.isEmpty() || logs.stream().noneMatch(log -> touchesNaturalLeaves(world, log))) {
            return 0;
        }
        int felled = 0;
        for (BlockPos log : logs) {
            // Stop one use short of breaking, so the hatchet never shatters mid-tree.
            if (tool.isDamageable() && tool.getDamage() >= tool.getMaxDamage() - 1) {
                break;
            }
            BlockState state = world.getBlockState(log);
            for (ItemStack drop : Block.getDroppedStacks(state, world, log, world.getBlockEntity(log), player, tool)) {
                Block.dropStack(world, origin, drop);
            }
            world.breakBlock(log, false, player);
            if (player != null) {
                tool.damage(1, player, EquipmentSlot.MAINHAND);
            } else {
                tool.damage(1, world, null, item -> { });
            }
            felled++;
        }
        return felled;
    }

    private static List<BlockPos> connectedLogs(ServerWorld world, BlockPos origin, Block block, int maxLogs) {
        List<BlockPos> found = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        seen.add(origin);
        queue.add(origin);
        while (!queue.isEmpty() && found.size() < maxLogs) {
            BlockPos current = queue.poll();
            for (BlockPos next : BlockPos.iterate(current.add(-1, 0, -1), current.add(1, 1, 1))) {
                if (found.size() >= maxLogs) {
                    break;
                }
                BlockPos candidate = next.toImmutable();
                if (candidate.getY() >= origin.getY() && seen.add(candidate)
                        && world.getBlockState(candidate).isOf(block)) {
                    found.add(candidate);
                    queue.add(candidate);
                }
            }
        }
        return found;
    }

    private static boolean touchesNaturalLeaves(ServerWorld world, BlockPos log) {
        for (BlockPos near : BlockPos.iterate(log.add(-1, -1, -1), log.add(1, 1, 1))) {
            BlockState state = world.getBlockState(near);
            if (state.getBlock() instanceof LeavesBlock && !state.get(LeavesBlock.PERSISTENT)) {
                return true;
            }
        }
        return false;
    }
}
