package slimeknights.mantle.mixin;

//? if >=1.17 <1.18.2 {
/*import net.minecraft.tags.TagContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.mantle.compat.event.CommonLifecycleEvents;
import slimeknights.mantle.compat.network.RegistryFriendlyByteBuf;

// Both the server and the client call it once they have new tags
@Mixin(TagContainer.class)
abstract class TagContainerMixin {
  @Inject(method = "bindToGlobal", at = @At("RETURN"))
  private void mantle$tagsLoaded(CallbackInfo ci) {
    CommonLifecycleEvents.TAGS_LOADED.invoker().onTagsLoaded(RegistryFriendlyByteBuf.defaultRegistryAccess(), net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType() == net.fabricmc.api.EnvType.CLIENT);
  }
}
*///?}
