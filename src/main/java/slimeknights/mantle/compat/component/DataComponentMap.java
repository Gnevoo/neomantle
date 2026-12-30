package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.google.common.collect.Iterators;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Spliterators;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

// Minimal 1.20.5+ DataComponentMap compatibility interface.
public interface DataComponentMap extends Iterable<TypedDataComponent<?>> {
  DataComponentMap EMPTY = new DataComponentMap() {
    @Nullable
    @Override
    public <T> T get(DataComponentType<? extends T> type) {
      return null;
    }

    @Override
    public Set<DataComponentType<?>> keySet() {
      return Set.of();
    }

    @Override
    public Iterator<TypedDataComponent<?>> iterator() {
      return Collections.emptyIterator();
    }
  };

  Codec<DataComponentType<?>> TYPE_CODEC = ResourceLocation.CODEC.comapFlatMap(
    id -> {
      DataComponentRegistry.ensureInitialized();
      DataComponentType<?> type = DataComponentRegistry.REGISTRY.get(id);
      return type != null ? DataResult.success(type) : DataResult.error(() -> "Unknown data component: " + id);
    },
    type -> {
      DataComponentRegistry.ensureInitialized();
      return Objects.requireNonNull(DataComponentRegistry.REGISTRY.getKey(type), "Unregistered data component: " + type);
    }
  );

  Codec<DataComponentMap> CODEC = new DispatchedMapCodec<DataComponentType<?>, Object>(TYPE_CODEC, DataComponentType::codecOrThrow)
    .xmap(DataComponentMap::ofMap, DataComponentMap::toMap);

  static DataComponentMap ofMap(Map<DataComponentType<?>, Object> map) {
    if (map.isEmpty()) {
      return EMPTY;
    }
    Reference2ObjectMap<DataComponentType<?>, Object> copy = map.size() < 8
      ? new Reference2ObjectArrayMap<>(map)
      : new Reference2ObjectOpenHashMap<>(map);
    return new SimpleMap(copy);
  }

  private static Map<DataComponentType<?>, Object> toMap(DataComponentMap map) {
    Reference2ObjectMap<DataComponentType<?>, Object> out = new Reference2ObjectArrayMap<>(map.size());
    for (TypedDataComponent<?> comp : map) {
      if (!comp.type().isTransient()) {
        out.put(comp.type(), comp.value());
      }
    }
    return out;
  }

  static DataComponentMap composite(DataComponentMap map1, DataComponentMap map2) {
    return new DataComponentMap() {
      @Nullable
      @Override
      public <T> T get(DataComponentType<? extends T> type) {
        T val = map2.get(type);
        return val != null ? val : map1.get(type);
      }

      @Override
      public Set<DataComponentType<?>> keySet() {
        return Sets.union(map1.keySet(), map2.keySet());
      }
    };
  }

  static Builder builder() {
    return new Builder();
  }

  @Nullable
  <T> T get(DataComponentType<? extends T> type);

  Set<DataComponentType<?>> keySet();

  default boolean has(DataComponentType<?> type) {
    return get(type) != null;
  }

  default <T> T getOrDefault(DataComponentType<? extends T> type, T defaultValue) {
    T value = get(type);
    return value != null ? value : defaultValue;
  }

  @Nullable
  default <T> TypedDataComponent<T> getTyped(DataComponentType<T> type) {
    T value = get(type);
    return value != null ? new TypedDataComponent<>(type, value) : null;
  }

  @Override
  default Iterator<TypedDataComponent<?>> iterator() {
    return Iterators.transform(keySet().iterator(), type -> Objects.requireNonNull(getTyped(type)));
  }

  default Stream<TypedDataComponent<?>> stream() {
    return StreamSupport.stream(Spliterators.spliterator(iterator(), size(), 1345), false);
  }

  default int size() {
    return keySet().size();
  }

  default boolean isEmpty() {
    return size() == 0;
  }

  default DataComponentMap filter(Predicate<DataComponentType<?>> predicate) {
    DataComponentMap self = this;
    return new DataComponentMap() {
      @Nullable
      @Override
      public <T> T get(DataComponentType<? extends T> type) {
        return predicate.test(type) ? self.get(type) : null;
      }

      @Override
      public Set<DataComponentType<?>> keySet() {
        return Sets.filter(self.keySet(), predicate::test);
      }
    };
  }

  final class Builder {
    private final Reference2ObjectMap<DataComponentType<?>, Object> map = new Reference2ObjectArrayMap<>();

    Builder() {}

    public <T> Builder set(DataComponentType<T> type, @Nullable T value) {
      if (value == null) {
        map.remove(type);
      } else {
        map.put(type, value);
      }
      return this;
    }

    public Builder addAll(DataComponentMap other) {
      for (TypedDataComponent<?> comp : other) {
        map.put(comp.type(), comp.value());
      }
      return this;
    }

    public DataComponentMap build() {
      if (map.isEmpty()) {
        return EMPTY;
      }
      Reference2ObjectMap<DataComponentType<?>, Object> copy = map.size() < 8
        ? new Reference2ObjectArrayMap<>(map)
        : new Reference2ObjectOpenHashMap<>(map);
      return new SimpleMap(copy);
    }
  }

  final class SimpleMap implements DataComponentMap {
    private final Reference2ObjectMap<DataComponentType<?>, Object> map;

    SimpleMap(Reference2ObjectMap<DataComponentType<?>, Object> map) {
      this.map = map;
    }

    @SuppressWarnings("unchecked")
    @Nullable
    @Override
    public <T> T get(DataComponentType<? extends T> type) {
      return (T) map.get(type);
    }

    @Override
    public boolean has(DataComponentType<?> type) {
      return map.containsKey(type);
    }

    @Override
    public Set<DataComponentType<?>> keySet() {
      return map.keySet();
    }

    @Override
    public Iterator<TypedDataComponent<?>> iterator() {
      return Iterators.transform(Reference2ObjectMaps.fastIterator(map), TypedDataComponent::fromEntryUnchecked);
    }

    @Override
    public int size() {
      return map.size();
    }

    @Override
    public boolean equals(Object obj) {
      if (this == obj) {
        return true;
      }
      if (obj instanceof SimpleMap other) {
        return map.equals(other.map);
      }
      if (obj instanceof DataComponentMap other) {
        if (size() != other.size()) {
          return false;
        }
        for (Map.Entry<DataComponentType<?>, Object> entry : map.entrySet()) {
          if (!Objects.equals(entry.getValue(), other.get(entry.getKey()))) {
            return false;
          }
        }
        return true;
      }
      return false;
    }

    @Override
    public int hashCode() {
      return map.hashCode();
    }

    @Override
    public String toString() {
      return map.toString();
    }
  }
}
*///?}
