package net.stillborough.fabric;

import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.function.Supplier;
//? if >=26.4.1 {
/*import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
*///?} else {
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
//?}
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.stillborough.platform.Platform;

/** Fabric implementation of the loader surface. */
public final class FabricPlatform implements Platform {
    @Override
    public Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public <T extends Block> Supplier<T> registerBlock(ResourceLocation id, Supplier<T> block) {
        T value = block.get();
        Registry.register(BuiltInRegistries.BLOCK, id, value);
        return () -> value;
    }

    @Override
    public <T extends Item> Supplier<T> registerItem(ResourceLocation id, Supplier<T> item) {
        T value = item.get();
        Registry.register(BuiltInRegistries.ITEM, id, value);
        return () -> value;
    }

//? if >=26.4.1 {
    /*@Override
    public void registerStructurePlacement(ResourceLocation id,
            MapCodec<? extends StructurePlacement> codec) {
        Registry.register(BuiltInRegistries.STRUCTURE_PLACEMENT, id, codec);
    }
    *///?} else {
    @Override
    public void registerStructurePlacement(ResourceLocation id, StructurePlacementType<?> type) {
        Registry.register(BuiltInRegistries.STRUCTURE_PLACEMENT, id, type);
    }
    //?}

    @Override
    public void registerStructureType(ResourceLocation id, StructureType<?> type) {
        Registry.register(BuiltInRegistries.STRUCTURE_TYPE, id, type);
    }

    @Override
    public void modifyCreativeTab(ResourceKey<CreativeModeTab> tab,
            Consumer<CreativeTabOutput> modifier) {
//? if >=26.4.1 {
        /*net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(tab)
                .register(output -> modifier.accept(new CreativeTabOutput() {
                    @Override
                    public void accept(Item item) {
                        output.accept(new ItemStack(item),
                                CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                    }
                }));
        *///?} else {
        net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.modifyEntriesEvent(tab)
                .register(entries -> modifier.accept(new CreativeTabOutput() {
                    @Override
                    public void accept(Item item) {
                        entries.accept(item);
                    }

                    @Override
                    public void addAfter(Item after, Item item) {
                        entries.addAfter(after, item);
                    }
                }));
        //?}
    }

    @Override
    public void onBlockBroken(BlockBreakListener listener) {
        net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.AFTER.register(
                (world, player, pos, state, blockEntity) -> {
                    if (!(world instanceof ServerLevel level)) {
                        return;
                    }
                    var server = level.getServer();
                    var task = new TickTask(
                            server.getTickCount() + 1,
                            () -> listener.afterBlockBreak(level, player, pos, state));
//? if >=1.21.11 {
                    /*server.schedule(task);
                    *///?} else {
                    server.tell(task);
                    //?}
                });
    }

    @Override
    public void runAfterContentRegistered(Runnable action) {
        action.run();
    }
}
