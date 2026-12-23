package slimeknights.mantle.client.model.util;

import com.mojang.datafixers.util.Either;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.resources.model.Material;
import slimeknights.mantle.client.model.geometry.GeometryContext;
import slimeknights.mantle.client.model.geometry.ModelRenderType;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * Wrapper around a {@link GeometryContext} instance to allow easier extending, mostly for dynamic textures
 */
@SuppressWarnings("WeakerAccess")
public class GeometryContextWrapper implements GeometryContext {
  private final GeometryContext base;

  /**
   * Creates a new configuration wrapper
   * @param base  Base model configuration
   */
  public GeometryContextWrapper(GeometryContext base) {
    this.base = base;
  }

  @Override
  public String getModelName() {
    return base.getModelName();
  }

  @Override
  public boolean hasMaterial(String name) {
    return base.hasMaterial(name);
  }

  @Override
  public Material getMaterial(String name) {
    return base.getMaterial(name);
  }

  @Override
  public boolean isGui3d() {
    return base.isGui3d();
  }

  @Override
  public boolean useBlockLight() {
    return base.useBlockLight();
  }

  @Override
  public boolean useAmbientOcclusion() {
    return base.useAmbientOcclusion();
  }

  @Override
  public ItemTransforms getTransforms() {
    return base.getTransforms();
  }

  @Nullable
  @Override
  public ModelRenderType getRenderType() {
    return base.getRenderType();
  }

  @Override
  public Iterable<Map<String,Either<Material,String>>> getTextureMaps() {
    return base.getTextureMaps();
  }
}
