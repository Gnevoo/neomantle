package slimeknights.mantle.client.model.builder;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;

/** Base builder for JSON models using a custom geometry loader. */
public abstract class GeometryBuilder {
  protected final ResourceLocation loaderId;

  protected GeometryBuilder(ResourceLocation loaderId) {
    this.loaderId = loaderId;
  }

  /** Writes the loader ID and this builder's fields into the given model JSON object. */
  public JsonObject toJson(JsonObject json) {
    json.addProperty("loader", loaderId.toString());
    return json;
  }
}
