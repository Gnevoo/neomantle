package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMaps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import slimeknights.mantle.compat.network.RegistryFriendlyByteBuf;
import slimeknights.mantle.compat.network.StreamCodec;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

// Minimal 1.20.5+ DataComponentPatch compatibility class.
public final class DataComponentPatch {
  public static final DataComponentPatch EMPTY = new DataComponentPatch(Reference2ObjectMaps.emptyMap());

  public static final Codec<DataComponentPatch> CODEC = new DispatchedMapCodec<PatchKey, Object>(PatchKey.CODEC, PatchKey::valueCodec).xmap(
    map -> {
      if (map.isEmpty()) {
        return EMPTY;
      }
      Reference2ObjectMap<DataComponentType<?>, Optional<?>> result = new Reference2ObjectArrayMap<>(map.size());
      for (Map.Entry<PatchKey, ?> entry : map.entrySet()) {
        PatchKey key = entry.getKey();
        if (key.removed()) {
          result.put(key.type(), Optional.empty());
        } else {
          result.put(key.type(), Optional.of(entry.getValue()));
        }
      }
      return new DataComponentPatch(result);
    },
    patch -> {
      Reference2ObjectMap<PatchKey, Object> result = new Reference2ObjectArrayMap<>(patch.map.size());
      for (Map.Entry<DataComponentType<?>, Optional<?>> entry : Reference2ObjectMaps.fastIterable(patch.map)) {
        DataComponentType<?> type = entry.getKey();
        if (!type.isTransient()) {
          Optional<?> value = entry.getValue();
          if (value.isPresent()) {
            result.put(new PatchKey(type, false), value.get());
          } else {
            result.put(new PatchKey(type, true), Unit.INSTANCE);
          }
        }
      }
      return result;
    }
  );

  public static final StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch> STREAM_CODEC = new StreamCodec<>() {
    @Override
    public DataComponentPatch decode(RegistryFriendlyByteBuf buffer) {
      DataComponentRegistry.ensureInitialized();
      int addedCount = buffer.readVarInt();
      int removedCount = buffer.readVarInt();
      if (addedCount == 0 && removedCount == 0) {
        return EMPTY;
      }
      Reference2ObjectMap<DataComponentType<?>, Optional<?>> map = new Reference2ObjectArrayMap<>(addedCount + removedCount);
      for (int i = 0; i < addedCount; i++) {
        ResourceLocation id = buffer.readResourceLocation();
        DataComponentType<?> type = DataComponentRegistry.REGISTRY.get(id);
        if (type == null) {
          throw new DecoderException("Unknown data component type: " + id);
        }
        Object value = type.streamCodec().decode(buffer);
        map.put(type, Optional.of(value));
      }
      for (int i = 0; i < removedCount; i++) {
        ResourceLocation id = buffer.readResourceLocation();
        DataComponentType<?> type = DataComponentRegistry.REGISTRY.get(id);
        if (type == null) {
          throw new DecoderException("Unknown data component type: " + id);
        }
        map.put(type, Optional.empty());
      }
      return new DataComponentPatch(map);
    }

    @Override
    public void encode(RegistryFriendlyByteBuf buffer, DataComponentPatch patch) {
      DataComponentRegistry.ensureInitialized();
      if (patch.isEmpty()) {
        buffer.writeVarInt(0);
        buffer.writeVarInt(0);
        return;
      }
      int added = 0;
      int removed = 0;
      for (Map.Entry<DataComponentType<?>, Optional<?>> entry : Reference2ObjectMaps.fastIterable(patch.map)) {
        if (entry.getValue().isPresent()) {
          added++;
        } else {
          removed++;
        }
      }
      buffer.writeVarInt(added);
      buffer.writeVarInt(removed);
      for (Map.Entry<DataComponentType<?>, Optional<?>> entry : Reference2ObjectMaps.fastIterable(patch.map)) {
        Optional<?> val = entry.getValue();
        if (val.isPresent()) {
          ResourceLocation id = DataComponentRegistry.REGISTRY.getKey(entry.getKey());
          if (id == null) {
            throw new EncoderException("Unregistered data component type: " + entry.getKey());
          }
          buffer.writeResourceLocation(id);
          encodeComponent(buffer, entry.getKey(), val.get());
        }
      }
      for (Map.Entry<DataComponentType<?>, Optional<?>> entry : Reference2ObjectMaps.fastIterable(patch.map)) {
        if (entry.getValue().isEmpty()) {
          ResourceLocation id = DataComponentRegistry.REGISTRY.getKey(entry.getKey());
          if (id == null) {
            throw new EncoderException("Unregistered data component type: " + entry.getKey());
          }
          buffer.writeResourceLocation(id);
        }
      }
    }

    @SuppressWarnings("unchecked")
    private <T> void encodeComponent(RegistryFriendlyByteBuf buffer, DataComponentType<T> type, Object value) {
      type.streamCodec().encode(buffer, (T) value);
    }
  };

  final Reference2ObjectMap<DataComponentType<?>, Optional<?>> map;

  DataComponentPatch(Reference2ObjectMap<DataComponentType<?>, Optional<?>> map) {
    this.map = map;
  }

  public static Builder builder() {
    return new Builder();
  }

  @SuppressWarnings("unchecked")
  @Nullable
  public <T> Optional<? extends T> get(DataComponentType<? extends T> type) {
    return (Optional<? extends T>) map.get(type);
  }

  public Set<Map.Entry<DataComponentType<?>, Optional<?>>> entrySet() {
    return map.entrySet();
  }

  public int size() {
    return map.size();
  }

  public DataComponentPatch forget(Predicate<DataComponentType<?>> predicate) {
    if (isEmpty()) {
      return EMPTY;
    }
    Reference2ObjectMap<DataComponentType<?>, Optional<?>> copy = new Reference2ObjectArrayMap<>(map);
    copy.keySet().removeIf(predicate);
    return copy.isEmpty() ? EMPTY : new DataComponentPatch(copy);
  }

  public boolean isEmpty() {
    return map.isEmpty();
  }

  public SplitResult split() {
    if (isEmpty()) {
      return SplitResult.EMPTY;
    }
    DataComponentMap.Builder added = DataComponentMap.builder();
    Set<DataComponentType<?>> removed = Sets.newIdentityHashSet();
    map.forEach((type, value) -> {
      if (value.isPresent()) {
        added.set(castType(type), value.get());
      } else {
        removed.add(type);
      }
    });
    return new SplitResult(added.build(), removed);
  }

  @SuppressWarnings("unchecked")
  private static DataComponentType<Object> castType(DataComponentType<?> type) {
    return (DataComponentType<Object>) type;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    return obj instanceof DataComponentPatch other && map.equals(other.map);
  }

  @Override
  public int hashCode() {
    return map.hashCode();
  }

  @Override
  public String toString() {
    return map.toString();
  }

  public record SplitResult(DataComponentMap added, Set<DataComponentType<?>> removed) {
    public static final SplitResult EMPTY = new SplitResult(DataComponentMap.EMPTY, Set.of());
  }

  public static class Builder {
    private final Reference2ObjectMap<DataComponentType<?>, Optional<?>> map = new Reference2ObjectArrayMap<>();

    Builder() {}

    public <T> Builder set(DataComponentType<T> type, T value) {
      map.put(type, Optional.of(Objects.requireNonNull(value)));
      return this;
    }

    public <T> Builder set(TypedDataComponent<T> component) {
      return set(component.type(), component.value());
    }

    public <T> Builder remove(DataComponentType<T> type) {
      map.put(type, Optional.empty());
      return this;
    }

    public DataComponentPatch build() {
      return map.isEmpty() ? EMPTY : new DataComponentPatch(new Reference2ObjectArrayMap<>(map));
    }
  }

  record PatchKey(DataComponentType<?> type, boolean removed) {
    static final Codec<PatchKey> CODEC = Codec.STRING.flatXmap(
      str -> {
        DataComponentRegistry.ensureInitialized();
        boolean removed = str.startsWith("!");
        String raw = removed ? str.substring(1) : str;
        ResourceLocation id = ResourceLocation.tryParse(raw);
        if (id == null) {
          return DataResult.error(() -> "Invalid component id: " + str);
        }
        DataComponentType<?> type = DataComponentRegistry.REGISTRY.get(id);
        if (type == null) {
          return DataResult.error(() -> "No component with type: '" + id + "'");
        }
        return type.isTransient()
          ? DataResult.error(() -> "'" + id + "' is not a persistent component")
          : DataResult.success(new PatchKey(type, removed));
      },
      key -> {
        DataComponentRegistry.ensureInitialized();
        ResourceLocation id = DataComponentRegistry.REGISTRY.getKey(key.type());
        if (id == null) {
          return DataResult.error(() -> "Unregistered component: " + key.type());
        }
        return DataResult.success(key.removed() ? "!" + id : id.toString());
      }
    );

    Codec<?> valueCodec() {
      return removed ? Codec.unit(Unit.INSTANCE) : type.codecOrThrow();
    }
  }
}
*///?}
