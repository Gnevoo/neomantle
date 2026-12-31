package slimeknights.mantle.compat.registry;

//? if <1.18.2 {
/*import com.mojang.serialization.DynamicOps;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.DelegatingOps;

// Format that also has the registries of the world, as the class of 1.18.2
public class RegistryOps<T> extends DelegatingOps<T> {
  public final RegistryAccess registryAccess;

  private RegistryOps(DynamicOps<T> delegate, RegistryAccess registryAccess) {
    super(delegate);
    this.registryAccess = registryAccess;
  }

  public static <T> RegistryOps<T> create(DynamicOps<T> delegate, RegistryAccess registryAccess) {
    return new RegistryOps<>(delegate, registryAccess);
  }
}
*///?}
