package slimeknights.mantle.compat.condition;

//? if <1.17 {
/*import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.compat.tag.TagKey;
import slimeknights.mantle.data.LoadedTags;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

// Conditions to load the files of the data packs, with the format that Fabric reads since 1.17
public final class ResourceConditions {
  public static final String CONDITIONS_KEY = "fabric:load_conditions";
  public static final String CONDITION_ID_KEY = "condition";
  private static final Map<ResourceLocation, Predicate<JsonObject>> CONDITIONS = new ConcurrentHashMap<>();

  static {
    register(new ResourceLocation("fabric", "not"), json -> !conditionMatches(GsonHelper.getAsJsonObject(json, "value")));
    register(new ResourceLocation("fabric", "and"), json -> conditionsMatch(GsonHelper.getAsJsonArray(json, "values"), true));
    register(new ResourceLocation("fabric", "or"), json -> conditionsMatch(GsonHelper.getAsJsonArray(json, "values"), false));
    register(new ResourceLocation("fabric", "all_mods_loaded"), json -> modsLoaded(json, true));
    register(new ResourceLocation("fabric", "any_mod_loaded"), json -> modsLoaded(json, false));
    register(new ResourceLocation("fabric", "block_tags_populated"), json -> tagsPopulated(json, Registry.BLOCK_REGISTRY));
    register(new ResourceLocation("fabric", "item_tags_populated"), json -> tagsPopulated(json, Registry.ITEM_REGISTRY));
    register(new ResourceLocation("fabric", "fluid_tags_populated"), json -> tagsPopulated(json, Registry.FLUID_REGISTRY));
    register(new ResourceLocation("fabric", "tags_populated"), json -> tagsPopulated(json, ResourceKey.createRegistryKey(new ResourceLocation(GsonHelper.getAsString(json, "registry", "minecraft:item")))));
  }

  private ResourceConditions() {}

  public static void register(ResourceLocation id, Predicate<JsonObject> condition) {
    if (CONDITIONS.putIfAbsent(id, condition) != null) {
      throw new IllegalArgumentException("Duplicate condition " + id);
    }
  }

  @Nullable
  public static Predicate<JsonObject> get(ResourceLocation id) {
    return CONDITIONS.get(id);
  }

  // If false, the file must not load
  public static boolean objectMatchesConditions(JsonObject object) {
    if (!object.has(CONDITIONS_KEY)) {
      return true;
    }
    try {
      return conditionsMatch(GsonHelper.getAsJsonArray(object, CONDITIONS_KEY), true);
    } catch (RuntimeException e) {
      Mantle.logger.warn("Skipping object {}. Failed to parse resource conditions", object, e);
      return false;
    }
  }

  public static boolean conditionsMatch(JsonArray conditions, boolean and) {
    for (JsonElement element : conditions) {
      if (!element.isJsonObject()) {
        throw new JsonParseException("Invalid condition entry: " + element);
      }
      if (conditionMatches(element.getAsJsonObject()) != and) {
        return !and;
      }
    }
    return and;
  }

  public static boolean conditionMatches(JsonObject json) {
    ResourceLocation id = new ResourceLocation(GsonHelper.getAsString(json, CONDITION_ID_KEY));
    Predicate<JsonObject> condition = get(id);
    if (condition == null) {
      throw new JsonParseException("Unknown condition: " + id);
    }
    return condition.test(json);
  }

  private static boolean modsLoaded(JsonObject json, boolean and) {
    for (JsonElement element : GsonHelper.getAsJsonArray(json, "values")) {
      if (FabricLoader.getInstance().isModLoaded(element.getAsString()) != and) {
        return !and;
      }
    }
    return and;
  }

  private static <T> boolean tagsPopulated(JsonObject json, ResourceKey<? extends Registry<T>> registry) {
    for (JsonElement element : GsonHelper.getAsJsonArray(json, "values")) {
      if (LoadedTags.get(TagKey.create(registry, new ResourceLocation(element.getAsString()))).isEmpty()) {
        return false;
      }
    }
    return true;
  }
}
*///?}
