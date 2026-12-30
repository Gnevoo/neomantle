package slimeknights.mantle.util;

//? if >=1.21.2 {
/*import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
//? if <26.3
import net.fabricmc.fabric.api.registry.FuelRegistryEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

/^* Registry objects as Minecraft 1.21.2 and newer want them ^/
public final class RegistryCompat {
  /^* Getter of items for recipe builders and predicates, tags do not need to exist ^/
  public static final HolderGetter<Item> ITEMS = new HolderGetter<>() {
    @Override
    public Optional<Holder.Reference<Item>> get(ResourceKey<Item> key) {
      return ((Registry<Item>) BuiltInRegistries.ITEM).get(key);
    }

    @Override
    public Optional<HolderSet.Named<Item>> get(TagKey<Item> tag) {
      return Optional.of(new LazyTag<>(BuiltInRegistries.ITEM, tag));
    }
  };
  /^* JSON with access to the registries that are not from data packs ^/
  public static final RegistryOps<JsonElement> JSON_OPS = RegistryOps.create(JsonOps.INSTANCE, new /^? if >=26.4 {^//^HolderGetter.Provider^//^?} else {^/RegistryOps.RegistryInfoLookup/^?}^/() {
    @SuppressWarnings("unchecked")
    @Override
    public <T> Optional</^? if >=26.3 {^//^HolderGetter<T>^//^?} else {^/RegistryOps.RegistryInfo<T>/^?}^/> lookup(ResourceKey<? extends Registry<? extends T>> key) {
      Registry<T> registry = (Registry<T>) BuiltInRegistries.REGISTRY.getValue(key.location());
      if (registry == null) {
        return Optional.empty();
      }
      HolderGetter<T> getter = key.location().equals(Registries.ITEM.location()) ? (HolderGetter<T>) ITEMS : registry;
      /^? if >=26.3 {^//^return Optional.of(getter);^//^?} else {^/return Optional.of(new RegistryOps.RegistryInfo<>(registry, getter, registry.registryLifecycle()));/^?}^/
    }
  });
  /^* Key of the object being created, blocks and items read it in their constructor ^/
  @Nullable
  private static ResourceKey<?> creating;

  private RegistryCompat() {}

  //? if >=26.1 {
  /^* Server running in this process, null if there is none ^/
  @Nullable
  private static net.minecraft.server.MinecraftServer server;

  /^* Remembers the running server ^/
  public static void trackServer() {
    net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTING.register(started -> server = started);
    net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(stopped -> server = null);
  }

  /^* Gets the registries of this side, as recipes no longer receive them to create their result ^/
  public static net.minecraft.core.HolderLookup.Provider registryAccess() {
    if (server != null) {
      return server.registryAccess();
    }
    if (net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType() == net.fabricmc.api.EnvType.CLIENT) {
      net.minecraft.world.level.Level level = slimeknights.mantle.client.SafeClientAccess.getLevel();
      if (level != null) {
        return level.registryAccess();
      }
    }
    return net.minecraft.core.RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
  }
  //?}

  //? if >=26.4 {
  /^/^¹* Gets the server running in this process, null if there is none ¹^/
  @Nullable
  public static net.minecraft.server.MinecraftServer getServer() {
    return server;
  }

  /^¹* Gets the lookup used to test load conditions ¹^/
  public static HolderGetter.Provider lookup(net.minecraft.core.HolderLookup.Provider registries) {
    return registries;
  }

  /^¹* Gets the registries of a connection. Buffers only offer a part of them, but both sides give them the complete ones ¹^/
  public static net.minecraft.core.HolderLookup.Provider lookup(net.minecraft.network.RegistryFriendlyByteBuf buffer) {
    return buffer.registries() instanceof net.minecraft.core.HolderLookup.Provider provider ? provider : registryAccess();
  }

  /^¹* Gets the registries of whoever runs or completes a command ¹^/
  public static net.minecraft.core.RegistryAccess registryAccess(Object source) {
    net.minecraft.server.MinecraftServer server = source instanceof net.minecraft.commands.CommandSourceStack stack ? stack.getServer() : ((net.minecraft.commands.suggestions.SuggestionContext) source).server();
    return server.registryAccess();
  }
  ^///?} else {
  /^* Gets the lookup used to test load conditions ^/
  public static RegistryOps.RegistryInfoLookup lookup(net.minecraft.core.HolderLookup.Provider registries) {
    return new RegistryOps.RegistryInfoLookup() {
      @Override
      public <T> Optional</^? if >=26.3 {^//^HolderGetter<T>^//^?} else {^/RegistryOps.RegistryInfo<T>/^?}^/> lookup(ResourceKey<? extends Registry<? extends T>> key) {
        return registries.lookup(key).map(/^? if >=26.3 {^//^lookup -> lookup^//^?} else {^/RegistryOps.RegistryInfo::fromRegistryLookup/^?}^/);
      }
    };
  }
  //?}

  public static ResourceKey<Recipe<?>> recipe(ResourceLocation id) {
    return ResourceKey.create(Registries.RECIPE, id);
  }

  public static ResourceKey<Recipe<?>> recipe(ResourceKey<Recipe<?>> key) {
    return key;
  }

  /^* Copies the properties of an item, to add components for a single item to properties that many of them share ^/
  public static Item.Properties copy(Item.Properties properties) {
    Item.Properties copy = new Item.Properties();
    //? if >=26.1 {
    /^copy.componentInitializer = properties.componentInitializer;
    ^///?} else
    copy.components.map.putAll(properties.components.map);
    copy.craftingRemainingItem = properties.craftingRemainingItem;
    copy.requiredFeatures = properties.requiredFeatures;
    return copy;
  }

  /^* Sets how long an item burns ^/
  //? if >=26.3 {
  /^public static Item.Properties withFuel(Item.Properties properties, int burnTime) {
    return copy(properties).component(net.minecraft.core.component.DataComponents.COOKING_FUEL, new net.minecraft.world.item.component.CookingFuel(
      new net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt.Constant(burnTime),
      net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat.fromKey(net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER)));
  }

  /^¹* Gets a reference to a recipe that may not be loaded ¹^/
  public static net.minecraft.core.Holder<Recipe<?>> recipeHolder(ResourceLocation id) {
    return net.minecraft.core.Holder.Reference.createStandAlone(new net.minecraft.core.HolderOwner<>() {
      @Override
      public boolean canSerialize(net.minecraft.core.HolderOwner<Recipe<?>> context) {
        return true;
      }
    }, recipe(id));
  }
  ^///?} else {
  public static void addFuel(ItemLike item, int burnTime) {
    FuelRegistryEvents.BUILD.register((builder, context) -> builder.add(item, burnTime));
  }
  //?}

  public static void setCreating(@Nullable ResourceKey<?> key) {
    creating = key;
  }

  /^* Gets the key of the object being created if it goes in the given registry ^/
  @Nullable
  public static <T> ResourceKey<T> getCreating(ResourceKey<? extends Registry<T>> registry) {
    return creating == null ? null : creating.cast(registry).orElse(null);
  }

  /^* Tag that reads its values when needed, so it works before tags load and after they change ^/
  private static class LazyTag<T> extends HolderSet.Named<T> {
    private final Registry<T> registry;

    private LazyTag(Registry<T> registry, TagKey<T> tag) {
      super(registry, tag);
      this.registry = registry;
    }

    @Override
    protected List<Holder<T>> contents() {
      return registry.get(key()).filter(HolderSet.Named::isBound).map(tag -> tag.stream().toList()).orElse(List.of());
    }

    @Override
    public boolean isBound() {
      return true;
    }
  }
}
*///?}
