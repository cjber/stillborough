package net.stillborough.block;

//? if >=1.21 && <26.3 {
import com.mojang.serialization.MapCodec;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if >=1.21 && <1.21.11 {
import net.minecraft.world.ItemInteractionResult;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.stillborough.Advancements;
import net.stillborough.Stillborough;
import net.stillborough.StillboroughContent;
import net.stillborough.compat.Compat;

/**
 * A padlocked iron-bound box. It opens only when pried with a Crowbar, which spills its loot and
 * leaves the box open and empty. Breaking it by hand ruins what is inside.
 */
@SuppressWarnings("deprecation") // Overriding these BlockBehaviour methods is the intended use.
public final class StrongboxBlock extends Block {
    //? if >=1.21 && <26.3 {
    public static final MapCodec<StrongboxBlock> CODEC = simpleCodec(StrongboxBlock::new);

    @Override
    public MapCodec<? extends Block> codec() {
        return CODEC;
    }
    //?}

    public static final BooleanProperty PRIED = BooleanProperty.create("pried");
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final net.minecraft.resources.ResourceLocation LOOT_ID =
            Stillborough.id("strongbox");
    public static final int PRY_DAMAGE = 10;
    private static final VoxelShape SHAPE_NS = Block.box(3, 0, 5, 13, 8, 11);
    private static final VoxelShape SHAPE_EW = Block.box(5, 0, 3, 11, 8, 13);

    public StrongboxBlock(BlockBehaviour.Properties settings) {
        super(settings);
        registerDefaultState(defaultBlockState().setValue(PRIED, false)
                .setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PRIED, FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING,
                context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos,
            CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.X ? SHAPE_EW : SHAPE_NS;
    }

//? if >=1.21 {
    @Override
    public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos,
            Player player, BlockHitResult hit) {
        if (state.getValue(PRIED)) {
            return InteractionResult.PASS;
        }
        if (world.isClientSide()) {
            Compat.sendMessage(player,
                    Component.translatable("block.stillborough.strongbox.locked"), true);
        } else {
            world.playSound(null, pos, lockedSound(), SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        return Compat.sidedSuccess(world.isClientSide());
    }

//? if >=1.21.11 {
    /*@Override
    public InteractionResult useItemOn(ItemStack stack, BlockState state, Level world,
            BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(StillboroughContent.CROWBAR.get()) || state.getValue(PRIED)) {
            // PASS would skip useWithoutItem, which gives the locked hint.
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (world instanceof ServerLevel serverWorld) {
            pry(serverWorld, pos, state, player);
            Compat.hurt(stack, PRY_DAMAGE, player, Compat.slotForHand(hand));
        }
        return Compat.sidedSuccess(world.isClientSide());
    }
    *///?} else {
    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world,
            BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(StillboroughContent.CROWBAR.get()) || state.getValue(PRIED)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (world instanceof ServerLevel serverWorld) {
            pry(serverWorld, pos, state, player);
            Compat.hurt(stack, PRY_DAMAGE, player, Compat.slotForHand(hand));
        }
        return ItemInteractionResult.sidedSuccess(world.isClientSide());
    }
    //?}
//?} else {
    /*@Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(StillboroughContent.CROWBAR.get()) && !state.getValue(PRIED)) {
            if (world instanceof ServerLevel serverWorld) {
                pry(serverWorld, pos, state, player);
                Compat.hurt(stack, PRY_DAMAGE, player, Compat.slotForHand(hand));
            }
            return Compat.sidedSuccess(world.isClientSide());
        }
        return useWithoutItem(state, world, pos, player, hit);
    }

    public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos,
            Player player, BlockHitResult hit) {
        if (state.getValue(PRIED)) {
            return InteractionResult.PASS;
        }
        if (world.isClientSide()) {
            Compat.sendMessage(player,
                    Component.translatable("block.stillborough.strongbox.locked"), true);
        } else {
            world.playSound(null, pos, lockedSound(), SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        return Compat.sidedSuccess(world.isClientSide());
    }
    *///?}

    /** Opens the box and spills its loot above it. */
    private static void pry(ServerLevel world, BlockPos pos, BlockState state, Player player) {
        world.setBlockAndUpdate(pos, state.setValue(PRIED, true));
        world.playSound(null, pos, breakSound(), SoundSource.BLOCKS, 1.0F, 0.8F);
        world.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 0.7F, 1.4F);
        for (ItemStack loot : Compat.rollLoot(world, LOOT_ID, pos, player)) {
            Block.popResource(world, pos.above(), loot);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            Advancements.grant(serverPlayer, Advancements.JIMMIED);
        }
    }

    private static net.minecraft.sounds.SoundEvent lockedSound() {
//? if >=26.4 {
        /*return SoundEvents.IRON_TRAPDOOR_CLOSE;
        *///?} else {
        return SoundEvents.CHAIN_HIT;
        //?}
    }

    private static net.minecraft.sounds.SoundEvent breakSound() {
//? if >=26.4 {
        /*return SoundEvents.IRON_TRAPDOOR_OPEN;
        *///?} else {
        return SoundEvents.CHAIN_BREAK;
        //?}
    }
}
