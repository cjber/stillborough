package net.stillborough.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import net.stillborough.Advancements;

/**
 * Floorboards that give way: they creak and fall through a moment after something walks on them,
 * at once under a fall, and the collapse can spread to the boards beside them. Sneaking is safe.
 */
public final class RottenPlanksBlock extends Block {
    public static final MapCodec<RottenPlanksBlock> CODEC = createCodec(RottenPlanksBlock::new);
    public static final int COLLAPSE_DELAY = 10;
    public static final int SPREAD_DELAY = 4;
    public static final float SPREAD_CHANCE = 0.4F;
    public static final float HARD_LANDING = 1.5F;

    public RottenPlanksBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends Block> getCodec() {
        return CODEC;
    }

    @Override
    public void onSteppedOn(World world, BlockPos pos, BlockState state, Entity entity) {
        if (world instanceof ServerWorld serverWorld && triggers(entity)
                && !serverWorld.getBlockTickScheduler().isQueued(pos, this)) {
            serverWorld.scheduleBlockTick(pos, this, COLLAPSE_DELAY);
            serverWorld.playSound(null, pos, SoundEvents.BLOCK_WOOD_HIT, SoundCategory.BLOCKS, 0.8F, 0.6F);
        }
        super.onSteppedOn(world, pos, state, entity);
    }

    @Override
    public void onLandedUpon(World world, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        if (world instanceof ServerWorld serverWorld && entity instanceof LivingEntity && fallDistance > HARD_LANDING) {
            collapse(serverWorld, pos, serverWorld.getRandom());
        }
        super.onLandedUpon(world, state, pos, entity, fallDistance);
    }

    @Override
    protected void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        collapse(world, pos, random);
    }

    /** Living things that are not sneaking (sneaking players step softly enough to cross). */
    public static boolean triggers(Entity entity) {
        return entity instanceof LivingEntity && !entity.bypassesSteppingEffects();
    }

    private void collapse(ServerWorld world, BlockPos pos, Random random) {
        for (ServerPlayerEntity player : world.getEntitiesByClass(ServerPlayerEntity.class,
                new Box(pos.up()).stretch(0, 1, 0), player -> true)) {
            Advancements.grant(player, Advancements.MIND_YOUR_STEP);
        }
        world.breakBlock(pos, true);
        for (Direction direction : Direction.Type.HORIZONTAL) {
            BlockPos next = pos.offset(direction);
            if (world.getBlockState(next).isOf(this) && random.nextFloat() < SPREAD_CHANCE
                    && !world.getBlockTickScheduler().isQueued(next, this)) {
                world.scheduleBlockTick(next, this, SPREAD_DELAY);
            }
        }
    }
}
