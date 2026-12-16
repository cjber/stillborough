package net.stillborough.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.stillborough.Advancements;
import net.stillborough.StillboroughContent;

/** A sword that also clears undergrowth: using it on brush cuts everything soft around that block. */
public final class MacheteItem extends SwordItem {
    public static final int RADIUS = 1;
    public static final int COOLDOWN_TICKS = 10;

    public MacheteItem(ToolMaterial material, Settings settings) {
        super(material, settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (!context.getWorld().getBlockState(context.getBlockPos()).isIn(StillboroughContent.MACHETE_CLEARABLE)) {
            return ActionResult.PASS;
        }
        if (!(context.getWorld() instanceof ServerWorld world)) {
            return ActionResult.SUCCESS;
        }
        PlayerEntity player = context.getPlayer();
        ItemStack stack = context.getStack();
        BlockPos center = context.getBlockPos();
        int cleared = 0;
        for (BlockPos pos : BlockPos.iterate(center.add(-RADIUS, -RADIUS, -RADIUS), center.add(RADIUS, RADIUS, RADIUS))) {
            if (stack.isEmpty()) {
                break;
            }
            BlockState state = world.getBlockState(pos);
            if (!state.isIn(StillboroughContent.MACHETE_CLEARABLE)) {
                continue;
            }
            Block.dropStacks(state, world, pos, world.getBlockEntity(pos), player, stack);
            world.breakBlock(pos, false, player);
            if (player != null) {
                stack.damage(1, player, LivingEntity.getSlotForHand(context.getHand()));
            } else {
                stack.damage(1, world, null, item -> { });
            }
            cleared++;
        }
        world.playSound(null, center, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0F, 1.2F);
        if (player != null) {
            player.getItemCooldownManager().set(this, COOLDOWN_TICKS);
        }
        if (cleared > 0 && player instanceof ServerPlayerEntity serverPlayer) {
            Advancements.grant(serverPlayer, Advancements.CLEARING_THE_WAY);
        }
        return ActionResult.SUCCESS;
    }
}
