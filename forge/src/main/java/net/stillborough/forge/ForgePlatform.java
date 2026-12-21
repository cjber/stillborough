package net.stillborough.forge;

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
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.stillborough.Stillborough;
import net.stillborough.platform.Platform;

/** Forge implementation of the loader surface. */
public final class ForgePlatform implements Platform {
  private final DeferredRegister<Block> blocks;
  private final DeferredRegister<Item> items;
  private final DeferredRegister<StructurePlacementType<?>> structurePlacements;
  private final DeferredRegister<StructureType<?>> structureTypes;
  private final Map<ResourceKey<CreativeModeTab>, List<Consumer<CreativeTabOutput>>> tabEntries =
      new HashMap<>();
  private final IEventBus modBus;

  public ForgePlatform(IEventBus modBus) {
    this.modBus = modBus;
    blocks = DeferredRegister.create(ForgeRegistries.BLOCKS, Stillborough.MOD_ID);
    items = DeferredRegister.create(ForgeRegistries.ITEMS, Stillborough.MOD_ID);
    structurePlacements =
        DeferredRegister.create(Registries.STRUCTURE_PLACEMENT, Stillborough.MOD_ID);
    structureTypes = DeferredRegister.create(Registries.STRUCTURE_TYPE, Stillborough.MOD_ID);
    blocks.register(modBus);
    items.register(modBus);
    structurePlacements.register(modBus);
    structureTypes.register(modBus);
    modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
      for (Consumer<CreativeTabOutput> modifier :
          tabEntries.getOrDefault(event.getTabKey(), List.of())) {
        modifier.accept(
            new CreativeTabOutput() {
              @Override
              public void accept(Item item) {
                event.accept(
                    new ItemStack(item), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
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

  @Override
  public void registerStructurePlacement(ResourceLocation id, StructurePlacementType<?> type) {
    structurePlacements.register(id.getPath(), () -> type);
  }

  @Override
  public void registerStructureType(ResourceLocation id, StructureType<?> type) {
    structureTypes.register(id.getPath(), () -> type);
  }

  @Override
  public void modifyCreativeTab(
      ResourceKey<CreativeModeTab> tab, Consumer<CreativeTabOutput> modifier) {
    tabEntries.computeIfAbsent(tab, key -> new ArrayList<>()).add(modifier);
  }

  @Override
  public void onBlockBroken(BlockBreakListener listener) {
    MinecraftForge.EVENT_BUS.addListener(
        (net.minecraftforge.event.level.BlockEvent.BreakEvent event) -> {
          if (event.isCanceled()
              || !(event.getLevel() instanceof ServerLevel level)
              || !(event.getPlayer() instanceof ServerPlayer player)) {
            return;
          }
          var pos = event.getPos();
          var state = event.getState();
          var server = level.getServer();
          server.tell(
              new TickTask(
                  server.getTickCount() + 1,
                  () -> {
                    if (level.getBlockState(pos).is(state.getBlock())) {
                      return;
                    }
                    listener.afterBlockBreak(level, player, pos, state);
                  }));
        });
  }

  @Override
  public void runAfterContentRegistered(Runnable action) {
    modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(action));
  }
}
