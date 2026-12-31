package slimeknights.mantle.data.client;

import com.google.common.hash.Hashing;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.Util;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.PackOutput.PathProvider;
import net.minecraft.data.PackOutput.Target;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.data.GenericDataProvider;

import javax.annotation.Nullable;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/** Data generator to create png image files */
public abstract class GenericTextureGenerator extends GenericDataProvider {
  /** Resource provider used to read existing textures, such as the first frame of an animated texture */
  @Nullable
  protected final ResourceProvider resources;
  /** Folder within the resource pack textures are read from and written to */
  protected final String folder;

  /** Constructs a texture generator writing into the given folder of the resource pack */
  public GenericTextureGenerator(PackOutput packOutput, @Nullable ResourceProvider resources, String folder) {
    super(packOutput, Target.RESOURCE_PACK, folder);
    this.resources = resources;
    this.folder = folder;
  }

  /** Saves the given image to the given location */
  protected CompletableFuture<?> saveImage(CachedOutput cache, ResourceLocation location, NativeImage image) {
    return saveImage(cache, pathProvider, location, image);
  }

  /** Saves metadata for the given image */
  protected CompletableFuture<?> saveMetadata(CachedOutput cache, ResourceLocation location, JsonObject metadata) {
    return DataProvider.saveStable(cache, metadata, this.pathProvider.file(location, "png.mcmeta"));
  }


  /* Helpers */

  /** Reads an image from the given resource provider. Note the caller is responsible for closing the result */
  public static NativeImage read(@Nullable ResourceProvider resources, String folder, ResourceLocation path) throws IOException {
    if (resources == null) {
      throw new IOException("No resource provider to read image at " + path);
    }
    try (InputStream stream = resources.open(path.withPath(folder + '/' + path.getPath() + ".png"))) {
      return NativeImage.read(stream);
    } catch (IOException e) {
      Mantle.logger.error("Failed to read image at {}", path, e);
      throw e;
    }
  }

  /** Saves the given image to the given location */
  public static CompletableFuture<?> saveImage(CachedOutput cache, PathProvider pathProvider, ResourceLocation location, NativeImage image) {
    return CompletableFuture.runAsync(() -> {
      try {
        Path path = pathProvider.file(location, "png");
        //? if >=1.21.2 {
        /*Path temporary = java.nio.file.Files.createTempFile("mantle", ".png");
        image.writeToFile(temporary);
        byte[] bytes = java.nio.file.Files.readAllBytes(temporary);
        java.nio.file.Files.delete(temporary);
        *///?} else {
        byte[] bytes = image.asByteArray();
        //?}
        cache.writeIfNeeded(path, bytes, Hashing.sha1().hashBytes(bytes));
      } catch (IOException e) {
        Mantle.logger.error("Couldn't write image for {}", location, e);
        throw new CompletionException(e);
      }
    }, Util.backgroundExecutor());
  }
}
