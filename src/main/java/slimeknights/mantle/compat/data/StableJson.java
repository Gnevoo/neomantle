package slimeknights.mantle.compat.data;

//? if <1.19 {
/*import com.google.common.hash.HashCode;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.stream.JsonWriter;
import net.minecraft.data.HashCache;

import javax.annotation.Nullable;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

// Writes generated files always in the same order, as the methods of 1.19
public final class StableJson {
  private static int order(String key) {
    return switch (key) {
      case "type" -> 0;
      case "parent" -> 1;
      default -> 2;
    };
  }

  public static final Comparator<String> KEY_COMPARATOR = Comparator.comparingInt(StableJson::order).thenComparing(key -> key);

  private StableJson() {}

  public static void writeValue(JsonWriter writer, @Nullable JsonElement json, @Nullable Comparator<String> comparator) throws IOException {
    if (json == null || json.isJsonNull()) {
      writer.nullValue();
    } else if (json instanceof JsonPrimitive primitive) {
      if (primitive.isNumber()) {
        writer.value(primitive.getAsNumber());
      } else if (primitive.isBoolean()) {
        writer.value(primitive.getAsBoolean());
      } else {
        writer.value(primitive.getAsString());
      }
    } else if (json instanceof JsonArray array) {
      writer.beginArray();
      for (JsonElement element : array) {
        writeValue(writer, element, comparator);
      }
      writer.endArray();
    } else if (json instanceof JsonObject object) {
      writer.beginObject();
      List<Map.Entry<String,JsonElement>> entries = new ArrayList<>(object.entrySet());
      if (comparator != null) {
        entries.sort(Map.Entry.comparingByKey(comparator));
      }
      for (Map.Entry<String,JsonElement> entry : entries) {
        writer.name(entry.getKey());
        writeValue(writer, entry.getValue(), comparator);
      }
      writer.endObject();
    } else {
      throw new IllegalArgumentException("Couldn't write " + json.getClass());
    }
  }

  // The providers may write from several threads
  public static void writeIfNeeded(HashCache output, Path path, byte[] bytes, HashCode hash) throws IOException {
    String text = hash.toString();
    synchronized (output) {
      if (!text.equals(output.getHash(path)) || !Files.exists(path)) {
        Files.createDirectories(path.getParent());
        Files.write(path, bytes);
      }
      output.putNew(path, text);
    }
  }
}
*///?}
