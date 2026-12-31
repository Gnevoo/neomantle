package slimeknights.mantle.loot;

import com.google.gson.JsonDeserializer;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.loot.condition.BlockTagLootCondition;
import slimeknights.mantle.loot.condition.ContainsItemModifierLootCondition;
import slimeknights.mantle.loot.condition.EmptyModifierLootCondition;
import slimeknights.mantle.loot.condition.HasLootContextSetCondition;
import slimeknights.mantle.loot.condition.ILootModifierCondition;
import slimeknights.mantle.loot.condition.InvertedModifierLootCondition;
import slimeknights.mantle.loot.condition.LootTableIdCondition;
import slimeknights.mantle.loot.condition.TagEmptyLootCondition;
import slimeknights.mantle.loot.condition.TagFilledLootCondition;
import slimeknights.mantle.loot.entry.TagPreferenceLootEntry;
import slimeknights.mantle.loot.function.RetexturedLootFunction;
import slimeknights.mantle.loot.function.SetFluidLootFunction;
import slimeknights.mantle.registration.ModRegistrar;
import slimeknights.mantle.registration.RegistryEntry;

import static slimeknights.mantle.loot.condition.ILootModifierCondition.MODIFIER_CONDITIONS;

/** Registers Mantle's loot conditions, functions, entries, and loot modifier serializers. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class MantleLoot {
  private static final ModRegistrar REGISTRAR = ModRegistrar.of(Mantle.modId);

  //? if >=26.1 {
  /*/^* Matches if the passed tag is empty ^/
  public static final RegistryEntry<com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.predicates.LootItemCondition>, com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.predicates.LootItemCondition>> TAG_EMPTY =
    REGISTRAR.register(Registries.LOOT_CONDITION_TYPE, "tag_empty", () -> TagEmptyLootCondition.CODEC);
  /^* Matches if the passed tag is filled ^/
  public static final RegistryEntry<com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.predicates.LootItemCondition>, com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.predicates.LootItemCondition>> TAG_FILLED =
    REGISTRAR.register(Registries.LOOT_CONDITION_TYPE, "tag_filled", () -> TagFilledLootCondition.CODEC);
  /^* Condition to match a block tag and property predicate ^/
  public static final RegistryEntry<com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.predicates.LootItemCondition>, com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.predicates.LootItemCondition>> BLOCK_TAG_CONDITION =
    REGISTRAR.register(Registries.LOOT_CONDITION_TYPE, "block_tag", () -> BlockTagLootCondition.CODEC);
  /^* Condition that ensures all required parameters of a loot context set are present ^/
  public static final RegistryEntry<com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.predicates.LootItemCondition>, com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.predicates.LootItemCondition>> HAS_CONTEXT_SET =
    REGISTRAR.register(Registries.LOOT_CONDITION_TYPE, "has_context_set", () -> HasLootContextSetCondition.CODEC);
  /^* Condition matching the root loot table ID ^/
  public static final RegistryEntry<com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.predicates.LootItemCondition>, com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.predicates.LootItemCondition>> LOOT_TABLE_ID =
    REGISTRAR.register(Registries.LOOT_CONDITION_TYPE, "loot_table_id", () -> LootTableIdCondition.CODEC);
  /^* Function to add block entity texture to a dropped item ^/
  public static final RegistryEntry<com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.functions.LootItemFunction>, com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.functions.LootItemFunction>> RETEXTURED_FUNCTION =
    REGISTRAR.register(Registries.LOOT_FUNCTION_TYPE, "fill_retextured_block", () -> RetexturedLootFunction.CODEC);
  /^* Function to add a fluid to a fluid container item ^/
  public static final RegistryEntry<com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.functions.LootItemFunction>, com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.functions.LootItemFunction>> SET_FLUID_FUNCTION =
    REGISTRAR.register(Registries.LOOT_FUNCTION_TYPE, "set_fluid", () -> SetFluidLootFunction.CODEC);
  /^* Entry to pull a value from a tag preference ^/
  public static final RegistryEntry<com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer>, com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer>> TAG_PREFERENCE =
    REGISTRAR.register(Registries.LOOT_POOL_ENTRY_TYPE, "tag_preference", () -> TagPreferenceLootEntry.CODEC);
  *///?} else {
  /** Matches if the passed tag is empty */
  public static final RegistryEntry<LootItemConditionType, LootItemConditionType> TAG_EMPTY =
    REGISTRAR.register(Registries.LOOT_CONDITION_TYPE, "tag_empty", () -> new LootItemConditionType(/*? if >=1.20.5 {*/TagEmptyLootCondition.CODEC/*?} elif >=1.20.2 {*//*TagEmptyLootCondition.CODEC.codec()*//*?} else {*//*slimeknights.mantle.compat.loot.LootCompat.codecSerializer(TagEmptyLootCondition.CODEC.codec())*//*?}*/));
  /** Matches if the passed tag is filled */
  public static final RegistryEntry<LootItemConditionType, LootItemConditionType> TAG_FILLED =
    REGISTRAR.register(Registries.LOOT_CONDITION_TYPE, "tag_filled", () -> new LootItemConditionType(/*? if >=1.20.5 {*/TagFilledLootCondition.CODEC/*?} elif >=1.20.2 {*//*TagFilledLootCondition.CODEC.codec()*//*?} else {*//*slimeknights.mantle.compat.loot.LootCompat.codecSerializer(TagFilledLootCondition.CODEC.codec())*//*?}*/));
  /** Condition to match a block tag and property predicate */
  public static final RegistryEntry<LootItemConditionType, LootItemConditionType> BLOCK_TAG_CONDITION =
    REGISTRAR.register(Registries.LOOT_CONDITION_TYPE, "block_tag", () -> new LootItemConditionType(/*? if >=1.20.5 {*/BlockTagLootCondition.CODEC/*?} elif >=1.20.2 {*//*BlockTagLootCondition.CODEC.codec()*//*?} else {*//*slimeknights.mantle.compat.loot.LootCompat.codecSerializer(BlockTagLootCondition.CODEC.codec())*//*?}*/));
  /** Condition that ensures all required parameters of a loot context set are present */
  public static final RegistryEntry<LootItemConditionType, LootItemConditionType> HAS_CONTEXT_SET =
    REGISTRAR.register(Registries.LOOT_CONDITION_TYPE, "has_context_set", () -> new LootItemConditionType(/*? if >=1.20.5 {*/HasLootContextSetCondition.CODEC/*?} elif >=1.20.2 {*//*HasLootContextSetCondition.CODEC.codec()*//*?} else {*//*slimeknights.mantle.compat.loot.LootCompat.codecSerializer(HasLootContextSetCondition.CODEC.codec())*//*?}*/));
  /** Condition matching the root loot table ID */
  public static final RegistryEntry<LootItemConditionType, LootItemConditionType> LOOT_TABLE_ID =
    REGISTRAR.register(Registries.LOOT_CONDITION_TYPE, "loot_table_id", () -> new LootItemConditionType(/*? if >=1.20.5 {*/LootTableIdCondition.CODEC/*?} elif >=1.20.2 {*//*LootTableIdCondition.CODEC.codec()*//*?} else {*//*slimeknights.mantle.compat.loot.LootCompat.codecSerializer(LootTableIdCondition.CODEC.codec())*//*?}*/));
  //?}

  //? if >=1.20.5 <26.1 {
  /** Function to add block entity texture to a dropped item */
  public static final RegistryEntry<LootItemFunctionType<?>, LootItemFunctionType<RetexturedLootFunction>> RETEXTURED_FUNCTION =
    REGISTRAR.register(Registries.LOOT_FUNCTION_TYPE, "fill_retextured_block", () -> new LootItemFunctionType<>(RetexturedLootFunction.CODEC));
  /** Function to add a fluid to a fluid container item */
  public static final RegistryEntry<LootItemFunctionType<?>, LootItemFunctionType<SetFluidLootFunction>> SET_FLUID_FUNCTION =
    REGISTRAR.register(Registries.LOOT_FUNCTION_TYPE, "set_fluid", () -> new LootItemFunctionType<>(SetFluidLootFunction.CODEC));
  //?} elif >=1.20.2 <1.20.5 {
  /*public static final RegistryEntry<LootItemFunctionType, LootItemFunctionType> RETEXTURED_FUNCTION =
    REGISTRAR.register(Registries.LOOT_FUNCTION_TYPE, "fill_retextured_block", () -> new LootItemFunctionType(RetexturedLootFunction.CODEC.codec()));
  public static final RegistryEntry<LootItemFunctionType, LootItemFunctionType> SET_FLUID_FUNCTION =
    REGISTRAR.register(Registries.LOOT_FUNCTION_TYPE, "set_fluid", () -> new LootItemFunctionType(SetFluidLootFunction.CODEC.codec()));
  *///?} elif <1.20.2 {
  /*public static final RegistryEntry<LootItemFunctionType, LootItemFunctionType> RETEXTURED_FUNCTION =
    REGISTRAR.register(Registries.LOOT_FUNCTION_TYPE, "fill_retextured_block", () -> new LootItemFunctionType(slimeknights.mantle.compat.loot.LootCompat.codecSerializer(RetexturedLootFunction.CODEC.codec())));
  public static final RegistryEntry<LootItemFunctionType, LootItemFunctionType> SET_FLUID_FUNCTION =
    REGISTRAR.register(Registries.LOOT_FUNCTION_TYPE, "set_fluid", () -> new LootItemFunctionType(slimeknights.mantle.compat.loot.LootCompat.codecSerializer(SetFluidLootFunction.CODEC.codec())));
  *///?}

  //? if <26.1 {
  /** Entry to pull a value from a tag preference */
  public static final RegistryEntry<LootPoolEntryType, LootPoolEntryType> TAG_PREFERENCE =
    REGISTRAR.register(Registries.LOOT_POOL_ENTRY_TYPE, "tag_preference", () -> new LootPoolEntryType(/*? if >=1.20.5 {*/TagPreferenceLootEntry.CODEC/*?} elif >=1.20.2 {*//*TagPreferenceLootEntry.CODEC.codec()*//*?} else {*//*slimeknights.mantle.compat.loot.LootCompat.codecSerializer(TagPreferenceLootEntry.CODEC.codec())*//*?}*/));
  //?}

  /** Registers loot modifier types, modifier condition deserializers, and the loot modifier reload listener */
  public static void init() {
    LootModifier.register(Mantle.getResource("add_entry"), AddEntryLootModifier.CODEC);
    LootModifier.register(Mantle.getResource("replace_item"), ReplaceItemLootModifier.CODEC);

    MODIFIER_CONDITIONS.registerDeserializer(InvertedModifierLootCondition.ID, (JsonDeserializer<? extends ILootModifierCondition>) InvertedModifierLootCondition::deserialize);
    MODIFIER_CONDITIONS.registerDeserializer(EmptyModifierLootCondition.ID, EmptyModifierLootCondition.INSTANCE);
    MODIFIER_CONDITIONS.registerDeserializer(ContainsItemModifierLootCondition.ID, (JsonDeserializer<? extends ILootModifierCondition>) ContainsItemModifierLootCondition::deserialize);

    LootModifierManager.init();
  }
}
