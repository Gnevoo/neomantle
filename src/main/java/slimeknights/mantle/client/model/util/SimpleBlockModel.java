package slimeknights.mantle.client.model.util;

import com.google.common.collect.AbstractIterator;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.datafixers.util.Either;
import lombok.Getter;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.SimpleBakedModel;
//? if <1.21.5
import net.minecraft.client.resources.model.SimpleBakedModel.Builder;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.InventoryMenu;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.client.model.baked.RenderTypeModel;
import slimeknights.mantle.client.model.geometry.GeometryContext;
import slimeknights.mantle.client.model.geometry.GeometryLoader;
import slimeknights.mantle.client.model.geometry.UnbakedGeometry;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Simpler version of {@link BlockModel} for use in an {@link UnbakedGeometry}, as the owner handles most block model properties
 */
@SuppressWarnings("WeakerAccess")
public class SimpleBlockModel implements UnbakedGeometry {
  //? if <1.21 {
  /*/^* Location given to vanilla when baking, only used for its log messages ^/
  public static final ResourceLocation BAKE_LOCATION = Mantle.getResource("dynamic");

  *///?}
  /** Model loader for vanilla block model, mainly intended for use in fallback registration */
  public static final GeometryLoader<SimpleBlockModel> LOADER = SimpleBlockModel::deserialize;

  /** Parent model location, used to fetch parts and for textures if the owner does not provide them */
  @Getter
  @Nullable
  private ResourceLocation parentLocation;
  /** Model parts for baked model, if empty uses parent parts */
  private final List<BlockElement> parts;
  /** Fallback textures in case the owner does not provide texture maps */
  @Getter
  private final Map<String,Either<Material,String>> textures;
  @Getter
  private /*? if >=1.21.5 {*//*net.minecraft.client.resources.model.ResolvedModel*//*?} elif >=1.21.4 {*//*UnbakedModel*//*?} else {*/BlockModel/*?}*/ parent;

  /**
   * Creates a new simple block model
   * @param parentLocation  Location of the parent model, if unset has no parent
   * @param textures        List of textures for iteration, in case the owner does not provide texture maps
   * @param parts           List of parts in the model
   */
  public SimpleBlockModel(@Nullable ResourceLocation parentLocation, Map<String,Either<Material,String>> textures, List<BlockElement> parts) {
    this.parts = parts;
    this.textures = textures;
    this.parentLocation = parentLocation;
  }

  public SimpleBlockModel(SimpleBlockModel base) {
    this.parts = base.parts;
    this.textures = base.textures;
    this.parentLocation = base.parentLocation;
    this.parent = base.parent;
  }


  /* Properties */

  /**
   * Gets the elements in this simple block model
   * @return  Elements in the model
   */
  public List<BlockElement> getElements() {
    //? if >=1.21.5 {
    /*if (parts.isEmpty()) {
      for (net.minecraft.client.resources.model.ResolvedModel current = parent; current != null; current = current.parent()) {
        if (current.wrapped().geometry() instanceof net.minecraft.client.renderer.block.model.SimpleUnbakedGeometry geo && !geo.elements().isEmpty()) {
          return geo.elements();
        }
      }
    }
    return parts;
    *///?} elif >=1.21.4 {
    /*if (parts.isEmpty()) {
      for (UnbakedModel current = parent; current != null; current = current.getParent()) {
        if (current instanceof BlockModel model && !model.getElements().isEmpty()) {
          return model.getElements();
        }
      }
    }
    return parts;
    *///?} else {
    return parts.isEmpty() && parent != null ? parent.getElements() : parts;
    //?}
  }

  /**
   * Gets the texture maps of this model and its parents, from closest to furthest
   * @return  Iterable of texture maps
   */
  public Iterable<Map<String,Either<Material,String>>> getTextureMaps() {
    //? if >=1.21.4 {
    /*var parents = slimeknights.mantle.client.model.geometry.BlockModelContext.getTextureMaps(parent);
    return textures.isEmpty() ? parents : com.google.common.collect.Iterables.concat(List.of(textures), parents);
    *///?} else {
    return () -> new AbstractIterator<>() {
      private boolean returnedOwn = false;
      @Nullable
      private BlockModel current = parent;

      @Override
      protected Map<String,Either<Material,String>> computeNext() {
        if (!returnedOwn) {
          returnedOwn = true;
          if (!textures.isEmpty()) {
            return textures;
          }
        }
        if (current == null) {
          return endOfData();
        }
        Map<String,Either<Material,String>> map = current.textureMap;
        current = current.parent;
        return map;
      }
    };
    //?}
  }

  /* Textures */

  @Override
  public void resolveParents(Function<ResourceLocation,UnbakedModel> modelGetter, GeometryContext owner) {
    // no work if no parent or the parent is fetched already
    if (parent != null || parentLocation == null) {
      return;
    }

    //? if >=1.21.4 {
    /*parent = modelGetter.resolve(parentLocation);
    *///?} elif >=1.21.2 {
    /*// the resolver also finds the parents of the parent, and warns about loops
    if (!(modelGetter.resolve(parentLocation) instanceof BlockModel blockModel)) {
      throw new IllegalStateException("BlockModel parent has to be a block model.");
    }
    parent = blockModel;
    *///?} else {
    // iterate through model parents
    Set<UnbakedModel> chain = Sets.newLinkedHashSet();

    // load the first model directly
    parent = getParent(modelGetter, chain, parentLocation, owner.getModelName());
    // null means no model, so set missing
    if (parent == null) {
      parent = getMissing(modelGetter);
      parentLocation = ModelBakery.MISSING_MODEL_LOCATION;
    }

    // loop through each parent, adding in parents
    for (BlockModel link = parent; link.parentLocation != null && link.parent == null; link = link.parent) {
      chain.add(link);

      // fetch model parent
      link.parent = getParent(modelGetter, chain, link.parentLocation, link.name);

      // null means no model, so set missing
      if (link.parent == null) {
        link.parent = getMissing(modelGetter);
        link.parentLocation = ModelBakery.MISSING_MODEL_LOCATION;
      }
    }
    //?}
  }

  //? if <1.21.2 {
  /**
   * Gets the parent for a model
   * @param modelGetter  Model getter function
   * @param chain        Chain of models that are in progress
   * @param location     Location to fetch
   * @param name         Name of the model being fetched
   * @return  Block model instance, null if there was an error
   */
  @Nullable
  private static BlockModel getParent(Function<ResourceLocation,UnbakedModel> modelGetter, Set<UnbakedModel> chain, ResourceLocation location, String name) {
    // model must exist
    UnbakedModel unbaked = modelGetter.apply(location);
    if (unbaked == null) {
      Mantle.logger.warn("No parent '{}' while loading model '{}'", location, name);
      return null;
    }
    // no loops in chain
    if (chain.contains(unbaked)) {
      Mantle.logger.warn("Found 'parent' loop while loading model '{}' in chain: {} -> {}", name, chain.stream().map(Object::toString).collect(Collectors.joining(" -> ")), location);
      return null;
    }
    // model must be block model
    if (!(unbaked instanceof BlockModel blockModel)) {
      throw new IllegalStateException("BlockModel parent has to be a block model.");
    }
    return blockModel;
  }

  /**
   * Gets the missing model, ensuring its the right type
   * @param modelGetter  Model getter function
   * @return  Missing model as a {@link BlockModel}
   */
  @Nonnull
  private static BlockModel getMissing(Function<ResourceLocation,UnbakedModel> modelGetter) {
    UnbakedModel model = modelGetter.apply(ModelBakery.MISSING_MODEL_LOCATION);
    if (!(model instanceof BlockModel blockModel)) {
      throw new IllegalStateException("Failed to load missing model");
    }
    return blockModel;
  }
  //?}

  /* Baking */

  /** Creates a new builder instance from the given context */
  public static SimpleBakedModel.Builder bakedBuilder(GeometryContext owner, ItemOverrides overrides) {
    return new SimpleBakedModel.Builder(owner.useAmbientOcclusion(), owner.useBlockLight(), owner.isGui3d(), owner.getTransforms(), overrides);
  }

  //? if >=1.21.5 {
  /*/^* Bakes a single face of a block element. ^/
  public static BakedQuad bakeFace(BlockElement part, BlockElementFace face, TextureAtlasSprite sprite, Direction direction, ModelState state) {
    //? if >=26.1 {
    /^return net.minecraft.client.renderer.block.model.FaceBakery.bakeQuad(QuadTransforms.FACE_BAKER, part.from(), part.to(), face, new net.minecraft.client.resources.model.sprite.Material.Baked(sprite, false), direction, state, part.rotation(), /^¹? if >=26.3 {¹^//^¹part.shadeDirectionOverride()¹^//^¹?} else {¹^/part.shade()/^¹?}¹^/, part.lightEmission());
    ^///?} elif >=1.21.11 {
    /^return net.minecraft.client.renderer.block.model.FaceBakery.bakeQuad(vector -> vector, part.from(), part.to(), face, sprite, direction, state, part.rotation(), part.shade(), part.lightEmission());
    ^///?} else
    return net.minecraft.client.renderer.block.model.FaceBakery.bakeQuad(part.from(), part.to(), face, sprite, direction, state, part.rotation(), part.shade(), part.lightEmission());
  }
  *///?}

  /**
   * Bakes a single part of the model into the builder
   * @param builder       Baked model builder
   * @param owner         Model owner
   * @param part          Part to bake
   * @param spriteGetter  Sprite getter
   * @param transform     Model transforms
   */
  public static void bakePart(SimpleBakedModel.Builder builder, GeometryContext owner, BlockElement part, Function<Material,TextureAtlasSprite> spriteGetter, ModelState transform) {
    for (Entry<Direction,BlockElementFace> entry : part.faces.entrySet()) {
      BlockElementFace face = entry.getValue();
      // ensure the name is not prefixed (it always is)
      String texture = face.texture();
      if (texture.charAt(0) == '#') {
        texture = texture.substring(1);
      }
      // bake the face
      TextureAtlasSprite sprite = spriteGetter.apply(owner.getMaterial(texture));
      //? if >=1.21 {
      BakedQuad bakedQuad = BlockModel.bakeFace(part, face, sprite, entry.getKey(), transform);
      //?} else {
      /*BakedQuad bakedQuad = BlockModel.bakeFace(part, face, sprite, entry.getKey(), transform, BAKE_LOCATION);
      *///?}
      // apply cull face
      //noinspection ConstantConditions  cullForDirection is nullable
      if (face.cullForDirection() == null) {
        builder.addUnculledFace(bakedQuad);
      } else {
        builder.addCulledFace(Direction.rotate(transform.getRotation().getMatrix(), face.cullForDirection()), bakedQuad);
      }
    }
  }

  /**
   * Bakes a list of block part elements into a model
   * @param owner         Model configuration
   * @param elements      Model elements
   * @param spriteGetter  Sprite getter instance
   * @param transform     Model transform
   * @param overrides     Model overrides
   * @return  Baked model
   */
  public static BakedModel bakeModel(GeometryContext owner, List<BlockElement> elements, Function<Material,TextureAtlasSprite> spriteGetter, ModelState transform, ItemOverrides overrides) {
    // iterate parts, adding to the builder
    TextureAtlasSprite particle = spriteGetter.apply(owner.getMaterial("particle"));
    SimpleBakedModel.Builder builder = bakedBuilder(owner, overrides).particle(particle);
    for (BlockElement part : elements) {
      bakePart(builder, owner, part, spriteGetter, transform);
    }
    return RenderTypeModel.wrap(builder.build(), owner.getRenderType());
  }

  @Override
  public BakedModel bake(GeometryContext owner, ModelBaker baker, Function<Material,TextureAtlasSprite> spriteGetter, ModelState transform, ItemOverrides overrides) {
    return bakeModel(owner, this.getElements(), spriteGetter, transform, overrides);
  }

  /**
   * Same as {@link #bakeDynamic(GeometryContext, ModelState)} but allows swapping the element list. Makes colored block model easier to work with.
   * @param owner      Model configuration
   * @param elements   Elements to bake
   * @param transform  Transform to apply
   * @return  Baked model
   */
  public BakedModel bakeWithElements(GeometryContext owner, List<BlockElement> elements, ModelState transform) {
    return bakeModel(owner, elements, Material::sprite, transform, ItemOverrides.EMPTY);
  }

  /**
   * Same as {@link #bake(GeometryContext, ModelBaker, Function, ModelState, ItemOverrides)}, but passes in sensible defaults for values unneeded in dynamic models
   * @param owner      Model configuration
   * @param transform  Transform to apply
   * @return  Baked model
   */
  public BakedModel bakeDynamic(GeometryContext owner, ModelState transform) {
    return bakeWithElements(owner, this.getElements(), transform);
  }


  /* Deserializing */

  /**
   * Deserializes a SimpleBlockModel from JSON
   * @param json     Json element containing the model
   * @param context  Json Context
   * @return  Deserialized model
   */
  public static SimpleBlockModel deserialize(JsonObject json, JsonDeserializationContext context) {
    // parent, null if missing
    String parentName = GsonHelper.getAsString(json, "parent", "");
    ResourceLocation parent = parentName.isEmpty() ? null : ResourceLocation.parse(parentName);

    // textures, empty map if missing
    Map<String,Either<Material,String>> textureMap;
    if (json.has("textures")) {
      JsonObject textures = GsonHelper.getAsJsonObject(json, "textures");
      //? if >=1.21.4 {
      /*textureMap = Map.copyOf(slimeknights.mantle.client.model.geometry.BlockModelContext.getTextures(net.minecraft.client.renderer.block.model.TextureSlots.parseTextureMap(textures/^? if <1.21.11 {^/, InventoryMenu.BLOCK_ATLAS/^?}^/)));
      *///?} else {
      ResourceLocation atlas = InventoryMenu.BLOCK_ATLAS;
      Map<String,Either<Material,String>> builder = new HashMap<>(textures.size());
      for (Entry<String,JsonElement> entry : textures.entrySet()) {
        builder.put(entry.getKey(), BlockModel.Deserializer.parseTextureLocationOrReference(atlas, entry.getValue().getAsString()));
      }
      textureMap = Map.copyOf(builder);
      //?}
    } else {
      textureMap = Map.of();
    }

    // elements, empty list if missing
    List<BlockElement> parts;
    if (json.has("elements")) {
      parts = getModelElements(context, GsonHelper.getAsJsonArray(json, "elements"), "elements");
    } else {
      parts = List.of();
    }
    return new SimpleBlockModel(parent, textureMap, parts);
  }

  /**
   * Gets a list of models from a JSON array
   * @param context  Json Context
   * @param element  Json array
   * @return  Model list
   */
  public static List<BlockElement> getModelElements(JsonDeserializationContext context, JsonElement element, String name) {
    // if just one element, array is optional
    if (element.isJsonObject()) {
      // cast ensures we call List.of(BlockElement) instead of List.of(BlockElement[]) as the type is vague
      return List.of((BlockElement)context.deserialize(element.getAsJsonObject(), BlockElement.class));
    }
    // if an array, get array of elements
    if (element.isJsonArray()) {
      JsonArray array = element.getAsJsonArray();
      List<BlockElement> builder = new ArrayList<>(array.size());
      for (JsonElement json : array) {
        builder.add(context.deserialize(json, BlockElement.class));
      }
      return List.copyOf(builder);
    }

    throw new JsonSyntaxException("Missing " + name + ", expected to find a JsonArray or JsonObject");
  }
}
