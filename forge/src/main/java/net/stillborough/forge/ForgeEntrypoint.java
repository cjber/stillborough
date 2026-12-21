package net.stillborough.forge;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.stillborough.Stillborough;

/** Forge entrypoint. */
@Mod(Stillborough.MOD_ID)
public final class ForgeEntrypoint {
  @SuppressWarnings("removal")
  public ForgeEntrypoint() {
    IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
    Stillborough.init(new ForgePlatform(modBus));
  }
}
