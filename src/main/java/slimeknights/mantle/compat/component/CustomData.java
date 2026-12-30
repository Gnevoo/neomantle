package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.compat.network.ByteBufCodecs;
import slimeknights.mantle.compat.network.StreamCodec;

import java.util.function.Consumer;

// Minimal 1.20.5+ CustomData compatibility class.
public final class CustomData {
  public static final CustomData EMPTY = new CustomData(new CompoundTag());
*///?}
//? if >=1.20.2 <1.20.5 {
/*  public static final Codec<CustomData> CODEC = TagParser.AS_CODEC.xmap(CustomData::new, data -> data.tag);
*///?} elif <1.20.2 {
/*  public static final Codec<CustomData> CODEC = Codec.STRING.comapFlatMap(str -> {
    try {
      return com.mojang.serialization.DataResult.success(TagParser.parseTag(str));
    } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
      return com.mojang.serialization.DataResult.error(e::getMessage);
    }
  }, CompoundTag::toString).xmap(CustomData::new, data -> data.tag);
*///?}
//? if <1.20.5 {
/*  public static final StreamCodec<ByteBuf, CustomData> STREAM_CODEC = ByteBufCodecs.COMPOUND_TAG.map(CustomData::new, data -> data.tag);

  private final CompoundTag tag;

  private CustomData(CompoundTag tag) {
    this.tag = tag;
  }

  public static CustomData of(CompoundTag tag) {
    return tag.isEmpty() ? EMPTY : new CustomData(tag.copy());
  }

  static CustomData ofUnsafe(CompoundTag tag) {
    return tag.isEmpty() ? EMPTY : new CustomData(tag);
  }

  public boolean matchedBy(CompoundTag other) {
    return NbtUtils.compareNbt(other, this.tag, true);
  }

  public static void update(DataComponentType<CustomData> type, ItemStack stack, Consumer<CompoundTag> updater) {
    CustomData updated = stack.getOrDefault(type, EMPTY).update(updater);
    if (updated.isEmpty()) {
      stack.remove(type);
    } else {
      stack.set(type, updated);
    }
  }

  public static void set(DataComponentType<CustomData> type, ItemStack stack, CompoundTag tag) {
    stack.set(type, of(tag));
  }

  public CustomData update(Consumer<CompoundTag> updater) {
    CompoundTag copy = this.tag.copy();
    updater.accept(copy);
    return copy.isEmpty() ? EMPTY : new CustomData(copy);
  }

  public int size() {
    return this.tag.size();
  }

  public boolean isEmpty() {
    return this.tag.isEmpty();
  }

  public CompoundTag copyTag() {
    return this.tag.copy();
  }

  public boolean contains(String key) {
    return this.tag.contains(key);
  }

  @Deprecated
  public CompoundTag getUnsafe() {
    return this.tag;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    return obj instanceof CustomData other && this.tag.equals(other.tag);
  }

  @Override
  public int hashCode() {
    return this.tag.hashCode();
  }

  @Override
  public String toString() {
    return this.tag.toString();
  }
}
*///?}
