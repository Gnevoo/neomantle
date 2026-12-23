package slimeknights.mantle.data;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagManager;
import net.minecraft.tags.TagManager.LoadResult;
import slimeknights.mantle.util.RegistryHelper;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.List;

/**
 * Gives the contents of tags at any time. During a data pack reload the registries still hold the tags of the previous load,
 * so conditions and recipes must read the new ones from here.
 */
public final class LoadedTags {
  /** Tags of the reload in progress, null if there is none */
  @Nullable
  private static volatile TagManager reloading = null;

  private LoadedTags() {}

  /** Called when a data pack reload starts */
  public static void startReload(TagManager manager) {
    reloading = manager;
  }

  /** Called once the registries have the tags of the reload */
  public static void finishReload(TagManager manager) {
    if (reloading == manager) {
      reloading = null;
    }
  }

  /** Gets the contents of the tag, empty if the tag does not exist */
  public static <T> Collection<Holder<T>> get(TagKey<T> tag) {
    TagManager manager = reloading;
    if (manager != null) {
      for (LoadResult<?> result : manager.getResult()) {
        if (result.key() == tag.registry()) {
          @SuppressWarnings("unchecked")  // the key of the registry ensures the type
          Collection<Holder<T>> contents = ((LoadResult<T>)result).tags().get(tag.location());
          return contents == null ? List.of() : contents;
        }
      }
    }
    Registry<T> registry = RegistryHelper.getRegistry(tag.registry());
    return registry == null ? List.of() : registry.getTag(tag).map(contents -> contents.stream().toList()).orElse(List.of());
  }
}
