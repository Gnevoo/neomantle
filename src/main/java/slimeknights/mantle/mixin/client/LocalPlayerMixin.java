package slimeknights.mantle.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.fluid.EntityFluidContact;

/** Lets the player sprint, swim and dive in our fluids with the same keys as in water */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
  @ModifyExpressionValue(method = /*? if >=26.1 {*//*{"aiStep", "shouldStopSwimSprinting"}*//*?} elif >=1.21.5 {*//*{"aiStep", "canStartSprinting", "shouldStopRunSprinting", "shouldStopSwimSprinting"}*//*?} else {*/"aiStep"/*?}*/, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isInWater()Z"))
  private boolean mantle$swimInFluid(boolean inWater) {
    return inWater || EntityFluidContact.canSwim((LocalPlayer) (Object) this);
  }

  @ModifyExpressionValue(method = /*? if >=26.1 {*//*"canStartSprinting"*//*?} elif >=1.21.5 {*//*{"canStartSprinting", "shouldStopRunSprinting"}*//*?} else {*/"aiStep"/*?}*/, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUnderWater()Z"))
  private boolean mantle$swimUnderFluid(boolean underWater) {
    return underWater || EntityFluidContact.canSwimUnder((LocalPlayer) (Object) this);
  }

  //? if >=26.1 {
  /*@ModifyExpressionValue(method = "isSprintingPossible", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isInShallowWater()Z"))
  private boolean mantle$inShallowFluid(boolean inShallowWater) {
    LocalPlayer player = (LocalPlayer) (Object) this;
    return inShallowWater || (EntityFluidContact.canSwim(player) && !EntityFluidContact.canSwimUnder(player));
  }
  *///?}
}
