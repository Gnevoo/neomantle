package slimeknights.mantle.compat;

//? if <1.18.2 {
/*import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

// Methods that the Gson of the game did not have or did not show
public final class OldGson {
  private OldGson() {}

  public static Set<String> keys(JsonObject json) {
    Set<String> keys = new LinkedHashSet<>();
    for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
      keys.add(entry.getKey());
    }
    return keys;
  }

  public static boolean isEmpty(JsonArray array) {
    return array.size() == 0;
  }

  @SuppressWarnings("unchecked")
  public static <T extends JsonElement> T copy(T json) {
    if (json instanceof JsonObject object) {
      JsonObject copy = new JsonObject();
      for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
        copy.add(entry.getKey(), copy(entry.getValue()));
      }
      return (T)copy;
    }
    if (json instanceof JsonArray array) {
      JsonArray copy = new JsonArray();
      for (JsonElement element : array) {
        copy.add(copy(element));
      }
      return (T)copy;
    }
    // the rest never changes
    return json;
  }

  public static JsonElement parseReader(Reader reader) {
    return new JsonParser().parse(reader);
  }

  public static JsonElement parseReader(com.google.gson.stream.JsonReader reader) {
    return new JsonParser().parse(reader);
  }

  public static JsonElement parseString(String text) {
    return new JsonParser().parse(text);
  }
}
*///?}
