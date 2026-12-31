package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.mojang.serialization.DynamicOps;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import slimeknights.mantle.client.SafeClientAccess;
import javax.annotation.Nullable;
import com.mojang.serialization.Lifecycle;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.compat.network.RegistryFriendlyByteBuf;

// Backing registry for DataComponentType in 1.20.4.
public final class DataComponentRegistry {
  private DataComponentRegistry() {}

  public static final ResourceKey<Registry<DataComponentType<?>>> KEY =
    ResourceKey.createRegistryKey(new ResourceLocation("data_component_type"));

  public static final MappedRegistry<DataComponentType<?>> REGISTRY =
    new MappedRegistry<>(KEY, Lifecycle.stable()/^? if >=1.18.2 <1.19.3 {^//^, null^//^?}^/);

  static <T> DataComponentType<T> registerVanilla(String name, DataComponentType<T> type) {
    return Registry.register(REGISTRY, new ResourceLocation("minecraft", name), type);
  }

  public static void ensureInitialized() {
    DataComponents.init();
  }

  // Server running in this process. Data pack registries such as the armor trims are only in its registries.
  @Nullable
  private static volatile MinecraftServer server;

  public static void trackServer() {
    ServerLifecycleEvents.SERVER_STARTING.register(started -> server = started);
    ServerLifecycleEvents.SERVER_STOPPED.register(stopped -> server = null);
  }

  // A stack does not know its level: the server thread uses the server registries, the rest those of the client level if any.
  private static RegistryAccess registryAccess() {
    MinecraftServer current = server;
    if (current != null && current.isSameThread()) {
      return current.registryAccess();
    }
    RegistryAccess client = SafeClientAccess.getRegistryAccess();
    if (client != null) {
      return client;
    }
    return current != null ? current.registryAccess() : RegistryFriendlyByteBuf.defaultRegistryAccess();
  }

  public static DynamicOps<Tag> nbtOps() {
    return RegistryOps.create(NbtOps.INSTANCE, registryAccess());
  }
}
*///?}
