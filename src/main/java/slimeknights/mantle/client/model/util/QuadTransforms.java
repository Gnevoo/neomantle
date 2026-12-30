package slimeknights.mantle.client.model.util;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.model.BakedQuad;

/** Static helpers to transform {@link BakedQuad} vertex data in place. */
public final class QuadTransforms {
  /** Number of ints per vertex in {@link com.mojang.blaze3d.vertex.DefaultVertexFormat#BLOCK} */
  public static final int VERTEX_STRIDE = 8;
  /** Offset of packed ABGR color within a vertex */
  public static final int COLOR_OFFSET = 3;
  /** Offset of packed U coordinate within a vertex */
  public static final int UV_OFFSET = 4;
  /** Offset of packed lightmap within a vertex */
  public static final int LIGHT_OFFSET = 6;
  /** Offset of packed normal within a vertex */
  public static final int NORMAL_OFFSET = 7;

  private QuadTransforms() {}

  /** Converts an ARGB color to ABGR (or vice versa). */
  public static int argbToAbgr(int color) {
    return (color & 0xFF00FF00)
      | ((color >> 16) & 0x000000FF)
      | ((color << 16) & 0x00FF0000);
  }

  /**
   * Sets the vertex color of all four vertices of the quad in place.
   * @param quad  Quad to modify
   * @param argb  Color in AARRGGBB format; {@code -1} is a no-op
   */
  public static void setColor(BakedQuad quad, int argb) {
    if (argb == -1) {
      return;
    }
    //? if >=26.1 {
    /*((VertexData)(Object)quad).mantle$setColor(argb);
    *///?} else {
    int abgr = argbToAbgr(argb);
    int[] vertices = quad.getVertices();
    for (int i = 0; i < 4; i++) {
      vertices[i * VERTEX_STRIDE + COLOR_OFFSET] = abgr;
    }
    //?}
  }

  /**
   * Sets the lightmap of all four vertices of the quad in place.
   * @param quad        Quad to modify
   * @param luminosity  Light level in 0..15; values {@code <= 0} are a no-op
   */
  public static void setLuminosity(BakedQuad quad, int luminosity) {
    if (luminosity <= 0) {
      return;
    }
    //? if >=26.1 {
    /*((VertexData)(Object)quad).mantle$setLuminosity(luminosity);
    *///?} else {
    int light = LightTexture.pack(luminosity, luminosity);
    int[] vertices = quad.getVertices();
    for (int i = 0; i < 4; i++) {
      vertices[i * VERTEX_STRIDE + LIGHT_OFFSET] = light;
    }
    //?}
  }

  //? if >=26.1 {
  /*/^* Color and light of a quad, which no longer has them in its vertices since Minecraft 26.1. Added to {@link BakedQuad} via mixin ^/
  public interface VertexData {
    int mantle$getColor();

    void mantle$setColor(int argb);

    int mantle$getLuminosity();

    void mantle$setLuminosity(int luminosity);
  }

  /^* Checks if a quad has a color or light of its own ^/
  public static boolean hasVertexData(BakedQuad quad) {
    VertexData data = (VertexData)(Object)quad;
    return data.mantle$getColor() != -1 || data.mantle$getLuminosity() > 0;
  }

  /^* Copies a quad to the emitter with its color and light, without emitting it ^/
  public static void copyTo(BakedQuad quad, net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter emitter) {
    emitter.fromBakedQuad(quad);
    VertexData data = (VertexData)(Object)quad;
    int color = data.mantle$getColor();
    if (color != -1) {
      emitter.multiplyColor(color);
      if (color >>> 24 != 0xFF) {
        emitter.chunkLayer(net.minecraft.client.renderer.chunk.ChunkSectionLayer.TRANSLUCENT).itemRenderType(net.minecraft.client.renderer.Sheets.translucentBlockItemSheet());
      }
    }
    int luminosity = data.mantle$getLuminosity();
    if (luminosity > 0) {
      emitter.minLightmap(LightTexture.pack(luminosity, luminosity));
    }
  }

  /^* Emits all quads of a part of a block with their color and light ^/
  public static void emitPart(net.minecraft.client.renderer.block.model.BlockModelPart part, net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter emitter, java.util.function.Predicate<net.minecraft.core.Direction> cullTest) {
    net.fabricmc.fabric.api.util.TriState ambientOcclusion = part.useAmbientOcclusion() ? net.fabricmc.fabric.api.util.TriState.DEFAULT : net.fabricmc.fabric.api.util.TriState.FALSE;
    for (int i = -1; i < 6; i++) {
      net.minecraft.core.Direction face = i == -1 ? null : net.minecraft.core.Direction.from3DDataValue(i);
      if (!cullTest.test(face)) {
        for (BakedQuad quad : part.getQuads(face)) {
          copyTo(quad, emitter);
          emitter.cullFace(face).ambientOcclusion(ambientOcclusion).emit();
        }
      }
    }
  }

  /^* Gives the baker of Minecraft all it needs from the {@link net.minecraft.client.resources.model.ModelBaker} ^/
  public static final net.minecraft.client.resources.model.ModelBaker FACE_BAKER = new net.minecraft.client.resources.model.ModelBaker() {
    private final Interner interner = new Interner() {
      @Override
      public org.joml.Vector3fc vector(org.joml.Vector3fc vector) {
        return vector;
      }

      @Override
      public BakedQuad.MaterialInfo materialInfo(BakedQuad.MaterialInfo material) {
        return material;
      }
    };

    @Override
    public Interner interner() {
      return interner;
    }

    @Override
    public net.minecraft.client.resources.model.ResolvedModel getModel(net.minecraft.resources.ResourceLocation id) {
      throw new UnsupportedOperationException();
    }

    @Override
    public net.minecraft.client.renderer.block.model.BlockModelPart missingBlockModelPart() {
      throw new UnsupportedOperationException();
    }

    @Override
    public net.minecraft.client.resources.model.sprite.MaterialBaker materials() {
      throw new UnsupportedOperationException();
    }

    @Override
    public <T> T compute(SharedOperationKey<T> key) {
      return key.compute(this);
    }
  };
  *///?}
}
