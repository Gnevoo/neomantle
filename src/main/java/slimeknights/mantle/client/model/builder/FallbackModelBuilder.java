package slimeknights.mantle.client.model.builder;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import slimeknights.mantle.Mantle;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Builder for {@link slimeknights.mantle.client.model.FallbackModelLoader} */
public class FallbackModelBuilder extends GeometryBuilder {
  private final List<DomainModel> models = new ArrayList<>();

  public FallbackModelBuilder() {
    super(Mantle.getResource("fallback"));
  }

  /** Adds a fallback model with a domain restriction */
  public FallbackModelBuilder fallback(Supplier<JsonElement> model, @Nullable String modId) {
    this.models.add(new DomainModel(model, modId));
    return this;
  }

  /** Adds a fallback model using the loader ID as the domain restriction */
  public FallbackModelBuilder fallback(Supplier<JsonElement> model) {
    return fallback(model, null);
  }

  /** Adds a fallback model with a domain restriction */
  public FallbackModelBuilder fallback(JsonObject model, @Nullable String modId) {
    return fallback(() -> model, modId);
  }

  /** Adds a fallback model using the loader ID as the domain restriction */
  public FallbackModelBuilder fallback(JsonObject model) {
    return fallback(model, null);
  }

  @Override
  public JsonObject toJson(JsonObject json) {
    json = super.toJson(json);
    if (this.models.size() < 2) {
      throw new IllegalStateException("Must have at least two models to use the fallback loader");
    }
    JsonArray fallbacks = new JsonArray();
    for (DomainModel model : models) {
      fallbacks.add(model.toJson());
    }
    json.add("models", fallbacks);
    return json;
  }

  /** Model JSON supplier with an optional domain restriction */
  private record DomainModel(Supplier<JsonElement> model, @Nullable String domain) {
    /** Converts this to JSON */
    public JsonObject toJson() {
      JsonObject json = model.get().getAsJsonObject();
      if (domain != null) {
        json.addProperty("fallback_mod_id", domain);
      }
      return json;
    }
  }
}
