package slimeknights.mantle.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.fluid.EntityFluidContact;

/** Moves living entities in our fluids as in water, see {@link EntityFluidContact} */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
  @ModifyExpressionValue(method = /*? if >=26.1 {*//*{/^? if <26.3 {^/"shouldTravelInFluid", /^?}^/"travelInFluid"/^? if <26.4 {^/, "aiStep"/^?}^/}*//*?} else {*/{"travel", "aiStep"}/*?}*/, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isInWater()Z"))
  private boolean mantle$moveInFluid(boolean inWater) {
    return inWater || EntityFluidContact.get((LivingEntity) (Object) this).isInFluid();
  }

  //? if >=26.3 {
  /*@ModifyExpressionValue(method = "shouldTravelInFluid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isInLiquid()Z"))
  private boolean mantle$travelInFluid(boolean inLiquid) {
    return inLiquid || EntityFluidContact.get((LivingEntity) (Object) this).isInFluid();
  }
  *///?}

  //? if <26.4 {
  /** Height to tell if the jump key makes the entity jump or float */
  @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getFluidHeight(Lnet/minecraft/tags/TagKey;)D"))
  private double mantle$floatInFluid(double height) {
    return Math.max(height, EntityFluidContact.get((LivingEntity) (Object) this).getHeight());
  }
  //?}

  @ModifyExpressionValue(method = "baseTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
  private boolean mantle$drownInFluid(boolean inWater) {
    return inWater || EntityFluidContact.isDrowning((LivingEntity) (Object) this);
  }
}
