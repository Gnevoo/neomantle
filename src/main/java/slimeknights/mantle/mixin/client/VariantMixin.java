package slimeknights.mantle.mixin.client;

//? if >=1.21.5 {
/*import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.Variant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.mantle.client.model.geometry.ModelBaking;

/^* Bakes block variants whose model has a {@link slimeknights.mantle.client.model.geometry.ModelExtension}. ^/
@Mixin(Variant.class)
abstract class VariantMixin {
  @Shadow @Final
  private ResourceLocation modelLocation;
  @Shadow @Final
  private Variant.SimpleModelState modelState;

  @Inject(method = "bake", at = @At("HEAD"), cancellable = true)
  private void mantle$bake(ModelBaker baker, CallbackInfoReturnable<BlockModelPart> cir) {
    ResolvedModel resolved = baker.getModel(modelLocation);
    if (ModelBaking.hasExtension(resolved)) {
      cir.setReturnValue(ModelBaking.bake(resolved, baker, modelState.asModelState()).asPart());
    }
  }
}
*///?}
