package slimeknights.mantle.mixin;

import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import slimeknights.mantle.loot.RootLootTable;

import javax.annotation.Nullable;
import java.util.Set;

/** Tracks the root loot table and exposes whether a roll is already active on {@link LootContext}. */
@Mixin(LootContext.class)
public abstract class LootContextMixin implements RootLootTable {
  @Shadow
  @Final
  //? if <1.20 {
  /*private Set<LootTable> visitedTables;
  *///?} else {
  private Set<LootContext.VisitedEntry<?>> visitedElements;
  //?}

  @Unique
  @Nullable
  private LootTable mantle$rootTable;

  @Override
  public void mantle$setRootTable(@Nullable LootTable table) {
    this.mantle$rootTable = table;
  }

  @Override
  @Nullable
  public LootTable mantle$getRootTable() {
    return this.mantle$rootTable;
  }

  @Override
  public boolean mantle$isRolling() {
    //? if <1.20 {
    /*return !this.visitedTables.isEmpty();
    *///?} else {
    return !this.visitedElements.isEmpty();
    //?}
  }
}
