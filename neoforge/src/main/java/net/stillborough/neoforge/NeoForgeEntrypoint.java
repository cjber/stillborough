package net.stillborough.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.stillborough.Stillborough;

/** NeoForge entrypoint. */
@Mod(Stillborough.MOD_ID)
public final class NeoForgeEntrypoint {
  public NeoForgeEntrypoint(IEventBus modBus) {
    Stillborough.init(new NeoForgePlatform(modBus));
  }
}
