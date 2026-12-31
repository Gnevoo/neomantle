package slimeknights.mantle.client.render;

//? if >=26.1 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import slimeknights.mantle.fluid.FluidAttributes;
import slimeknights.mantle.fluid.InvertedFluid;
import slimeknights.mantle.fluid.texture.FluidTexture;
import slimeknights.mantle.fluid.texture.FluidTextureManager;

import java.util.HashMap;
import java.util.Map;

/^* Models of the fluids with {@link FluidAttributes}, using {@link FluidTexture}s from resource packs ^/
public class MantleFluidRenderHandler {
  private MantleFluidRenderHandler() {}

  /^* Adds the models of our fluids to those of the game, called via mixin each time resources load ^/
  public static Map<Fluid,FluidModel> addModels(Map<Fluid,FluidModel> models, MaterialBaker materials) {
    // the listener of the textures may run after the models
    FluidTextureManager.reload(Minecraft.getInstance().getResourceManager());
    Map<Fluid,FluidModel> map = new HashMap<>(models);
    for (Fluid fluid : BuiltInRegistries.FLUID) {
      // models registered in Fabric API are added after ours
      if (FluidAttributes.get(fluid) != null && !map.containsKey(fluid)) {
        FluidTexture data = FluidTextureManager.getData(fluid);
        int color = data.color();
        boolean translucent = color >>> 24 != 0xFF;
        ResourceLocation overlay = data.overlay();
        // inverted fluids flow upwards in the world
        ResourceLocation flowing = fluid instanceof InvertedFluid ? data.flowing().withSuffix("_inverted") : data.flowing();
        map.put(fluid, new FluidModel.Unbaked(
          new net.minecraft.client.resources.model.sprite.Material(data.still(), translucent), new net.minecraft.client.resources.model.sprite.Material(flowing, translucent), overlay == null ? null : new net.minecraft.client.resources.model.sprite.Material(overlay, translucent), state -> color
        ).bake(materials, () -> "fluid " + BuiltInRegistries.FLUID.getKey(fluid)));
      }
    }
    return map;
  }

  /^* Gets the still and flowing sprites to draw a fluid outside of the world ^/
  public static TextureAtlasSprite[] getSprites(Fluid fluid) {
    if (FluidAttributes.get(fluid) != null) {
      TextureAtlas atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS);
      FluidTexture data = FluidTextureManager.getData(fluid);
      return new TextureAtlasSprite[] { atlas.getSprite(data.still()), atlas.getSprite(data.flowing()) };
    }
    FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState());
    return new TextureAtlasSprite[] { model.stillMaterial().sprite(), model.flowingMaterial().sprite() };
  }

  public static void registerAll() {}
}
*///?} else {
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

  /*? if >=1.17 {*/@Override/*?}*/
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
        MantleFluidRenderHandler handler = new MantleFluidRenderHandler(fluid);
        FluidRenderHandlerRegistry.INSTANCE.register(fluid, handler);
        //? if <1.17 {
        /*// nothing tells the handlers about a reload, so they look for their sprites again after it
        net.fabricmc.fabric.api.event.client.ClientSpriteRegistryCallback.event(TextureAtlas.LOCATION_BLOCKS).register((atlas, registry) -> {
          handler.sprites = null;
          handler.invertedSprites = null;
        });
        *///?}
      }
    }
  }
}
//?}
