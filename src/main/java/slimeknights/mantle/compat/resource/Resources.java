package slimeknights.mantle.compat.resource;

//? if <1.19 {
/*import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceProvider;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Predicate;

// The methods of the resource manager of 1.19
public final class Resources {
  private Resources() {}

  public static Optional<Resource> get(ResourceManager packs, ResourceLocation location) {
    return packs.hasResource(location) ? Optional.of(new Resource(packs, location, -1)) : Optional.empty();
  }

  public static List<Resource> getStack(ResourceManager packs, ResourceLocation location) {
    List<Resource> stack = new ArrayList<>();
    if (packs.hasResource(location)) {
      try {
        for (net.minecraft.server.packs.resources.Resource resource : packs.getResources(location)) {
          resource.close();
          stack.add(new Resource(packs, location, stack.size()));
        }
      } catch (IOException e) {
        slimeknights.mantle.Mantle.logger.error("Failed to find the files of {}", location, e);
      }
    }
    return stack;
  }

  public static Map<ResourceLocation,Resource> list(ResourceManager packs, String folder, Predicate<ResourceLocation> filter) {
    Map<ResourceLocation,Resource> resources = new TreeMap<>();
    for (ResourceLocation location : packs.listResources(folder, name -> true)) {
      if (filter.test(location)) {
        resources.put(location, new Resource(packs, location, -1));
      }
    }
    return resources;
  }

  public static Map<ResourceLocation,List<Resource>> listStacks(ResourceManager packs, String folder, Predicate<ResourceLocation> filter) {
    Map<ResourceLocation,List<Resource>> resources = new TreeMap<>();
    for (ResourceLocation location : packs.listResources(folder, name -> true)) {
      if (filter.test(location)) {
        resources.put(location, getStack(packs, location));
      }
    }
    return resources;
  }

  public static InputStream open(ResourceProvider provider, ResourceLocation location) throws IOException {
    return provider.getResource(location).getInputStream();
  }
}
*///?}
