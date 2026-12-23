package slimeknights.mantle.client.model.geometry;

import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

/** Geometry of a model before baking. The same instance bakes all models that inherit it, each with its own context. */
public interface UnbakedGeometry {
  /** Finds any other models needed, called before baking */
  default void resolveParents(Function<ResourceLocation,UnbakedModel> modelGetter, GeometryContext context) {}

  /**
   * Bakes the geometry
   * @param context       Properties of the model using the geometry
   * @param baker         Bakes other models
   * @param spriteGetter  Gets the sprites
   * @param transform     Rotation of the model
   * @param overrides     Overrides of the model
   */
  BakedModel bake(GeometryContext context, ModelBaker baker, Function<Material,TextureAtlasSprite> spriteGetter, ModelState transform, ItemOverrides overrides);
}
