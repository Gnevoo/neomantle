package slimeknights.mantle.client.model.geometry;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Loaders available for the key {@code loader} of model JSON files */
public final class GeometryLoaders {
  private static final Map<ResourceLocation,GeometryLoader<?>> LOADERS = new ConcurrentHashMap<>();

  private GeometryLoaders() {}

  /** Adds a loader, call from the client initializer */
  public static void register(ResourceLocation id, GeometryLoader<?> loader) {
    if (LOADERS.putIfAbsent(id, loader) != null) {
      throw new IllegalArgumentException("Duplicate geometry loader " + id);
    }
  }

  /** Reads the geometry of a model, null if it uses none of our loaders */
  @Nullable
  static UnbakedGeometry read(JsonObject json, JsonDeserializationContext context) throws JsonParseException {
    // other mods may use the same key for their own system, so an unknown loader is not an error
    if (!json.has("loader") || !json.get("loader").isJsonPrimitive()) {
      return null;
    }
    GeometryLoader<?> loader = LOADERS.get(ResourceLocation.parse(GsonHelper.getAsString(json, "loader")));
    return loader == null ? null : loader.read(json, context);
  }
}
