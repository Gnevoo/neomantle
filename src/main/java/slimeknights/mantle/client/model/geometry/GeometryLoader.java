package slimeknights.mantle.client.model.geometry;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

/**
 * Reads the geometry of model JSON files that use this loader
 * @see GeometryLoaders
 */
@FunctionalInterface
public interface GeometryLoader<T extends UnbakedGeometry> {
  /**
   * Reads the geometry
   * @param json     Whole JSON of the model
   * @param context  Context to read elements and nested models
   */
  T read(JsonObject json, JsonDeserializationContext context) throws JsonParseException;
}
