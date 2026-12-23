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
    int abgr = argbToAbgr(argb);
    int[] vertices = quad.getVertices();
    for (int i = 0; i < 4; i++) {
      vertices[i * VERTEX_STRIDE + COLOR_OFFSET] = abgr;
    }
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
    int light = LightTexture.pack(luminosity, luminosity);
    int[] vertices = quad.getVertices();
    for (int i = 0; i < 4; i++) {
      vertices[i * VERTEX_STRIDE + LIGHT_OFFSET] = light;
    }
  }
}
