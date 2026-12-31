package slimeknights.mantle.compat.tag;

//? if <1.18.2 {
/*import com.google.common.collect.Interner;
import com.google.common.collect.Interners;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.SerializationTags;
import net.minecraft.tags.Tag;

import java.util.List;
import java.util.Optional;

// Name of a tag, as the class of 1.18.2. It is also a tag of the game, so what checks tags of the game takes it
public record TagKey<T>(ResourceKey<? extends Registry<T>> registry, ResourceLocation location) implements Tag.Named<T> {
  private static final Interner<TagKey<?>> VALUES = Interners.newStrongInterner();

  @SuppressWarnings("unchecked")
  public static <T> TagKey<T> create(ResourceKey<? extends Registry<T>> registry, ResourceLocation location) {
    return (TagKey<T>)VALUES.intern(new TagKey<>(registry, location));
  }

  public static <T> Codec<TagKey<T>> codec(ResourceKey<? extends Registry<T>> registry) {
    return ResourceLocation.CODEC.xmap(name -> create(registry, name), TagKey::location);
  }

  public static <T> Codec<TagKey<T>> hashedCodec(ResourceKey<? extends Registry<T>> registry) {
    return Codec.STRING.comapFlatMap(
      name -> name.startsWith("#") ? ResourceLocation.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, new com.google.gson.JsonPrimitive(name.substring(1))).map(id -> create(registry, id)) : DataResult.error("Not a tag id"),
      tag -> "#" + tag.location);
  }

  public boolean isFor(ResourceKey<? extends Registry<?>> registry) {
    return this.registry == registry;
  }

  @SuppressWarnings("unchecked")
  public <E> Optional<TagKey<E>> cast(ResourceKey<? extends Registry<E>> registry) {
    return isFor(registry) ? Optional.of((TagKey<E>)this) : Optional.empty();
  }

  // Gets the contents, null if the data packs do not have the tag
  @javax.annotation.Nullable
  public Tag<T> contents() {
    return /^? if <1.17 {^//^OldTags.get(registry)^//^?} else {^/SerializationTags.getInstance().getOrEmpty(registry)/^?}^/.getTag(location);
  }

  @Override
  public ResourceLocation getName() {
    return location;
  }

  @Override
  public boolean contains(T value) {
    Tag<T> contents = contents();
    return contents != null && contents.contains(value);
  }

  @Override
  public List<T> getValues() {
    Tag<T> contents = contents();
    return contents == null ? List.of() : contents.getValues();
  }

  @Override
  public String toString() {
    return "TagKey[" + registry.location() + " / " + location + "]";
  }
}
*///?}
