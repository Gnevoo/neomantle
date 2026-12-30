package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;

import java.util.Map;

// Minimal 1.20.5+ TypedDataComponent compatibility record.
public record TypedDataComponent<T>(DataComponentType<T> type, T value) {
  @SuppressWarnings("unchecked")
  public static TypedDataComponent<?> fromEntryUnchecked(Map.Entry<DataComponentType<?>, Object> entry) {
    return createUnchecked((DataComponentType<Object>) entry.getKey(), entry.getValue());
  }

  @SuppressWarnings("unchecked")
  public static <T> TypedDataComponent<T> createUnchecked(DataComponentType<T> type, Object value) {
    return new TypedDataComponent<>(type, (T) value);
  }

  public void applyTo(PatchedDataComponentMap map) {
    map.set(type, value);
  }

  public <D> DataResult<D> encodeValue(DynamicOps<D> ops) {
    Codec<T> codec = type.codec();
    return codec == null ? DataResult.error(() -> "Component of type " + type + " is not encodable") : codec.encodeStart(ops, value);
  }

  @Override
  public String toString() {
    return type + "=>" + value;
  }
}
*///?}
