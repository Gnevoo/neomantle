package slimeknights.mantle.compat.resource;

//? if <1.19.3 {
/*import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.util.List;
import java.util.Map;

// Converts between resource names and their files, as the class of 1.19.3
public class FileToIdConverter {
  private final String prefix;
  private final String extension;

  public FileToIdConverter(String prefix, String extension) {
    this.prefix = prefix;
    this.extension = extension;
  }

  public static FileToIdConverter json(String folder) {
    return new FileToIdConverter(folder, ".json");
  }

  public ResourceLocation idToFile(ResourceLocation id) {
    return new ResourceLocation(id.getNamespace(), prefix + "/" + id.getPath() + extension);
  }

  public ResourceLocation fileToId(ResourceLocation file) {
    String path = file.getPath();
    return new ResourceLocation(file.getNamespace(), path.substring(prefix.length() + 1, path.length() - extension.length()));
  }

  public Map<ResourceLocation,Resource> listMatchingResources(ResourceManager manager) {
    return manager.listResources(prefix, file -> file.getPath().endsWith(extension));
  }

  public Map<ResourceLocation,List<Resource>> listMatchingResourceStacks(ResourceManager manager) {
    return manager.listResourceStacks(prefix, file -> file.getPath().endsWith(extension));
  }
}
*///?}
