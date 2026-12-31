package slimeknights.mantle.compat.condition;

//? if <1.17 {
/*import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

// Condition to load a file, as the class that Fabric has since 1.17
public interface ConditionJsonProvider {
  static void write(JsonObject object, @Nullable ConditionJsonProvider... conditions) {
    if (conditions == null) {
      return;
    }
    if (object.has(ResourceConditions.CONDITIONS_KEY)) {
      throw new IllegalArgumentException("Object already has a condition entry: " + object);
    }
    JsonArray array = new JsonArray();
    for (ConditionJsonProvider condition : conditions) {
      array.add(condition.toJson());
    }
    object.add(ResourceConditions.CONDITIONS_KEY, array);
  }

  default JsonObject toJson() {
    JsonObject json = new JsonObject();
    json.addProperty(ResourceConditions.CONDITION_ID_KEY, getConditionId().toString());
    writeParameters(json);
    return json;
  }

  ResourceLocation getConditionId();

  void writeParameters(JsonObject object);
}
*///?}
