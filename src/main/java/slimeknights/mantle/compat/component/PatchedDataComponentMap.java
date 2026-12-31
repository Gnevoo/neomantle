package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMaps;
import it.unimi.dsi.fastutil.objects.ReferenceArraySet;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

// Minimal 1.20.5+ PatchedDataComponentMap compatibility class.
public final class PatchedDataComponentMap implements DataComponentMap {
  private final DataComponentMap prototype;
  private Reference2ObjectMap<DataComponentType<?>, Optional<?>> patch;
  private boolean copyOnWrite;

  public PatchedDataComponentMap(DataComponentMap prototype) {
    this(prototype, Reference2ObjectMaps.emptyMap(), true);
  }

  private PatchedDataComponentMap(DataComponentMap prototype, Reference2ObjectMap<DataComponentType<?>, Optional<?>> patch, boolean copyOnWrite) {
    this.prototype = prototype;
    this.patch = patch;
    this.copyOnWrite = copyOnWrite;
  }

  public static PatchedDataComponentMap fromPatch(DataComponentMap prototype, DataComponentPatch patch) {
    if (isPatchSanitized(prototype, patch.map)) {
      return new PatchedDataComponentMap(prototype, patch.map, true);
    }
    PatchedDataComponentMap map = new PatchedDataComponentMap(prototype);
    map.applyPatch(patch);
    return map;
  }

  private static boolean isPatchSanitized(DataComponentMap prototype, Reference2ObjectMap<DataComponentType<?>, Optional<?>> patch) {
    for (Map.Entry<DataComponentType<?>, Optional<?>> entry : Reference2ObjectMaps.fastIterable(patch)) {
      Object protoVal = prototype.get(entry.getKey());
      Optional<?> patchVal = entry.getValue();
      if (patchVal.isPresent() && patchVal.get().equals(protoVal)) {
        return false;
      }
      if (patchVal.isEmpty() && protoVal == null) {
        return false;
      }
    }
    return true;
  }

  @SuppressWarnings("unchecked")
  @Nullable
  @Override
  public <T> T get(DataComponentType<? extends T> type) {
    Optional<?> patched = patch.get(type);
    return patched != null ? (T) patched.orElse(null) : prototype.get(type);
  }

  @SuppressWarnings("unchecked")
  @Nullable
  public <T> T set(DataComponentType<? super T> type, @Nullable T value) {
    ensureMapOwnership();
    T protoVal = (T) prototype.get(type);
    Optional<?> previous;
    if (Objects.equals(value, protoVal)) {
      previous = patch.remove(type);
    } else {
      previous = patch.put(type, Optional.ofNullable(value));
    }
    return previous != null ? (T) previous.orElse(null) : protoVal;
  }

  @SuppressWarnings("unchecked")
  @Nullable
  public <T> T remove(DataComponentType<? extends T> type) {
    ensureMapOwnership();
    T protoVal = prototype.get(type);
    Optional<?> previous;
    if (protoVal != null) {
      previous = patch.put(type, Optional.empty());
    } else {
      previous = patch.remove(type);
    }
    return previous != null ? (T) previous.orElse(null) : protoVal;
  }

  public void applyPatch(DataComponentPatch patch) {
    ensureMapOwnership();
    for (Map.Entry<DataComponentType<?>, Optional<?>> entry : Reference2ObjectMaps.fastIterable(patch.map)) {
      applyPatch(entry.getKey(), entry.getValue());
    }
  }

  @SuppressWarnings("unchecked")
  private void applyPatch(DataComponentType<?> type, Optional<?> value) {
    Object protoVal = prototype.get(type);
    if (value.isPresent()) {
      if (value.get().equals(protoVal)) {
        patch.remove(type);
      } else {
        patch.put(type, value);
      }
    } else if (protoVal != null) {
      patch.put(type, Optional.empty());
    } else {
      patch.remove(type);
    }
  }

  public void restorePatch(DataComponentPatch patch) {
    ensureMapOwnership();
    this.patch.clear();
    this.patch.putAll(patch.map);
  }

  @SuppressWarnings("unchecked")
  public void setAll(DataComponentMap components) {
    for (TypedDataComponent<?> comp : components) {
      set((DataComponentType<Object>) comp.type(), comp.value());
    }
  }

  private void ensureMapOwnership() {
    if (copyOnWrite) {
      patch = new Reference2ObjectArrayMap<>(patch);
      copyOnWrite = false;
    }
  }

  @Override
  public Set<DataComponentType<?>> keySet() {
    if (patch.isEmpty()) {
      return prototype.keySet();
    }
    Set<DataComponentType<?>> set = new ReferenceArraySet<>(prototype.keySet());
    for (Map.Entry<DataComponentType<?>, Optional<?>> entry : Reference2ObjectMaps.fastIterable(patch)) {
      if (entry.getValue().isPresent()) {
        set.add(entry.getKey());
      } else {
        set.remove(entry.getKey());
      }
    }
    return set;
  }

  @Override
  public Iterator<TypedDataComponent<?>> iterator() {
    if (patch.isEmpty()) {
      return prototype.iterator();
    }
    List<TypedDataComponent<?>> list = new ArrayList<>(prototype.size() + patch.size());
    for (Map.Entry<DataComponentType<?>, Optional<?>> entry : Reference2ObjectMaps.fastIterable(patch)) {
      if (entry.getValue().isPresent()) {
        list.add(TypedDataComponent.createUnchecked(entry.getKey(), entry.getValue().get()));
      }
    }
    for (TypedDataComponent<?> comp : prototype) {
      if (!patch.containsKey(comp.type())) {
        list.add(comp);
      }
    }
    return list.iterator();
  }

  @Override
  public int size() {
    int count = prototype.size();
    for (Map.Entry<DataComponentType<?>, Optional<?>> entry : Reference2ObjectMaps.fastIterable(patch)) {
      boolean present = entry.getValue().isPresent();
      boolean inProto = prototype.has(entry.getKey());
      if (present != inProto) {
        count += present ? 1 : -1;
      }
    }
    return count;
  }

  public DataComponentPatch asPatch() {
    if (patch.isEmpty()) {
      return DataComponentPatch.EMPTY;
    }
    copyOnWrite = true;
    return new DataComponentPatch(patch);
  }

  public PatchedDataComponentMap copy() {
    copyOnWrite = true;
    return new PatchedDataComponentMap(prototype, patch, true);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    return obj instanceof PatchedDataComponentMap other
      && prototype.equals(other.prototype)
      && patch.equals(other.patch);
  }

  @Override
  public int hashCode() {
    return prototype.hashCode() + patch.hashCode() * 31;
  }

  @Override
  public String toString() {
    return patch.toString();
  }
}
*///?}
