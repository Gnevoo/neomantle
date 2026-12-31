package slimeknights.mantle.data;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.Registry;
import net.minecraft.data.PackOutput;
/*? if >=26.2 {*//*import net.minecraft.data.tags.TagsProvider;*//*?} else {*/import net.minecraft.data.tags.IntrinsicHolderTagsProvider;/*?}*/

import java.util.concurrent.CompletableFuture;

/** Tag provider for any registry from {@link net.minecraft.core.registries.BuiltInRegistries} that lacks a standard tag provider. */
public abstract class BuiltinRegistryTagProvider<T> extends /*? if >=26.2 {*//*TagsProvider<T>*//*?} else {*/IntrinsicHolderTagsProvider<T>/*?}*/ {
  //? if >=26.2 {
  /*private final Registry<T> registry;

  public BuiltinRegistryTagProvider(PackOutput packOutput, Registry<T> registry, CompletableFuture<Provider> lookupProvider) {
    super(packOutput, registry.key(), lookupProvider);
    this.registry = registry;
  }

  /^* Adds the values to the tag, tags are made of keys since Minecraft 26.2 ^/
  @SafeVarargs
  protected final void addValues(net.minecraft.tags.TagKey<T> tag, T... values) {
    for (T value : values) {
      this.tag(tag).add(registry.getResourceKey(value).orElseThrow());
    }
  }
  *///?} else {
  public BuiltinRegistryTagProvider(PackOutput packOutput, Registry<T> registry, CompletableFuture<Provider> lookupProvider) {
    super(packOutput, registry.key(), lookupProvider,
      // not sure why fetching the resource key from the object is such a pain
      value -> registry.getHolder(registry.getId(value)).orElseThrow().key());
  }

  /** Adds the values to the tag */
  @SafeVarargs
  protected final void addValues(net.minecraft.tags.TagKey<T> tag, T... values) {
    this.tag(tag).add(values);
  }
  //?}
}
