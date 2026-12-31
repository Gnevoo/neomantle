package slimeknights.mantle.compat.data;

//? if <1.19.3 {
/*import com.google.gson.JsonElement;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

// Data provider which returns a future, as those of 1.19.3
public interface AsyncDataProvider extends DataProvider {
  CompletableFuture<?> runAsync(CachedOutput output);

  @Override
  default void run(CachedOutput output) throws IOException {
    runAsync(output).join();
  }

  static CompletableFuture<?> saveStable(CachedOutput output, JsonElement json, Path path) {
    try {
      // on two lines, so the rules for the calls of the mod leave it
      DataProvider
        .saveStable(output, json, path);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return CompletableFuture.completedFuture(null);
  }
}
*///?}
