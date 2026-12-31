package slimeknights.mantle.mixin.client;

//? if >=26.1 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.FluidStateModelSet;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.client.render.MantleFluidRenderHandler;

import java.util.Map;

/^* Adds the fluids that take their textures from resource packs ^/
@Mixin(FluidStateModelSet.class)
abstract class FluidStateModelSetMixin {
  @ModifyReturnValue(method = "bake", at = @At("RETURN"))
  private static Map<Fluid,FluidModel> mantle$addFluids(Map<Fluid,FluidModel> models, @Local(argsOnly = true) MaterialBaker materials) {
    return MantleFluidRenderHandler.addModels(models, materials);
  }
}
*///?}
