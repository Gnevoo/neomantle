package slimeknights.mantle.mixin.client;

//? if >=1.21.5 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.SingleVariant;
import net.minecraft.client.renderer.block.model.Variant;
import net.minecraft.client.resources.model.ModelBaker;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import slimeknights.mantle.client.model.geometry.ModelBaking;

/^* Returns Mantle baked models directly as {@link BlockStateModel} so dynamic block models receive world context. ^/
@Mixin(SingleVariant.Unbaked.class)
abstract class SingleVariantUnbakedMixin {
  @Shadow @Final
  private Variant variant;

  @WrapMethod(method = "bake")
  private BlockStateModel mantle$bake(ModelBaker baker, Operation<BlockStateModel> original) {
    if (ModelBaking.hasExtension(baker.getModel(variant.modelLocation())) && variant.bake(baker) instanceof slimeknights.mantle.client.model.baked.BakedModel.Part part) {
      return part.model();
    }
    return original.call(baker);
  }
}
*///?}
