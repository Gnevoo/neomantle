package slimeknights.mantle.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
//? if >=1.21.6 {
/*import net.minecraft.client.renderer.fog.FogRenderer;
*///?} else {
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.FogRenderer.FogMode;
//?}
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.mantle.client.render.FluidCameraEffects;

/** Applies the fog of our fluids when the camera is inside them */
@Mixin(FogRenderer.class)
abstract class FogRendererMixin {
  //? if >=26.1 {
  /*@com.llamalad7.mixinextras.injector.ModifyReturnValue(method = "setupFog", at = @At("RETURN"))
  private net.minecraft.client.renderer.fog.FogData mantle$fluidFog(net.minecraft.client.renderer.fog.FogData fog, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) Camera camera) {
    FluidCameraEffects.modifyFog(camera, fog);
    Vector3f color = new Vector3f(fog.color.x, fog.color.y, fog.color.z);
    FluidCameraEffects.modifyFogColor(camera, color);
    fog.color.set(color, fog.color.w);
    return fog;
  }
  *///?} elif >=1.21.2 {
  /*@com.llamalad7.mixinextras.injector.ModifyReturnValue(method = "computeFogColor", at = @At("RETURN"))
  private /^? if <1.21.6 {^/static /^?}^/org.joml.Vector4f mantle$fluidFogColor(org.joml.Vector4f original, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) Camera camera) {
    Vector3f color = new Vector3f(original.x, original.y, original.z);
    FluidCameraEffects.modifyFogColor(camera, color);
    return new org.joml.Vector4f(color, original.w);
  }

  /^? if >=1.21.6 {^/
  /^@Inject(method = "setupFog", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;getDevice()Lcom/mojang/blaze3d/systems/GpuDevice;", remap = false))
  private void mantle$fluidFog(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<org.joml.Vector4f> ci, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) Camera camera, @com.llamalad7.mixinextras.sugar.Local net.minecraft.client.renderer.fog.FogData fog) {
    FluidCameraEffects.modifyFog(camera, fog);
  }
  ^//^?} else {^/
  @com.llamalad7.mixinextras.injector.ModifyReturnValue(method = "setupFog", at = @At("RETURN"))
  private static net.minecraft.client.renderer.FogParameters mantle$fluidFog(net.minecraft.client.renderer.FogParameters original, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) Camera camera) {
    return FluidCameraEffects.modifyFog(camera, original);
  }
  /^?}^/
  *///?} else {
  @Shadow
  private static float fogRed;
  @Shadow
  private static float fogGreen;
  @Shadow
  private static float fogBlue;

  @Inject(method = "setupColor", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;clearColor(FFFF)V", remap = false))
  private static void mantle$fluidFogColor(Camera camera, float partialTicks, ClientLevel level, int renderDistance, float darkness, CallbackInfo ci) {
    Vector3f color = new Vector3f(fogRed, fogGreen, fogBlue);
    FluidCameraEffects.modifyFogColor(camera, color);
    fogRed = color.x();
    fogGreen = color.y();
    fogBlue = color.z();
  }

  @Inject(method = "setupFog", at = @At("TAIL"))
  private static void mantle$fluidFog(Camera camera, FogMode mode, float farPlaneDistance, boolean createFog, /*? if >=1.19 {*/float partialTick, /*?}*/CallbackInfo ci) {
    FluidCameraEffects.modifyFog(camera);
  }
  //?}
}
