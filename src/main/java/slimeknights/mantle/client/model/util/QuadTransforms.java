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
    //? if >=1.21.11 {
    /*((ColoredQuad) (Object) quad).mantle$setColor(argb);
    *///?} else {
    int abgr = argbToAbgr(argb);
    int[] vertices = quad.getVertices();
    for (int i = 0; i < 4; i++) {
      vertices[i * VERTEX_STRIDE + COLOR_OFFSET] = abgr;
    }
    //?}
  }

  //? if >=1.21.6 {
  /*/^* Draws a quad like the renderer does with the parts of the blocks, plus the color of {@link #setColor(BakedQuad, int)} ^/
  public static void emit(net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter emitter, BakedQuad quad, @javax.annotation.Nullable net.minecraft.core.Direction face, net.fabricmc.fabric.api.util.TriState ambientOcclusion) {
    emitter.fromBakedQuad(quad).cullFace(face).ambientOcclusion(ambientOcclusion).shadeMode(net.fabricmc.fabric.api.renderer.v1.mesh.ShadeMode.VANILLA);
    /^? if >=1.21.11 {^/
    /^int color = getColor(quad);
    emitter.color(color, color, color, color);
    ^//^?}^/
    emitter.emit();
  }
  *///?}

  //? if >=1.21.11 {
  /*/^* Gets the color of a quad in AARRGGBB format, {@code -1} for none ^/
  public static int getColor(BakedQuad quad) {
    return ((ColoredQuad) (Object) quad).mantle$getColor();
  }

  /^* Gets the same quad with at least the given light, from 0 to 15. The quads cannot change since this version ^/
  public static BakedQuad withLuminosity(BakedQuad quad, int luminosity) {
    if (luminosity <= quad.lightEmission()) {
      return quad;
    }
    BakedQuad bright = new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(), quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(),
      quad.tintIndex(), quad.direction(), quad.sprite(), quad.shade(), luminosity);
    setColor(bright, getColor(quad));
    return bright;
  }

  /^* Implemented on {@link BakedQuad}, whose vertices have no color since this version ^/
  public interface ColoredQuad {
    int mantle$getColor();

    void mantle$setColor(int argb);
  }
  *///?} else {
  /**
   * Sets the lightmap of all four vertices of the quad in place.
   * @param quad        Quad to modify
   * @param luminosity  Light level in 0..15; values {@code <= 0} are a no-op
   */
  public static void setLuminosity(BakedQuad quad, int luminosity) {
    if (luminosity <= 0) {
      return;
    }
    int light = LightTexture.pack(luminosity, luminosity);
    int[] vertices = quad.getVertices();
    for (int i = 0; i < 4; i++) {
      vertices[i * VERTEX_STRIDE + LIGHT_OFFSET] = light;
    }
  }
  //?}
}
