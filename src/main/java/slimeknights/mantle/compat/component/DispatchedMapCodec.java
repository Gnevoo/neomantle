package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;

import java.util.Collections;
import java.util.Map;
import java.util.function.Function;

// DFU 6 replacement for DFU 7's Codec.dispatchedMap.
final class DispatchedMapCodec<K, V> implements Codec<Map<K, V>> {
  private final Codec<K> keyCodec;
  private final Function<K, Codec<? extends V>> valueCodecFunction;

  DispatchedMapCodec(Codec<K> keyCodec, Function<K, Codec<? extends V>> valueCodecFunction) {
    this.keyCodec = keyCodec;
    this.valueCodecFunction = valueCodecFunction;
  }

  @Override
  public <T> DataResult<Pair<Map<K, V>, T>> decode(DynamicOps<T> ops, T input) {
    return ops.getMap(input).flatMap(map -> decodeMap(ops, map)).map(m -> Pair.of(m, input));
  }

  private <T> DataResult<Map<K, V>> decodeMap(DynamicOps<T> ops, MapLike<T> input) {
    Map<K, V> entries = new Object2ObjectArrayMap<>();
    DataResult<Map<K, V>> result = DataResult.success(entries);
    input.entries().forEach(pair -> {
      DataResult<K> keyRes = keyCodec.parse(ops, pair.getFirst());
      DataResult<? extends V> valRes = keyRes.flatMap(k -> {
        try {
          return valueCodecFunction.apply(k).parse(ops, pair.getSecond());
        } catch (RuntimeException e) {
          return DataResult.error(e::getMessage);
        }
      });
      if (keyRes.result().isPresent() && valRes.result().isPresent()) {
        entries.put(keyRes.result().get(), valRes.result().get());
      }
    });
    // Re-check for any errors to report them cleanly
    java.util.List<String> errors = new java.util.ArrayList<>();
    input.entries().forEach(pair -> {
      DataResult<K> keyRes = keyCodec.parse(ops, pair.getFirst());
      if (keyRes.error().isPresent()) {
        errors.add(keyRes.error().get().message());
      } else {
        K k = keyRes.result().get();
        DataResult<? extends V> valRes;
        try {
          valRes = valueCodecFunction.apply(k).parse(ops, pair.getSecond());
        } catch (RuntimeException e) {
          errors.add(e.getMessage());
          return;
        }
        if (valRes.error().isPresent()) {
          errors.add(valRes.error().get().message());
        }
      }
    });
    if (!errors.isEmpty()) {
      return DataResult.error(() -> String.join("; ", errors), Collections.unmodifiableMap(entries));
    }
    return result.map(Collections::unmodifiableMap);
  }

  @SuppressWarnings("unchecked")
  @Override
  public <T> DataResult<T> encode(Map<K, V> input, DynamicOps<T> ops, T prefix) {
    RecordBuilder<T> builder = ops.mapBuilder();
    for (Map.Entry<K, V> entry : input.entrySet()) {
      K key = entry.getKey();
      Codec<V> valCodec = (Codec<V>) valueCodecFunction.apply(key);
      builder.add(keyCodec.encodeStart(ops, key), valCodec.encodeStart(ops, entry.getValue()));
    }
    return builder.build(prefix);
  }
}
*///?}
