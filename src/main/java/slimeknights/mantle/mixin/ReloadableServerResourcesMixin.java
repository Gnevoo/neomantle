package slimeknights.mantle.mixin;

import net.minecraft.server.ReloadableServerResources;
//? if <1.21.2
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
  //? if >=1.21.2 {
  /*private java.util.List<net.minecraft.core.Registry.PendingTags<?>> postponedTags;
  *///?} else
  private TagManager tagManager;

  //? if <1.21 {
  /*@Shadow @Final
  private ReloadableServerResources.ConfigurableRegistryLookup registryLookup;
  *///?}

  @Inject(method = "<init>", at = @At("RETURN"))
  private void mantle$startReload(CallbackInfo ci) {
    LoadedTags.startReload(/*? if >=1.21.2 {*//*postponedTags*//*?} else {*/tagManager/*?}*/);
    //? if <1.21
    /*slimeknights.mantle.data.listener.ReloadListeners.startReload(registryLookup);*/
  }

  @Inject(method = /*? if >=1.21.2 {*//*"updateStaticRegistryTags()V"*//*?} else {*/"updateRegistryTags()V"/*?}*/, at = @At("RETURN"))
  private void mantle$finishReload(CallbackInfo ci) {
    LoadedTags.finishReload(/*? if >=1.21.2 {*//*postponedTags*//*?} else {*/tagManager/*?}*/);
  }
}
