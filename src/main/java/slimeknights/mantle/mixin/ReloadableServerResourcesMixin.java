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

  //? if >=1.20.5 <1.21 {
  /*@Shadow @Final
  private ReloadableServerResources.ConfigurableRegistryLookup registryLookup;
  *///?}

  @Inject(method = "<init>", at = @At("RETURN"))
  //? if <1.17 {
  /*private void mantle$startReload(net.minecraft.commands.Commands.CommandSelection selection, int permissionLevel, CallbackInfo ci) {
    LoadedTags.startReload(tagManager);
    slimeknights.mantle.data.listener.ReloadListeners.startReload(slimeknights.mantle.compat.network.RegistryFriendlyByteBuf.defaultRegistryAccess());
  }
  *///?} elif <1.18.2 {
  /*private void mantle$startReload(net.minecraft.core.RegistryAccess registries, net.minecraft.commands.Commands.CommandSelection selection, int permissionLevel, CallbackInfo ci) {
    LoadedTags.startReload(tagManager);
    slimeknights.mantle.data.listener.ReloadListeners.startReload(registries);
  }
  *///?} elif <1.19.3 {
  /*private void mantle$startReload(net.minecraft.core.RegistryAccess.Frozen registries, net.minecraft.commands.Commands.CommandSelection selection, int permissionLevel, CallbackInfo ci) {
    LoadedTags.startReload(tagManager);
    slimeknights.mantle.data.listener.ReloadListeners.startReload(registries);
  }
  *///?} elif <1.20.5 {
  /*private void mantle$startReload(net.minecraft.core.RegistryAccess.Frozen registries, net.minecraft.world.flag.FeatureFlagSet features, net.minecraft.commands.Commands.CommandSelection selection, int permissionLevel, CallbackInfo ci) {
    LoadedTags.startReload(tagManager);
    slimeknights.mantle.data.listener.ReloadListeners.startReload(registries);
  }
  *///?} else {
  private void mantle$startReload(CallbackInfo ci) {
    LoadedTags.startReload(/*? if >=1.21.2 {*//*postponedTags*//*?} else {*/tagManager/*?}*/);
    //? if <1.21
    /*slimeknights.mantle.data.listener.ReloadListeners.startReload(registryLookup);*/
  }
  //?}

  @Inject(method = /*? if <1.18.2 {*//*"updateGlobals"*//*?} elif >=26.1 {*//*"updateComponentsAndStaticRegistryTags()V"*//*?} elif >=1.21.2 {*//*"updateStaticRegistryTags()V"*//*?} elif >=1.20.5 {*/"updateRegistryTags()V"/*?} else {*//*"updateRegistryTags(Lnet/minecraft/core/RegistryAccess;)V"*//*?}*/, at = @At("RETURN"))
  private void mantle$finishReload(CallbackInfo ci) {
    LoadedTags.finishReload(/*? if >=1.21.2 {*//*postponedTags*//*?} else {*/tagManager/*?}*/);
    //? if <1.17
    /*slimeknights.mantle.compat.event.CommonLifecycleEvents.TAGS_LOADED.invoker().onTagsLoaded(slimeknights.mantle.compat.network.RegistryFriendlyByteBuf.defaultRegistryAccess(), net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType() == net.fabricmc.api.EnvType.CLIENT);*/
  }
}
