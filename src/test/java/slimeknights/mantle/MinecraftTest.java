package slimeknights.mantle;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;

/** Bootstraps the Minecraft registries once before tests that need them. */
public abstract class MinecraftTest {
  @BeforeAll
  static void bootstrap() {
    /*? if <1.17 {*//*SharedConstants.getCurrentVersion()*//*?} else {*/SharedConstants.tryDetectVersion()/*?}*/;
    Bootstrap.bootStrap();
    // item components are part of the data pack since 26.1, so nothing binds them without a world
    //? if >=26.1 {
    /*net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(net.minecraft.data.registries.VanillaRegistries./^? if >=26.3 {^//^createWorldLookup^//^?} else {^/createLookup/^?}^/())
      .forEach(net.minecraft.core.component.DataComponentInitializers.PendingComponents::apply);
    *///?}
  }
}
