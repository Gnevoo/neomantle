package slimeknights.mantle.loot.condition;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import slimeknights.mantle.loot.MantleLoot;
import slimeknights.mantle.loot.RootLootTable;

/** Loot condition matching the ID of the root loot table currently being rolled. */
public record LootTableIdCondition(ResourceLocation targetLootTableId) implements LootItemCondition {
  /** Codec for this condition */
  public static final MapCodec<LootTableIdCondition> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
    ResourceLocation.CODEC.fieldOf("loot_table_id").forGetter(LootTableIdCondition::targetLootTableId)
  ).apply(inst, LootTableIdCondition::new));

  /** Creates a builder matching the given loot table ID */
  public static LootItemCondition.Builder builder(ResourceLocation targetLootTableId) {
    return () -> new LootTableIdCondition(targetLootTableId);
  }

  @Override
  //? if >=26.1 {
  /*public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.storage.loot.predicates.LootItemCondition> codec() {
    return CODEC;
  }
  *///?} else {
  public LootItemConditionType getType() {
    return MantleLoot.LOOT_TABLE_ID.get();
  }
  //?}

  //? if >=26.4 {
  /*@Override
  public void validate(net.minecraft.world.level.storage.loot.ValidationContext context) {}

  @javax.annotation.Nullable
  @Override
  public Boolean constantValue(ConstantConditionEvaluationContext context) {
    return null;
  }
  *///?}

  @Override
  public boolean test(LootContext context) {
    LootTable table = ((RootLootTable) context).mantle$getRootTable();
    if (table == null) {
      return false;
    }
    //? if >=1.21.2 {
    /*return context.getLevel().getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(Registries.LOOT_TABLE, targetLootTableId)) == table;
    *///?} elif >=1.20.5 {
    ResourceLocation id = context.getLevel().getServer().reloadableRegistries().get().registryOrThrow(Registries.LOOT_TABLE).getKey(table);
    return targetLootTableId.equals(id);
    //?} elif <1.20 {
    /*return context.getLevel().getServer().getLootTables().get(targetLootTableId) == table;
    *///?} else {
    /*return context.getLevel().getServer().getLootData().getLootTable(targetLootTableId) == table;
    *///?}
  }
}
