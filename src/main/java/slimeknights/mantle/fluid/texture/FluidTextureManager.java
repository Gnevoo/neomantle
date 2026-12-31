package slimeknights.mantle.fluid.texture;

import com.google.gson.JsonElement;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
//? if <1.20 {
/*import net.minecraft.resources.FileToIdConverter;
import net.minecraft.server.packs.resources.Resource;
import java.io.IOException;
import java.io.Reader;
*///?}
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.data.listener.IEarlySafeManagerReloadListener;
import slimeknights.mantle.data.listener.ReloadListeners;
import slimeknights.mantle.util.JsonHelper;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Manager for handling fluid textures */
public class FluidTextureManager implements IEarlySafeManagerReloadListener {
  /** Folder containing the logic */
  public static final String FOLDER = "mantle/fluid_texture";

  /* Instance data */
  private static final FluidTextureManager INSTANCE = new FluidTextureManager();
  /** Map of still fluid to texture */
  private Map<Fluid,FluidTexture> textures = Collections.emptyMap();
  /** Fallback texture instance */
  private static final FluidTexture FALLBACK = new FluidTexture(ResourceLocation.parse("block/water_still"), ResourceLocation.parse("block/water_flow"), null, null, 0, -1, -1, false, null, 0, 0);

  private FluidTextureManager() {}


  /**
   * Initializes this manager, registering it with the resource manager
   */
  public static void init() {
    ReloadListeners.resources(Mantle.getResource("fluid_texture"), INSTANCE);
  }

  @Override
  public void onReloadSafe(ResourceManager resourceManager) {
    long time = System.nanoTime();
    // fetch JSONs
    Map<ResourceLocation,JsonElement> jsons = new HashMap<>();
    //? if <1.20 {
    /*FileToIdConverter converter = FileToIdConverter.json(FOLDER);
    for (Map.Entry<ResourceLocation, Resource> entry : converter.listMatchingResources(resourceManager).entrySet()) {
      try (Reader reader = entry.getValue().openAsReader()) {
        jsons.put(converter.fileToId(entry.getKey()), GsonHelper.fromJson(JsonHelper.DEFAULT_GSON, reader, JsonElement.class));
      } catch (IOException e) {
        Mantle.logger.error("Couldn't parse data file {}", entry.getKey(), e);
      }
    }
    *///?} else {
    SimpleJsonResourceReloadListener.scanDirectory(resourceManager, FOLDER, JsonHelper.DEFAULT_GSON, jsons);
    //?}

    // start building fluid map
    Map<Fluid, FluidTexture> map = new HashMap<>();

    for (Map.Entry<ResourceLocation,JsonElement> entry : jsons.entrySet()) {
      ResourceLocation id = entry.getKey();
      // first step is to find the matching still fluid, if there is none ignore the file
      if (!BuiltInRegistries.FLUID.containsKey(id)) {
        Mantle.logger.debug("Ignoring fluid texture {} as no fluid exists with that name", id);
      } else {
        try {
          // parse it if valid
          map.put(BuiltInRegistries.FLUID.get(id), FluidTexture.deserialize(GsonHelper.convertToJsonObject(entry.getValue(), "fluid_texture")));
        } catch (RuntimeException e) {
          Mantle.logger.error("Failed to deserialize fluid texture {}", id, e);
        }
      }
    }
    this.textures = map;
    Mantle.logger.info("Loaded {} fluid textures in {} ms", map.size(), (System.nanoTime() - time) / 1000000f);
  }

  /** Loads the textures right away, for those that need them before the listener runs */
  public static void reload(ResourceManager manager) {
    INSTANCE.onReloadSafe(manager);
  }

  /** Gets the texture for the given fluid, using the still fluid's texture for flowing fluids */
  public static FluidTexture getData(Fluid fluid) {
    //? if <26.4 {
    if (fluid instanceof FlowingFluid flowing) {
      fluid = flowing.getSource();
    }
    //?}
    return INSTANCE.textures.getOrDefault(fluid, FALLBACK);
  }

  /** Gets the still texture for the given fluid */
  public static ResourceLocation getStillTexture(Fluid fluid) {
    return getData(fluid).still();
  }

  /** Gets the flowing texture for the given fluid */
  public static ResourceLocation getFlowingTexture(Fluid fluid) {
    return getData(fluid).flowing();
  }

  /** Gets the overlay texture for the given fluid */
  @Nullable
  public static ResourceLocation getOverlayTexture(Fluid fluid) {
    return getData(fluid).overlay();
  }

  /** Gets the camera texture for the given fluid */
  @Nullable
  public static ResourceLocation getCameraTexture(Fluid fluid) {
    return getData(fluid).camera();
  }

  /** Gets the tint color for the given fluid */
  public static int getColor(Fluid fluid) {
    return getData(fluid).color();
  }
}
