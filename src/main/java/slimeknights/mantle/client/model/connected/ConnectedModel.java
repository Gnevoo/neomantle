package slimeknights.mantle.client.model.connected;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import com.mojang.datafixers.util.Either;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
//? if <1.21.4
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
//? if <1.21.5
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.Plane;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import slimeknights.mantle.client.model.baked.DynamicModel;
import slimeknights.mantle.client.model.geometry.GeometryContext;
import slimeknights.mantle.client.model.geometry.GeometryLoader;
import slimeknights.mantle.client.model.geometry.UnbakedGeometry;
import slimeknights.mantle.client.model.util.ColoredBlockModel;
import slimeknights.mantle.client.model.util.ExtraTextureContext;
import slimeknights.mantle.client.model.util.SimpleBlockModel;
import slimeknights.mantle.util.typed.TypedMap;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Model that handles generating variants for connected textures
 */
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class ConnectedModel implements UnbakedGeometry {
  /** Loader instance */
  public static final GeometryLoader<ConnectedModel> LOADER = ConnectedModel::deserialize;

  /** Parent model */
  private final SimpleBlockModel model;
  /** Map of texture name to index of suffixes (indexed as 0bENWS) */
  private final Map<String,String[]> connectedTextures;
  /** Function to run to check if this block connects to another */
  private final BiPredicate<BlockState,BlockState> connectionPredicate;
  /** List of sides to check when getting block directions */
  private final Set<Direction> sides;

  @Override
  public void resolveParents(Function<ResourceLocation,UnbakedModel> modelGetter, GeometryContext owner) {
    model.resolveParents(modelGetter, owner);
  }

  /** Collects the suffixed textures for all connected textures defined on the given model context */
  private Map<String,Material> collectExtraTextures(GeometryContext owner) {
    Map<String,Material> extraTextures = new HashMap<>();
    for (Entry<String,String[]> entry : connectedTextures.entrySet()) {
      String name = entry.getKey();
      if (!owner.hasMaterial(name)) {
        continue;
      }
      Material base = owner.getMaterial(name);
      ResourceLocation atlas = base.atlasLocation();
      ResourceLocation texture = base.texture();
      String namespace = texture.getNamespace();
      String path = texture.getPath();

      // use base atlas and texture, but suffix the name
      for (String suffix : entry.getValue()) {
        if (suffix.isEmpty()) {
          continue;
        }
        String suffixedName = name + "_" + suffix;
        if (!extraTextures.containsKey(suffixedName)) {
          Material mat;
          // allow overriding a specific texture
          if (owner.hasMaterial(suffixedName)) {
            mat = owner.getMaterial(suffixedName);
          } else {
            mat = new Material(atlas, ResourceLocation.fromNamespaceAndPath(namespace, path + "/" + suffix));
          }
          extraTextures.put(suffixedName, mat);
        }
      }
    }
    return Map.copyOf(extraTextures);
  }

  @Override
  public BakedModel bake(GeometryContext owner, ModelBaker baker, Function<Material,TextureAtlasSprite> spriteGetter, ModelState transform, ItemOverrides overrides) {
    BakedModel baked = model.bake(owner, baker, spriteGetter, transform, overrides);
    return new Baked(this, new ExtraTextureContext(owner, collectExtraTextures(owner)), transform, baked);
  }

  @SuppressWarnings("WeakerAccess")
  protected static class Baked extends DynamicModel {
    private final ConnectedModel parent;
    private final GeometryContext owner;
    private final ModelState transforms;
    private final AtomicReferenceArray<BakedModel> cache = new AtomicReferenceArray<>(64);
    private final Map<String,String> nameMappingCache = new ConcurrentHashMap<>();

    public Baked(ConnectedModel parent, GeometryContext owner, ModelState transforms, BakedModel baked) {
      super(baked);
      this.parent = parent;
      this.owner = owner;
      this.transforms = transforms;
      // all directions false gives cache key of 0, that is ourself
      this.cache.set(0, baked);
    }

    /**
     * Gets the direction rotated
     * @param direction  Original direction to rotate
     * @param rotation   Rotation origin, aka the face of the block we are looking at. As a result, UP is identity
     * @return  Rotated direction
     */
    private static Direction rotateDirection(Direction direction, Direction rotation) {
      if (rotation == Direction.UP) {
        return direction;
      }
      if (rotation == Direction.DOWN) {
        // Z is backwards on the bottom
        if (direction.getAxis() == Axis.Z) {
          return direction.getOpposite();
        }
        // X is normal
        return direction;
      }
      // sides all just have the next side for left and right, and consistent up and down
      return switch (direction) {
        case NORTH -> Direction.UP;
        case SOUTH -> Direction.DOWN;
        case EAST -> rotation.getCounterClockWise();
        case WEST -> rotation.getClockWise();
        default -> throw new IllegalArgumentException("Direction must be horizontal axis");
      };
    }

    //? if >=1.21.5 {
    /*/^* Gets a transform function based on the block face UV and rotation ^/
    private static Function<Direction,Direction> getTransform(Direction face, @Nullable BlockElementFace.UVs uv, com.mojang.math.Quadrant rotation) {
      Function<Direction,Direction> transform = (d) -> rotateDirection(d, face);
      if (uv != null) {
        boolean flipV = uv.minV() > uv.maxV();
        if (uv.minU() > uv.maxU()) {
          if (flipV) {
            transform = transform.compose(Direction::getOpposite);
          } else {
            transform = transform.compose((d) -> d.getAxis() == Axis.X ? d.getOpposite() : d);
          }
        } else if (flipV) {
          transform = transform.compose((d) -> d.getAxis() == Axis.Z ? d.getOpposite() : d);
        }
      }
      return switch (rotation) {
        case R90 -> transform.compose(Direction::getClockWise);
        case R180 -> transform.compose(Direction::getOpposite);
        case R270 -> transform.compose(Direction::getCounterClockWise);
        default -> transform;
      };
    }
    *///?} else {
    /**
     * Gets a transform function based on the block part UV and block face
     * @param face   Block face in question
     * @param uv     Block UV data
     * @return  Direction transform function
     */
    private static Function<Direction,Direction> getTransform(Direction face, BlockFaceUV uv) {
      // TODO: how do I apply UV lock?
      // final transform switches from face (NSWE) to world direction, the rest are composed in to apply first
      Function<Direction,Direction> transform = (d) -> rotateDirection(d, face);

      // flipping
      boolean flipV = uv.uvs[1] > uv.uvs[3];
      if (uv.uvs[0] > uv.uvs[2]) {
        // flip both
        if (flipV) {
          transform = transform.compose(Direction::getOpposite);
        } else {
          // flip U
          transform = transform.compose((d) -> {
            if (d.getAxis() == Axis.X) {
              return d.getOpposite();
            }
            return d;
          });
        }
      } else if (flipV) {
        transform = transform.compose((d) -> {
          if (d.getAxis() == Axis.Z) {
            return d.getOpposite();
          }
          return d;
        });
      }

      // rotation
      return switch (uv.rotation) {
        // 90 degrees
        case 90 -> transform.compose(Direction::getClockWise);
        case 180 -> transform.compose(Direction::getOpposite);
        case 270 -> transform.compose(Direction::getCounterClockWise);
        default -> transform;
      };
    }
    //?}

    /** Uncached variant of {@link #getConnectedName(String)}, used internally */
    private String getConnectedNameUncached(String key) {
      Iterable<Map<String,Either<Material,String>>> maps = owner.getTextureMaps();
      if (!maps.iterator().hasNext()) {
        maps = parent.model.getTextureMaps();
      }
      String check = key;
      for (Map<String,Either<Material,String>> textures : maps) {
        Either<Material,String> either = textures.get(check);
        if (either != null) {
          // if no name, it is not connected
          Optional<String> newName = either.right();
          if (newName.isEmpty()) {
            return "";
          }
          // if the name is connected, we are done
          check = newName.get();
          if (parent.connectedTextures.containsKey(check)) {
            return check;
          }
        }
      }
      return "";
    }

    /**
     * Gets the name of this texture that supports connected textures, or empty if never connected
     * @param key  Name of the part texture
     * @return  Name of the connected texture
     */
    private String getConnectedName(String key) {
      if (key.charAt(0) == '#') {
        key = key.substring(1);
      }
      // if the name is connected, we are done
      if (parent.connectedTextures.containsKey(key)) {
        return key;
      }
      return nameMappingCache.computeIfAbsent(key, this::getConnectedNameUncached);
    }

    /**
     * Gets the texture suffix
     * @param texture      Texture name, must be a connected texture
     * @param connections  Connections byte
     * @param transform    Rotations to apply to faces
     * @return  Suffix for the connected texture, or empty string if none
     */
    private String getTextureSuffix(String texture, byte connections, Function<Direction,Direction> transform) {
      int key = 0;
      for (Direction dir : Plane.HORIZONTAL) {
        int flag = 1 << transform.apply(dir).get3DDataValue();
        if ((connections & flag) == flag) {
          key |= 1 << dir.get2DDataValue();
        }
      }
      // if empty, do not prefix
      String[] suffixes = parent.connectedTextures.get(texture);
      assert suffixes != null;
      String suffix = suffixes[key];
      if (suffix.isEmpty()) {
        return suffix;
      }
      return "_" + suffix;
    }

    /**
     * Gets the model based on the connections in the given connections bitmask
     * @param connections  Bitmask of connected faces
     * @return  Model with connections applied
     */
    private BakedModel applyConnections(byte connections) {
      // copy each element with updated faces
      List<BlockElement> elements = Lists.newArrayList();
      for (BlockElement part : parent.model.getElements()) {
        Map<Direction,BlockElementFace> partFaces = new EnumMap<>(Direction.class);
        for (Map.Entry<Direction,BlockElementFace> entry : part.faces.entrySet()) {
          // first, determine which texture to use on this side
          Direction dir = entry.getKey();
          BlockElementFace original = entry.getValue();
          BlockElementFace face = original;

          // follow the texture name back to the original name
          // if it never reaches a connected texture, skip
          String connectedTexture = getConnectedName(original.texture());
          if (!connectedTexture.isEmpty()) {
            // if empty string, we can keep the old face
            //? if >=1.21.5 {
            /*String suffix = getTextureSuffix(connectedTexture, connections, getTransform(dir, original.uvs(), original.rotation()));
            if (!suffix.isEmpty()) {
              String fullTexture = connectedTexture + suffix;
              face = new BlockElementFace(original.cullForDirection(), original.tintIndex(), "#" + fullTexture, original.uvs(), original.rotation());
            }
            *///?} else {
            String suffix = getTextureSuffix(connectedTexture, connections, getTransform(dir, original.uv()));
            if (!suffix.isEmpty()) {
              // suffix the texture
              String fullTexture = connectedTexture + suffix;
              face = new BlockElementFace(original.cullForDirection(), original.tintIndex(), "#" + fullTexture, original.uv());
            }
            //?}
          }
          // add the updated face
          partFaces.put(dir, face);
        }
        // add the updated parts into a new model part
        elements.add(new BlockElement(part.from, part.to, partFaces, part.rotation, /*? if >=26.3 {*//*part.shadeDirectionOverride()*//*?} else {*/part.shade/*?}*//*? if >=1.21.2 {*//*, part.lightEmission*//*?} else {*//*?}*/));
      }

      // bake the model
      return parent.model.bakeWithElements(owner, elements, transforms);
    }

    /**
     * Gets a 6-bit mask of directions where a connection exists, indexed using 3D direction values
     * @param predicate  Function that returns true if the block is connected on the given side
     * @return  Bitmask of connected sides
     */
    private static byte getConnections(Predicate<Direction> predicate) {
      byte connections = 0;
      for (Direction dir : Direction.values()) {
        if (predicate.test(dir)) {
          connections |= 1 << dir.get3DDataValue();
        }
      }
      return connections;
    }

    /** Gets the cached model for the given connections bitmask, baking it if not yet cached */
    private BakedModel getCachedModel(byte connections) {
      int index = connections & 0x3F;
      BakedModel model = cache.get(index);
      if (model == null) {
        BakedModel built = applyConnections(connections);
        if (cache.compareAndSet(index, null, built)) {
          return built;
        }
        return cache.get(index);
      }
      return model;
    }

    @Override
    protected BakedModel getModel(@Nullable BlockState state, TypedMap data) {
      return /*? if <1.19.3 {*//*wrapped*//*?} else {*/getWrappedModel()/*?}*/;
    }

    @Override
    public void emitBlockQuads(/*? if >=1.21.4 {*//*net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter emitter, *//*?} else {*//*?}*/BlockAndTintGetter blockView, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, /*? if >=1.21.4 {*//*java.util.function.Predicate<Direction> cullTest*//*?} else {*/RenderContext context/*?}*/) {
      /*? if >=1.21.5 {*//*org.joml.Matrix4fc*//*?} else {*/Matrix4f/*?}*/ rotation = transforms.getRotation().getMatrix();
      byte connections = getConnections(dir -> parent.sides.contains(dir) && parent.connectionPredicate.test(state, blockView.getBlockState(pos.relative(Direction.rotate(rotation, dir)))));
      /*? if <1.19.4 {*//*((net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel) getCachedModel(connections))*//*?} else {*/getCachedModel(connections)/*?}*/.emitBlockQuads(/*? if >=1.21.4 {*//*emitter, *//*?} else {*//*?}*/blockView, state, pos, randomSupplier, /*? if >=1.21.4 {*//*cullTest*//*?} else {*/context/*?}*/);
    }
  }

  /** Deserializes this model from JSON */
  public static ConnectedModel deserialize(JsonObject json, JsonDeserializationContext context) {
    ColoredBlockModel model = ColoredBlockModel.deserialize(json, context);

    // root object for all model data
    JsonObject data = GsonHelper.getAsJsonObject(json, "connection");

    // need at least one connected texture
    JsonObject connected = GsonHelper.getAsJsonObject(data, "textures");
    if (connected.size() == 0) {
      throw new JsonSyntaxException("Must have at least one texture in connected");
    }

    // build texture list
    Map<String,String[]> connectedTextures = new HashMap<>(connected.size());
    for (Entry<String,JsonElement> entry : connected.entrySet()) {
      // don't validate texture as it may be contained in a child model that is not yet loaded
      // get type, put in map
      String name = entry.getKey();
      connectedTextures.put(name, ConnectedModelRegistry.deserializeType(entry.getValue(), "textures[" + name + "]"));
    }

    // get a list of sides to pay attention to
    Set<Direction> sides;
    if (data.has("sides")) {
      JsonArray array = GsonHelper.getAsJsonArray(data, "sides");
      sides = EnumSet.noneOf(Direction.class);
      for (int i = 0; i < array.size(); i++) {
        String side = GsonHelper.convertToString(array.get(i), "sides[" + i + "]");
        Direction dir = Direction.byName(side);
        if (dir == null) {
          throw new JsonParseException("Invalid side " + side);
        }
        sides.add(dir);
      }
    } else {
      sides = EnumSet.allOf(Direction.class);
    }

    // other data
    BiPredicate<BlockState,BlockState> predicate = ConnectedModelRegistry.deserializePredicate(data, "predicate");

    // final model instance
    return new ConnectedModel(model, Map.copyOf(connectedTextures), predicate, sides);
  }
}
