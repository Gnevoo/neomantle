package slimeknights.mantle.client.render;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import org.joml.Vector3f;
import slimeknights.mantle.fluid.FluidAttributes;
import slimeknights.mantle.fluid.texture.FluidTexture;
import slimeknights.mantle.fluid.texture.FluidTextureManager;

import javax.annotation.Nullable;

/** Effects on the screen when the camera is inside one of our fluids */
public final class FluidCameraEffects {
  private FluidCameraEffects() {}

  /** Gets the texture data of the fluid the camera is in, null if not in one of our fluids */
  @Nullable
  private static FluidTexture getTexture(Camera camera) {
    if (!camera.isInitialized()) {
      return null;
    }
    Level level = camera.getEntity().level();
    BlockPos pos = camera.getBlockPosition();
    FluidState state = level.getFluidState(pos);
    if (state.isEmpty() || FluidAttributes.get(state.getType()) == null || camera.getPosition().y >= pos.getY() + state.getHeight(level, pos)) {
      return null;
    }
    return FluidTextureManager.getData(state.getType());
  }

  /** Draws the texture of the fluid over the screen, if it has one */
  public static void renderOverlay(Minecraft minecraft, PoseStack poseStack/*? if >=26.2 {*//*, net.minecraft.client.renderer.SubmitNodeCollector collector*//*?}*/) {
    FluidTexture data = getTexture(minecraft.gameRenderer./*? if >=26.2 {*//*mainCamera()*//*?} else {*/getMainCamera()/*?}*/);
    if (data != null) {
      ResourceLocation overlay = data.camera();
      if (overlay != null) {
        FluidRenderer.renderCamera(minecraft, poseStack, /*? if >=26.2 {*//*collector, *//*?}*/overlay, data.cameraOpacity(), data.color());
      }
    }
  }

  /** Tints the color of the fog */
  public static void modifyFogColor(Camera camera, Vector3f fogColor) {
    FluidTexture data = getTexture(camera);
    if (data != null && data.fogColor() != -1) {
      int color = data.fogColor();
      fogColor.mul(FastColor.ARGB32.red(color) / 255f, FastColor.ARGB32.green(color) / 255f, FastColor.ARGB32.blue(color) / 255f);
    }
  }

  /** Brings the fog closer, never further away than it is */
  //? if >=1.21.6 {
  /*public static void modifyFog(Camera camera, net.minecraft.client.renderer.fog.FogData fog) {
    FluidTexture data = getTexture(camera);
    if (data != null && data.fogShape() != null) {
      // each distance has its own shape
      if (data.fogShape() == FogShape.SPHERE) {
        fog.environmentalStart = Math.min(fog.environmentalStart, data.fogStart());
        fog.environmentalEnd = Math.min(fog.environmentalEnd, data.fogEnd());
      } else {
        fog.renderDistanceStart = Math.min(fog.renderDistanceStart, data.fogStart());
        fog.renderDistanceEnd = Math.min(fog.renderDistanceEnd, data.fogEnd());
      }
      fog.skyEnd = Math.min(fog.skyEnd, data.fogEnd());
      fog.cloudEnd = Math.min(fog.cloudEnd, data.fogEnd());
    }
  }
  *///?} elif >=1.21.2 {
  /*public static net.minecraft.client.renderer.FogParameters modifyFog(Camera camera, net.minecraft.client.renderer.FogParameters fog) {
    FluidTexture data = getTexture(camera);
    if (data == null || data.fogShape() == null) {
      return fog;
    }
    return new net.minecraft.client.renderer.FogParameters(Math.min(fog.start(), data.fogStart()), Math.min(fog.end(), data.fogEnd()), data.fogShape(), fog.red(), fog.green(), fog.blue(), fog.alpha());
  }
  *///?} else {
  public static void modifyFog(Camera camera) {
    FluidTexture data = getTexture(camera);
    if (data != null) {
      FogShape shape = data.fogShape();
      if (shape != null) {
        //? if >=1.18.2
        RenderSystem.setShaderFogShape(shape);
        //? if <1.17 {
        /*slimeknights.mantle.compat.client.OldRender.closerFog(data.fogStart(), data.fogEnd());
        *///?} else {
        RenderSystem.setShaderFogStart(Math.min(RenderSystem.getShaderFogStart(), data.fogStart()));
        RenderSystem.setShaderFogEnd(Math.min(RenderSystem.getShaderFogEnd(), data.fogEnd()));
        //?}
      }
    }
  }
  //?}
}
