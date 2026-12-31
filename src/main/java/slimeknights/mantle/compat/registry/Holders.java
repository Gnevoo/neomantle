package slimeknights.mantle.compat.registry;

//? if <1.18.2 {
/*import com.mojang.serialization.Codec;
import net.minecraft.core.IdMap;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.SerializationTags;
import net.minecraft.tags.Tag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import slimeknights.mantle.compat.tag.TagKey;

import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

// The methods with holders and tags that the registries have since 1.18.2
public final class Holders {
  private Holders() {}

  // Access to the registries that do not depend on the world
  public static final RegistryAccess BUILTIN_ACCESS = new RegistryAccess() {
    @SuppressWarnings("unchecked")
    @Override
    public <E> Optional<net.minecraft.core.WritableRegistry<E>> /^? if <1.17 {^//^registry(ResourceKey<? extends Registry<E>> key)^//^?} else {^/ownedRegistry(ResourceKey<? extends Registry<? extends E>> key)/^?}^/ {
      /^? if <1.17 {^//^return Optional.ofNullable((net.minecraft.core.WritableRegistry<E>)((Registry<Registry<?>>)Registry.REGISTRY).get(key.location()));^//^?} else {^/return Optional.empty();/^?}^/
    }
  };

  // Registry with its key
  public record RegistryEntry<T>(ResourceKey<? extends Registry<T>> key, Registry<T> value) {}

  // Gets all registries, those of the world first
  @SuppressWarnings({"unchecked", "rawtypes"})
  public static Stream<RegistryEntry<?>> registries(RegistryAccess access) {
    java.util.Map<ResourceKey, RegistryEntry<?>> entries = new java.util.LinkedHashMap<>();
    for (ResourceKey key : RegistryAccess.REGISTRIES.keySet()) {
      /^? if <1.17 {^//^((Optional<Registry>)(Optional)access.registry(key))^//^?} else {^/access.ownedRegistry(key)/^?}^/.ifPresent(registry -> entries.put(key, new RegistryEntry(key, (Registry)registry)));
    }
    for (Registry registry : Registry.REGISTRY) {
      entries.putIfAbsent(registry.key(), new RegistryEntry(registry.key(), registry));
    }
    return entries.values().stream();
  }

  // Holders by the number of their value
  public interface HolderIdMap<T> extends IdMap<Holder<T>> {
    default Holder<T> byIdOrThrow(int index) {
      Holder<T> holder = byId(index);
      if (holder == null) {
        throw new IllegalArgumentException("No value with id " + index);
      }
      return holder;
    }
  }

  // Gets the holder of a value of the registry
  public static <T> Holder.Reference<T> of(Registry<T> registry, T value) {
    ResourceKey<T> key = registry.getResourceKey(value).orElseThrow(() -> new IllegalArgumentException(value + " is not in " + registry.key()));
    return new Holder.Reference<>(key, value, registry.key());
  }

  // Gets the holder of a value, direct if it is not in the registry
  public static <T> Holder<T> wrap(Registry<T> registry, T value) {
    return registry.getResourceKey(value).<Holder<T>>map(key -> new Holder.Reference<>(key, value, registry.key())).orElseGet(() -> Holder.direct(value));
  }

  public static Holder.Reference<Item> of(Item item) {
    return of(Registry.ITEM, item);
  }

  public static Holder.Reference<Block> of(Block block) {
    return of(Registry.BLOCK, block);
  }

  public static Holder.Reference<Fluid> of(Fluid fluid) {
    return of(Registry.FLUID, fluid);
  }

  public static Holder.Reference<EntityType<?>> of(EntityType<?> type) {
    return of(Registry.ENTITY_TYPE, type);
  }

  public static <T> Optional<Holder<T>> get(Registry<T> registry, ResourceKey<T> key) {
    return registry.getOptional(key).map(value -> new Holder.Reference<>(key, value, registry.key()));
  }

  public static <T> Optional<Holder<T>> get(Registry<T> registry, int index) {
    T value = registry.byId(index);
    return value == null ? Optional.empty() : Optional.of(of(registry, value));
  }

  public static <T> Holder<T> getOrThrow(Registry<T> registry, ResourceKey<T> key) {
    return get(registry, key).orElseThrow(() -> new IllegalStateException("Missing: " + key));
  }

  public static <T> Stream<Holder.Reference<T>> all(Registry<T> registry) {
    return registry.stream().map(value -> of(registry, value));
  }

  public static <T> Codec<Holder<T>> codec(Registry<T> registry) {
    return registry.byNameCodec().xmap(value -> wrap(registry, value), Holder::value);
  }

  public static <T> HolderIdMap<T> idMap(Registry<T> registry) {
    return new HolderIdMap<>() {
      @Override
      public int getId(Holder<T> holder) {
        return registry.getId(holder.value());
      }

      @Override
      public Holder<T> byId(int index) {
        return get(registry, index).orElse(null);
      }

      @Override
      public Iterator<Holder<T>> iterator() {
        return registry.stream().<Holder<T>>map(value -> of(registry, value)).iterator();
      }

      /^? if >=1.18 {^//^@Override
      public int size() {
        return registry.keySet().size();
      }
      ^//^?}^/
    };
  }

  // Gets the contents of a tag, empty if the data packs do not have it
  public static <T> Optional<HolderSet.Named<T>> getTag(Registry<T> registry, TagKey<T> tag) {
    Tag<T> contents = tag.contents();
    return contents == null ? Optional.empty() : Optional.of(new HolderSet.Named<>(tag, wrapAll(registry, contents.getValues())));
  }

  public static <T> Iterable<Holder<T>> getTagOrEmpty(Registry<T> registry, TagKey<T> tag) {
    return wrapAll(registry, tag.getValues());
  }

  public static <T> List<Holder<T>> wrapAll(Registry<T> registry, List<T> values) {
    return values.stream().map(value -> wrap(registry, value)).toList();
  }

  public static <T> Stream<TagKey<T>> tagNames(Registry<T> registry) {
    ResourceKey<? extends Registry<T>> key = registry.key();
    return /^? if <1.17 {^//^slimeknights.mantle.compat.tag.OldTags.get(key)^//^?} else {^/SerializationTags.getInstance().getOrEmpty(key)/^?}^/.getAvailableTags().stream().map(name -> TagKey.create(key, name));
  }

  public static <T> Stream<TagKey<T>> tagsOf(ResourceKey<? extends Registry<T>> registry, T value) {
    return /^? if <1.17 {^//^slimeknights.mantle.compat.tag.OldTags.names(slimeknights.mantle.compat.tag.OldTags.get(registry), value)^//^?} else {^/SerializationTags.getInstance().getOrEmpty(registry).getMatchingTags(value)/^?}^/.stream().map(name -> TagKey.create(registry, name));
  }

  // Folder of the tags of a registry
  public static String tagFolder(ResourceKey<? extends Registry<?>> registry) {
    ResourceLocation name = registry.location();
    return switch (name.getPath()) {
      case "block", "item", "fluid", "entity_type", "game_event" -> "tags/" + name.getPath() + "s";
      default -> "tags/" + name.getPath();
    };
  }

  //? if >=1.17 {
  // The game only reads the tags of the types it knows. Adds those that we use
  public static void addTagTypes() {
    net.fabricmc.fabric.api.tag.TagFactory.of(Registry.MOB_EFFECT_REGISTRY, tagFolder(Registry.MOB_EFFECT_REGISTRY));
    net.fabricmc.fabric.api.tag.TagFactory.of(Registry.ENCHANTMENT_REGISTRY, tagFolder(Registry.ENCHANTMENT_REGISTRY));
    net.fabricmc.fabric.api.tag.TagFactory.of(Registry.POTION_REGISTRY, tagFolder(Registry.POTION_REGISTRY));
    net.fabricmc.fabric.api.tag.TagFactory.of(Registry.MENU_REGISTRY, tagFolder(Registry.MENU_REGISTRY));
    net.fabricmc.fabric.api.tag.TagFactory.of(Registry.BLOCK_ENTITY_TYPE_REGISTRY, tagFolder(Registry.BLOCK_ENTITY_TYPE_REGISTRY));
  }
  //?}
}
*///?}
