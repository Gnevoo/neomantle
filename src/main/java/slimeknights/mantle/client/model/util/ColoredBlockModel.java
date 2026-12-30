package slimeknights.mantle.client.model.util;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import com.mojang.math.Transformation;
import lombok.Getter;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.SimpleBakedModel;
//? if <1.21.5
import net.minecraft.client.resources.model.SimpleBakedModel.Builder;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;
import slimeknights.mantle.client.model.baked.RenderTypeModel;
import slimeknights.mantle.client.model.geometry.GeometryContext;
import slimeknights.mantle.client.model.geometry.GeometryLoader;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.common.ColorLoadable;
import slimeknights.mantle.data.loadable.primitive.BooleanLoadable;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.util.LogicHelper;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;

/**
 * Block model for setting color, luminosity, and per element uv lock. Similar to {@link MantleItemLayerModel} but for blocks
 */
@SuppressWarnings("unused")  // API
public class ColoredBlockModel extends SimpleBlockModel {
  /** Model loader to allow doing basic coloring outside of other models */
  public static final GeometryLoader<SimpleBlockModel> LOADER = ColoredBlockModel::deserialize;

  /** Colors to use for each piece */
  @Getter
  private final List<ColorData> colorData;

  /**
   * Creates a new colored block model
   * @param parentLocation  Location of the parent model, if unset has no parent
   * @param textures        List of textures for iteration, in case the owner does not provide texture maps
   * @param parts           List of parts in the model
   * @param colorData       Additional information about colors in the model
   */
  public ColoredBlockModel(@Nullable ResourceLocation parentLocation, Map<String,Either<Material,String>> textures, List<BlockElement> parts, List<ColorData> colorData) {
    super(parentLocation, textures, parts);
    this.colorData = colorData;
  }

  public ColoredBlockModel(SimpleBlockModel base, List<ColorData> colorData) {
    super(base);
    this.colorData = colorData;
  }

  /**
   * Bakes a single part of the model into the builder
   * @param builder       Baked model builder
   * @param owner         Model owner
   * @param part          Part to bake
   * @param color         Color tint in AARRGGBB format, {@code -1} for no color
   * @param luminosity    Luminosity in 0..15, {@code <= 0} for none
   * @param spriteGetter  Sprite getter
   * @param transform     Model state with rotation and UV lock for the face
   */
  public static void bakePart(SimpleBakedModel.Builder builder, GeometryContext owner, BlockElement part, int color, int luminosity, Function<Material,TextureAtlasSprite> spriteGetter, ModelState transform) {
    for (Entry<Direction,BlockElementFace> entry : part.faces.entrySet()) {
      BlockElementFace face = entry.getValue();
      // ensure the name is not prefixed (it always is)
      String texture = face.texture();
      if (texture.charAt(0) == '#') {
        texture = texture.substring(1);
      }
      // bake the face with the extra colors
      TextureAtlasSprite sprite = spriteGetter.apply(owner.getMaterial(texture));
      BakedQuad quad = bakeFace(part, face, sprite, entry.getKey(), transform, color, luminosity);
      // apply cull face
      //noinspection ConstantConditions  cullForDirection is nullable
      if (face.cullForDirection() == null) {
        builder.addUnculledFace(quad);
      } else {
        builder.addCulledFace(Direction.rotate(transform.getRotation().getMatrix(), face.cullForDirection()), quad);
      }
    }
  }

  /**
   * Bakes a list of block part elements into a model
   * @param owner         Model configuration
   * @param elements      Model elements
   * @param colorData     Per-element color, luminosity, and UV lock overrides
   * @param spriteGetter  Sprite getter instance
   * @param transform     Model transform
   * @param overrides     Model overrides
   * @return  Baked model
   */
  public static BakedModel bakeModel(GeometryContext owner, List<BlockElement> elements, List<ColorData> colorData, Function<Material,TextureAtlasSprite> spriteGetter, ModelState transform, ItemOverrides overrides) {
    TextureAtlasSprite particle = spriteGetter.apply(owner.getMaterial("particle"));
    SimpleBakedModel.Builder builder = bakedBuilder(owner, overrides).particle(particle);
    int size = elements.size();
    Transformation transformation = transform.getRotation();
    //? if >=1.21.5 {
    /*for (int i = 0; i < size; i++) {
      BlockElement part = elements.get(i);
      ColorData colors = LogicHelper.getOrDefault(colorData, i, ColorData.DEFAULT);
      ModelState partState = colors.uvlock() == null ? transform : modelState(transformation, colors.uvlock());
      bakePart(builder, owner, part, colors.color(), colors.luminosity(), spriteGetter, partState);
    }
    *///?} else {
    boolean uvlock = transform.isUvLocked();
    for (int i = 0; i < size; i++) {
      BlockElement part = elements.get(i);
      ColorData colors = LogicHelper.getOrDefault(colorData, i, ColorData.DEFAULT);
      boolean partUvLock = colors.isUvLock(uvlock);
      ModelState partState = partUvLock == uvlock ? transform : modelState(transformation, partUvLock);
      bakePart(builder, owner, part, colors.color(), colors.luminosity(), spriteGetter, partState);
    }
    //?}
    return new RenderTypeModel(builder.build(), owner.getRenderType());
  }

  @Override
  public BakedModel bake(GeometryContext owner, ModelBaker baker, Function<Material,TextureAtlasSprite> spriteGetter, ModelState modelTransform, ItemOverrides overrides) {
    return bakeModel(owner, getElements(), colorData, spriteGetter, modelTransform, overrides);
  }

  @Override
  public BakedModel bakeWithElements(GeometryContext owner, List<BlockElement> elements, ModelState transform) {
    return bakeModel(owner, elements, colorData, Material::sprite, transform, ItemOverrides.EMPTY);
  }

  /**
   * Data class for setting properties when baking colored elements
   */
  public record ColorData(int color, int luminosity, @Nullable Boolean uvlock) {
    public static final ColorData DEFAULT = new ColorData(-1, -1, null);
    public static final RecordLoadable<ColorData> LOADABLE = RecordLoadable.create(
      ColorLoadable.ALPHA.defaultField("color", false, ColorData::color),
      IntLoadable.range(-1, 15).defaultField("luminosity", -1, ColorData::luminosity),
      BooleanLoadable.INSTANCE.nullableField("uvlock", ColorData::uvlock),
      ColorData::new);
    public static final Loadable<List<ColorData>> LIST_LOADABLE = LOADABLE.list(0);

    /** Gets the UV lock for the given part */
    public boolean isUvLock(boolean defaultLock) {
      return uvlock == null ? defaultLock : uvlock;
    }
  }


  /* Deserializing */

  /** Deserializes the model from JSON */
  public static ColoredBlockModel deserialize(JsonObject json, JsonDeserializationContext context) {
    SimpleBlockModel model = SimpleBlockModel.deserialize(json, context);
    List<ColorData> colorData = ColorData.LIST_LOADABLE.getOrDefault(json, "colors", List.of());
    return new ColoredBlockModel(model, colorData);
  }


  /* Face bakery */

  /**
   * Converts an ARGB color to an ABGR color (or vice versa).
   * @param color  ARGB color
   * @return  ABGR color
   */
  public static int swapColorRedBlue(int color) {
    return QuadTransforms.argbToAbgr(color);
  }

  /** Creates a {@link ModelState} with the given transform and UV lock */
  private static ModelState modelState(Transformation transform, boolean uvlock) {
    //? if >=1.21.5 {
    /*if (!uvlock) {
      return new ModelState() {
        @Override
        public Transformation transformation() {
          return transform;
        }
      };
    }
    return new ModelState() {
      @Override
      public Transformation transformation() {
        return transform;
      }

      @Override
      public org.joml.Matrix4fc faceTransformation(Direction direction) {
        return net.minecraft.core.BlockMath.getFaceTransformation(transform, direction).getMatrix();
      }

      @Override
      public org.joml.Matrix4fc inverseFaceTransformation(Direction direction) {
        return faceTransformation(direction).invertAffine(new org.joml.Matrix4f());
      }
    };
    *///?} else {
    return new ModelState() {
      @Override
      public Transformation getRotation() {
        return transform;
      }

      @Override
      public boolean isUvLocked() {
        return uvlock;
      }
    };
    //?}
  }

  /**
   * Extension of {@link BlockModel#bakeFace(BlockElement, BlockElementFace, TextureAtlasSprite, Direction, ModelState)} with color and luminosity arguments.
   * @param part        Part containing the face
   * @param face        Face data
   * @param sprite      Sprite for the face
   * @param facing      Direction of the face
   * @param state       Model state for the face
   * @param color       Color tint in AARRGGBB format, {@code -1} for none
   * @param luminosity  Luminosity in 0..15, {@code <= 0} for none
   */
  public static BakedQuad bakeFace(BlockElement part, BlockElementFace face, TextureAtlasSprite sprite, Direction facing, ModelState state, int color, int luminosity) {
    //? if >=1.21 {
    BakedQuad quad = BlockModel.bakeFace(part, face, sprite, facing, state);
    //?} else {
    /*BakedQuad quad = BlockModel.bakeFace(part, face, sprite, facing, state, SimpleBlockModel.BAKE_LOCATION);
    *///?}
    //? if >=1.21.11 <26.1 {
    /*quad = QuadTransforms.withLuminosity(quad, luminosity);
    *///?} else {
    QuadTransforms.setLuminosity(quad, luminosity);
    //?}
    QuadTransforms.setColor(quad, color);
    return quad;
  }

  /**
   * Extension of {@link BlockModel#bakeFace(BlockElement, BlockElementFace, TextureAtlasSprite, Direction, ModelState)} with UV lock, color, and luminosity arguments.
   * @param part        Part containing the face
   * @param face        Face data
   * @param sprite      Sprite for the face
   * @param facing      Direction of the face
   * @param transform   Transform for the face
   * @param uvlock      UV lock for the face, separated to allow overriding the model state
   * @param color       Color tint in AARRGGBB format, {@code -1} for none
   * @param luminosity  Luminosity in 0..15, {@code <= 0} for none
   */
  public static BakedQuad bakeFace(BlockElement part, BlockElementFace face, TextureAtlasSprite sprite, Direction facing, Transformation transform, boolean uvlock, int color, int luminosity) {
    return bakeFace(part, face, sprite, facing, modelState(transform, uvlock), color, luminosity);
  }

  /**
   * Bakes a single quad with UV lock, color, and luminosity overrides.
   * @param posFrom       Face start position
   * @param posTo         Face end position
   * @param face          Face data
   * @param sprite        Sprite for the face
   * @param facing        Direction of the face
   * @param transform     Transform for the face
   * @param uvlock        UV lock for the face, separated to allow overriding the model state
   * @param partRotation  Rotation for the part
   * @param shade         If true, shades the part
   * @param color         Color tint in AARRGGBB format, {@code -1} for none
   * @param luminosity    Luminosity in 0..15, {@code <= 0} for none
   * @return  Baked quad
   */
  public static BakedQuad bakeQuad(Vector3f posFrom, Vector3f posTo, BlockElementFace face, TextureAtlasSprite sprite,
                                   Direction facing, Transformation transform, boolean uvlock, @Nullable BlockElementRotation partRotation,
                                   boolean shade, int color, int luminosity) {
    //? if >=26.1 {
    /*BakedQuad quad = net.minecraft.client.renderer.block.model.FaceBakery.bakeQuad(QuadTransforms.FACE_BAKER, posFrom, posTo, face, new net.minecraft.client.resources.model.sprite.Material.Baked(sprite, false), facing, modelState(transform, uvlock), partRotation, /^? if >=26.3 {^//^shade ? null : Direction.UP^//^?} else {^/shade/^?}^/, 0);
    *///?} elif >=1.21 {
    BakedQuad quad = BlockModel.FACE_BAKERY.bakeQuad(/*? if >=1.21.11 {*//*vector -> vector, *//*?}*/posFrom, posTo, face, sprite, facing, modelState(transform, uvlock), partRotation, shade/*? if >=1.21.2 {*//*, 0*//*?} else {*//*?}*/);
    //?} else {
    /*BakedQuad quad = BlockModel.FACE_BAKERY.bakeQuad(posFrom, posTo, face, sprite, facing, modelState(transform, uvlock), partRotation, shade, SimpleBlockModel.BAKE_LOCATION);
    *///?}
    //? if >=1.21.11 <26.1 {
    /*quad = QuadTransforms.withLuminosity(quad, luminosity);
    *///?} else {
    QuadTransforms.setLuminosity(quad, luminosity);
    //?}
    QuadTransforms.setColor(quad, color);
    return quad;
  }
}
