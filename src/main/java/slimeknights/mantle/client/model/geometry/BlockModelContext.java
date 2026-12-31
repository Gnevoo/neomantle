package slimeknights.mantle.client.model.geometry;

import com.google.common.collect.AbstractIterator;
import com.mojang.datafixers.util.Either;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.resources.model.Material;

import javax.annotation.Nullable;
import java.util.Map;
//? if >=1.21.5 {
/*import lombok.RequiredArgsConstructor;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ResolvedModel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
*///?} elif >=1.21.4 {
/*import lombok.RequiredArgsConstructor;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.UnbakedModel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
*///?}

//? if >=1.21.5 {
/*/^* Context that takes the properties from a resolved JSON model ^/
@RequiredArgsConstructor
public class BlockModelContext implements GeometryContext {
  private final ResolvedModel model;
  /^* Textures of the model and its parents, null until needed ^/
  @Nullable
  private TextureSlots textures;

  private TextureSlots textures() {
    if (textures == null) {
      textures = model.getTopTextureSlots();
    }
    return textures;
  }

  @Override
  public String getModelName() {
    return model.debugName();
  }

  @Override
  public boolean hasMaterial(String name) {
    return textures().getMaterial(name) != null;
  }

  @Override
  public Material getMaterial(String name) {
    //? if >=26.1 {
    /^net.minecraft.client.resources.model.sprite.Material found = textures().getMaterial(name);
    Material material = found == null ? null : new Material(TextureAtlas.LOCATION_BLOCKS, found.sprite());
    ^///?} else
    Material material = textures().getMaterial(name);
    return material == null ? new Material(TextureAtlas.LOCATION_BLOCKS, MissingTextureAtlasSprite.getLocation()) : material;
  }

  @Override
  public boolean isGui3d() {
    return true;
  }

  @Override
  public boolean useBlockLight() {
    return model.getTopGuiLight().lightLikeBlock();
  }

  @Override
  public boolean useAmbientOcclusion() {
    return model.getTopAmbientOcclusion();
  }

  @Override
  public ItemTransforms getTransforms() {
    return model.getTopTransforms();
  }

  @Nullable
  @Override
  public ModelRenderType getRenderType() {
    return ModelExtension.find(model, ModelExtension::renderType);
  }

  @Override
  public Iterable<Map<String,Either<Material,String>>> getTextureMaps() {
    return getTextureMaps(model);
  }

  /^* Gets the textures declared by the model and each of its parents, from the closest to the furthest ^/
  public static Iterable<Map<String,Either<Material,String>>> getTextureMaps(@Nullable ResolvedModel model) {
    List<Map<String,Either<Material,String>>> list = new ArrayList<>();
    for (ResolvedModel current = model; current != null; current = current.parent()) {
      list.add(getTextures(current.wrapped().textureSlots()));
    }
    return list;
  }

  /^* Converts the textures from the format of vanilla ^/
  public static Map<String,Either<Material,String>> getTextures(TextureSlots.Data data) {
    Map<String,Either<Material,String>> map = new HashMap<>();
    data.values().forEach((key, contents) -> {
      if (contents instanceof TextureSlots.Value value) {
        map.put(key, Either.left(/^? if >=26.1 {^//^new Material(TextureAtlas.LOCATION_BLOCKS, value.material().sprite())^//^?} else {^/value.material()/^?}^/));
      } else if (contents instanceof TextureSlots.Reference reference) {
        map.put(key, Either.right(reference.target()));
      }
    });
    return map;
  }
}
*///?} elif >=1.21.4 {
/*/^* Context that takes the properties from a JSON model ^/
@RequiredArgsConstructor
public class BlockModelContext implements GeometryContext {
  private final UnbakedModel model;
  private final ModelDebugName name;
  /^* Textures of the model and its parents, null until needed as the parents may not be known ^/
  @Nullable
  private TextureSlots textures;

  private TextureSlots textures() {
    if (textures == null) {
      textures = UnbakedModel.getTopTextureSlots(model, name);
    }
    return textures;
  }

  @Override
  public String getModelName() {
    return name.get();
  }

  @Override
  public boolean hasMaterial(String name) {
    return textures().getMaterial(name) != null;
  }

  @Override
  public Material getMaterial(String name) {
    Material material = textures().getMaterial(name);
    return material == null ? new Material(TextureAtlas.LOCATION_BLOCKS, MissingTextureAtlasSprite.getLocation()) : material;
  }

  @Override
  public boolean isGui3d() {
    return true;
  }

  @Override
  public boolean useBlockLight() {
    return UnbakedModel.getTopGuiLight(model).lightLikeBlock();
  }

  @Override
  public boolean useAmbientOcclusion() {
    return UnbakedModel.getTopAmbientOcclusion(model);
  }

  @Override
  public ItemTransforms getTransforms() {
    return UnbakedModel.getTopTransforms(model);
  }

  @Nullable
  @Override
  public ModelRenderType getRenderType() {
    return ModelExtension.find(model, ModelExtension::renderType);
  }

  @Override
  public Iterable<Map<String,Either<Material,String>>> getTextureMaps() {
    return getTextureMaps(model);
  }

  /^* Gets the textures declared by the model and each of its parents, from the closest to the furthest ^/
  public static Iterable<Map<String,Either<Material,String>>> getTextureMaps(@Nullable UnbakedModel model) {
    List<Map<String,Either<Material,String>>> list = new ArrayList<>();
    for (UnbakedModel current = model; current != null; current = current.getParent()) {
      list.add(getTextures(current.getTextureSlots()));
    }
    return list;
  }

  /^* Converts the textures from the format of vanilla ^/
  public static Map<String,Either<Material,String>> getTextures(TextureSlots.Data data) {
    Map<String,Either<Material,String>> map = new HashMap<>();
    data.values().forEach((key, contents) -> {
      if (contents instanceof TextureSlots.Value value) {
        map.put(key, Either.left(value.material()));
      } else if (contents instanceof TextureSlots.Reference reference) {
        map.put(key, Either.right(reference.target()));
      }
    });
    return map;
  }
}
*///?} else {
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
//?}
