package slimeknights.mantle.compat.tag;

//? if <1.17 {
/*import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.SerializationTags;
import net.minecraft.tags.Tag;
import net.minecraft.tags.TagCollection;
import net.minecraft.tags.TagContainer;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.compat.registry.Holders;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Tags of any registry. The game only had those of blocks, items, fluids and entities before 1.17, here are the rest that we use
public final class OldTags {
  public static final ResourceLocation PACKET = Mantle.getResource("tags");
  private static final List<Registry<?>> REGISTRIES = List.of(Registry.MOB_EFFECT, Registry.ENCHANTMENT, Registry.POTION, Registry.MENU, Registry.BLOCK_ENTITY_TYPE);
  private static volatile Map<ResourceKey<?>, TagCollection<?>> collections = Map.of();

  private OldTags() {}

  // Gets the tags of the registry that are in use
  public static <T> TagCollection<T> get(ResourceKey<? extends Registry<T>> registry) {
    return get(SerializationTags.getInstance(), registry);
  }

  @SuppressWarnings("unchecked")
  public static <T> TagCollection<T> get(TagContainer tags, ResourceKey<? extends Registry<T>> registry) {
    TagCollection<?> collection;
    if ((Object)registry == Registry.BLOCK_REGISTRY) {
      collection = tags.getBlocks();
    } else if ((Object)registry == Registry.ITEM_REGISTRY) {
      collection = tags.getItems();
    } else if ((Object)registry == Registry.FLUID_REGISTRY) {
      collection = tags.getFluids();
    } else if ((Object)registry == Registry.ENTITY_TYPE_REGISTRY) {
      collection = tags.getEntityTypes();
    } else {
      collection = collections.get(registry);
    }
    return collection == null ? TagCollection.empty() : (TagCollection<T>)collection;
  }

  // Names of the tags with the value
  public static <T> List<ResourceLocation> names(TagCollection<T> tags, T value) {
    return tags.getAllTags().entrySet().stream().filter(entry -> entry.getValue().contains(value)).map(Map.Entry::getKey).toList();
  }

  // Reads the tags along with those of the game
  public static void load(ResourceManager manager) {
    Map<ResourceKey<?>, TagCollection<?>> loaded = new HashMap<>();
    for (Registry<?> registry : REGISTRIES) {
      loaded.put(registry.key(), load(registry, manager));
    }
    collections = loaded;
  }

  private static <T> TagCollection<T> load(Registry<T> registry, ResourceManager manager) {
    net.minecraft.tags.TagLoader<T> loader = new net.minecraft.tags.TagLoader<T>(registry::getOptional, Holders.tagFolder(registry.key()), registry.key().location().getPath());
    return loader.load(loader.prepare(manager, Runnable::run).join());
  }

  public static void send(ServerPlayer player) {
    if (!ServerPlayNetworking.canSend(player, PACKET)) {
      return;
    }
    FriendlyByteBuf buffer = PacketByteBufs.create();
    for (Registry<?> registry : REGISTRIES) {
      write(buffer, registry);
    }
    ServerPlayNetworking.send(player, PACKET, buffer);
  }

  private static <T> void write(FriendlyByteBuf buffer, Registry<T> registry) {
    Map<ResourceLocation, Tag<T>> tags = OldTags.<T>get(registry.key()).getAllTags();
    buffer.writeVarInt(tags.size());
    tags.forEach((name, tag) -> {
      buffer.writeResourceLocation(name);
      buffer.writeVarInt(tag.getValues().size());
      tag.getValues().forEach(value -> buffer.writeVarInt(registry.getId(value)));
    });
  }

  // Reads the packet, call the result in the thread of the game
  public static Runnable read(FriendlyByteBuf buffer) {
    Map<ResourceKey<?>, TagCollection<?>> received = new HashMap<>();
    for (Registry<?> registry : REGISTRIES) {
      received.put(registry.key(), read(buffer, registry));
    }
    return () -> collections = received;
  }

  private static <T> TagCollection<T> read(FriendlyByteBuf buffer, Registry<T> registry) {
    Map<ResourceLocation, Tag<T>> tags = new HashMap<>();
    int size = buffer.readVarInt();
    for (int i = 0; i < size; i++) {
      ResourceLocation name = buffer.readResourceLocation();
      int count = buffer.readVarInt();
      Set<T> values = new LinkedHashSet<>();
      for (int j = 0; j < count; j++) {
        T value = registry.byId(buffer.readVarInt());
        if (value != null) {
          values.add(value);
        }
      }
      tags.put(name, Tag.fromSet(values));
    }
    return TagCollection.of(tags);
  }
}
*///?}
