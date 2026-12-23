package slimeknights.mantle.registration;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.registration.object.IdAwareObject;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Handle to an object that a {@link ModRegistrar} registers later.
 * The id and key are known from the start, the value and holder only once the object is registered.
 * This is not a {@link Holder} on purpose: Minecraft compares and encodes holders by identity, so use {@link #holder()} where one is needed.
 * @param <R>  Registry type
 * @param <T>  Object type
 */
public final class RegistryEntry<R, T extends R> implements Supplier<T>, IdAwareObject {
  private final ResourceKey<R> key;
  private Holder.Reference<R> holder;

  RegistryEntry(ResourceKey<R> key) {
    this.key = key;
  }

  /** Called by the registrar when the object is registered */
  void bind(Holder.Reference<R> holder) {
    if (this.holder != null) {
      throw new IllegalStateException(key + " was registered twice");
    }
    this.holder = Objects.requireNonNull(holder);
  }

  /** Gets the key of this object in its registry */
  public ResourceKey<R> getKey() {
    return key;
  }

  @Override
  public ResourceLocation getId() {
    return key.location();
  }

  /** Checks if the object is registered already */
  public boolean isBound() {
    return holder != null;
  }

  /** Gets the registry holder, throws if the object is not registered yet */
  public Holder.Reference<R> holder() {
    if (holder == null) {
      throw new IllegalStateException(key + " is not registered yet");
    }
    return holder;
  }

  /** Gets the object, throws if it is not registered yet */
  @SuppressWarnings("unchecked")  // the registrar only binds what the factory of type T returned
  @Override
  public T get() {
    return (T) holder().value();
  }

  @Override
  public String toString() {
    return "RegistryEntry[" + key + (isBound() ? "]" : ", unbound]");
  }
}
