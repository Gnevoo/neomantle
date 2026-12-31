package slimeknights.mantle.client.model.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.block.Block;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Utilities to help in custom models
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ModelHelper {
  private static final Map<Block,ResourceLocation> TEXTURE_NAME_CACHE = new ConcurrentHashMap<>();
  /** Listener instance to clear cache */
  public static final ResourceManagerReloadListener LISTENER = manager -> TEXTURE_NAME_CACHE.clear();

  /**
   * Gets the texture name for a block from the model manager
   * @param block  Block to fetch
   * @return Texture name for the block
   */
  private static ResourceLocation getParticleTextureInternal(Block block) {
    TextureAtlasSprite particle = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(block.defaultBlockState())./*? if >=26.1 {*//*particleMaterial().sprite()*//*?} elif >=1.21.5 {*//*particleIcon()*//*?} else {*/getParticleIcon()/*?}*/;
    //noinspection ConstantConditions  mods may return null particle icons
    if (particle != null) {
      return particle.contents().name();
    }
    return MissingTextureAtlasSprite.getLocation();
  }

  /**
   * Gets the name of a particle texture for a block, using the cached value if present
   * @param block Block to fetch
   * @return Texture name for the block
   */
  public static ResourceLocation getParticleTexture(Block block) {
    return TEXTURE_NAME_CACHE.computeIfAbsent(block, ModelHelper::getParticleTextureInternal);
  }

  /**
   * Gets the packed ABGR color of a pixel in the given sprite frame.
   * @param sprite  Sprite to read
   * @param frame   Frame index
   * @param x       Pixel X coordinate
   * @param y       Pixel Y coordinate
   * @return  Packed ABGR color
   */
  public static int getPixelRGBA(TextureAtlasSprite sprite, int frame, int x, int y) {
    SpriteContents contents = sprite.contents();
    //? if <1.17 {
    /*x += contents.framesX[frame] * contents.width();
    y += contents.framesY[frame] * contents.height();
    *///?} else {
    if (contents.animatedTexture != null) {
      x += contents.animatedTexture.getFrameX(frame) * contents.width();
      y += contents.animatedTexture.getFrameY(frame) * contents.height();
    }
    //?}
    return /*? if >=1.21.2 {*//*net.minecraft.util.ARGB.toABGR(contents.originalImage.getPixel(x, y))*//*?} elif <1.19.3 {*//*contents.mainImage[0].getPixelRGBA(x, y)*//*?} else {*/contents.originalImage.getPixelRGBA(x, y)/*?}*/;
  }

  /* JSON */

  /** Validates the given rotation is in 90 degree increments */
  public static boolean checkRotation(float rotation) {
    return rotation >= 0 && rotation % 90 == 0 && rotation <= 270;
  }

  /**
   * Gets a rotation from JSON
   * @param json  JSON parent
   * @return  Integer of 0, 90, 180, or 270
   */
  public static int getRotation(JsonObject json, String key) {
    int i = GsonHelper.getAsInt(json, key, 0);
    if (checkRotation(i)) {
      return i;
    } else {
      throw new JsonParseException("Invalid '" + key + "' " + i + " found, only 0/90/180/270 allowed");
    }
  }
}
