package net.stillborough.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ItemActionResult;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.stillborough.Advancements;
import net.stillborough.Stillborough;
import net.stillborough.StillboroughContent;

/**
 * A padlocked iron-bound box. It opens only when pried with a Crowbar, which spills its loot and leaves the
 * box open and empty. Breaking it by hand ruins what is inside.
 */
public final class StrongboxBlock extends Block {
    public static final MapCodec<StrongboxBlock> CODEC = createCodec(StrongboxBlock::new);
    public static final BooleanProperty PRIED = BooleanProperty.of("pried");
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final RegistryKey<LootTable> LOOT = RegistryKey.of(RegistryKeys.LOOT_TABLE, Stillborough.id("strongbox"));
    public static final int PRY_DAMAGE = 10;
    private static final VoxelShape SHAPE_NS = Block.createCuboidShape(3, 0, 5, 13, 8, 11);
    private static final VoxelShape SHAPE_EW = Block.createCuboidShape(5, 0, 3, 11, 8, 13);

    public StrongboxBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(PRIED, false).with(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends Block> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(PRIED, FACING);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext context) {
        return getDefaultState().with(FACING, context.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return state.get(FACING).getAxis() == Direction.Axis.X ? SHAPE_EW : SHAPE_NS;
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos,
            PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!stack.isOf(StillboroughContent.CROWBAR) || state.get(PRIED)) {
            return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (world instanceof ServerWorld serverWorld) {
            pry(serverWorld, pos, state, player);
            stack.damage(PRY_DAMAGE, player, LivingEntity.getSlotForHand(hand));
        }
        return ItemActionResult.success(world.isClient);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (state.get(PRIED)) {
            return ActionResult.PASS;
        }
        if (world.isClient) {
            player.sendMessage(Text.translatable("block.stillborough.strongbox.locked"), true);
        } else {
            world.playSound(null, pos, SoundEvents.BLOCK_CHAIN_HIT, SoundCategory.BLOCKS, 0.8F, 1.0F);
        }
        return ActionResult.success(world.isClient);
    }

    /** Opens the box and spills its loot above it. */
    private static void pry(ServerWorld world, BlockPos pos, BlockState state, PlayerEntity player) {
        world.setBlockState(pos, state.with(PRIED, true));
        world.playSound(null, pos, SoundEvents.BLOCK_CHAIN_BREAK, SoundCategory.BLOCKS, 1.0F, 0.8F);
        world.playSound(null, pos, SoundEvents.BLOCK_IRON_DOOR_OPEN, SoundCategory.BLOCKS, 0.7F, 1.4F);
        LootTable table = world.getServer().getReloadableRegistries().getLootTable(LOOT);
        LootContextParameterSet parameters = new LootContextParameterSet.Builder(world)
                .add(LootContextParameters.ORIGIN, Vec3d.ofCenter(pos))
                .luck(player.getLuck())
                .add(LootContextParameters.THIS_ENTITY, player)
                .build(LootContextTypes.CHEST);
        for (ItemStack loot : table.generateLoot(parameters)) {
            Block.dropStack(world, pos.up(), loot);
        }
        if (player instanceof ServerPlayerEntity serverPlayer) {
            Advancements.grant(serverPlayer, Advancements.JIMMIED);
        }
    }
}
