package slimeknights.mantle.client.model.util;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.mojang.math.Transformation;
import lombok.RequiredArgsConstructor;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.BlockMath;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.client.model.baked.LayeredModel;
import slimeknights.mantle.client.model.geometry.GeometryContext;
import slimeknights.mantle.client.model.geometry.GeometryLoader;
import slimeknights.mantle.client.model.geometry.ModelRenderType;
import slimeknights.mantle.client.model.geometry.UnbakedGeometry;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.common.ColorLoadable;
import slimeknights.mantle.data.loadable.primitive.BooleanLoadable;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.util.ItemLayerPixels;
import slimeknights.mantle.util.LogicHelper;
import slimeknights.mantle.util.ReversedListBuilder;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.PrimitiveIterator;
import java.util.function.Function;

/**
 * Item layer model supporting hardcoded vertex colors, luminosity, optional tint suppression, and per-layer render types.
 */
@RequiredArgsConstructor
public class MantleItemLayerModel implements UnbakedGeometry {
  /** Model loader instance */
  public static final GeometryLoader<MantleItemLayerModel> LOADER = MantleItemLayerModel::deserialize;

  private static final Direction[] HORIZONTALS = {Direction.UP, Direction.DOWN};
  private static final Direction[] VERTICALS = {Direction.WEST, Direction.EAST};

  /** Layers in the model */
  private final List<LayerData> layers;

  /** Gets the layer at the given index */
  private LayerData getLayer(int index) {
    return LogicHelper.getOrDefault(layers, index, LayerData.DEFAULT);
  }

  @Override
  public BakedModel bake(GeometryContext owner, ModelBaker baker, Function<Material,TextureAtlasSprite> spriteGetter, ModelState modelTransform, ItemOverrides overrides) {
    List<Material> textures = new ArrayList<>();
    for (int i = 0; owner.hasMaterial("layer" + i); i++) {
      textures.add(owner.getMaterial("layer" + i));
    }
    if (textures.isEmpty()) {
      throw new IllegalStateException("Empty textures list in " + owner.getModelName());
    }
    // determine particle texture
    TextureAtlasSprite particle = spriteGetter.apply(owner.hasMaterial("particle") ? owner.getMaterial("particle") : textures.get(0));

    // setup quad building
    record QuadGroup(@Nullable ModelRenderType renderType, Collection<BakedQuad> quads) {}
    ReversedListBuilder<QuadGroup> quadBuilder = new ReversedListBuilder<>();
    ItemLayerPixels pixels = textures.size() == 1 ? null : new ItemLayerPixels();

    // setup render types
    ModelRenderType defaultRenderType = owner.getRenderType();

    // convert block-center transform to corner-relative for item vertices
    Transformation transform = modelTransform.getRotation();
    if (!Transformation.identity().equals(transform)) {
      transform = BlockMath.blockCenterToCorner(transform);
    }

    // skip the pixel tracking if using a single texture only
    for (int i = textures.size() - 1; i >= 0; i--) {
      TextureAtlasSprite sprite = spriteGetter.apply(textures.get(i));
      LayerData data = getLayer(i);
      quadBuilder.add(new QuadGroup(data.getRenderType(defaultRenderType), getQuadsForSprite(data.color(), data.noTint() ? -1 : i, sprite, transform, data.luminosity(), pixels)));
    }

    // build final model
    LayeredModel.Builder modelBuilder = LayeredModel.builder(owner, false, particle, overrides);
    quadBuilder.build(quadGroup -> modelBuilder.addQuads(quadGroup.renderType(), quadGroup.quads()));
    return modelBuilder.build();
  }

  /**
   * Gets all quads for an item layer for the given sprite
   * @param color       Color for the sprite in AARRGGBB format.
   * @param tint        Tint index for {@link net.minecraft.client.color.block.BlockColors} and {@link net.minecraft.client.color.item.ItemColors}. Generally unused
   * @param sprite      Sprite to convert into quads
   * @param transform   Transforms to apply
   * @param luminosity  Extra light to add to the quad from 0-15, makes it appear to glow a bit
   * @return  List of baked quads
   */
  public static List<BakedQuad> getQuadsForSprite(int color, int tint, TextureAtlasSprite sprite, Transformation transform, int luminosity) {
    return getQuadsForSprite(color, tint, sprite, transform, luminosity, null);
  }

  /**
   * Gets all quads including side quads for an item layer for the given sprite.
   * @param color       Color for the sprite in AARRGGBB format.
   * @param tint        Tint index for {@link net.minecraft.client.color.block.BlockColors} and {@link net.minecraft.client.color.item.ItemColors}. Generally unused
   * @param sprite      Sprite to convert into quads
   * @param transform   Transforms to apply
   * @param luminosity  Extra light to add to the quad from 0-15, makes it appear to glow a bit
   * @param pixels      Object to keep track of used pixels across multiple layers to help prevent z-fighting. To effectively use, sprites must be built in reverse order. Use null to skip this logic
   * @return  List of baked quads
   * @see #getQuadForGui(int, int, TextureAtlasSprite, Transformation, int)
   */
  public static List<BakedQuad> getQuadsForSprite(int color, int tint, TextureAtlasSprite sprite, Transformation transform, int luminosity, @Nullable ItemLayerPixels pixels) {
    List<BakedQuad> builder = new ArrayList<>();

    SpriteContents contents = sprite.contents();
    int uMax = contents.width();
    int vMax = contents.height();
    FaceData faceData = new FaceData(uMax, vMax);
    boolean translucent = false;

    PrimitiveIterator.OfInt iterator = /*? if <1.17 {*//*java.util.stream.IntStream.range(0, contents.getFrameCount()).filter(frame -> contents.framesX[frame] >= 0).iterator()*//*?} else {*/contents.getUniqueFrames().iterator()/*?}*/;
    boolean hasFrames = iterator.hasNext();
    while (iterator.hasNext()) {
      int f = iterator.nextInt();
      boolean ptu;
      boolean[] ptv = new boolean[uMax];
      Arrays.fill(ptv, true);
      for (int v = 0; v < vMax; v++) {
        ptu = true;
        for (int u = 0; u < uMax; u++) {
          int alpha = ModelHelper.getPixelRGBA(sprite, f, u, vMax - v - 1) >> 24 & 0xFF;
          boolean t = alpha / 255f <= 0.1f;

          if (!t && alpha < 255) {
            translucent = true;
          }

          if (ptu && !t) { // left - transparent, right - opaque
            faceData.set(Direction.WEST, u, v);
          }
          if (!ptu && t) { // left - opaque, right - transparent
            faceData.set(Direction.EAST, u - 1, v);
          }
          if (ptv[u] && !t) { // up - transparent, down - opaque
            faceData.set(Direction.UP, u, v);
          }
          if (!ptv[u] && t) { // up - opaque, down - transparent
            faceData.set(Direction.DOWN, u, v - 1);
          }

          ptu = t;
          ptv[u] = t;
        }
        if (!ptu) { // last - opaque
          faceData.set(Direction.EAST, uMax - 1, v);
        }
      }
      // last line
      for (int u = 0; u < uMax; u++) {
        if (!ptv[u]) {
          faceData.set(Direction.DOWN, u, vMax - 1);
        }
      }
    }

    ItemQuadBuilder quadBuilder = new ItemQuadBuilder(sprite, tint, transform);

    // horizontal quads
    for (Direction facing : HORIZONTALS) {
      for (int v = 0; v < vMax; v++) {
        int uStart = 0, uEnd = uMax;
        boolean building = false;
        for (int u = 0; u < uMax; u++) {
          boolean canDraw = pixels == null || !pixels.get(u, v, uMax, vMax);
          boolean face = canDraw && faceData.get(facing, u, v);
          // set the end for translucent to draw right after this pixel
          if (face) {
            uEnd = u + 1;
            // if not currently building and we have data, start new quad
            if (!building) {
              building = true;
              uStart = u;
            }
          }
          // make quad [uStart, u]
          else if (building) {
            // finish current quad if translucent (minimize overdraw) or we are forbidden from touching this pixel (previous layer drew here)
            if (!canDraw || translucent) {
              int off = facing == Direction.DOWN ? 1 : 0;
              builder.add(buildSideQuad(quadBuilder, facing, color, sprite, uStart, v + off, uEnd - uStart, luminosity));
              building = false;
            }
          }
        }
        if (building) { // build remaining quad
          int off = facing == Direction.DOWN ? 1 : 0;
          builder.add(buildSideQuad(quadBuilder, facing, color, sprite, uStart, v + off, uEnd - uStart, luminosity));
        }
      }
    }

    // vertical quads
    for (Direction facing : VERTICALS) {
      for (int u = 0; u < uMax; u++) {
        int vStart = 0, vEnd = vMax;
        boolean building = false;
        for (int v = 0; v < vMax; v++) {
          boolean canDraw = pixels == null || !pixels.get(u, v, uMax, vMax);
          boolean face = canDraw && faceData.get(facing, u, v);
          // set the end for translucent to draw right after this pixel
          if (face) {
            vEnd = v + 1;
            // if not currently building and we have data, start new quad
            if (!building) {
              building = true;
              vStart = v;
            }
          }
          // make quad [vStart, v]
          else if (building) {
            // finish current quad if translucent (minimize overdraw) or we are forbidden from touching this pixel (future layer drew here)
            if (!canDraw || translucent) {
              int off = facing == Direction.EAST ? 1 : 0;
              builder.add(buildSideQuad(quadBuilder, facing, color, sprite, u + off, vStart, vEnd - vStart, luminosity));
              building = false;
            }
          }
        }
        if (building) { // build remaining quad
          int off = facing == Direction.EAST ? 1 : 0;
          builder.add(buildSideQuad(quadBuilder, facing, color, sprite, u + off, vStart, vEnd - vStart, luminosity));
        }
      }
    }

    // back
    builder.add(buildQuad(quadBuilder, Direction.NORTH, color, luminosity,
      0, 0, 7.5f / 16f, sprite.getU0(), sprite.getV1(),
      0, 1, 7.5f / 16f, sprite.getU0(), sprite.getV0(),
      1, 1, 7.5f / 16f, sprite.getU1(), sprite.getV0(),
      1, 0, 7.5f / 16f, sprite.getU1(), sprite.getV1()));
    // front
    builder.add(buildQuad(quadBuilder, Direction.SOUTH, color, luminosity,
      0, 0, 8.5f / 16f, sprite.getU0(), sprite.getV1(),
      1, 0, 8.5f / 16f, sprite.getU1(), sprite.getV1(),
      1, 1, 8.5f / 16f, sprite.getU1(), sprite.getV0(),
      0, 1, 8.5f / 16f, sprite.getU0(), sprite.getV0()));

    // fill in the pixel map with new pixels from the sprite
    if (pixels != null && hasFrames) {
      // use the first frame for animated textures to avoid gaps without excessive z-fighting calculation
      for (int v = 0; v < vMax; v++) {
        for (int u = 0; u < uMax; u++) {
          int alpha = ModelHelper.getPixelRGBA(sprite, 0, u, vMax - v - 1) >> 24 & 0xFF;
          if (alpha / 255f > 0.1f) {
            pixels.set(u, v, uMax, vMax);
          }
        }
      }
    }

    return List.copyOf(builder);
  }

  /**
   * Gets the quad to display in GUIs for the given sprite. Unlike {@link #getQuadsForSprite(int, int, TextureAtlasSprite, Transformation, int, ItemLayerPixels)}, this method will not build side quads as GUIs don't see those.
   * This method is notably more efficient when you are only building a GUI model; if you want a full model it is probably more efficient to call the other method then filter out {@link Direction#SOUTH} quads.
   * @param color       Color for the sprite in AARRGGBB format.
   * @param tint        Tint index for {@link net.minecraft.client.color.block.BlockColors} and {@link net.minecraft.client.color.item.ItemColors}. Generally unused
   * @param sprite      Sprite to convert into quads
   * @param transform   Transforms to apply
   * @param luminosity  Extra light to add to the quad from 0-15, makes it appear to glow a bit
   * @return  Baked GUI quad
   * @see #getQuadsForSprite(int, int, TextureAtlasSprite, Transformation, int, ItemLayerPixels)
   */
  @SuppressWarnings("unused")  // API
  public static BakedQuad getQuadForGui(int color, int tint, TextureAtlasSprite sprite, Transformation transform, int luminosity) {
    ItemQuadBuilder quadBuilder = new ItemQuadBuilder(sprite, tint, transform);
    return buildQuad(quadBuilder, Direction.SOUTH, color, luminosity,
      0, 0, 8.5f / 16f, sprite.getU0(), sprite.getV1(),
      1, 0, 8.5f / 16f, sprite.getU1(), sprite.getV1(),
      1, 1, 8.5f / 16f, sprite.getU1(), sprite.getV0(),
      0, 1, 8.5f / 16f, sprite.getU0(), sprite.getV0());
  }

  /**
   * Builds a single quad on the side of the sprite
   * @param builder     Quad builder instance
   * @param side        Side to build
   * @param color       Color for the sprite
   * @param sprite      Sprite to render
   * @param u           Sprite U
   * @param v           Sprite V
   * @param size        Size of the quad in the correct direction (depth is always 1 pixel)
   * @param luminosity  Extra light to add to the quad between 0 and 15
   */
  private static BakedQuad buildSideQuad(ItemQuadBuilder builder, Direction side, int color, TextureAtlasSprite sprite, int u, int v, int size, int luminosity) {
    final float eps = 1e-2f;
    SpriteContents contents = sprite.contents();
    int width = contents.width();
    int height = contents.height();
    float x0 = (float) u / width;
    float y0 = (float) v / height;
    float x1 = x0, y1 = y0;
    float z0 = 7.5f / 16f, z1 = 8.5f / 16f;
    switch (side) {
      case WEST:
        z0 = 8.5f / 16f;
        z1 = 7.5f / 16f;
        // fall through into EAST
      case EAST:
        y1 = (float) (v + size) / height;
        break;
      case DOWN:
        z0 = 8.5f / 16f;
        z1 = 7.5f / 16f;
        // fall through into UP
      case UP:
        x1 = (float) (u + size) / width;
        break;
      default:
        throw new IllegalArgumentException("can't handle z-oriented side");
    }

    // for the side, Y axis's use of getOpposite is related to the swapping of V direction
    float dx = side.getNormal().getX() * eps / width;
    float dy = side.getNormal().getY() * eps / height;
    float u0 = x0 - dx;
    float u1 = x1 - dx;
    float v0 = 1f - y0 - dy;
    float v1 = 1f - y1 - dy;
    return buildQuad(builder, side.getAxis() == Axis.Y ? side.getOpposite() : side,
      color, luminosity,
      x0, y0, z0, sprite.getU(u0), sprite.getV(v0),
      x1, y1, z0, sprite.getU(u1), sprite.getV(v1),
      x1, y1, z1, sprite.getU(u1), sprite.getV(v1),
      x0, y0, z1, sprite.getU(u0), sprite.getV(v0));
  }

  /**
   * Builds a single quad in the model
   * @param builder     Quad builder instance
   * @param side        Quad side
   * @param color       Color for the sprite in AARRGGBB format
   * @param luminosity  Extra light to add to the quad between 0 and 15
   */
  public static BakedQuad buildQuad(ItemQuadBuilder builder, Direction side, int color, int luminosity,
                                    float x0, float y0, float z0, float u0, float v0,
                                    float x1, float y1, float z1, float u1, float v1,
                                    float x2, float y2, float z2, float u2, float v2,
                                    float x3, float y3, float z3, float u3, float v3) {
    float nx = side.getStepX();
    float ny = side.getStepY();
    float nz = side.getStepZ();
    return builder
      .vertex(x0, y0, z0, u0, v0, nx, ny, nz, color, luminosity)
      .vertex(x1, y1, z1, u1, v1, nx, ny, nz, color, luminosity)
      .vertex(x2, y2, z2, u2, v2, nx, ny, nz, color, luminosity)
      .vertex(x3, y3, z3, u3, v3, nx, ny, nz, color, luminosity)
      .build(side);
  }

  /** Tracks exposed pixel edges for each cardinal direction of a sprite */
  private static class FaceData {
    private final EnumMap<Direction,BitSet> data = new EnumMap<>(Direction.class);
    private final int uMax;

    FaceData(int uMax, int vMax) {
      this.uMax = uMax;

      data.put(Direction.WEST, new BitSet(uMax * vMax));
      data.put(Direction.EAST, new BitSet(uMax * vMax));
      data.put(Direction.UP,   new BitSet(uMax * vMax));
      data.put(Direction.DOWN, new BitSet(uMax * vMax));
    }

    public void set(Direction facing, int u, int v) {
      data.get(facing).set(getIndex(u, v));
    }

    public boolean get(Direction facing, int u, int v) {
      return data.get(facing).get(getIndex(u, v));
    }

    private int getIndex(int u, int v) {
      return v * uMax + u;
    }
  }

  /**
   * Class holding details about a single layer in the model
   */
  public record LayerData(int color, int luminosity, boolean noTint, @Nullable ModelRenderType renderType) {
    public static final LayerData DEFAULT = new LayerData(-1, 0, false, null);
    private static final Loadable<ModelRenderType> RENDER_TYPE_LOADABLE = Loadables.RESOURCE_LOCATION.map(
      ModelRenderType::byId,
      type -> ResourceLocation.withDefaultNamespace(type.name().toLowerCase(Locale.ROOT)));
    public static final RecordLoadable<LayerData> LOADABLE = RecordLoadable.create(
      ColorLoadable.ALPHA.defaultField("color", false, LayerData::color),
      IntLoadable.range(0, 15).defaultField("luminosity", 0, LayerData::luminosity),
      BooleanLoadable.INSTANCE.defaultField("no_tint", false, false, LayerData::noTint),
      RENDER_TYPE_LOADABLE.nullableField("render_type", LayerData::renderType),
      LayerData::new);
    public static final Loadable<List<LayerData>> LIST_LOADABLE = LOADABLE.list(1);

    /** Gets the render type for this layer, falling back to the passed type if not requested */
    @Nullable
    public ModelRenderType getRenderType(@Nullable ModelRenderType defaultType) {
      return renderType != null ? renderType : defaultType;
    }
  }

  /** Deserializes this model from JSON */
  public static MantleItemLayerModel deserialize(JsonObject json, JsonDeserializationContext context) {
    return new MantleItemLayerModel(LayerData.LIST_LOADABLE.getOrDefault(json, "layers", List.of()));
  }
}
