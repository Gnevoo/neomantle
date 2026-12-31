package slimeknights.mantle.client.model.geometry;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import com.mojang.math.Transformation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Transformation of a whole model from the key {@code transform}, applied before the rotation of the block state.
 * <p>It is an object with the optional keys {@code translation} and {@code scale} (3 numbers), {@code left_rotation} (or {@code rotation}) and
 * {@code right_rotation} (or {@code post_rotation}), and {@code origin}. Rotations are a quaternion as 4 numbers, 3 angles in degrees,
 * an object with an angle in degrees by axis, or a list of those objects. The origin is {@code corner}, {@code center}, {@code opposing-corner} or a position in blocks.
 * It may also be just a matrix of 3 rows with 4 numbers.</p>
 * @param matrix  Matrix around the center of the block, as vanilla does with the rotation of block states
 */
public record RootTransform(Matrix4f matrix) {
  /** Distance from the corner of the block to its center */
  private static final Vector3f CENTER = new Vector3f(0.5f, 0.5f, 0.5f);

  /** Applies this transform before that of the model state */
  public ModelState apply(ModelState state) {
    //? if >=1.21.5 {
    /*Transformation combined = new Transformation(state.transformation().getMatrix().mul(matrix, new Matrix4f()));
    return new ModelState() {
      @Override
      public Transformation transformation() {
        return combined;
      }

      @Override
      public org.joml.Matrix4fc faceTransformation(net.minecraft.core.Direction direction) {
        return state.faceTransformation(direction);
      }

      @Override
      public org.joml.Matrix4fc inverseFaceTransformation(net.minecraft.core.Direction direction) {
        return state.inverseFaceTransformation(direction);
      }
    };
    *///?} else {
    //? if <1.19.3 {
    /*Matrix4f product = state.getRotation().getMatrix();
    product.multiply(matrix);
    Transformation combined = new Transformation(product);
    *///?} else
    Transformation combined = new Transformation(state.getRotation().getMatrix().mul(matrix, new Matrix4f()));
    boolean uvLocked = state.isUvLocked();
    return new ModelState() {
      @Override
      public Transformation getRotation() {
        return combined;
      }

      @Override
      public boolean isUvLocked() {
        return uvLocked;
      }
    };
    //?}
  }

  /** Reads the transform from JSON */
  public static RootTransform read(JsonElement json) throws JsonParseException {
    if (json.isJsonArray()) {
      return around(readMatrix(json.getAsJsonArray()), new Vector3f());
    }
    JsonObject object = GsonHelper.convertToJsonObject(json, "transform");
    if (object.has("matrix")) {
      return around(readMatrix(GsonHelper.getAsJsonArray(object, "matrix")), new Vector3f());
    }
    //? if <1.19.3 {
    /*Matrix4f matrix = identity();
    if (object.has("translation")) {
      matrix.translate(readVector(object.get("translation"), "translation"));
    }
    matrix.multiply(readRotation(object, "left_rotation", "rotation"));
    if (object.has("scale")) {
      JsonElement json1 = object.get("scale");
      Vector3f scale = json1.isJsonPrimitive() ? new Vector3f(json1.getAsFloat(), json1.getAsFloat(), json1.getAsFloat()) : readVector(json1, "scale");
      matrix.multiply(Matrix4f.createScaleMatrix(scale.x(), scale.y(), scale.z()));
    }
    matrix.multiply(readRotation(object, "right_rotation", "post_rotation"));
    *///?} else {
    Matrix4f matrix = new Matrix4f();
    if (object.has("translation")) {
      matrix.translate(readVector(object.get("translation"), "translation"));
    }
    matrix.rotate(readRotation(object, "left_rotation", "rotation"));
    if (object.has("scale")) {
      JsonElement scale = object.get("scale");
      matrix.scale(scale.isJsonPrimitive() ? new Vector3f(scale.getAsFloat()) : readVector(scale, "scale"));
    }
    matrix.rotate(readRotation(object, "right_rotation", "post_rotation"));
    //?}
    return around(matrix, object.has("origin") ? readOrigin(object.get("origin")) : new Vector3f(1, 1, 1));
  }

  /** Creates the transform from a matrix around the given point, relative to the corner of the block */
  private static RootTransform around(Matrix4f matrix, Vector3f origin) {
    //? if <1.19.3 {
    /*float x = origin.x() - CENTER.x(), y = origin.y() - CENTER.y(), z = origin.z() - CENTER.z();
    Matrix4f result = Matrix4f.createTranslateMatrix(x, y, z);
    result.multiply(matrix);
    result.multiply(Matrix4f.createTranslateMatrix(-x, -y, -z));
    return new RootTransform(result);
    *///?} else {
    Vector3f offset = origin.sub(CENTER, new Vector3f());
    return new RootTransform(new Matrix4f().translate(offset).mul(matrix).translate(offset.negate()));
    //?}
  }

  //? if <1.19.3 {
  /*private static Matrix4f identity() {
    Matrix4f matrix = new Matrix4f();
    matrix.setIdentity();
    return matrix;
  }
  *///?}

  private static Vector3f readOrigin(JsonElement json) {
    if (json.isJsonArray()) {
      return readVector(json, "origin");
    }
    String name = GsonHelper.convertToString(json, "origin");
    return switch (name) {
      case "corner" -> new Vector3f();
      case "center" -> /*? if <1.19.3 {*//*CENTER.copy()*//*?} else {*/new Vector3f(CENTER)/*?}*/;
      case "opposing-corner" -> new Vector3f(1, 1, 1);
      default -> throw new JsonSyntaxException("Unknown transform origin '" + name + '\'');
    };
  }

  private static Matrix4f readMatrix(JsonArray rows) {
    if (rows.size() != 3) {
      throw new JsonSyntaxException("Transform matrix must have 3 rows, found " + rows.size());
    }
    //? if <1.19.3 {
    /*java.nio.FloatBuffer buffer = java.nio.FloatBuffer.allocate(16);
    for (int row = 0; row < 3; row++) {
      float[] values = readFloats(rows.get(row), "matrix[" + row + ']');
      if (values.length != 4) {
        throw new JsonSyntaxException("Transform matrix rows must have 4 numbers, found " + values.length);
      }
      buffer.put(row * 4, values);
    }
    buffer.put(15, 1);
    //? if <1.17 {
    /^Matrix4f matrix = slimeknights.mantle.compat.client.OldMatrix.fromRows(buffer.array());
    ^///?} else {
    Matrix4f matrix = new Matrix4f();
    matrix.loadTransposed(buffer);
    //?}
    *///?} else {
    Matrix4f matrix = new Matrix4f();
    for (int row = 0; row < 3; row++) {
      float[] values = readFloats(rows.get(row), "matrix[" + row + ']');
      if (values.length != 4) {
        throw new JsonSyntaxException("Transform matrix rows must have 4 numbers, found " + values.length);
      }
      for (int column = 0; column < 4; column++) {
        matrix.setRowColumn(row, column, values[column]);
      }
    }
    //?}
    return matrix;
  }

  private static float[] readFloats(JsonElement json, String name) {
    JsonArray array = GsonHelper.convertToJsonArray(json, name);
    float[] values = new float[array.size()];
    for (int i = 0; i < values.length; i++) {
      values[i] = GsonHelper.convertToFloat(array.get(i), name);
    }
    return values;
  }

  private static Vector3f readVector(JsonElement json, String name) {
    float[] values = readFloats(json, name);
    if (values.length != 3) {
      throw new JsonSyntaxException("Transform " + name + " must have 3 numbers, found " + values.length);
    }
    return new Vector3f(values[0], values[1], values[2]);
  }

  private static Quaternionf readRotation(JsonObject json, String name, String alias) {
    if (json.has(name)) {
      return readRotation(json.get(name), name);
    }
    return json.has(alias) ? readRotation(json.get(alias), alias) : /*? if <1.19.3 {*//*Quaternionf.ONE.copy()*//*?} else {*/new Quaternionf()/*?}*/;
  }

  private static Quaternionf readRotation(JsonElement json, String name) {
    if (json.isJsonObject()) {
      return readAxisRotation(json.getAsJsonObject(), name);
    }
    JsonArray array = GsonHelper.convertToJsonArray(json, name);
    if (!array.isEmpty() && array.get(0).isJsonObject()) {
      Quaternionf rotation = /*? if <1.19.3 {*//*Quaternionf.ONE.copy()*//*?} else {*/new Quaternionf()/*?}*/;
      for (JsonElement element : array) {
        rotation.mul(readAxisRotation(GsonHelper.convertToJsonObject(element, name), name));
      }
      return rotation;
    }
    float[] values = readFloats(json, name);
    return switch (values.length) {
      case 3 -> /*? if <1.17 {*//*slimeknights.mantle.compat.client.OldMatrix.fromXYZ(values[0] * Mth.DEG_TO_RAD, values[1] * Mth.DEG_TO_RAD, values[2] * Mth.DEG_TO_RAD)*//*?} elif <1.19.3 {*//*Quaternionf.fromXYZ(values[0] * Mth.DEG_TO_RAD, values[1] * Mth.DEG_TO_RAD, values[2] * Mth.DEG_TO_RAD)*//*?} else {*/new Quaternionf().rotateXYZ(values[0] * Mth.DEG_TO_RAD, values[1] * Mth.DEG_TO_RAD, values[2] * Mth.DEG_TO_RAD)/*?}*/;
      case 4 -> /*? if <1.19.3 {*//*net.minecraft.Util.make(new Quaternionf(values[0], values[1], values[2], values[3]), Quaternionf::normalize)*//*?} else {*/new Quaternionf(values[0], values[1], values[2], values[3]).normalize()/*?}*/;
      default -> throw new JsonSyntaxException("Transform " + name + " must have 3 angles or 4 numbers, found " + values.length);
    };
  }

  private static Quaternionf readAxisRotation(JsonObject json, String name) {
    if (json.size() != 1) {
      throw new JsonSyntaxException("Transform " + name + " must have a single axis on each object, found " + json.size());
    }
    String axis = json.keySet().iterator().next();
    float angle = GsonHelper.getAsFloat(json, axis) * Mth.DEG_TO_RAD;
    return switch (axis) {
      case "x" -> /*? if <1.19.3 {*//*Vector3f.XP.rotation(angle)*//*?} else {*/new Quaternionf().rotationX(angle)/*?}*/;
      case "y" -> /*? if <1.19.3 {*//*Vector3f.YP.rotation(angle)*//*?} else {*/new Quaternionf().rotationY(angle)/*?}*/;
      case "z" -> /*? if <1.19.3 {*//*Vector3f.ZP.rotation(angle)*//*?} else {*/new Quaternionf().rotationZ(angle)/*?}*/;
      default -> throw new JsonSyntaxException("Unknown rotation axis '" + axis + "' in transform " + name);
    };
  }
}
