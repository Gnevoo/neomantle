package slimeknights.mantle.client.model.util;

//? if >=1.21.2 {
/*/^? if >=1.21.4 {^//^import slimeknights.mantle.client.model.baked.ForwardingBakedModel;^//^?} else {^/import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;/^?}^/
/^? if >=1.21.4 {^//^import slimeknights.mantle.client.model.item.BakedOverrides;^//^?} else {^/import net.minecraft.client.renderer.block.model.BakedOverrides;/^?}^/
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;

/^* Builder of models with overrides, vanilla ones do not have them since Minecraft 1.21.2 ^/
public class BakedModelBuilder extends SimpleBakedModel.Builder {
  private final BakedOverrides overrides;

  public BakedModelBuilder(boolean useAmbientOcclusion, boolean useBlockLight, boolean isGui3d, ItemTransforms transforms, BakedOverrides overrides) {
    super(useAmbientOcclusion, useBlockLight, isGui3d, transforms);
    this.overrides = overrides;
  }

  @Override
  public BakedModel build() {
    return wrap(super.build(), overrides);
  }

  /^* Adds overrides to a model ^/
  public static BakedModel wrap(BakedModel model, BakedOverrides overrides) {
    return overrides == BakedOverrides.EMPTY ? model : new Baked(model, overrides);
  }

  private static class Baked extends ForwardingBakedModel {
    private final BakedOverrides overrides;

    private Baked(BakedModel model, BakedOverrides overrides) {
      this.wrapped = model;
      this.overrides = overrides;
    }

    @Override
    public BakedOverrides overrides() {
      return overrides;
    }
  }
}
*///?}
