package slimeknights.mantle.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.FogRenderer.FogMode;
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
    fogRed = color.x;
    fogGreen = color.y;
    fogBlue = color.z;
  }

  @Inject(method = "setupFog", at = @At("TAIL"))
  private static void mantle$fluidFog(Camera camera, FogMode mode, float farPlaneDistance, boolean createFog, float partialTick, CallbackInfo ci) {
    FluidCameraEffects.modifyFog(camera);
  }
}
