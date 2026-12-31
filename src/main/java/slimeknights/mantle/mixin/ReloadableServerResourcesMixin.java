package slimeknights.mantle.mixin;

import net.minecraft.server.ReloadableServerResources;
import net.minecraft.tags.TagManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.mantle.data.LoadedTags;

/** Tells {@link LoadedTags} when a data pack reload starts and ends */
@Mixin(ReloadableServerResources.class)
abstract class ReloadableServerResourcesMixin {
  @Shadow @Final
  private TagManager tagManager;

  //? if <1.21 {
  /*@Shadow @Final
  private ReloadableServerResources.ConfigurableRegistryLookup registryLookup;
  *///?}

  @Inject(method = "<init>", at = @At("RETURN"))
  private void mantle$startReload(CallbackInfo ci) {
    LoadedTags.startReload(tagManager);
    //? if <1.21
    /*slimeknights.mantle.data.listener.ReloadListeners.startReload(registryLookup);*/
  }

  @Inject(method = "updateRegistryTags()V", at = @At("RETURN"))
  private void mantle$finishReload(CallbackInfo ci) {
    LoadedTags.finishReload(tagManager);
  }
}
