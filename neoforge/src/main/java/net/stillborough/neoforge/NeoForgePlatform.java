package net.stillborough.neoforge;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.StructureType;
//? if >=26.4.1 {
/*import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
*///?} else {
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
//?}
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
//? if >=26.4.1 {
/*import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
*///?} else {
import net.neoforged.neoforge.event.level.BlockEvent;
//?}
import net.neoforged.neoforge.registries.DeferredRegister;
import net.stillborough.Stillborough;
import net.stillborough.platform.Platform;

/** NeoForge implementation of the loader surface. */
public final class NeoForgePlatform implements Platform {
    private final DeferredRegister<Block> blocks;
    private final DeferredRegister<Item> items;
//? if >=26.4.1 {
    /*private final DeferredRegister<MapCodec<? extends StructurePlacement>> structurePlacements;
    *///?} else {
    private final DeferredRegister<StructurePlacementType<?>> structurePlacements;
    //?}
    private final DeferredRegister<StructureType<?>> structureTypes;
    private final Map<ResourceKey<CreativeModeTab>, List<Consumer<CreativeTabOutput>>> tabEntries =
            new HashMap<>();
    private final IEventBus modBus;

    public NeoForgePlatform(IEventBus modBus) {
        this.modBus = modBus;
        blocks = DeferredRegister.create(Registries.BLOCK, Stillborough.MOD_ID);
        items = DeferredRegister.create(Registries.ITEM, Stillborough.MOD_ID);
        structurePlacements =
                DeferredRegister.create(Registries.STRUCTURE_PLACEMENT, Stillborough.MOD_ID);
        structureTypes = DeferredRegister.create(Registries.STRUCTURE_TYPE, Stillborough.MOD_ID);
        blocks.register(modBus);
        items.register(modBus);
        structurePlacements.register(modBus);
        structureTypes.register(modBus);
        modBus.addListener(BuildCreativeModeTabContentsEvent.class, event -> {
            for (Consumer<CreativeTabOutput> modifier :
                    tabEntries.getOrDefault(event.getTabKey(), List.of())) {
                modifier.accept(new CreativeTabOutput() {
                    @Override
                    public void accept(Item item) {
                        event.accept(new ItemStack(item),
                                CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                    }
                });
            }
        });
    }

    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public <T extends Block> Supplier<T> registerBlock(ResourceLocation id, Supplier<T> block) {
        var registered = blocks.register(id.getPath(), block);
        return registered::get;
    }

    @Override
    public <T extends Item> Supplier<T> registerItem(ResourceLocation id, Supplier<T> item) {
        var registered = items.register(id.getPath(), item);
        return registered::get;
    }

//? if >=26.4.1 {
    /*@Override
    public void registerStructurePlacement(ResourceLocation id,
            MapCodec<? extends StructurePlacement> codec) {
        structurePlacements.register(id.getPath(), () -> codec);
    }
    *///?} else {
    @Override
    public void registerStructurePlacement(ResourceLocation id, StructurePlacementType<?> type) {
        structurePlacements.register(id.getPath(), () -> type);
    }
    //?}

    @Override
    public void registerStructureType(ResourceLocation id, StructureType<?> type) {
        structureTypes.register(id.getPath(), () -> type);
    }

    @Override
    public void modifyCreativeTab(ResourceKey<CreativeModeTab> tab,
            Consumer<CreativeTabOutput> modifier) {
        tabEntries.computeIfAbsent(tab, key -> new ArrayList<>()).add(modifier);
    }

    @Override
    public void onBlockBroken(BlockBreakListener listener) {
//? if >=26.4.1 {
        /*NeoForge.EVENT_BUS.addListener(BreakBlockEvent.class, event -> {
            if (event.isCanceled()) {
                return;
            }
            if (event.getLevel() instanceof Level level) {
                listener.afterBlockBreak(level, event.getPlayer(), event.getPos(),
                        event.getState());
            }
        });
        *///?} else {
        NeoForge.EVENT_BUS.addListener(BlockEvent.BreakEvent.class, event -> {
            if (event.isCanceled()) {
                return;
            }
            if (event.getLevel() instanceof Level level) {
                listener.afterBlockBreak(level, event.getPlayer(), event.getPos(),
                        event.getState());
            }
        });
        //?}
    }

    @Override
    public void runAfterContentRegistered(Runnable action) {
        modBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(action));
    }
}
