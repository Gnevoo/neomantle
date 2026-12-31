package slimeknights.mantle.client.model.geometry;

//? if >=1.21.5 {
/*import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.QuadCollection;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.client.model.baked.BakedModel;
import slimeknights.mantle.client.model.baked.RenderTypeModel;
import slimeknights.mantle.client.model.item.BakedOverrides;
import slimeknights.mantle.client.model.item.ItemOverride;
import slimeknights.mantle.client.model.util.BakedModelBuilder;

import javax.annotation.Nullable;
import java.util.List;

/^* Bakes the models with a {@link ModelExtension} ^/
public final class ModelBaking {
  private ModelBaking() {}

  /^* Resolves a model ID to its {@link ResolvedModel} during model discovery. ^/
  @FunctionalInterface
  public interface Resolver {
    ResolvedModel resolve(ResourceLocation id);
  }

  /^* Lightweight {@link ResolvedModel} wrapper for inline child {@link BlockModel}s (such as composite or fallback children). ^/
  public record InlineResolvedModel(BlockModel wrapped, @Nullable ResolvedModel parent, String debugName) implements ResolvedModel {}

  /^* Resolves dependencies of an inline child {@link BlockModel}. ^/
  public static void resolveInline(BlockModel model, Resolver resolver) {
    ResolvedModel parent = model.parent() == null ? null : resolver.resolve(model.parent());
    ResolvedModel resolved = new InlineResolvedModel(model, parent, "inline");
    for (ItemOverride override : ModelExtension.get(model).overrides()) {
      resolver.resolve(override.model());
    }
    UnbakedGeometry geometry = ModelExtension.find(resolved, ModelExtension::geometry);
    if (geometry != null) {
      geometry.resolveParents(resolver, new BlockModelContext(resolved));
    }
  }

  /^* Checks whether the model or any of its parents declares a Mantle {@link ModelExtension}. ^/
  public static boolean hasExtension(ResolvedModel model) {
    if (!ModelExtension.get(model.wrapped()).overrides().isEmpty()) {
      return true;
    }
    return ModelExtension.find(model, ext -> ext.geometry() != null || ext.rootTransform() != null || ext.renderType() != null ? Boolean.TRUE : null) != null;
  }

  /^* Bakes an inline child {@link BlockModel}. ^/
  public static BakedModel bake(BlockModel model, ModelBaker baker, ModelState state) {
    ResolvedModel parent = model.parent() == null ? null : baker.getModel(model.parent());
    return bake(new InlineResolvedModel(model, parent, "inline"), baker, state);
  }

  /^* Bakes a resolved model with its {@link ModelExtension}. ^/
  public static BakedModel bake(ResolvedModel model, ModelBaker baker, ModelState state) {
    RootTransform transform = ModelExtension.find(model, ModelExtension::rootTransform);
    if (transform != null) {
      state = transform.apply(state);
    }
    List<ItemOverride> overrides = ModelExtension.get(model.wrapped()).overrides();
    BakedOverrides baked = overrides.isEmpty() ? BakedOverrides.EMPTY : new BakedOverrides(baker, overrides);
    UnbakedGeometry geometry = ModelExtension.find(model, ModelExtension::geometry);
    if (geometry != null) {
      return geometry.bake(new BlockModelContext(model), baker, mat -> /^? if >=26.1 {^//^baker.materials().get(new net.minecraft.client.resources.model.sprite.Material(mat.texture()), model).sprite()^//^?} elif >=1.21.11 {^//^baker.sprites().get(slimeknights.mantle.client.AtlasCompat.anyAtlas(mat), model)^//^?} else {^/baker.sprites().get(mat, model)/^?}^/, state, baked);
    }
    TextureSlots slots = model.getTopTextureSlots();
    QuadCollection quads = model.bakeTopGeometry(slots, baker, state);
    TextureAtlasSprite particle = model./^? if >=26.1 {^//^resolveParticleMaterial(slots, baker).sprite()^//^?} else {^/resolveParticleSprite(slots, baker)/^?}^/;
    BakedModel vanilla = new BakedModelBuilder.SimpleModel(quads, model.getTopAmbientOcclusion(), model.getTopGuiLight().lightLikeBlock(), true, particle, model.getTopTransforms(), BakedOverrides.EMPTY);
    return BakedModelBuilder.wrap(RenderTypeModel.wrap(vanilla, ModelExtension.find(model, ModelExtension::renderType)), baked);
  }
}
*///?} elif >=1.21.4 {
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
