package slimeknights.mantle.mixin.client;

//? if <1.21.4 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.client.model.geometry.ModelExtension;
import slimeknights.mantle.client.model.geometry.ModelRenderType;

/** Keeps the render type of items generated from their layers */
@Mixin(ItemModelGenerator.class)
abstract class ItemModelGeneratorMixin {
  @ModifyReturnValue(method = "generateBlockModel", at = @At("RETURN"))
  private BlockModel mantle$copyRenderType(BlockModel generated, @Local(argsOnly = true) BlockModel model) {
    ModelRenderType renderType = ModelExtension.find(model, ModelExtension::renderType);
    if (renderType != null) {
      ((ModelExtension.Holder)generated).mantle$setExtension(new ModelExtension(null, null, renderType));
    }
    return generated;
  }
}
//?}
