package slimeknights.mantle.client.model.builder;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import slimeknights.mantle.Mantle;

/** Builder for {@link slimeknights.mantle.client.model.RetexturedModel} */
public class RetexturedModelBuilder extends ColoredModelBuilder {
  private final JsonArray retextured = new JsonArray();

  public RetexturedModelBuilder() {
    super(Mantle.getResource("retextured"));
  }

  /** Marks the given texture as retextured. Uses the texture name, not path. */
  public RetexturedModelBuilder retexture(String name) {
    this.retextured.add(name);
    return this;
  }

  @Override
  public JsonObject toJson(JsonObject json) {
    if (retextured.isEmpty()) {
      throw new IllegalStateException("Must have at least 1 texture to be retextured.");
    }
    json = super.toJson(json);
    json.add("retextured", retextured);
    return json;
  }
}
