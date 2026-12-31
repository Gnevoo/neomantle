package slimeknights.mantle.client.render;

//? if >=1.21.5 {
/*import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderPipelines;
import slimeknights.mantle.Mantle;

/^* Handles any custom shaders registered by Mantle. ^/
public class MantleShaders {
  public static final RenderPipeline BLOCK_FULL_BRIGHT = /^? if <26.4 {^/RenderPipelines.register/^?}^/(
    RenderPipeline.builder(/^? if >=26.1 {^//^RenderPipelines.MATRICES_FOG_SNIPPET^//^?} else {^/RenderPipelines.MATRICES_COLOR_FOG_OFFSET_SNIPPET/^?}^/)
      .withLocation(Mantle.getResource("pipeline/block_fullbright"))
      .withVertexShader(Mantle.getResource("core/block_fullbright"))
      .withFragmentShader(Mantle.getResource("core/block_fullbright"))
      /^? if >=26.2 {^//^.withBindGroupLayout(net.minecraft.client.renderer.BindGroupLayouts.SAMPLER0_SAMPLER1)^//^?} else {^/.withSampler("Sampler0").withSampler("Sampler1")/^?}^/
      /^? if >=26.1 {^//^.withColorTargetState(new com.mojang.blaze3d.pipeline.ColorTargetState(BlendFunction.TRANSLUCENT)).withDepthStencilState(com.mojang.blaze3d.pipeline.DepthStencilState.DEFAULT)^//^?} else {^/.withBlend(BlendFunction.TRANSLUCENT)/^?}^/
      /^? if >=26.2 {^//^.withVertexBinding(0, MantleRenderTypes.BLOCK_WITH_OVERLAY).withPrimitiveTopology(com.mojang.blaze3d.PrimitiveTopology.QUADS)^//^?} else {^/.withVertexFormat(MantleRenderTypes.BLOCK_WITH_OVERLAY, VertexFormat.Mode.QUADS)/^?}^/
      .build()
  );
}
*///?} elif >=1.21.2 {
/*import net.minecraft.client.renderer.ShaderDefines;
import net.minecraft.client.renderer.ShaderProgram;
import slimeknights.mantle.Mantle;

/^* Handles any custom shaders registered by Mantle. ^/
public class MantleShaders {
  public static final ShaderProgram BLOCK_FULL_BRIGHT = new ShaderProgram(Mantle.getResource("core/block_fullbright"), MantleRenderTypes.BLOCK_WITH_OVERLAY, ShaderDefines.EMPTY);
}
*///?} elif <1.17 {
/*/^* The game had no shaders, so its own render types are used ^/
public class MantleShaders {
  public static void init() {}
}
*///?} else {
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import lombok.Getter;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.config.Config;

import javax.annotation.Nullable;

/** Handles any custom shaders registered by Mantle. */
public class MantleShaders {
  @Nullable
  @Getter
  private static ShaderInstance blockFullBrightShader;
  @Nullable
  @Getter
  private static ShaderInstance fluidShader;

  /** Gets the shader to use for {@link MantleRenderTypes#FLUID_SHADER}, checking the config option to select which shader to use. */
  @Nullable
  public static ShaderInstance getConfiguredFluidShader() {
    if (Config.ENABLE_FLUID_FOG_FIX.get()) {
      return fluidShader;
    }
    return Config.FLUID_USE_TEXT_SHADER.get() ? GameRenderer.getRendertypeTextShader() : GameRenderer.getPositionColorTexLightmapShader();
  }

  /** Registers the shaders, call from the client initializer */
  public static void init() {
    CoreShaderRegistrationCallback.EVENT.register(context -> {
      context.register(Mantle.getResource("block_fullbright"), DefaultVertexFormat.BLOCK, shader -> blockFullBrightShader = shader);
      context.register(Mantle.getResource("fluid"), DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, shader -> fluidShader = shader);
    });
  }
}
//?}
