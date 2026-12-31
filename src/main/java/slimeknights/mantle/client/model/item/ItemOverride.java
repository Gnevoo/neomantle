package slimeknights.mantle.client.model.item;

//? if >=1.21.4 {
/*import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

/^*
 * Entry of the key {@code overrides} of a model JSON
 * @param model       Model to use when all predicates match
 * @param predicates  Lowest value of each property
 ^/
public record ItemOverride(ResourceLocation model, List<Predicate> predicates) {
  /^* Reads the overrides of a model, empty if it has none ^/
  public static List<ItemOverride> read(JsonObject json) {
    if (!json.has("overrides")) {
      return List.of();
    }
    List<ItemOverride> overrides = new ArrayList<>();
    for (JsonElement element : GsonHelper.getAsJsonArray(json, "overrides")) {
      JsonObject override = GsonHelper.convertToJsonObject(element, "override");
      List<Predicate> predicates = new ArrayList<>();
      for (Entry<String,JsonElement> entry : GsonHelper.getAsJsonObject(override, "predicate").entrySet()) {
        predicates.add(new Predicate(ResourceLocation.parse(entry.getKey()), GsonHelper.convertToFloat(entry.getValue(), entry.getKey())));
      }
      overrides.add(new ItemOverride(ResourceLocation.parse(GsonHelper.getAsString(override, "model")), List.copyOf(predicates)));
    }
    return List.copyOf(overrides);
  }

  /^* Lowest value of a property ^/
  public record Predicate(ResourceLocation property, float value) {}
}
*///?}
