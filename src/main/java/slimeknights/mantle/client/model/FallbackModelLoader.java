package slimeknights.mantle.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import slimeknights.mantle.client.model.geometry.GeometryContext;
import slimeknights.mantle.client.model.geometry.GeometryLoader;
import slimeknights.mantle.client.model.geometry.UnbakedGeometry;

import java.util.function.Function;

/**
 * Loads the first model from a list of models that has a loaded mod ID, ideal for optional CTM model support
 */
public enum FallbackModelLoader implements GeometryLoader<FallbackModelLoader.BlockModelWrapper> {
  INSTANCE;

  @Override
  public BlockModelWrapper read(JsonObject data, JsonDeserializationContext context) {
    JsonArray models = GsonHelper.getAsJsonArray(data, "models");
    if (models.size() < 2) {
      throw new JsonSyntaxException("Fallback model must contain at least 2 models");
    }

    // try loading each model
    for (int i = 0; i < models.size(); i++) {
      String debugName = "models[" + i + "]";
      JsonObject entry = GsonHelper.convertToJsonObject(models.get(i), debugName);

      // first, determine required mod ID
      String modId = null;
      if (entry.has("fallback_mod_id")) {
        modId = GsonHelper.getAsString(entry, "fallback_mod_id");
      } else if (entry.has("loader")) {
        ResourceLocation loader = ResourceLocation.parse(GsonHelper.getAsString(entry, "loader"));
        modId = loader.getNamespace();
      }

      // if the mod is loaded, try loading the given model
      if (modId == null || FabricLoader.getInstance().isModLoaded(modId)) {
        try {
          // use a model wrapper to ensure the child model gets the proper context
          // this means its not possible to extend the fallback model, but that is not normally possible with loaders
          return new BlockModelWrapper(context.deserialize(entry, BlockModel.class));
        } catch (JsonSyntaxException e) {
          // wrap exceptions to make it more clear what failed
          throw new JsonSyntaxException("Failed to parse fallback model " + debugName, e);
        }
      }
    }

    // no model was successful
    throw new JsonSyntaxException("Failed to load fallback model, all " + models.size() + " variants had a failed condition");
  }

  /**
   * Wrapper around a single block model, redirects all standard calls to vanilla logic.
   * Final baked model will still be the original instance, which is what is important.
   */
  public record BlockModelWrapper(BlockModel model) implements UnbakedGeometry {
    @Override
    public BakedModel bake(GeometryContext owner, ModelBaker baker, Function<Material,TextureAtlasSprite> spriteGetter, ModelState modelTransform, ItemOverrides overrides) {
      //? if >=1.21.4 {
      /*return slimeknights.mantle.client.model.geometry.ModelBaking.bake(model, baker, modelTransform);
      *///?} else if >=1.21.2 {
      /*return model.bake(baker, spriteGetter, modelTransform);
      *///?} else if >=1.21 {
      return model.bake(baker, model, spriteGetter, modelTransform, true);
      //?} else {
      /*return model.bake(baker, model, spriteGetter, modelTransform, slimeknights.mantle.client.model.util.SimpleBlockModel.BAKE_LOCATION, true);
      *///?}
    }

    @Override
    public void resolveParents(Function<ResourceLocation,UnbakedModel> modelGetter, GeometryContext context) {
      //? if >=1.21.5 {
      /*slimeknights.mantle.client.model.geometry.ModelBaking.resolveInline(model, modelGetter);
      *///?} else {
      /*? if <1.19.3 {*//*model.getMaterials(modelGetter, new java.util.HashSet<>())*//*?} else {*/model.resolveParents(modelGetter)/*?}*/;
      //?}
    }
  }
}
