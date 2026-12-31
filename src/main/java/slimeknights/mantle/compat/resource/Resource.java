package slimeknights.mantle.compat.resource;

//? if <1.19 {
/*import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.BufferedReader;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

// File of a pack that is only opened to read it, as the class of 1.19
public final class Resource {
  private final ResourceManager packs;
  private final ResourceLocation location;
  // position in the packs with the file, or negative for the one with priority
  private final int index;

  Resource(ResourceManager packs, ResourceLocation location, int index) {
    this.packs = packs;
    this.location = location;
    this.index = index;
  }

  private net.minecraft.server.packs.resources.Resource find() throws IOException {
    if (index < 0) {
      return packs.getResource(location);
    }
    List<net.minecraft.server.packs.resources.Resource> resources = packs.getResources(location);
    net.minecraft.server.packs.resources.Resource found = null;
    for (int i = 0; i < resources.size(); i++) {
      if (i == index) {
        found = resources.get(i);
      } else {
        resources.get(i).close();
      }
    }
    if (found == null) {
      throw new java.io.FileNotFoundException(location.toString());
    }
    return found;
  }

  public InputStream open() throws IOException {
    net.minecraft.server.packs.resources.Resource resource = find();
    return new FilterInputStream(resource.getInputStream()) {
      @Override
      public void close() throws IOException {
        resource.close();
      }
    };
  }

  public BufferedReader openAsReader() throws IOException {
    return new BufferedReader(new InputStreamReader(open(), StandardCharsets.UTF_8));
  }

  public String sourcePackId() {
    try (net.minecraft.server.packs.resources.Resource resource = find()) {
      return resource.getSourceName();
    } catch (IOException e) {
      return "unknown";
    }
  }
}
*///?}
