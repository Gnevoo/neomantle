package slimeknights.mantle.mixin.client;

//? if >=1.21.2 <1.21.4 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.block.model.BakedOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ItemModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/^* Keeps the overrides of our models, they already include the ones in the JSON ^/
@Mixin(ItemModel.class)
abstract class ItemModelMixin {
  @ModifyExpressionValue(method = "bake", at = @At(value = "INVOKE", target = "Ljava/util/List;isEmpty()Z"))
  private boolean mantle$keepOverrides(boolean original, @Local BakedModel model) {
    return original || model.overrides() != BakedOverrides.EMPTY;
  }
}
*///?}
