package slimeknights.mantle.compat.tag;

//? if <1.19 {
/*import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.compat.resource.Resource;
import slimeknights.mantle.compat.resource.Resources;
import slimeknights.mantle.util.JsonHelper;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

// Reads tags to lists of entries, as the class of 1.19
public class TagLoader<T> {
  private final Function<ResourceLocation,Optional<T>> elements;
  private final String folder;

  public TagLoader(Function<ResourceLocation,Optional<T>> elements, String folder) {
    this.elements = elements;
    this.folder = folder;
  }

  public Map<ResourceLocation,List<EntryWithSource>> load(ResourceManager manager) {
    Map<ResourceLocation,List<EntryWithSource>> tags = new HashMap<>();
    for (Map.Entry<ResourceLocation,List<Resource>> file : Resources.listStacks(manager, folder, name -> name.getPath().endsWith(".json")).entrySet()) {
      List<EntryWithSource> entries = new ArrayList<>();
      for (Resource resource : file.getValue()) {
        String pack = resource.sourcePackId();
        try (Reader reader = resource.openAsReader()) {
          TagFile tag = JsonHelper.parse(TagFile.CODEC, reader);
          if (tag.replace()) {
            entries.clear();
          }
          tag.entries().forEach(entry -> entries.add(new EntryWithSource(entry, pack)));
        } catch (Exception e) {
          Mantle.logger.error("Couldn't read tag {} in data pack {}", file.getKey(), pack, e);
        }
      }
      tags.put(JsonHelper.localize(file.getKey(), folder, ".json"), entries);
    }
    return tags;
  }

  public Map<ResourceLocation,Collection<T>> build(Map<ResourceLocation,List<EntryWithSource>> tags) {
    Map<ResourceLocation,Collection<T>> built = new HashMap<>();
    Set<ResourceLocation> invalid = new HashSet<>();
    for (ResourceLocation name : tags.keySet()) {
      build(name, tags, built, invalid, new HashSet<>());
    }
    return built;
  }

  // Builds a tag after those it contains, returns null if something required is missing
  private Collection<T> build(ResourceLocation name, Map<ResourceLocation,List<EntryWithSource>> tags, Map<ResourceLocation,Collection<T>> built, Set<ResourceLocation> invalid, Set<ResourceLocation> parents) {
    Collection<T> known = built.get(name);
    if (known != null || invalid.contains(name) || !tags.containsKey(name) || !parents.add(name)) {
      return known;
    }
    Set<T> values = new LinkedHashSet<>();
    List<EntryWithSource> missing = new ArrayList<>();
    for (EntryWithSource value : tags.get(name)) {
      TagEntry entry = value.entry();
      Collection<T> found = entry.tag ? build(entry.id, tags, built, invalid, parents) : elements.apply(entry.id).map(List::of).orElse(null);
      if (found != null) {
        values.addAll(found);
      } else if (entry.required) {
        missing.add(value);
      }
    }
    parents.remove(name);
    if (!missing.isEmpty()) {
      Mantle.logger.error("Couldn't load tag {} as it is missing following references: {}", name, missing);
      invalid.add(name);
      return null;
    }
    built.put(name, values);
    return values;
  }

  public record EntryWithSource(TagEntry entry, String source) {
    @Override
    public String toString() {
      return entry + " (from " + source + ")";
    }
  }
}
*///?}
