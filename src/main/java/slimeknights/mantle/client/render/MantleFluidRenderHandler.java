package slimeknights.mantle.client.render;

import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import slimeknights.mantle.fluid.FluidAttributes;
import slimeknights.mantle.fluid.InvertedFluid;
import slimeknights.mantle.fluid.texture.FluidTexture;
import slimeknights.mantle.fluid.texture.FluidTextureManager;

import javax.annotation.Nullable;
import java.util.function.Function;

/**
 * Fluid render handler for fluids with {@link FluidAttributes}, using {@link FluidTexture}s from resource packs.
 * Inverted fluids swap in the flowing texture with the "_inverted" suffix when rendered in the world.
 */
public class MantleFluidRenderHandler implements FluidRenderHandler {
  private final Fluid fluid;
  /** Cached sprites from the last reload: still, flowing, plus overlay if defined */
  @Nullable
  private TextureAtlasSprite[] sprites;
  /** Cached sprites using the inverted flowing texture, only used for inverted fluids */
  @Nullable
  private TextureAtlasSprite[] invertedSprites;

  public MantleFluidRenderHandler(Fluid fluid) {
    this.fluid = fluid;
  }

  /** Fills the sprite caches from the given atlas */
  private void loadSprites(Function<ResourceLocation,TextureAtlasSprite> atlas) {
    FluidTexture data = FluidTextureManager.getData(fluid);
    TextureAtlasSprite still = atlas.apply(data.still());
    TextureAtlasSprite flowing = atlas.apply(data.flowing());
    ResourceLocation overlay = data.overlay();
    if (overlay == null) {
      this.sprites = new TextureAtlasSprite[] {still, flowing};
    } else {
      this.sprites = new TextureAtlasSprite[] {still, flowing, atlas.apply(overlay)};
    }
    if (fluid instanceof InvertedFluid) {
      TextureAtlasSprite inverted = atlas.apply(/*? if <1.19.4 {*//*slimeknights.mantle.compat.CompatUtil.withSuffix(data.flowing(), "_inverted")*//*?} else {*/data.flowing().withSuffix("_inverted")/*?}*/);
      if (overlay == null) {
        this.invertedSprites = new TextureAtlasSprite[] {still, inverted};
      } else {
        this.invertedSprites = new TextureAtlasSprite[] {still, inverted, atlas.apply(overlay)};
      }
    }
  }

  @Override
  public void reloadTextures(TextureAtlas textureAtlas) {
    loadSprites(textureAtlas::getSprite);
  }

  @Override
  public TextureAtlasSprite[] getFluidSprites(@Nullable BlockAndTintGetter view, @Nullable BlockPos pos, FluidState state) {
    // inverted fluids only use their inverted texture in the world; with no view there is nothing to invert
    if (view != null && fluid instanceof InvertedFluid) {
      if (invertedSprites == null) {
        loadSprites(Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS));
      }
      return invertedSprites;
    }
    if (sprites == null) {
      loadSprites(Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS));
    }
    return sprites;
  }

  @Override
  public int getFluidColor(@Nullable BlockAndTintGetter view, @Nullable BlockPos pos, FluidState state) {
    return FluidTextureManager.getColor(fluid);
  }

  /**
   * Registers a render handler for every fluid with {@link FluidAttributes} that does not have one yet
   */
  public static void registerAll() {
    for (Fluid fluid : BuiltInRegistries.FLUID) {
      if (FluidAttributes.get(fluid) != null && FluidRenderHandlerRegistry.INSTANCE.get(fluid) == null) {
        FluidRenderHandlerRegistry.INSTANCE.register(fluid, new MantleFluidRenderHandler(fluid));
      }
    }
  }
}
