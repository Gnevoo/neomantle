package slimeknights.mantle.compat.component;

//? if <1.20.5 {
/*import com.google.common.collect.Iterables;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import slimeknights.mantle.compat.network.ByteBufCodecs;
import slimeknights.mantle.compat.network.RegistryFriendlyByteBuf;
import slimeknights.mantle.compat.network.StreamCodec;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

// Minimal 1.20.5+ PotionContents compatibility record.
public record PotionContents(Optional<Holder<Potion>> potion, Optional<Integer> customColor, List<MobEffectInstance> customEffects) {
  public static final PotionContents EMPTY = new PotionContents(Optional.empty(), Optional.empty(), List.of());

  private static final Codec<MobEffectInstance> EFFECT_CODEC = CompoundTag.CODEC.comapFlatMap(
    tag -> {
      MobEffectInstance instance = MobEffectInstance.load(tag);
      return instance != null ? DataResult.success(instance) : DataResult.error(() -> "Invalid MobEffectInstance tag: " + tag);
    },
    instance -> instance.save(new CompoundTag())
  );

  private static final StreamCodec<RegistryFriendlyByteBuf, MobEffectInstance> EFFECT_STREAM_CODEC =
    ByteBufCodecs.COMPOUND_TAG.map(MobEffectInstance::load, inst -> inst.save(new CompoundTag())).mapStream(buf -> buf);

  private static final Codec<PotionContents> FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(
    BuiltInRegistries.POTION.holderByNameCodec().optionalFieldOf("potion").forGetter(PotionContents::potion),
    Codec.INT.optionalFieldOf("custom_color").forGetter(PotionContents::customColor),
    EFFECT_CODEC.listOf().optionalFieldOf("custom_effects", List.of()).forGetter(PotionContents::customEffects)
  ).apply(instance, PotionContents::new));

  public static final Codec<PotionContents> CODEC = Codec.either(BuiltInRegistries.POTION.holderByNameCodec(), FULL_CODEC)
    .xmap(
      either -> either.map(PotionContents::new, c -> c),
      contents -> contents.customColor.isEmpty() && contents.customEffects.isEmpty() && contents.potion.isPresent()
        ? com.mojang.datafixers.util.Either.left(contents.potion.get())
        : com.mojang.datafixers.util.Either.right(contents)
    );

  public static final StreamCodec<RegistryFriendlyByteBuf, PotionContents> STREAM_CODEC = StreamCodec.composite(
    ByteBufCodecs.optional(ByteBufCodecs.holderRegistry(Registries.POTION)), PotionContents::potion,
    ByteBufCodecs.optional(ByteBufCodecs.INT), PotionContents::customColor,
    EFFECT_STREAM_CODEC.apply(ByteBufCodecs.list()), PotionContents::customEffects,
    PotionContents::new
  );

  public PotionContents(Holder<Potion> potion) {
    this(Optional.of(potion), Optional.empty(), List.of());
  }

  public PotionContents(Potion potion) {
    this(potion == Potions.EMPTY ? Optional.empty() : Optional.of(BuiltInRegistries.POTION.wrapAsHolder(potion)), Optional.empty(), List.of());
  }

  public static ItemStack createItemStack(Item item, Holder<Potion> potion) {
    ItemStack stack = new ItemStack(item);
    stack.set(DataComponents.POTION_CONTENTS, new PotionContents(potion));
    return stack;
  }

  public static ItemStack createItemStack(Item item, Potion potion) {
    return createItemStack(item, BuiltInRegistries.POTION.wrapAsHolder(potion));
  }

  public boolean is(Holder<Potion> target) {
    return potion.isPresent() && potion.get().value() == target.value() && customEffects.isEmpty() && customColor.isEmpty();
  }

  public boolean is(Potion target) {
    return potion.isPresent() && potion.get().value() == target && customEffects.isEmpty() && customColor.isEmpty();
  }

  public Iterable<MobEffectInstance> getAllEffects() {
    if (potion.isEmpty()) {
      return customEffects;
    }
    List<MobEffectInstance> base = potion.get().value().getEffects();
    return customEffects.isEmpty() ? base : Iterables.concat(base, customEffects);
  }

  public void forEachEffect(Consumer<MobEffectInstance> consumer) {
    if (potion.isPresent()) {
      for (MobEffectInstance effect : potion.get().value().getEffects()) {
        consumer.accept(new MobEffectInstance(effect));
      }
    }
    for (MobEffectInstance effect : customEffects) {
      consumer.accept(new MobEffectInstance(effect));
    }
  }

  public boolean hasEffects() {
    if (!customEffects.isEmpty()) {
      return true;
    }
    return potion.isPresent() && !potion.get().value().getEffects().isEmpty();
  }

  public int getColor() {
    if (customColor.isPresent()) {
      return customColor.get();
    }
    return getColor(getAllEffects());
  }

  public static int getColor(Holder<Potion> potion) {
    return PotionUtils.getColor(potion.value());
  }

  public static int getColor(Potion potion) {
    return PotionUtils.getColor(potion);
  }

  public static int getColor(Iterable<MobEffectInstance> effects) {
    if (effects instanceof Collection<MobEffectInstance> col) {
      return PotionUtils.getColor(col);
    }
    List<MobEffectInstance> list = new ArrayList<>();
    effects.forEach(list::add);
    return PotionUtils.getColor(list);
  }

  public PotionContents withPotion(Holder<Potion> newPotion) {
    return new PotionContents(Optional.of(newPotion), customColor, customEffects);
  }

  public PotionContents withEffectAdded(MobEffectInstance effect) {
    List<MobEffectInstance> list = new ArrayList<>(customEffects.size() + 1);
    list.addAll(customEffects);
    list.add(effect);
    return new PotionContents(potion, customColor, List.copyOf(list));
  }

  public void addPotionTooltip(Consumer<Component> consumer, float durationFactor, float ticksPerSecond) {
    addPotionTooltip(getAllEffects(), consumer, durationFactor, ticksPerSecond);
  }

  public static void addPotionTooltip(Iterable<MobEffectInstance> allEffects, Consumer<Component> consumer, float durationFactor, float ticksPerSecond) {
    List<MobEffectInstance> effects = new ArrayList<>();
    allEffects.forEach(effects::add);
    List<Component> lines = new ArrayList<>();
    //? if <1.19.3 {
    /^// it only takes a stack
    ItemStack stack = new ItemStack(net.minecraft.world.item.Items.POTION);
    PotionUtils.setCustomEffects(stack, effects);
    PotionUtils.addPotionTooltip(stack, lines, durationFactor);
    ^///?} elif <1.20.3 {
    /^PotionUtils.addPotionTooltip(effects, lines, durationFactor);
    ^///?} else {
    PotionUtils.addPotionTooltip(effects, lines, durationFactor, ticksPerSecond);
    //?}
    lines.forEach(consumer);
  }
}
*///?}
