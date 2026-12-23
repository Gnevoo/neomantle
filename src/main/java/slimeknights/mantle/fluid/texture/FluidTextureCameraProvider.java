package slimeknights.mantle.fluid.texture;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.level.material.Fluid;
import slimeknights.mantle.data.client.DeanimateTextureGenerator;

import java.util.Map.Entry;
import java.util.Set;

/** Generates fluid camera textures using the first frame of the still texture */
public class FluidTextureCameraProvider extends DeanimateTextureGenerator {
  private final AbstractFluidTextureProvider provider;
  /** Fluids from the provider to ignore */
  private final Set<Fluid> skip;

  public FluidTextureCameraProvider(PackOutput packOutput, ResourceProvider resourceProvider, AbstractFluidTextureProvider provider, Set<Fluid> skip) {
    super(packOutput, resourceProvider);
    this.provider = provider;
    this.skip = skip;
  }

  public FluidTextureCameraProvider(PackOutput packOutput, ResourceProvider resourceProvider, AbstractFluidTextureProvider provider) {
    this(packOutput, resourceProvider, provider, Set.of());
  }

  @Override
  protected void addTextures() {
    for (Entry<Fluid, FluidTexture.Builder> entry : provider.getAllTextures().entrySet()) {
      if (!skip.contains(entry.getKey())) {
        FluidTexture.Builder builder = entry.getValue();
        ResourceLocation camera = builder.getCamera();
        if (camera != null) {
          deanimate(builder.getStill(), camera);
        }
      }
    }
  }

  @Override
  public String getName() {
    return "Fluid texture camera provider";
  }
}
