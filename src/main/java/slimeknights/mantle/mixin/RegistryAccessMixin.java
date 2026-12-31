package slimeknights.mantle.mixin;

//? if <1.17 {
/*import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

// Also finds the registries that do not depend on the world, such as items and enchantments, which the game does since 1.17
@Mixin(net.minecraft.core.RegistryAccess.RegistryHolder.class)
public class RegistryAccessMixin {
  @SuppressWarnings({"unchecked", "rawtypes"})
  @Inject(method = "registry", at = @At("RETURN"), cancellable = true)
  private void mantle$findBuiltIn(ResourceKey<? extends Registry<?>> key, CallbackInfoReturnable<Optional<WritableRegistry<?>>> cir) {
    if (!cir.getReturnValue().isPresent()) {
      Registry<?> registry = ((Registry<Registry<?>>)Registry.REGISTRY).get(key.location());
      if (registry instanceof WritableRegistry) {
        cir.setReturnValue((Optional)Optional.of(registry));
      }
    }
  }
}
*///?}
