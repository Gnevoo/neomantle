package slimeknights.mantle.compat.network;

//? if <1.20.5 {
/*import io.netty.buffer.ByteBuf;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;

// FriendlyByteBuf carrying a RegistryAccess, matching 1.20.5+ RegistryFriendlyByteBuf.
public class RegistryFriendlyByteBuf extends FriendlyByteBuf {
  //? if <1.18.2 {
  /^private static final RegistryAccess BUILTIN_ACCESS = slimeknights.mantle.compat.registry.Holders.BUILTIN_ACCESS;
  ^///?} else
  private static final RegistryAccess BUILTIN_ACCESS = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
  private final RegistryAccess registryAccess;

  public RegistryFriendlyByteBuf(ByteBuf source, RegistryAccess registryAccess) {
    super(source);
    this.registryAccess = registryAccess;
  }

  public RegistryAccess registryAccess() {
    return registryAccess;
  }

  public static RegistryAccess defaultRegistryAccess() {
    return BUILTIN_ACCESS;
  }

  public static RegistryFriendlyByteBuf wrap(FriendlyByteBuf buffer, RegistryAccess access) {
    return buffer instanceof RegistryFriendlyByteBuf reg ? reg : new RegistryFriendlyByteBuf(buffer, access);
  }

  public static RegistryFriendlyByteBuf wrap(FriendlyByteBuf buffer) {
    return wrap(buffer, BUILTIN_ACCESS);
  }
}
*///?}
