package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.mojang.serialization.DynamicOps;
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
    new MappedRegistry<>(KEY, Lifecycle.stable());

  static <T> DataComponentType<T> registerVanilla(String name, DataComponentType<T> type) {
    return Registry.register(REGISTRY, new ResourceLocation("minecraft", name), type);
  }

  public static void ensureInitialized() {
    DataComponents.init();
  }

  public static DynamicOps<Tag> nbtOps() {
    return RegistryOps.create(NbtOps.INSTANCE, RegistryFriendlyByteBuf.defaultRegistryAccess());
  }
}
*///?}
