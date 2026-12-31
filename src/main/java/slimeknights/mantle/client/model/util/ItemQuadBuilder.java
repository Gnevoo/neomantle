package slimeknights.mantle.client.model.util;

import com.mojang.math.Transformation;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import javax.annotation.Nullable;

/** Collects four vertices and builds a {@link BakedQuad} in {@link com.mojang.blaze3d.vertex.DefaultVertexFormat#BLOCK} layout. */
public class ItemQuadBuilder {
  private final TextureAtlasSprite sprite;
  private final int tintIndex;
  @Nullable
  private final Matrix4f positionMatrix;
  @Nullable
  private final Matrix3f normalMatrix;
  private final Vector4f posScratch = new Vector4f();
  private final Vector3f normalScratch = new Vector3f();

  //? if >=1.21.11 {
  /*private Vector3f[] positions = new Vector3f[4];
  private final long[] uvs = new long[4];
  private int color = -1;
  private int light = 0;
  *///?} else {
  private int[] vertices = new int[4 * QuadTransforms.VERTEX_STRIDE];
  //?}
  private int vertexIndex = 0;

  /**
   * Creates a quad builder for the given sprite, tint index, and vertex transform.
   * @param sprite     Sprite of the resulting quads
   * @param tintIndex  Tint index, or {@code -1} for no tint
   * @param transform  Vertex transformation matrix
   */
  public ItemQuadBuilder(TextureAtlasSprite sprite, int tintIndex, Transformation transform) {
    this.sprite = sprite;
    this.tintIndex = tintIndex;
    if (Transformation.identity().equals(transform)) {
      this.positionMatrix = null;
      this.normalMatrix = null;
    } else {
      this.positionMatrix = new Matrix4f(transform.getMatrix());
      //? if <1.19.3 {
      /*this.normalMatrix = new Matrix3f(this.positionMatrix);
      this.normalMatrix.invert();
      this.normalMatrix.transpose();
      *///?} else
      this.normalMatrix = new Matrix3f(this.positionMatrix).invert().transpose();
    }
  }

  /**
   * Appends a vertex to the current quad.
   * @param x           X position
   * @param y           Y position
   * @param z           Z position
   * @param u           Texture U coordinate
   * @param v           Texture V coordinate
   * @param nx          Normal X
   * @param ny          Normal Y
   * @param nz          Normal Z
   * @param argb        Color in AARRGGBB format
   * @param luminosity  Extra light level in 0..15
   */
  public ItemQuadBuilder vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz, int argb, int luminosity) {
    if (vertexIndex >= 4) {
      throw new IllegalStateException("Quad already has 4 vertices");
    }
    if (positionMatrix != null) {
      posScratch.set(x, y, z, 1f);
      /*? if <1.19.3 {*//*posScratch.transform(positionMatrix)*//*?} else {*/positionMatrix.transform(posScratch)/*?}*/;
      x = posScratch.x();
      y = posScratch.y();
      z = posScratch.z();
    }
    if (normalMatrix != null) {
      normalScratch.set(nx, ny, nz);
      /*? if <1.19.3 {*//*normalScratch.transform(normalMatrix)*//*?} else {*/normalMatrix.transform(normalScratch)/*?}*/;
      if (/*? if <1.19.3 {*//*normalScratch.dot(normalScratch) > 0*//*?} else {*/normalScratch.lengthSquared() > 0/*?}*/) {
        normalScratch.normalize();
      }
      nx = normalScratch.x();
      ny = normalScratch.y();
      nz = normalScratch.z();
    }
    //? if >=1.21.11 {
    /*positions[vertexIndex] = new Vector3f(x, y, z);
    uvs[vertexIndex] = net.minecraft.client.model.geom.builders.UVPair.pack(u, v);
    // every caller uses the same color and light in the whole quad
    color = argb;
    light = Math.max(luminosity, 0);
    *///?} else {
    int offset = vertexIndex * QuadTransforms.VERTEX_STRIDE;
    vertices[offset] = Float.floatToRawIntBits(x);
    vertices[offset + 1] = Float.floatToRawIntBits(y);
    vertices[offset + 2] = Float.floatToRawIntBits(z);
    vertices[offset + QuadTransforms.COLOR_OFFSET] = QuadTransforms.argbToAbgr(argb);
    vertices[offset + QuadTransforms.UV_OFFSET] = Float.floatToRawIntBits(u);
    vertices[offset + QuadTransforms.UV_OFFSET + 1] = Float.floatToRawIntBits(v);
    vertices[offset + QuadTransforms.LIGHT_OFFSET] = luminosity > 0 ? LightTexture.pack(luminosity, luminosity) : 0;
    vertices[offset + QuadTransforms.NORMAL_OFFSET] = packNormal(nx, ny, nz);
    //?}
    vertexIndex++;
    return this;
  }

  /**
   * Builds a {@link BakedQuad} from the four collected vertices and resets the builder for the next quad.
   * @param direction  Unrotated face direction
   */
  public BakedQuad build(Direction direction) {
    if (vertexIndex != 4) {
      throw new IllegalStateException("Expected 4 vertices for a quad, got " + vertexIndex);
    }
    Direction facing = positionMatrix != null ? Direction.rotate(positionMatrix, direction) : direction;
    //? if >=26.1 {
    /*BakedQuad quad = new BakedQuad(positions[0], positions[1], positions[2], positions[3], uvs[0], uvs[1], uvs[2], uvs[3], facing,
      BakedQuad.MaterialInfo.of(new net.minecraft.client.resources.model.sprite.Material.Baked(sprite, false), sprite.contents().transparency(), tintIndex, /^? if >=26.3 {^//^null^//^?} else {^/true/^?}^/, 0));
    // all vertices have the same color and light
    QuadTransforms.setColor(quad, color);
    QuadTransforms.setLuminosity(quad, light);
    positions = new Vector3f[4];
    *///?} elif >=1.21.11 {
    /*BakedQuad quad = new BakedQuad(positions[0], positions[1], positions[2], positions[3], uvs[0], uvs[1], uvs[2], uvs[3], tintIndex, facing, sprite, true, light);
    QuadTransforms.setColor(quad, color);
    positions = new Vector3f[4];
    *///?} else {
    BakedQuad quad = new BakedQuad(vertices, tintIndex, facing, sprite, true/*? if >=1.21.2 {*//*, 0*//*?} else {*//*?}*/);
    vertices = new int[4 * QuadTransforms.VERTEX_STRIDE];
    //?}
    vertexIndex = 0;
    return quad;
  }

  private static int packNormal(float x, float y, float z) {
    int bx = ((int)(Mth.clamp(x, -1f, 1f) * 127f)) & 0xFF;
    int by = ((int)(Mth.clamp(y, -1f, 1f) * 127f)) & 0xFF;
    int bz = ((int)(Mth.clamp(z, -1f, 1f) * 127f)) & 0xFF;
    return bx | (by << 8) | (bz << 16);
  }
}
