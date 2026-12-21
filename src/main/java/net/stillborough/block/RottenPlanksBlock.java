package net.stillborough.block;

//? if >=1.21 && <26.4 {
import com.mojang.serialization.MapCodec;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.stillborough.Advancements;

/**
 * Floorboards that give way: they creak and fall through a moment after something walks on them,
 * at once under a fall, and the collapse can spread to the boards beside them. Sneaking is safe.
 */
@SuppressWarnings("deprecation") // Overriding these BlockBehaviour methods is the intended use.
public final class RottenPlanksBlock extends Block {
    //? if >=1.21 && <26.4 {
    public static final MapCodec<RottenPlanksBlock> CODEC = simpleCodec(RottenPlanksBlock::new);

    @Override
    public MapCodec<? extends Block> codec() {
        return CODEC;
    }
    //?}

    public static final int COLLAPSE_DELAY = 10;
    public static final int SPREAD_DELAY = 4;
    public static final float SPREAD_CHANCE = 0.4F;
    public static final float HARD_LANDING = 1.5F;

    public RottenPlanksBlock(BlockBehaviour.Properties settings) {
        super(settings);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level instanceof ServerLevel serverLevel && triggers(entity)
                && !serverLevel.getBlockTicks().hasScheduledTick(pos, this)) {
            serverLevel.scheduleTick(pos, this, COLLAPSE_DELAY);
            serverLevel.playSound(null, pos, creakSound(), SoundSource.BLOCKS, 0.8F, 0.6F);
        }
        super.stepOn(level, pos, state, entity);
    }

//? if >=1.21.11 {
    /*@Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        if (level instanceof ServerLevel serverLevel && entity instanceof LivingEntity
                && fallDistance > HARD_LANDING) {
            collapse(serverLevel, pos, serverLevel.getRandom());
        }
        super.fallOn(level, state, pos, entity, fallDistance);
    }
    *///?} else {
    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        if (level instanceof ServerLevel serverLevel && entity instanceof LivingEntity
                && fallDistance > HARD_LANDING) {
            collapse(serverLevel, pos, serverLevel.getRandom());
        }
        super.fallOn(level, state, pos, entity, fallDistance);
    }
    //?}

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        collapse(level, pos, random);
    }

    /** Living things that are not sneaking (sneaking players step softly enough to cross). */
    public static boolean triggers(Entity entity) {
        return entity instanceof LivingEntity && !entity.isSteppingCarefully();
    }

    private void collapse(ServerLevel level, BlockPos pos, RandomSource random) {
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class,
                new AABB(pos.above()).expandTowards(0, 1, 0), player -> true)) {
            Advancements.grant(player, Advancements.MIND_YOUR_STEP);
        }
        level.destroyBlock(pos, true);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos next = pos.relative(direction);
            if (level.getBlockState(next).is(this) && random.nextFloat() < SPREAD_CHANCE
                    && !level.getBlockTicks().hasScheduledTick(next, this)) {
                level.scheduleTick(next, this, SPREAD_DELAY);
            }
        }
    }

    private static net.minecraft.sounds.SoundEvent creakSound() {
//? if >=26.4.1 {
        /*return SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_ON;
        *///?} else {
        return SoundEvents.WOOD_HIT;
        //?}
    }
}
