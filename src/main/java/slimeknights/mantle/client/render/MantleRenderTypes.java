package slimeknights.mantle.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
/*? if >=1.17 <26.1 {*/import com.mojang.blaze3d.vertex.VertexFormat.Mode;/*?}*/
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.world.inventory.InventoryMenu;
/*? if <1.21.11 {*/import net.minecraft.client.renderer.RenderStateShard;/*?}*/
import net.minecraft.client.renderer.RenderType;
import slimeknights.mantle.Mantle;

/**
 * Class for render types defined by Mantle
 */
public /*? if >=1.21.5 {*//*abstract *//*?}*/class MantleRenderTypes /*? if <1.21.11 {*/extends RenderType /*?}*/{

  //? if >=1.21.11 {
  /*private MantleRenderTypes() {}
  *///?} elif >=1.21.5 {
  /*private MantleRenderTypes(String name, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, Runnable setupTaskIn, Runnable clearTaskIn) {
    super(name, bufferSize, affectsCrumbling, sortOnUpload, setupTaskIn, clearTaskIn);
  }
  *///?} else {
  private MantleRenderTypes(String name, VertexFormat format, /*? if <1.17 {*//*int*//*?} else {*/Mode/*?}*/ mode, int bufferSize, boolean useDelegate, boolean needsSorting, Runnable setupTaskIn, Runnable clearTaskIn) {
    super(name, format, mode, bufferSize, useDelegate, needsSorting, setupTaskIn, clearTaskIn);
  }
  //?}

  //? if >=1.17 <1.21.2 {
  /** Extension of {@link RenderType#POSITION_COLOR_TEX_LIGHTMAP_SHADER} with fog information based on {@link RenderType#ENTITY_TRANSLUCENT_CULL} */
  public static final RenderStateShard.ShaderStateShard FLUID_SHADER = new RenderStateShard.ShaderStateShard(MantleShaders::getConfiguredFluidShader);
  //?}

  /**
   * Render type used for the fluid renderer.
   * <p>1.21: uses the vanilla {@link RenderType#entityTranslucentCull} shader and {@link DefaultVertexFormat#NEW_ENTITY}
   * format (vertices must include overlay + normal, see {@link FluidRenderer#putTexturedQuad}). The previous custom
   * {@link #FLUID_SHADER} / {@code POSITION_COLOR_TEX_LIGHTMAP} render type was invisible under Iris/Oculus, which only
   * render geometry on render types they recognize; the vanilla entity-translucent shader is fully supported.
   */
  //? if >=26.1 {
  /*public static final RenderType FLUID = net.minecraft.client.renderer.rendertype.RenderTypes./^? if >=26.3 {^//^entityTranslucentCull^//^?} else {^/entityTranslucentCullItemTarget/^?}^/(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS);
  *///?} elif >=1.21.11 {
  /*public static final RenderType FLUID = net.minecraft.client.renderer.rendertype.RenderTypes.itemEntityTranslucentCull(InventoryMenu.BLOCK_ATLAS);
  *///?} else
  public static final RenderType FLUID = entityTranslucentCull(InventoryMenu.BLOCK_ATLAS);

  /**
   * Render type used for the structure renderer
   */
  //? if >=26.2 {
  /*public static final VertexFormat BLOCK_WITH_OVERLAY = DefaultVertexFormat.ENTITY;
  *///?} elif >=1.21 {
  public static final VertexFormat BLOCK_WITH_OVERLAY = VertexFormat.builder()
    .add("Position", VertexFormatElement.POSITION)
    .add("Color", VertexFormatElement.COLOR)
    .add("UV0", VertexFormatElement.UV0)
    .add("UV1", VertexFormatElement.UV1)
    .add("UV2", VertexFormatElement.UV2)
    .add("Normal", VertexFormatElement.NORMAL)
    .padding(1)
    .build();
  //?} elif <1.17 {
  /*public static final VertexFormat BLOCK_WITH_OVERLAY = DefaultVertexFormat.NEW_ENTITY;
  *///?} else {
  /*public static final VertexFormat BLOCK_WITH_OVERLAY = new VertexFormat(com.google.common.collect.ImmutableMap.<String,VertexFormatElement>builder()
    .put("Position", DefaultVertexFormat.ELEMENT_POSITION)
    .put("Color", DefaultVertexFormat.ELEMENT_COLOR)
    .put("UV0", DefaultVertexFormat.ELEMENT_UV0)
    .put("UV1", DefaultVertexFormat.ELEMENT_UV1)
    .put("UV2", DefaultVertexFormat.ELEMENT_UV2)
    .put("Normal", DefaultVertexFormat.ELEMENT_NORMAL)
    .put("Padding", DefaultVertexFormat.ELEMENT_PADDING)
    .build());
  *///?}

  //? if >=26.1 {
  /*public static final RenderType TRANSLUCENT_FULLBRIGHT = RenderType.create(
    Mantle.modId + ":translucent_fullbright",
    net.minecraft.client.renderer.rendertype.RenderSetup./^? if >=26.4 {^//^nonOitBuilder^//^?} else {^/builder/^?}^/(MantleShaders.BLOCK_FULL_BRIGHT)
      .withTexture("Sampler0", net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS)
      .useOverlay()
      /^? if >=26.3 {^//^.withForcedSolidModelPhase()^//^?} elif <26.2 {^/.bufferSize(256)/^?}^/
      .createRenderSetup());
  *///?} elif >=1.21.11 {
  /*public static final RenderType TRANSLUCENT_FULLBRIGHT = RenderType.create(
    Mantle.modId + ":translucent_fullbright",
    net.minecraft.client.renderer.rendertype.RenderSetup.builder(MantleShaders.BLOCK_FULL_BRIGHT)
      .withTexture("Sampler0", InventoryMenu.BLOCK_ATLAS)
      .useOverlay()
      .bufferSize(256)
      .createRenderSetup());
  *///?} elif >=1.21.5 {
  /*public static final RenderType TRANSLUCENT_FULLBRIGHT = create(
    Mantle.modId + ":translucent_fullbright",
    256, false, false,
    MantleShaders.BLOCK_FULL_BRIGHT,
    RenderType.CompositeState.builder()
      .setLightmapState(NO_LIGHTMAP)
      .setOverlayState(OVERLAY)
      .setTextureState(BLOCK_SHEET_MIPPED)
      .createCompositeState(false));
  *///?} elif >=1.21.2 {
  /*public static final RenderType TRANSLUCENT_FULLBRIGHT = create(
    Mantle.modId + ":translucent_fullbright",
    BLOCK_WITH_OVERLAY, Mode.QUADS, 256, false, false,
    RenderType.CompositeState.builder()
      .setShaderState(new RenderStateShard.ShaderStateShard(MantleShaders.BLOCK_FULL_BRIGHT))
      .setLightmapState(new RenderStateShard.LightmapStateShard(false))
      .setOverlayState(OVERLAY)
      .setTextureState(BLOCK_SHEET_MIPPED)
      .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
      .createCompositeState(false));
  *///?} elif <1.17 {
  /*public static final RenderType TRANSLUCENT_FULLBRIGHT = create(
    Mantle.modId + ":translucent_fullbright",
    BLOCK_WITH_OVERLAY, 7, 256, false, false,
    RenderType.CompositeState.builder()
      .setLightmapState(NO_LIGHTMAP)
      .setOverlayState(OVERLAY)
      .setTextureState(BLOCK_SHEET_MIPPED)
      .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
      .createCompositeState(false));
  *///?} else {
  public static final RenderType TRANSLUCENT_FULLBRIGHT = create(
    Mantle.modId + ":translucent_fullbright",
    BLOCK_WITH_OVERLAY, Mode.QUADS, 256, false, false,
    RenderType.CompositeState.builder()
      .setShaderState(new RenderStateShard.ShaderStateShard(MantleShaders::getBlockFullBrightShader))
      .setLightmapState(new RenderStateShard.LightmapStateShard(false))
      .setOverlayState(OVERLAY)
      .setTextureState(BLOCK_SHEET_MIPPED)
      .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
      .createCompositeState(false));
  //?}
}
