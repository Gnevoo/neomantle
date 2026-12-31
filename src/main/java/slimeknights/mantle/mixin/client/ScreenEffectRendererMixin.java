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
  @Inject(method = "renderScreenEffect", at = @At("TAIL"))
  private static void mantle$fluidOverlay(Minecraft minecraft, PoseStack poseStack, /*? if >=1.21.4 {*//*net.minecraft.client.renderer.MultiBufferSource buffer, *//*?} else {*//*?}*/CallbackInfo ci) {
    if (minecraft.player != null && !minecraft.player.isSpectator()) {
      FluidCameraEffects.renderOverlay(minecraft, poseStack);
    }
  }
}
