package slimeknights.mantle.compat.client;

//? if <1.17 {
/*import com.mojang.math.Matrix4f;
import com.mojang.math.Quaternion;

// Math of the client that the game has since 1.17
public final class OldMatrix {
  private OldMatrix() {}

  // Rotates around X, then Y, then Z, in radians
  public static Quaternion fromXYZ(float x, float y, float z) {
    Quaternion rotation = aroundX(x);
    rotation.mul(aroundY(y));
    rotation.mul(aroundZ(z));
    return rotation;
  }

  // Rotates around Y, then X, then Z, in radians
  public static Quaternion fromYXZ(float y, float x, float z) {
    Quaternion rotation = aroundY(y);
    rotation.mul(aroundX(x));
    rotation.mul(aroundZ(z));
    return rotation;
  }

  private static Quaternion aroundX(float angle) {
    return new Quaternion((float)Math.sin(angle / 2), 0, 0, (float)Math.cos(angle / 2));
  }

  private static Quaternion aroundY(float angle) {
    return new Quaternion(0, (float)Math.sin(angle / 2), 0, (float)Math.cos(angle / 2));
  }

  private static Quaternion aroundZ(float angle) {
    return new Quaternion(0, 0, (float)Math.sin(angle / 2), (float)Math.cos(angle / 2));
  }

  // Makes a matrix from its 16 numbers, row by row
  public static Matrix4f fromRows(float[] rows) {
    Matrix4f matrix = new Matrix4f();
    matrix.m00 = rows[0];
    matrix.m01 = rows[1];
    matrix.m02 = rows[2];
    matrix.m03 = rows[3];
    matrix.m10 = rows[4];
    matrix.m11 = rows[5];
    matrix.m12 = rows[6];
    matrix.m13 = rows[7];
    matrix.m20 = rows[8];
    matrix.m21 = rows[9];
    matrix.m22 = rows[10];
    matrix.m23 = rows[11];
    matrix.m30 = rows[12];
    matrix.m31 = rows[13];
    matrix.m32 = rows[14];
    matrix.m33 = rows[15];
    return matrix;
  }
}
*///?}
