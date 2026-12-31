package slimeknights.mantle.data;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;
//? if <1.21.2 {
import net.minecraft.tags.TagManager;
//? if >=1.18.2
import net.minecraft.tags.TagManager.LoadResult;
//?}
import slimeknights.mantle.util.RegistryHelper;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.List;
//? if >=1.21.2 {
/*import net.minecraft.tags.TagLoader;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
*///?}

/**
 * Gives the contents of tags at any time. During a data pack reload the registries still hold the tags of the previous load,
 * so conditions and recipes must read the new ones from here.
 */
public final class LoadedTags {
  /** Tags of the reload in progress, null if there is none */
  @Nullable
  private static volatile /*? if >=1.21.2 {*//*List<Registry.PendingTags<?>>*//*?} else {*/TagManager/*?}*/ reloading = null;

  //? if >=1.21.2 {
  /*/^* Contents of the tags that were not applied yet, vanilla only gives their names ^/
  private static final Map<Registry.PendingTags<?>,TagLoader.LoadResult<?>> PENDING = Collections.synchronizedMap(new WeakHashMap<>());

  /^* Called when tags load ^/
  public static <T> void addPending(Registry.PendingTags<T> pending, TagLoader.LoadResult<T> result) {
    PENDING.put(pending, result);
  }
  *///?}

  private LoadedTags() {}

  /** Called when a data pack reload starts */
  public static void startReload(/*? if >=1.21.2 {*//*List<Registry.PendingTags<?>>*//*?} else {*/TagManager/*?}*/ manager) {
    reloading = manager;
  }

  /** Called once the registries have the tags of the reload */
  public static void finishReload(/*? if >=1.21.2 {*//*List<Registry.PendingTags<?>>*//*?} else {*/TagManager/*?}*/ manager) {
    if (reloading == manager) {
      reloading = null;
    }
  }

  /** Gets the contents of the tag, empty if the tag does not exist */
  public static <T> Collection<Holder<T>> get(TagKey<T> tag) {
    //? if >=1.21.2 {
    /*List<Registry.PendingTags<?>> manager = reloading;
    if (manager != null) {
      for (Registry.PendingTags<?> pending : manager) {
        if (pending.key() == tag.registry()) {
          @SuppressWarnings("unchecked")  // the key of the registry ensures the type
          Registry.PendingTags<T> tags = (Registry.PendingTags<T>)pending;
          TagLoader.LoadResult<T> result = (TagLoader.LoadResult<T>)PENDING.get(tags);
          return result == null ? List.of() : result.tags().getOrDefault(tag, List.of());
        }
      }
    }
    *///?} elif <1.18.2 {
    /*TagManager manager = reloading;
    if (manager != null) {
      net.minecraft.tags.Tag<T> contents = /^? if <1.17 {^//^slimeknights.mantle.compat.tag.OldTags.get(manager.getTags(), tag.registry())^//^?} else {^/manager.getTags().getOrEmpty(tag.registry())/^?}^/.getTag(tag.location());
      Registry<T> values = RegistryHelper.getRegistry(tag.registry());
      return contents == null || values == null ? List.of() : slimeknights.mantle.compat.registry.Holders.wrapAll(values, contents.getValues());
    }
    *///?} else {
    TagManager manager = reloading;
    if (manager != null) {
      for (LoadResult<?> result : manager.getResult()) {
        if (result.key() == tag.registry()) {
          @SuppressWarnings("unchecked")  // the key of the registry ensures the type
          /*? if <1.19 {*//*net.minecraft.tags.Tag*//*?} else {*/Collection/*?}*/<Holder<T>> contents = ((LoadResult<T>)result).tags().get(tag.location());
          return contents == null ? List.of() : contents/*? if <1.19 {*//*.getValues()*//*?}*/;
        }
      }
    }
    //?}
    Registry<T> registry = RegistryHelper.getRegistry(tag.registry());
    //? if <1.18.2 {
    /*return registry == null ? List.of() : slimeknights.mantle.compat.registry.Holders.getTag(registry, tag).map(contents -> contents.stream().toList()).orElse(List.of());
    *///?} else {
    return registry == null ? List.of() : registry./*? if >=1.21.2 {*//*get*//*?} else {*/getTag/*?}*/(tag).map(contents -> contents.stream().toList()).orElse(List.of());
    //?}
  }
}
