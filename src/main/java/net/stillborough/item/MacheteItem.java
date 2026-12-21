package net.stillborough.item;

import java.util.List;
//? if <1.21.11 {
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
//?}
//? if >=1.21 && <1.21.11 {
import net.minecraft.world.item.component.Tool;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.stillborough.Advancements;
import net.stillborough.StillboroughContent;
import net.stillborough.compat.Compat;

/** A sword that also clears undergrowth: using it on brush cuts everything soft around that block. */
public final class MacheteItem extends
//? if <1.21.11 {
        SwordItem
//?} else {
        /*Item
        *///?}
{
    public static final int RADIUS = 1;
    public static final int COOLDOWN_TICKS = 10;

    public MacheteItem(Item.Properties properties) {
//? if <1.21 {
        /*super(Tiers.IRON, 3, -2.2F, properties);
        *///?} elif <1.21.11 {
        super(Tiers.IRON, properties);
//?} else {
        /*super(properties);
        *///?}
    }

//? if <1.21 {
    /*@Override
    @SuppressWarnings("deprecation")
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (state.is(Blocks.COBWEB)) {
            return 15.0F;
        }
        if (state.is(StillboroughContent.MACHETE_MINEABLE)) {
            return 12.0F;
        }
        if (state.is(BlockTags.SWORD_EFFICIENT)) {
            return 1.5F;
        }
        return super.getDestroySpeed(stack, state);
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isCorrectToolForDrops(BlockState state) {
        return state.is(Blocks.COBWEB) || super.isCorrectToolForDrops(state);
    }
    *///?}

//? if >=1.21.11 {
    /*@Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (state.is(Blocks.COBWEB)) {
            return 15.0F;
        }
        if (state.is(StillboroughContent.MACHETE_MINEABLE)) {
            return 12.0F;
        }
        if (state.is(BlockTags.SWORD_EFFICIENT)) {
            return 1.5F;
        }
        return super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return state.is(Blocks.COBWEB) || state.is(StillboroughContent.MACHETE_MINEABLE)
                || super.isCorrectToolForDrops(stack, state);
    }
    *///?}

//? if >=1.21 && <1.21.11 {
    @Override
    public net.minecraft.core.component.DataComponentMap components() {
        return net.minecraft.core.component.DataComponentMap.builder()
                .addAll(super.components())
                .set(net.minecraft.core.component.DataComponents.TOOL, tool())
                .build();
    }

    @SuppressWarnings("deprecation")
    public static Tool tool() {
        return new Tool(List.of(
                Tool.Rule.minesAndDrops(List.of(Blocks.COBWEB), 15.0F),
                Tool.Rule.minesAndDrops(StillboroughContent.MACHETE_MINEABLE, 12.0F),
                Tool.Rule.overrideSpeed(BlockTags.SWORD_EFFICIENT, 1.5F)),
                1.0F, 2);
    }
//?}

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!context.getLevel().getBlockState(context.getClickedPos())
                .is(StillboroughContent.MACHETE_CLEARABLE)) {
            return InteractionResult.PASS;
        }
        if (!(context.getLevel() instanceof ServerLevel world)) {
            return InteractionResult.SUCCESS;
        }
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        BlockPos center = context.getClickedPos();
        int cleared = 0;
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-RADIUS, -RADIUS, -RADIUS),
                center.offset(RADIUS, RADIUS, RADIUS))) {
            if (stack.isEmpty()) {
                break;
            }
            BlockPos target = pos.immutable();
            BlockState state = world.getBlockState(target);
            if (!state.is(StillboroughContent.MACHETE_CLEARABLE)) {
                continue;
            }
            Block.dropResources(state, world, target, world.getBlockEntity(target), player, stack);
            world.destroyBlock(target, false, player);
            Compat.hurt(stack, 1, player, Compat.slotForHand(context.getHand()));
            cleared++;
        }
        world.playSound(null, center, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS,
                1.0F, 1.2F);
        if (player != null) {
            Compat.addCooldown(player, this, COOLDOWN_TICKS);
        }
        if (cleared > 0 && player instanceof ServerPlayer serverPlayer) {
            Advancements.grant(serverPlayer, Advancements.CLEARING_THE_WAY);
        }
        return InteractionResult.SUCCESS;
    }
}
