package slimeknights.mantle.client.model.geometry;

import com.mojang.datafixers.util.Either;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.resources.model.Material;

import javax.annotation.Nullable;
import java.util.Map;

/** Properties of a model needed to bake its geometry. Properties not in the JSON come from the parents. */
public interface GeometryContext {
  /** Gets the name of the model for errors */
  String getModelName();

  /** Checks if the model has a texture with the name, following the references */
  boolean hasMaterial(String name);

  /** Gets the texture with the name, following the references. The missing texture if there is none. */
  Material getMaterial(String name);

  /** Checks if items show with depth in screens */
  boolean isGui3d();

  /** Checks if items in screens have the light of a block, false for flat items */
  boolean useBlockLight();

  boolean useAmbientOcclusion();

  ItemTransforms getTransforms();

  /** Gets the render type from the key {@code render_type}, null to use that of the block or item */
  @Nullable
  ModelRenderType getRenderType();

  /** Gets the textures declared by the model and each of its parents, from the closest to the furthest */
  Iterable<Map<String,Either<Material,String>>> getTextureMaps();
}
