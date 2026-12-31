package slimeknights.mantle.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/** Helpers for NBT API differences across Minecraft versions. */
public final class NbtCompat {
  /** Matches any numeric tag type, same as {@code Tag.TAG_ANY_NUMERIC} before 1.21.5. */
  public static final int TAG_ANY_NUMERIC = 99;

  private NbtCompat() {}

  /** Checks whether {@code tag} has a key of the given NBT type (or any numeric type when {@code type == 99}). */
  public static boolean contains(CompoundTag tag, String key, int type) {
    //? if >=1.21.5 {
    /*Tag value = tag.get(key);
    int id = value == null ? Tag.TAG_END : value.getId();
    if (id == type) {
      return true;
    }
    if (type != TAG_ANY_NUMERIC) {
      return false;
    }
    return id >= Tag.TAG_BYTE && id <= Tag.TAG_DOUBLE;
    *///?} else {
    return tag.contains(key, type);
    //?}
  }

  /** Parses an item stack from a compound tag, returning {@link ItemStack#EMPTY} when empty or invalid. */
  public static ItemStack parseOptional(HolderLookup.Provider registries, CompoundTag tag) {
    //? if >=1.21.6 {
    /*return tag.isEmpty() ? ItemStack.EMPTY : ItemStack.CODEC.parse(registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), tag)
      .resultOrPartial(error -> slimeknights.mantle.Mantle.logger.error("Tried to load invalid item: '{}'", error)).orElse(ItemStack.EMPTY);
    *///?} elif >=1.21.5 {
    /*return tag.isEmpty() ? ItemStack.EMPTY : ItemStack.parse(registries, tag).orElse(ItemStack.EMPTY);
    *///?} elif >=1.20.5 {
    return ItemStack.parseOptional(registries, tag);
    //?} else {
    /*return slimeknights.mantle.compat.CompatUtil.parseOptionalItem(registries, tag);
    *///?}
  }

  //? if >=1.21.6 {
  /*/^* Adds the item stack, which cannot be empty, to a copy of the tag ^/
  public static Tag save(HolderLookup.Provider registries, ItemStack stack, CompoundTag tag) {
    return ItemStack.CODEC.encode(stack, registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), tag).getOrThrow();
  }
  *///?}
}
