package slimeknights.mantle.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.fluid.EntityFluidContact;

/** Makes items float in our fluids, see {@link EntityFluidContact} */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
  @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;isInWater()Z"))
  private boolean mantle$floatInFluid(boolean inWater) {
    return inWater || EntityFluidContact.get((ItemEntity) (Object) this).isInFluid();
  }

  @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;getFluidHeight(Lnet/minecraft/tags/TagKey;)D"))
  private double mantle$fluidHeight(double height) {
    return Math.max(height, EntityFluidContact.get((ItemEntity) (Object) this).getHeight());
  }
}
