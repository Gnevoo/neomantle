package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantment;
import slimeknights.mantle.compat.network.ByteBufCodecs;
import slimeknights.mantle.compat.network.RegistryFriendlyByteBuf;
import slimeknights.mantle.compat.network.StreamCodec;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

// Minimal 1.20.5+ ItemEnchantments compatibility class.
public final class ItemEnchantments {
  public static final ItemEnchantments EMPTY = new ItemEnchantments(new Object2IntOpenHashMap<>(), true);

  private static final Codec<Object2IntOpenHashMap<Holder<Enchantment>>> LEVELS_CODEC =
    Codec.unboundedMap(BuiltInRegistries.ENCHANTMENT.holderByNameCodec(), Codec.intRange(0, 255))
      .xmap(Object2IntOpenHashMap::new, m -> m);

  private static final Codec<ItemEnchantments> FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(
    LEVELS_CODEC.fieldOf("levels").forGetter(e -> e.enchantments),
    Codec.BOOL.optionalFieldOf("show_in_tooltip", true).forGetter(e -> e.showInTooltip)
  ).apply(instance, ItemEnchantments::new));

  public static final Codec<ItemEnchantments> CODEC = Codec.either(LEVELS_CODEC, FULL_CODEC).xmap(
    either -> either.map(levels -> new ItemEnchantments(levels, true), e -> e),
    e -> e.showInTooltip ? Either.left(e.enchantments) : Either.right(e)
  );

  public static final StreamCodec<RegistryFriendlyByteBuf, ItemEnchantments> STREAM_CODEC = new StreamCodec<>() {
    private final StreamCodec<RegistryFriendlyByteBuf, Holder<Enchantment>> ENCH = ByteBufCodecs.holderRegistry(Registries.ENCHANTMENT);

    @Override
    public ItemEnchantments decode(RegistryFriendlyByteBuf buffer) {
      int size = buffer.readVarInt();
      Object2IntOpenHashMap<Holder<Enchantment>> map = new Object2IntOpenHashMap<>(size);
      for (int i = 0; i < size; i++) {
        Holder<Enchantment> ench = ENCH.decode(buffer);
        int level = buffer.readVarInt();
        map.put(ench, level);
      }
      boolean show = buffer.readBoolean();
      return new ItemEnchantments(map, show);
    }

    @Override
    public void encode(RegistryFriendlyByteBuf buffer, ItemEnchantments value) {
      buffer.writeVarInt(value.enchantments.size());
      for (Object2IntMap.Entry<Holder<Enchantment>> entry : value.enchantments.object2IntEntrySet()) {
        ENCH.encode(buffer, entry.getKey());
        buffer.writeVarInt(entry.getIntValue());
      }
      buffer.writeBoolean(value.showInTooltip);
    }
  };

  final Object2IntOpenHashMap<Holder<Enchantment>> enchantments;
  final boolean showInTooltip;

  ItemEnchantments(Object2IntOpenHashMap<Holder<Enchantment>> enchantments, boolean showInTooltip) {
    this.enchantments = enchantments;
    this.showInTooltip = showInTooltip;
  }

  public int getLevel(Holder<Enchantment> enchantment) {
    return enchantments.getInt(enchantment);
  }

  public int getLevel(Enchantment enchantment) {
    return enchantments.getInt(BuiltInRegistries.ENCHANTMENT.wrapAsHolder(enchantment));
  }

  public Set<Holder<Enchantment>> keySet() {
    return Collections.unmodifiableSet(enchantments.keySet());
  }

  public Set<Object2IntMap.Entry<Holder<Enchantment>>> entrySet() {
    return Collections.unmodifiableSet(enchantments.object2IntEntrySet());
  }

  public int size() {
    return enchantments.size();
  }

  public boolean isEmpty() {
    return enchantments.isEmpty();
  }

  public boolean showInTooltip() {
    return showInTooltip;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    return obj instanceof ItemEnchantments other
      && showInTooltip == other.showInTooltip
      && enchantments.equals(other.enchantments);
  }

  @Override
  public int hashCode() {
    return 31 * enchantments.hashCode() + Boolean.hashCode(showInTooltip);
  }

  @Override
  public String toString() {
    return "ItemEnchantments{enchantments=" + enchantments + ", showInTooltip=" + showInTooltip + "}";
  }

  public static class Mutable {
    private final Object2IntOpenHashMap<Holder<Enchantment>> enchantments = new Object2IntOpenHashMap<>();
    public boolean showInTooltip;

    public Mutable(ItemEnchantments base) {
      this.enchantments.putAll(base.enchantments);
      this.showInTooltip = base.showInTooltip;
    }

    public void set(Holder<Enchantment> enchantment, int level) {
      if (level <= 0) {
        enchantments.removeInt(enchantment);
      } else {
        enchantments.put(enchantment, Math.min(level, 255));
      }
    }

    public void set(Enchantment enchantment, int level) {
      set(BuiltInRegistries.ENCHANTMENT.wrapAsHolder(enchantment), level);
    }

    public void upgrade(Holder<Enchantment> enchantment, int level) {
      if (level > 0) {
        enchantments.merge(enchantment, Math.min(level, 255), Math::max);
      }
    }

    public void upgrade(Enchantment enchantment, int level) {
      upgrade(BuiltInRegistries.ENCHANTMENT.wrapAsHolder(enchantment), level);
    }

    public void removeIf(Predicate<Holder<Enchantment>> predicate) {
      enchantments.keySet().removeIf(predicate);
    }

    public int getLevel(Holder<Enchantment> enchantment) {
      return enchantments.getOrDefault(enchantment, 0);
    }

    public int getLevel(Enchantment enchantment) {
      return getLevel(BuiltInRegistries.ENCHANTMENT.wrapAsHolder(enchantment));
    }

    public Set<Holder<Enchantment>> keySet() {
      return enchantments.keySet();
    }

    public ItemEnchantments toImmutable() {
      return enchantments.isEmpty() && showInTooltip
        ? EMPTY
        : new ItemEnchantments(new Object2IntOpenHashMap<>(enchantments), showInTooltip);
    }
  }
}
*///?}
