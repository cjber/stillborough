package net.stillborough;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.stillborough.config.StillboroughConfig;
import net.stillborough.item.TreeFeller;
import net.stillborough.world.ConfiguredSpreadPlacement;
import net.stillborough.world.DryJigsawStructure;

public final class Stillborough implements ModInitializer {
    public static final String MOD_ID = "stillborough";

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        StillboroughConfig.load(FabricLoader.getInstance().getConfigDir().resolve("stillborough.json"));
        Registry.register(Registries.STRUCTURE_PLACEMENT, id("configured_spread"), ConfiguredSpreadPlacement.TYPE);
        Registry.register(Registries.STRUCTURE_TYPE, id("dry_jigsaw"), DryJigsawStructure.TYPE);
        StillboroughContent.register();
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (world instanceof ServerWorld serverWorld && player instanceof ServerPlayerEntity serverPlayer) {
                TreeFeller.afterBreak(serverWorld, serverPlayer, pos, state);
            }
        });
    }
}
