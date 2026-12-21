package net.stillborough.gametest.forge;

import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("stillborough_test")
public final class ForgeTestMod {
  @SuppressWarnings("removal")
  public ForgeTestMod() {
    IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
    modBus.addListener((RegisterGameTestsEvent event) -> event.register(ForgeGameTests.class));
  }
}
