package slimeknights.mantle.loot.entry;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.entries./*? if >=26.3 {*//*SingleEntryContainerBase*//*?} else {*/LootPoolSingletonContainer/*?}*/;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import slimeknights.mantle.loot.MantleLoot;
import slimeknights.mantle.recipe.helper.TagPreference;

import java.util.List;
import java.util.function.Consumer;

/** Loot entry that returns the preferred item from a tag. See {@link TagPreference} */
public class TagPreferenceLootEntry extends /*? if >=26.3 {*//*SingleEntryContainerBase*//*?} else {*/LootPoolSingletonContainer/*?}*/ {
  /** Codec for this entry */
  //? if >=1.20.2 {
  public static final MapCodec<TagPreferenceLootEntry> CODEC = RecordCodecBuilder.mapCodec(inst ->
    inst.group(TagKey.codec(Registries.ITEM).fieldOf("tag").forGetter(e -> e.tag))
        .and(/*? if >=26.3 {*//*uniformFields*//*?} else {*/singletonFields/*?}*/(inst))
        .apply(inst, TagPreferenceLootEntry::new));
  //?} else {
  /*public static final MapCodec<TagPreferenceLootEntry> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
    TagKey.codec(Registries.ITEM).fieldOf("tag").forGetter(e -> e.tag),
    com.mojang.serialization.Codec.INT.optionalFieldOf("weight", /^? if <1.17 {^//^1^//^?} else {^/DEFAULT_WEIGHT/^?}^/).forGetter(e -> e.weight),
    com.mojang.serialization.Codec.INT.optionalFieldOf("quality", /^? if <1.17 {^//^0^//^?} else {^/DEFAULT_QUALITY/^?}^/).forGetter(e -> e.quality),
    slimeknights.mantle.compat.loot.LootCompat.LOOT_CONDITION_CODEC.listOf().optionalFieldOf("conditions", List.of()).forGetter(e -> List.of(e.conditions)),
    slimeknights.mantle.compat.loot.LootCompat.LOOT_FUNCTION_CODEC.listOf().optionalFieldOf("functions", List.of()).forGetter(e -> List.of(e.functions))
  ).apply(inst, TagPreferenceLootEntry::new));
  *///?}

  private final TagKey<Item> tag;
  protected TagPreferenceLootEntry(TagKey<Item> tag, int weight, int quality, /*? if >=26.3 {*//*java.util.Optional<net.minecraft.core.Holder<LootItemCondition>> conditions, java.util.Optional<net.minecraft.core.Holder<LootItemFunction>> functions*//*?} else {*/List<LootItemCondition> conditions, List<LootItemFunction> functions/*?}*/) {
    //? if >=1.20.2 {
    super(weight, quality, conditions, functions);
    //?} else {
    /*super(weight, quality, conditions.toArray(new LootItemCondition[0]), functions.toArray(new LootItemFunction[0]));
    *///?}
    this.tag = tag;
  }

  @Override
  //? if >=26.1 {
  /*public com.mojang.serialization.MapCodec<TagPreferenceLootEntry> codec() {
    return CODEC;
  }
  *///?} else {
  public LootPoolEntryType getType() {
    return MantleLoot.TAG_PREFERENCE.get();
  }
  //?}

  @Override
  protected void createItemStack(Consumer<ItemStack> consumer, LootContext context) {
    TagPreference.getPreference(tag).ifPresent(item -> consumer.accept(new ItemStack(item)));
  }

  /** Creates a new builder */
  @SuppressWarnings("unused") // API
  public static /*? if >=26.3 {*//*net.minecraft.world.level.storage.loot.entries.UniformContainerBase.*//*?}*/Builder<?> tagPreference(TagKey<Item> tag) {
    //? if >=1.20.2 {
    return simpleBuilder((weight, quality, conditions, functions) -> new TagPreferenceLootEntry(tag, weight, quality, conditions, functions));
    //?} else {
    /*return simpleBuilder((weight, quality, conditions, functions) -> new TagPreferenceLootEntry(tag, weight, quality, List.of(conditions), List.of(functions)));
    *///?}
  }
}
