package slimeknights.mantle.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.fluid.EntityFluidContact;

/** Makes entities notice our fluids, see {@link EntityFluidContact} */
@Mixin(Entity.class)
public abstract class EntityMixin implements EntityFluidContact.Holder {
  @Unique
  private final EntityFluidContact mantle$fluidContact = new EntityFluidContact();

  @Override
  public EntityFluidContact mantle$getFluidContact() {
    return mantle$fluidContact;
  }

  @ModifyReturnValue(method = /*? if >=26.1 {*//*"updateFluidInteraction"*//*?} else {*/"updateInWaterStateAndDoFluidPushing"/*?}*/, at = @At("RETURN"))
  private boolean mantle$updateFluidContact(boolean inFluid) {
    return mantle$fluidContact.update((Entity) (Object) this) || inFluid;
  }

  @ModifyExpressionValue(method = {"updateSwimming", "isVisuallyCrawling"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;" + /*? if >=26.4 {*//*"isInSwimmableLiquid"*//*?} else {*/"isInWater"/*?}*/ + "()Z"))
  private boolean mantle$swimInFluid(boolean inWater) {
    return inWater || EntityFluidContact.canSwim((Entity) (Object) this);
  }

  @ModifyExpressionValue(method = "updateSwimming", at = {
    @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;" + /*? if >=26.4 {*//*"isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"*//*?} else {*/"isUnderWater()Z"/*?}*/),
    @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;is(Lnet/minecraft/tags/TagKey;)Z")
  })
  private boolean mantle$startSwimming(boolean underWater) {
    return underWater || EntityFluidContact.canSwimUnder((Entity) (Object) this);
  }
}
