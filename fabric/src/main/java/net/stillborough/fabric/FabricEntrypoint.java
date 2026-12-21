package net.stillborough.fabric;

import net.fabricmc.api.ModInitializer;
import net.stillborough.Stillborough;

/** Fabric entrypoint. */
public final class FabricEntrypoint implements ModInitializer {
  @Override
  public void onInitialize() {
    Stillborough.init(new FabricPlatform());
  }
}
