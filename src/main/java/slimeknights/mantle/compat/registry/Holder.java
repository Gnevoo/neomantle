package slimeknights.mantle.compat.registry;

//? if <1.18.2 {
/*import com.mojang.datafixers.util.Either;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.compat.tag.TagKey;

import java.util.Optional;
import java.util.stream.Stream;

// Value of a registry with its name, as the class of 1.18.2. The registries do not keep them, so they are compared by value
public interface Holder<T> {
  T value();

  Kind kind();

  Optional<ResourceKey<T>> unwrapKey();

  Stream<TagKey<T>> tags();

  boolean is(TagKey<T> tag);

  default boolean isBound() {
    return true;
  }

  default boolean is(ResourceLocation name) {
    return unwrapKey().filter(key -> key.location().equals(name)).isPresent();
  }

  default boolean is(ResourceKey<T> key) {
    return unwrapKey().filter(own -> own == key).isPresent();
  }

  default Either<ResourceKey<T>,T> unwrap() {
    return unwrapKey().<Either<ResourceKey<T>,T>>map(Either::left).orElseGet(() -> Either.right(value()));
  }

  static <T> Holder<T> direct(T value) {
    return new Direct<>(value);
  }

  enum Kind {REFERENCE, DIRECT}

  record Direct<T>(T value) implements Holder<T> {
    @Override
    public Kind kind() {
      return Kind.DIRECT;
    }

    @Override
    public Optional<ResourceKey<T>> unwrapKey() {
      return Optional.empty();
    }

    @Override
    public Stream<TagKey<T>> tags() {
      return Stream.empty();
    }

    @Override
    public boolean is(TagKey<T> tag) {
      return false;
    }
  }

  record Reference<T>(ResourceKey<T> key, T value, ResourceKey<? extends Registry<T>> registry) implements Holder<T> {
    @Override
    public Kind kind() {
      return Kind.REFERENCE;
    }

    @Override
    public Optional<ResourceKey<T>> unwrapKey() {
      return Optional.of(key);
    }

    @Override
    public Stream<TagKey<T>> tags() {
      return Holders.tagsOf(registry, value);
    }

    @Override
    public boolean is(TagKey<T> tag) {
      return tag.contains(value);
    }

    @Override
    public boolean equals(Object other) {
      return this == other || other instanceof Reference<?> reference && reference.key == key && reference.value == value;
    }

    @Override
    public int hashCode() {
      return key.hashCode();
    }
  }
}
*///?}
