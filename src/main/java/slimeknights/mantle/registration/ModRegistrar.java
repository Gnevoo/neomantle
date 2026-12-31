package slimeknights.mantle.registration;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Collects everything a mod wants to register, then registers it in a safe order when the mod initializer calls {@link #registerAll()}.
 * Collecting first lets static fields refer to each other through {@link RegistryEntry} regardless of class loading order,
 * for instance a fluid that needs its bucket and a bucket that needs its fluid.
 */
public final class ModRegistrar {
  private static final Map<String, ModRegistrar> REGISTRARS = new ConcurrentHashMap<>();
  /** Registries whose objects are read by the constructors of blocks, items and effects, so they go before the vanilla order */
  private static final List<ResourceKey<? extends Registry<?>>> FIRST = List.of(Registries.ATTRIBUTE, Registries.DATA_COMPONENT_TYPE/*? if >=1.20.5 <1.21.2 {*/, Registries.ARMOR_MATERIAL/*?}*/);

  private final String modId;
  private final Map<ResourceKey<? extends Registry<?>>, List<Runnable>> queue = new LinkedHashMap<>();
  private final Set<ResourceKey<?>> names = new LinkedHashSet<>();
  private boolean done = false;

  private ModRegistrar(String modId) {
    this.modId = modId;
  }

  /** Gets the registrar of the given mod */
  public static ModRegistrar of(String modId) {
    return REGISTRARS.computeIfAbsent(modId, ModRegistrar::new);
  }

  /**
   * Queues an object for registration
   * @param registry  Registry key
   * @param name      Name inside the namespace of this mod
   * @param factory   Creates the object, called once when it is its turn to be registered
   * @return  Handle to the object
   */
  public synchronized <R, T extends R> RegistryEntry<R, T> register(ResourceKey<? extends Registry<R>> registry, String name, Supplier<? extends T> factory) {
    ResourceKey<R> key = ResourceKey.create(registry, ResourceLocation.fromNamespaceAndPath(modId, name));
    if (!names.add(key)) {
      throw new IllegalArgumentException("Duplicate registration of " + key);
    }
    RegistryEntry<R, T> entry = new RegistryEntry<>(key);
    whenRegistering(registry, target -> {
      //? if >=1.21.2
      /*slimeknights.mantle.util.RegistryCompat.setCreating(key);*/
      entry.bind(/*? if <1.19.3 {*//*registerForHolder(target, key, factory.get())*//*?} else {*/Registry.registerForHolder(target, key, factory.get())/*?}*/);
      //? if >=1.21.2
      /*slimeknights.mantle.util.RegistryCompat.setCreating(null);*/
    });
    return entry;
  }

  //? if <1.19.3 {
  /*private static <R> net.minecraft.core.Holder.Reference<R> registerForHolder(Registry<R> registry, ResourceKey<R> key, R value) {
    //? if <1.18.2 {
    /^Registry.register(registry, key.location(), value);
    ^///?} else
    Registry.register(registry, key, value);
    return (net.minecraft.core.Holder.Reference<R>) registry.getHolderOrThrow(key);
  }
  *///?}

  /** Queues an action that runs when it is the turn of the given registry, after the objects queued before it */
  public synchronized <R> void whenRegistering(ResourceKey<? extends Registry<R>> registry, RegistryAction<R> action) {
    if (done) {
      throw new IllegalStateException(modId + " already registered its objects, cannot add more to " + registry.location());
    }
    queue.computeIfAbsent(registry, key -> new ArrayList<>()).add(() -> action.run(getRegistry(registry)));
  }

  /** Registers everything queued. Call it once from the mod initializer, after loading the classes that declare the objects. */
  public void registerAll() {
    Set<ResourceKey<? extends Registry<?>>> order;
    synchronized (this) {
      if (done) {
        throw new IllegalStateException(modId + " already registered its objects");
      }
      done = true;
      order = new LinkedHashSet<>(FIRST);
      // iterating the registry follows the vanilla order, its key set does not have any
      for (Registry<?> registry : BuiltInRegistries.REGISTRY) {
        order.add(registry.key());
      }
    }
    for (ResourceKey<? extends Registry<?>> registry : order) {
      List<Runnable> actions = queue.remove(registry);
      if (actions != null) {
        actions.forEach(Runnable::run);
      }
    }
    if (!queue.isEmpty()) {
      throw new IllegalStateException(modId + " queued objects for registries that do not exist: " + queue.keySet());
    }
  }

  @SuppressWarnings("unchecked")
  private static <R> Registry<R> getRegistry(ResourceKey<? extends Registry<R>> key) {
    //? if <1.20.5 {
    /*if (key.equals(slimeknights.mantle.compat.component.DataComponentRegistry.KEY)) {
      return (Registry<R>) slimeknights.mantle.compat.component.DataComponentRegistry.REGISTRY;
    }
    *///?}
    Registry<?> registry = BuiltInRegistries.REGISTRY.get(key.location());
    if (registry == null) {
      throw new IllegalStateException("Registry " + key.location() + " does not exist");
    }
    return (Registry<R>) registry;
  }

  /** Action that runs with the registry being filled */
  @FunctionalInterface
  public interface RegistryAction<R> {
    void run(Registry<R> registry);
  }
}
