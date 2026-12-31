package slimeknights.mantle.compat;

//? if <1.20.5 {
/*import com.mojang.serialization.DynamicOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import slimeknights.mantle.compat.network.RegistryFriendlyByteBuf;
import slimeknights.mantle.compat.network.StreamCodec;

import java.util.Optional;

// Shared 1.20.5+ helper methods missing from vanilla 1.20.4.
public final class CompatUtil {
  private CompatUtil() {}

  //? if <1.19.4 {
  /^public static ResourceLocation withSuffix(ResourceLocation id, String suffix) {
    return new ResourceLocation(id.getNamespace(), id.getPath() + suffix);
  }

  public static <T> java.util.List<net.fabricmc.fabric.api.transfer.v1.storage.StorageView<T>> nonEmptyViews(net.fabricmc.fabric.api.transfer.v1.storage.Storage<T> storage) {
    java.util.List<net.fabricmc.fabric.api.transfer.v1.storage.StorageView<T>> views = new java.util.ArrayList<>();
    for (net.fabricmc.fabric.api.transfer.v1.storage.StorageView<T> view : views(storage)) {
      if (!view.isResourceBlank() && view.getAmount() > 0) {
        views.add(view);
      }
    }
    return views;
  }

  public static <T> com.mojang.serialization.Codec<T> validate(com.mojang.serialization.Codec<T> codec, java.util.function.Function<T,com.mojang.serialization.DataResult<T>> check) {
    return codec.flatXmap(check, check);
  }
  ^///?}

  //? if <1.17 {
  /^// Item stacks could only be compared with the item of the stack
  public static boolean is(ItemStack stack, net.minecraft.world.item.Item item) {
    return stack.getItem() == item;
  }

  public static boolean is(ItemStack stack, slimeknights.mantle.compat.tag.TagKey<net.minecraft.world.item.Item> tag) {
    return slimeknights.mantle.compat.registry.Holders.of(stack.getItem()).is(tag);
  }

  public static boolean isSameItemSameTags(ItemStack first, ItemStack second) {
    return ItemStack.isSame(first, second) && ItemStack.tagMatches(first, second);
  }
  ^///?}

  //? if <1.18.2 {
  /^public static <T> T byIdOrThrow(net.minecraft.core.IdMap<T> registry, int index) {
    T value = registry.byId(index);
    if (value == null) {
      throw new IllegalArgumentException("No value with id " + index);
    }
    return value;
  }

  // Codec that is created the first time that it is used
  public static <T> com.mojang.serialization.Codec<T> lazyCodec(java.util.function.Supplier<com.mojang.serialization.Codec<T>> supplier) {
    com.google.common.base.Supplier<com.mojang.serialization.Codec<T>> codec = com.google.common.base.Suppliers.memoize(supplier::get);
    return new com.mojang.serialization.Codec<>() {
      @Override
      public <S> com.mojang.serialization.DataResult<com.mojang.datafixers.util.Pair<T,S>> decode(DynamicOps<S> ops, S input) {
        return codec.get().decode(ops, input);
      }

      @Override
      public <S> com.mojang.serialization.DataResult<S> encode(T input, DynamicOps<S> ops, S prefix) {
        return codec.get().encode(input, ops, prefix);
      }
    };
  }
  ^///?}

  //? if <1.19 {
  /^// Draws the contents of a buffer
  public static void draw(com.mojang.blaze3d.vertex.BufferBuilder buffer) {
    buffer.end();
    com.mojang.blaze3d.vertex.BufferUploader.end(buffer);
  }

  // Joins the views of a storage, only valid until something changes in it
  public static <T> java.util.List<net.fabricmc.fabric.api.transfer.v1.storage.StorageView<T>> views(net.fabricmc.fabric.api.transfer.v1.storage.Storage<T> storage) {
    java.util.List<net.fabricmc.fabric.api.transfer.v1.storage.StorageView<T>> views = new java.util.ArrayList<>();
    try (net.fabricmc.fabric.api.transfer.v1.transaction.Transaction transaction = net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openNested(net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.getCurrentUnsafe())) {
      for (net.fabricmc.fabric.api.transfer.v1.storage.StorageView<T> view : storage.iterable(transaction)) {
        views.add(view);
      }
    }
    return views;
  }
  ^///?} elif <1.19.4 {
  /^// The views of a storage
  public static <T> Iterable<net.fabricmc.fabric.api.transfer.v1.storage.StorageView<T>> views(net.fabricmc.fabric.api.transfer.v1.storage.Storage<T> storage) {
    return storage;
  }
  ^///?}

  //? if <1.19.3 {
  /^public static <T, E extends Exception> T getOrThrow(com.mojang.serialization.DataResult<T> result, java.util.function.Function<String,E> error) throws E {
    Optional<com.mojang.serialization.DataResult.PartialResult<T>> partial = result.error();
    if (partial.isPresent()) {
      throw error.apply(partial.get().message());
    }
    return result.result().orElseThrow();
  }

  public static ItemStack copyWithCount(ItemStack stack, int count) {
    ItemStack copy = stack.copy();
    copy.setCount(count);
    return copy;
  }

  public static <T> Holder<T> wrapAsHolder(Registry<T> registry, T value) {
    //? if <1.18.2 {
    /^return slimeknights.mantle.compat.registry.Holders.wrap(registry, value);
    ^///?} else {
    return registry.getResourceKey(value).flatMap(registry::getHolder).orElseGet(() -> Holder.direct(value));
    //?}
  }
  ^///?}

  public static int colorFromFloat(float alpha, float red, float green, float blue) {
    return FastColor.ARGB32.color(
      Mth.floor(alpha * 255.0F),
      Mth.floor(red * 255.0F),
      Mth.floor(green * 255.0F),
      Mth.floor(blue * 255.0F)
    );
  }

  public static String potionName(Optional<Holder<Potion>> potion, String prefix) {
    return potion.map(Holder::value).orElse(Potions.EMPTY).getName(prefix);
  }

  public static BlockPos readBlockPos(CompoundTag tag) {
    return NbtUtils.readBlockPos(tag);
  }

  public static Optional<BlockPos> readBlockPos(CompoundTag tag, String key) {
    if (tag.contains(key, Tag.TAG_INT_ARRAY)) {
      int[] arr = tag.getIntArray(key);
      if (arr.length == 3) {
        return Optional.of(new BlockPos(arr[0], arr[1], arr[2]));
      }
    } else if (tag.contains(key, Tag.TAG_COMPOUND)) {
      return Optional.of(NbtUtils.readBlockPos(tag.getCompound(key)));
    }
    return Optional.empty();
  }

  public static <T> Optional<Holder.Reference<T>> getHolder(Registry<T> registry, ResourceLocation id) {
    return registry.getHolder(ResourceKey.create(registry.key(), id))/^? if <1.19.3 {^//^.map(holder -> (Holder.Reference<T>) holder)^//^?}^/;
  }

  public static Optional<ItemStack> parseItem(HolderLookup.Provider registries, Tag tag) {
    if (tag instanceof CompoundTag compound && compound.contains("id")) {
      ItemStack stack = ItemStack.of(compound);
      return stack.isEmpty() ? Optional.empty() : Optional.of(stack);
    }
    return Optional.empty();
  }

  public static ItemStack parseOptionalItem(HolderLookup.Provider registries, CompoundTag tag) {
    return tag.isEmpty() || !tag.contains("id") ? ItemStack.EMPTY : ItemStack.of(tag);
  }

  public static EquipmentSlot getSlotForHand(InteractionHand hand) {
    return hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
  }

  public static <T> RegistryOps<T> createSerializationContext(HolderLookup.Provider provider, DynamicOps<T> ops) {
    return RegistryOps.create(ops, provider);
  }

  public static ItemInteractionResult useItemOn(BlockState state, ItemStack stack, Level level, Player player, InteractionHand hand, BlockHitResult hit) {
    InteractionResult res = state.use(level, player, hand, hit);
    switch (res) {
      case SUCCESS: return ItemInteractionResult.SUCCESS;
      case CONSUME: return ItemInteractionResult.CONSUME;
      //? if >=1.17
      case CONSUME_PARTIAL: return ItemInteractionResult.CONSUME_PARTIAL;
      case FAIL: return ItemInteractionResult.FAIL;
      default: return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }
  }

  public static InteractionResult useWithoutItem(BlockState state, Level level, Player player, BlockHitResult hit) {
    return state.use(level, player, InteractionHand.MAIN_HAND, hit);
  }

  public static <T> EntityDataSerializer<T> dataSerializer(StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
    //? if <1.19 {
    /^return new EntityDataSerializer<>() {
      @Override
      public void write(net.minecraft.network.FriendlyByteBuf buffer, T value) {
        codec.encode(RegistryFriendlyByteBuf.wrap(buffer), value);
      }

      @Override
      public T read(net.minecraft.network.FriendlyByteBuf buffer) {
        return codec.decode(RegistryFriendlyByteBuf.wrap(buffer));
      }

      @Override
      public T copy(T value) {
        return value;
      }
    };
    ^///?} else {
    return EntityDataSerializer.simple(
      (buf, val) -> codec.encode(RegistryFriendlyByteBuf.wrap(buf), val),
      buf -> codec.decode(RegistryFriendlyByteBuf.wrap(buf))
    );
    //?}
  }
}
*///?}
