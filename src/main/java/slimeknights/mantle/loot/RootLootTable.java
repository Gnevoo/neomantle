package slimeknights.mantle.loot;

import net.minecraft.world.level.storage.loot.LootTable;

import javax.annotation.Nullable;

/** Exposes the root loot table and active rolling state on a {@link net.minecraft.world.level.storage.loot.LootContext}. */
public interface RootLootTable {
  /** Sets the root loot table currently being rolled */
  void mantle$setRootTable(@Nullable LootTable table);

  /** Gets the root loot table currently being rolled, or null if none */
  @Nullable
  LootTable mantle$getRootTable();

  /** Returns true if the context is already inside a loot table roll */
  boolean mantle$isRolling();
}
