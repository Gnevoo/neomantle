package slimeknights.mantle.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.mantle.client.render.FluidCameraEffects;

/** Draws the overlay of our fluids when the camera is inside them */
@Mixin(ScreenEffectRenderer.class)
abstract class ScreenEffectRendererMixin {
  //? if >=1.21.6 {
  /*//? if <26.3 {
  @org.spongepowered.asm.mixin.Shadow
  @org.spongepowered.asm.mixin.Final
  private Minecraft minecraft;
  //?}

  //? if >=26.3 {
  /^@Inject(method = "submit", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/state/level/PlayerRenderState;waterOverlay:Lnet/minecraft/client/renderer/state/level/PlayerRenderState$WaterOverlay;", ordinal = 0))
  private void mantle$fluidOverlay(float partialTicks, net.minecraft.client.renderer.SubmitNodeCollector collector, net.minecraft.client.renderer.state.level.PlayerRenderState player, net.minecraft.client.renderer.state.level.CameraRenderState camera, boolean hideGui, CallbackInfo ci, @com.llamalad7.mixinextras.sugar.Local PoseStack poseStack) {
    FluidCameraEffects.renderOverlay(Minecraft.getInstance(), poseStack, collector);
  }
  ^///?} elif >=26.1 {
  /^@Inject(method = /^¹? if >=26.2 {¹^//^¹"submit"¹^//^¹?} else {¹^/"renderScreenEffect"/^¹?}¹^/, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderItemActivationAnimation(Lcom/mojang/blaze3d/vertex/PoseStack;FLnet/minecraft/client/renderer/SubmitNodeCollector;)V"))
  private void mantle$fluidOverlay(boolean firstPerson, boolean sleeping, float partialTicks, net.minecraft.client.renderer.SubmitNodeCollector collector, boolean hideGui, CallbackInfo ci, @com.llamalad7.mixinextras.sugar.Local PoseStack poseStack) {
    if (firstPerson && !sleeping && minecraft.player != null && !minecraft.player.isSpectator()) {
      FluidCameraEffects.renderOverlay(minecraft, poseStack/^¹? if >=26.2 {¹^//^¹, collector¹^//^¹?}¹^/);
    }
  }
  ^///?} else {
  @Inject(method = "renderScreenEffect", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Options;hideGui:Z"))
  private void mantle$fluidOverlay(boolean sleeping, float partialTicks, /^? if >=1.21.9 {^//^net.minecraft.client.renderer.SubmitNodeCollector collector, ^//^?}^/CallbackInfo ci, @com.llamalad7.mixinextras.sugar.Local PoseStack poseStack) {
    if (!sleeping && minecraft.options.getCameraType().isFirstPerson() && minecraft.player != null && !minecraft.player.isSpectator()) {
      FluidCameraEffects.renderOverlay(minecraft, poseStack);
    }
  }
  //?}
  *///?} else {
  @Inject(method = "renderScreenEffect", at = @At("TAIL"))
  private static void mantle$fluidOverlay(Minecraft minecraft, PoseStack poseStack, /*? if >=1.21.4 {*//*net.minecraft.client.renderer.MultiBufferSource buffer, *//*?}*/CallbackInfo ci) {
    if (minecraft.player != null && !minecraft.player.isSpectator()) {
      FluidCameraEffects.renderOverlay(minecraft, poseStack);
    }
  }
  //?}
}
