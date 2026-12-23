package slimeknights.mantle.registration.deferred;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import slimeknights.mantle.registration.ModRegistrar;
import slimeknights.mantle.registration.RegistryEntry;

import java.util.function.Supplier;

/**
 * Queues objects of a single registry in the {@link ModRegistrar} of a mod
 * @param <T>  Registry type
 */
public final class SynchronizedDeferredRegister<T> {
  private final ResourceKey<? extends Registry<T>> registry;
  private final ModRegistrar registrar;

  private SynchronizedDeferredRegister(ResourceKey<? extends Registry<T>> registry, ModRegistrar registrar) {
    this.registry = registry;
    this.registrar = registrar;
  }

  /** Creates a new register for the given registry and mod */
  public static <T> SynchronizedDeferredRegister<T> create(ResourceKey<? extends Registry<T>> registry, String modId) {
    return new SynchronizedDeferredRegister<>(registry, ModRegistrar.of(modId));
  }

  /** Queues an object, it is registered by {@link ModRegistrar#registerAll()} */
  public <I extends T> RegistryEntry<T,I> register(String name, Supplier<? extends I> factory) {
    return registrar.register(registry, name, factory);
  }
}
