package slimeknights.mantle.client.model.geometry;

import com.google.common.collect.AbstractIterator;
import com.mojang.datafixers.util.Either;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.resources.model.Material;

import javax.annotation.Nullable;
import java.util.Map;

/** Context that takes the properties from a JSON model */
public record BlockModelContext(BlockModel model) implements GeometryContext {
  @Override
  public String getModelName() {
    return model.name;
  }

  @Override
  public boolean hasMaterial(String name) {
    return model.hasTexture(name);
  }

  @Override
  public Material getMaterial(String name) {
    return model.getMaterial(name);
  }

  @Override
  public boolean isGui3d() {
    return true;
  }

  @Override
  public boolean useBlockLight() {
    return model.getGuiLight().lightLikeBlock();
  }

  @Override
  public boolean useAmbientOcclusion() {
    return model.hasAmbientOcclusion();
  }

  @Override
  public ItemTransforms getTransforms() {
    return model.getTransforms();
  }

  @Nullable
  @Override
  public ModelRenderType getRenderType() {
    return ModelExtension.find(model, ModelExtension::renderType);
  }

  @Override
  public Iterable<Map<String,Either<Material,String>>> getTextureMaps() {
    return () -> new AbstractIterator<>() {
      @Nullable
      private BlockModel current = model;

      @Override
      protected Map<String,Either<Material,String>> computeNext() {
        if (current == null) {
          return endOfData();
        }
        Map<String,Either<Material,String>> textures = current.textureMap;
        current = current.parent;
        return textures;
      }
    };
  }
}
