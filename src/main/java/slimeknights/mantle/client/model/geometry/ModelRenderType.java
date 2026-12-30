package slimeknights.mantle.client.model.geometry;

import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.Mantle;

import javax.annotation.Nullable;

/** Ways to blend the quads of a model, from the key {@code render_type} */
public enum ModelRenderType {
  SOLID(BlendMode.SOLID),
  CUTOUT(BlendMode.CUTOUT),
  CUTOUT_MIPPED(/*? if >=26.1 {*//*BlendMode.CUTOUT*//*?} else {*/BlendMode.CUTOUT_MIPPED/*?}*/),
  TRANSLUCENT(BlendMode.TRANSLUCENT);

  private final BlendMode blendMode;

  ModelRenderType(BlendMode blendMode) {
    this.blendMode = blendMode;
  }

  public BlendMode getBlendMode() {
    return blendMode;
  }

  /** Gets the type with the given ID, null with a warning if it does not exist. */
  @Nullable
  public static ModelRenderType byId(ResourceLocation id) {
    return switch (id.getPath()) {
      case "solid" -> SOLID;
      case "cutout" -> CUTOUT;
      case "cutout_mipped", "cutout_mipped_all" -> CUTOUT_MIPPED;
      case "translucent", "tripwire" -> TRANSLUCENT;
      default -> {
        Mantle.logger.warn("Ignoring unknown model render type {}", id);
        yield null;
      }
    };
  }
}
