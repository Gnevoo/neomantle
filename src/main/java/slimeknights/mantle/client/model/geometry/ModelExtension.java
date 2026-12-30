package slimeknights.mantle.client.model.geometry;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

import javax.annotation.Nullable;
import java.util.function.Function;

/**
 * Keys of a model JSON that vanilla does not have
 * @param geometry       Geometry from the key {@code loader}
 * @param rootTransform  Transformation from the key {@code transform}
 * @param renderType     Render type from the key {@code render_type}
 */
public record ModelExtension(@Nullable UnbakedGeometry geometry, @Nullable RootTransform rootTransform, @Nullable ModelRenderType renderType/*? if >=1.21.4 {*//*, java.util.List<slimeknights.mantle.client.model.item.ItemOverride> overrides*//*?}*/) {
  public static final ModelExtension EMPTY = new ModelExtension(null, null, null/*? if >=1.21.4 {*//*, java.util.List.of()*//*?}*/);

  /** Added to {@link BlockModel} with a mixin */
  public interface Holder {
    ModelExtension mantle$getExtension();

    void mantle$setExtension(ModelExtension extension);
  }

  /** Gets the extension of the model without its parents */
  public static ModelExtension get(/*? if >=1.21.4 {*//*net.minecraft.client.resources.model.UnbakedModel*//*?} else {*/BlockModel/*?}*/ model) {
    return /*? if >=1.21.4 {*//*!(model instanceof Holder) ? EMPTY : *//*?}*/((Holder)model).mantle$getExtension();
  }

  /** Gets a property from the model or the closest parent that has it */
  //? if >=1.21.5 {
  /*@Nullable
  public static <T> T find(net.minecraft.client.resources.model.ResolvedModel model, Function<ModelExtension,T> property) {
    for (net.minecraft.client.resources.model.ResolvedModel current = model; current != null; current = current.parent()) {
      T value = property.apply(get(current.wrapped()));
      if (value != null) {
        return value;
      }
    }
    return null;
  }
  *///?} elif >=1.21.4 {
  /*@Nullable
  public static <T> T find(net.minecraft.client.resources.model.UnbakedModel model, Function<ModelExtension,T> property) {
    for (net.minecraft.client.resources.model.UnbakedModel current = model; current != null; current = current.getParent()) {
      T value = property.apply(get(current));
      if (value != null) {
        return value;
      }
    }
    return null;
  }
  *///?} else {
  @Nullable
  public static <T> T find(BlockModel model, Function<ModelExtension,T> property) {
    for (BlockModel current = model; current != null; current = current.parent) {
      T value = property.apply(get(current));
      if (value != null) {
        return value;
      }
    }
    return null;
  }
  //?}

  /** Reads the extension from the JSON of a model */
  public static ModelExtension read(JsonObject json, JsonDeserializationContext context) throws JsonParseException {
    UnbakedGeometry geometry = GeometryLoaders.read(json, context);
    RootTransform transform = json.has("transform") ? RootTransform.read(json.get("transform")) : null;
    ModelRenderType renderType = json.has("render_type") ? ModelRenderType.byId(ResourceLocation.parse(GsonHelper.getAsString(json, "render_type"))) : null;
    //? if >=1.21.4 {
    /*var overrides = slimeknights.mantle.client.model.item.ItemOverride.read(json);
    return geometry == null && transform == null && renderType == null && overrides.isEmpty() ? EMPTY : new ModelExtension(geometry, transform, renderType, overrides);
    *///?} else {
    return geometry == null && transform == null && renderType == null ? EMPTY : new ModelExtension(geometry, transform, renderType);
    //?}
  }
}
