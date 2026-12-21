package net.stillborough.platform;

import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.function.Supplier;
//? if >=26.4.1 {
/*import com.mojang.serialization.MapCodec;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.StructureType;
//? if <26.4.1 {
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
//?} else {
/*import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
*///?}

/** The small surface each loader implements. */
public interface Platform {
    static Platform get() {
        return State.instance;
    }

    static void set(Platform platform) {
        State.instance = platform;
    }

    static void fireBlockBroken(
            Level level,
            Player player,
            BlockPos pos,
            BlockState state,
            ItemStack tool,
            boolean sneaking) {
        BlockBreakListener listener = State.breakListener;
        if (listener != null) {
            listener.afterBlockBreak(level, player, pos, state, tool, sneaking);
        }
    }

    final class State {
        private static Platform instance;
        private static BlockBreakListener breakListener;

        private State() {
        }
    }

    Path configDir();

    <T extends Block> Supplier<T> registerBlock(ResourceLocation id, Supplier<T> block);

    <T extends Item> Supplier<T> registerItem(ResourceLocation id, Supplier<T> item);

//? if >=26.4.1 {
/*    void registerStructurePlacement(ResourceLocation id, MapCodec<? extends StructurePlacement> codec);
*///?} else {
    void registerStructurePlacement(ResourceLocation id, StructurePlacementType<?> type);
//?}

    void registerStructureType(ResourceLocation id, StructureType<?> type);

    void modifyCreativeTab(ResourceKey<CreativeModeTab> tab, Consumer<CreativeTabOutput> modifier);

    default void onBlockBroken(BlockBreakListener listener) {
        State.breakListener = listener;
    }

    void runAfterContentRegistered(Runnable action);

    interface CreativeTabOutput {
        void accept(Item item);

        default void addAfter(Item after, Item item) {
            accept(item);
        }
    }

    @FunctionalInterface
    interface BlockBreakListener {
        void afterBlockBreak(
                Level level,
                Player player,
                BlockPos pos,
                BlockState state,
                ItemStack tool,
                boolean sneaking);
    }
}
