package slimeknights.mantle.compat;

//? if <1.19 {
/*import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.minecraft.util.StringRepresentable;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

// Codec which also finds a value from its name, as the class of 1.19
public final class EnumCodec<E extends Enum<E> & StringRepresentable> implements Codec<E> {
  private final Codec<E> codec;
  private final Map<String,E> names;

  private EnumCodec(Supplier<E[]> values) {
    this.names = Arrays.stream(values.get()).collect(Collectors.toMap(StringRepresentable::getSerializedName, Function.identity()));
    this.codec = StringRepresentable
      .fromEnum(values, this::byName);
  }

  public static <E extends Enum<E> & StringRepresentable> EnumCodec<E> of(Supplier<E[]> values) {
    return new EnumCodec<>(values);
  }

  @Nullable
  public E byName(@Nullable String name) {
    return this.names.get(name);
  }

  public E byName(@Nullable String name, E fallback) {
    E value = byName(name);
    return value != null ? value : fallback;
  }

  @Override
  public <T> DataResult<Pair<E,T>> decode(DynamicOps<T> ops, T input) {
    return this.codec.decode(ops, input);
  }

  @Override
  public <T> DataResult<T> encode(E input, DynamicOps<T> ops, T prefix) {
    return this.codec.encode(input, ops, prefix);
  }
}
*///?}
