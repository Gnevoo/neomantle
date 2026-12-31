package slimeknights.mantle.client.model;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import com.mojang.math.Transformation;
import lombok.RequiredArgsConstructor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.BlockMath;
import net.minecraft.core.component.DataComponents;
//? if >=1.21.9
/*import net.minecraft.nbt.CompoundTag;*/
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import slimeknights.mantle.client.model.baked.LayeredModel;
import slimeknights.mantle.client.model.geometry.GeometryContext;
import slimeknights.mantle.client.model.geometry.GeometryLoader;
import slimeknights.mantle.client.model.geometry.UnbakedGeometry;
import slimeknights.mantle.client.model.util.MantleItemLayerModel;
import slimeknights.mantle.util.JsonHelper;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;

/** Model which uses a key in custom data to select which texture variant to load. */
@RequiredArgsConstructor
public class NBTKeyModel implements UnbakedGeometry {
  /** Model loader instance */
  public static final GeometryLoader<NBTKeyModel> LOADER = NBTKeyModel::deserialize;

  /** Key to check in item custom data */
  private final String nbtKey;
  /** Key denoting which extra textures to fetch from the map */
  @Nullable
  private final ResourceLocation extraTexturesKey;

  /** Collects all variant textures for the given model context */
  private Map<String,Material> collectTextures(GeometryContext owner) {
    Map<String,Material> textures = new HashMap<>();
    // must have a default
    textures.put("default", owner.getMaterial("default"));
    // fetch all textures defined on the model and its parents
    for (Map<String,Either<Material,String>> map : owner.getTextureMaps()) {
      for (String key : map.keySet()) {
        if (!textures.containsKey(key) && owner.hasMaterial(key)) {
          textures.put(key, owner.getMaterial(key));
        }
      }
    }
    // fetch extra textures from resource packs
    if (extraTexturesKey != null) {
      Map<String,ResourceLocation> extraTextures = TextureMapManager.INSTANCE.getTextureMap(Minecraft.getInstance().getResourceManager(), extraTexturesKey);
      for (Entry<String,ResourceLocation> extra : extraTextures.entrySet()) {
        textures.putIfAbsent(extra.getKey(), new Material(InventoryMenu.BLOCK_ATLAS, extra.getValue()));
      }
    }
    return Map.copyOf(textures);
  }

  /** Bakes a model for the given texture */
  private static BakedModel bakeModel(GeometryContext owner, Material texture, Function<Material,TextureAtlasSprite> spriteGetter, Transformation rotation, ItemOverrides overrides) {
    TextureAtlasSprite sprite = spriteGetter.apply(texture);
    LayeredModel.Builder builder = LayeredModel.builder(owner, false, sprite, overrides);
    builder.addQuads(owner.getRenderType(), MantleItemLayerModel.getQuadsForSprite(-1, -1, sprite, rotation, 0));
    return builder.build();
  }

  @Override
  public BakedModel bake(GeometryContext owner, ModelBaker baker, Function<Material,TextureAtlasSprite> spriteGetter, ModelState modelTransform, ItemOverrides overrides) {
    Map<String,Material> textures = collectTextures(owner);
    Transformation transform = modelTransform.getRotation();
    if (!Transformation.identity().equals(transform)) {
      transform = BlockMath.blockCenterToCorner(transform);
    }
    // build variants map
    Map<String,BakedModel> variants = new HashMap<>(textures.size());
    for (Entry<String,Material> entry : textures.entrySet()) {
      String key = entry.getKey();
      if (!key.equals("default")) {
        variants.put(key, bakeModel(owner, entry.getValue(), spriteGetter, transform, ItemOverrides.EMPTY));
      }
    }
    return bakeModel(owner, textures.get("default"), spriteGetter, transform, new Overrides(nbtKey, textures, Map.copyOf(variants)));
  }

  /** Overrides list for a tool slot item model */
  @RequiredArgsConstructor
  public static class Overrides extends ItemOverrides {
    private final String nbtKey;
    private final Map<String,Material> textures;
    private final Map<String,BakedModel> variants;

    @Override
    public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity livingEntity/*? if >=1.17 {*/, int pSeed/*?}*/) {
      CustomData data = stack.get(DataComponents.CUSTOM_DATA);
      //? if >=1.21.9 {
      /*CompoundTag tag = data == null ? null : data.copyTag();
      if (tag != null && tag.contains(nbtKey)) {
        return variants.getOrDefault(tag.getStringOr(nbtKey, ""), model);
      }
      *///?} else {
      if (data != null && data.contains(nbtKey)) {
        return variants.getOrDefault(data.getUnsafe().getString(nbtKey), model);
      }
      //?}
      return model;
    }

    /** Gets the given texture from the model */
    @SuppressWarnings("unused")  // API usage
    public Material getTexture(String name) {
      Material texture = textures.get(name);
      return texture != null ? texture : textures.get("default");
    }
  }

  /** Deserializes this model from JSON */
  public static NBTKeyModel deserialize(JsonObject json, JsonDeserializationContext context) {
    String key = GsonHelper.getAsString(json, "nbt_key");
    ResourceLocation extraTexturesKey = null;
    if (json.has("extra_textures_key")) {
      extraTexturesKey = JsonHelper.getResourceLocation(json, "extra_textures_key");
    }
    return new NBTKeyModel(key, extraTexturesKey);
  }
}
