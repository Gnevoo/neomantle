package slimeknights.mantle.mixin.client;

//? if >=1.17 <1.19.3 {
/*import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Same as SheetsMixin, for the models of the signs
@Mixin(ModelLayers.class)
public class ModelLayersMixin {
  @Inject(method = "createSignModelName", at = @At("HEAD"), cancellable = true)
  private static void mantle$useNamespace(WoodType type, CallbackInfoReturnable<ModelLayerLocation> cir) {
    if (type.name().indexOf(':') != -1) {
      ResourceLocation id = new ResourceLocation(type.name());
      cir.setReturnValue(new ModelLayerLocation(new ResourceLocation(id.getNamespace(), "sign/" + id.getPath()), "main"));
    }
  }
}
*///?}
