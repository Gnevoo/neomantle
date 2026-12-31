package slimeknights.mantle.client.model;

import com.google.gson.JsonElement;
import com.google.gson.JsonSyntaxException;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import slimeknights.mantle.client.model.baked.LayeredModel;
import slimeknights.mantle.client.model.geometry.GeometryContext;
import slimeknights.mantle.client.model.geometry.GeometryLoader;
import slimeknights.mantle.client.model.geometry.UnbakedGeometry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Function;

/** Model that draws several models in order, each with its own textures and render type */
public record CompositeModel(List<BlockModel> children) implements UnbakedGeometry {
  /** Reads the models from the object {@code children}, the names just help to tell them apart */
  public static final GeometryLoader<CompositeModel> LOADER = (json, context) -> {
    List<BlockModel> children = new ArrayList<>();
    for (Entry<String,JsonElement> entry : GsonHelper.getAsJsonObject(json, "children").entrySet()) {
      children.add(context.deserialize(entry.getValue(), BlockModel.class));
    }
    if (children.isEmpty()) {
      throw new JsonSyntaxException("Composite model must contain at least 1 child");
    }
    return new CompositeModel(List.copyOf(children));
  };

  @Override
  public void resolveParents(Function<ResourceLocation,UnbakedModel> modelGetter, GeometryContext context) {
    //? if >=1.21.5 {
    /*children.forEach(child -> slimeknights.mantle.client.model.geometry.ModelBaking.resolveInline(child, modelGetter));
    *///?} else {
    children.forEach(child -> /*? if <1.19.3 {*//*child.getMaterials(modelGetter, new java.util.HashSet<>())*//*?} else {*/child.resolveParents(modelGetter)/*?}*/);
    //?}
  }

  @Override
  public BakedModel bake(GeometryContext context, ModelBaker baker, Function<Material,TextureAtlasSprite> spriteGetter, ModelState transform, ItemOverrides overrides) {
    BakedModel base = new SimpleBakedModel.Builder(context.useAmbientOcclusion(), context.useBlockLight(), context.isGui3d(), context.getTransforms(), overrides)
      .particle(spriteGetter.apply(context.getMaterial("particle")))
      .build();
    //? if >=1.21.4 {
    /*List<BakedModel> layers = children.stream().map(child -> slimeknights.mantle.client.model.geometry.ModelBaking.bake(child, baker, transform)).toList();
    *///?} else if >=1.21.2 {
    /*List<BakedModel> layers = children.stream().map(child -> child.bake(baker, spriteGetter, transform)).toList();
    *///?} else if >=1.21 {
    List<BakedModel> layers = children.stream().map(child -> child.bake(baker, child, spriteGetter, transform, context.isGui3d())).toList();
    //?} else {
    /*List<BakedModel> layers = children.stream().map(child -> child.bake(baker, child, spriteGetter, transform, slimeknights.mantle.client.model.util.SimpleBlockModel.BAKE_LOCATION, context.isGui3d())).toList();
    *///?}
    return new LayeredModel(base, layers);
  }
}
