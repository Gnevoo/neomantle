package slimeknights.mantle.mixin.client;

//? if >=1.21.5 {
/*import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.mantle.client.model.baked.BakedModel;
import slimeknights.mantle.client.model.item.OverridesItemModel;

import javax.annotation.Nullable;

/^* Stores the resolved {@link BakedModel} on an item layer for {@link OverridesItemModel#getModel} and {@link OverridesItemModel#render}. ^/
@Mixin(ItemStackRenderState.LayerRenderState.class)
abstract class LayerRenderStateMixin implements OverridesItemModel.LayerModelHolder {
  @Unique
  @Nullable
  private BakedModel mantle$model;

  @Override
  @Nullable
  public BakedModel mantle$getModel() {
    return mantle$model;
  }

  @Override
  public void mantle$setModel(@Nullable BakedModel model) {
    this.mantle$model = model;
  }

  @Inject(method = "clear", at = @At("TAIL"))
  private void mantle$clearModel(CallbackInfo ci) {
    this.mantle$model = null;
  }
}
*///?}
