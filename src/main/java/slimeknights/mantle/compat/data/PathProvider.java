package slimeknights.mantle.compat.data;

//? if <1.19 {
/*import net.minecraft.data.DataGenerator;
import net.minecraft.resources.ResourceLocation;

import java.nio.file.Path;

// Makes the paths of the generated files, as the class of 1.19
public class PathProvider {
  private final Path root;
  private final String folder;

  public PathProvider(DataGenerator output, Target target, String folder) {
    this.root = output.getOutputFolder().resolve(target.folder);
    this.folder = folder;
  }

  public Path file(ResourceLocation location, String extension) {
    return this.root.resolve(location.getNamespace()).resolve(this.folder).resolve(location.getPath() + "." + extension);
  }

  public Path json(ResourceLocation location) {
    return file(location, "json");
  }
}
*///?}
