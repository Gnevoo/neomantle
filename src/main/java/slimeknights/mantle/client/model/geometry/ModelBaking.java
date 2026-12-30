package slimeknights.mantle.client.model.geometry;

//? if >=1.21.4 {
/*import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import slimeknights.mantle.client.model.baked.RenderTypeModel;
import slimeknights.mantle.client.model.item.BakedOverrides;
import slimeknights.mantle.client.model.item.ItemOverride;
import slimeknights.mantle.client.model.util.BakedModelBuilder;

import java.util.List;
import java.util.function.Function;

/^* Bakes the models with a {@link ModelExtension} ^/
public final class ModelBaking {
  private ModelBaking() {}

  /^* Bakes a model that is part of another ^/
  public static BakedModel bake(UnbakedModel model, ModelBaker baker, ModelState state) {
    return bake(model, baker, state, newState -> UnbakedModel.bakeWithTopModelValues(model, baker, newState));
  }

  /^*
   * Bakes a model
   * @param vanilla  Bakes the model as vanilla does, for those without our geometry
   ^/
  public static BakedModel bake(UnbakedModel model, ModelBaker baker, ModelState state, Function<ModelState,BakedModel> vanilla) {
    RootTransform transform = ModelExtension.find(model, ModelExtension::rootTransform);
    if (transform != null) {
      state = transform.apply(state);
    }
    List<ItemOverride> overrides = ModelExtension.get(model).overrides();
    BakedOverrides baked = overrides.isEmpty() ? BakedOverrides.EMPTY : new BakedOverrides(baker, overrides);
    UnbakedGeometry geometry = ModelExtension.find(model, ModelExtension::geometry);
    if (geometry != null) {
      return geometry.bake(new BlockModelContext(model, baker.rootName()), baker, baker.sprites()::get, state, baked);
    }
    return BakedModelBuilder.wrap(RenderTypeModel.wrap(vanilla.apply(state), ModelExtension.find(model, ModelExtension::renderType)), baked);
  }
}
*///?}
